package compass;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.inject.Inject;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.api.Skill;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentCaptor;

/** Exercises actual startup/shutdown and RuneLite's client-thread queue. */
public class PluginRuntimeLifecycleTest extends CatalogHostTest
{
    private final OsrsStrategistPlugin plugin = new OsrsStrategistPlugin();
    private final AtomicBoolean onClientThread = new AtomicBoolean();
    private final ClientThread clientThread = new ClientThread();
    private Client client;
    private StrategyDataAssembler assembler;
    private ClientToolbar toolbar;
    private OverlayManager overlays;

    @Before
    public void wire() throws Exception
    {
        for (Field field : OsrsStrategistPlugin.class.getDeclaredFields())
        {
            if (!field.isAnnotationPresent(Inject.class)) continue;
            field.setAccessible(true);
            field.set(plugin, field.getType() == PlanContinuityService.class
                    ? new PlanContinuityService() : mock(field.getType()));
        }
        set(plugin, "config", new OsrsStrategistConfig() { });
        set(plugin, "clientThread", clientThread);
        toolbar = (ClientToolbar) get(plugin, "clientToolbar");
        overlays = (OverlayManager) get(plugin, "overlayManager");
        assembler = (StrategyDataAssembler) get(plugin, "strategyDataAssembler");
        Player player = mock(Player.class);
        when(player.getName()).thenReturn("Test player");
        client = mock(Client.class, invocation -> {
            if (invocation.getMethod().getName().equals("isClientThread"))
                return onClientThread.get();
            assertTrue("Live client access outside client thread: "
                    + invocation.getMethod().getName(), onClientThread.get());
            switch (invocation.getMethod().getName())
            {
                case "getGameState": return GameState.LOGGED_IN;
                case "getLocalPlayer": return player;
                default: return RETURNS_DEFAULTS.answer(invocation);
            }
        });
        set(clientThread, "client", client);
        AccountReader reader = new AccountReader(client);
        when(assembler.read()).thenAnswer(invocation -> {
            reader.read(); // Real varbit/varp/player/skill reads enforce the contract.
            return null; // No stable account snapshot: publish the waiting state.
        });
    }

    @Test
    public void enableDisableEnableRegistersSidebarAndOverlaysWithoutOffThreadReads()
            throws Exception
    {
        for (int cycle = 0; cycle < 2; cycle++)
        {
            SwingUtilities.invokeAndWait(plugin::startUp);
            assertNotNull(get(plugin, "panel"));
            NavigationButton navigation = (NavigationButton) get(plugin, "navButton");
            assertEquals("Gielinor Compass", navigation.getTooltip());
            assertSame(get(plugin, "panel"), navigation.getPanel());
            verify(toolbar).addNavigation(navigation);
            verify(assembler, times(cycle)).read();
            drainClientQueue();
            verify(assembler, times(cycle + 1)).read();
            SwingUtilities.invokeAndWait(plugin::shutDown);
            verify(toolbar).removeNavigation(navigation);
            assertNull(get(plugin, "panel"));
        }
        verify(overlays, times(6)).add(any());
        verify(overlays, times(6)).remove(any());
        onClientThread.set(true);
        verify(client, times(2)).getVarbitValue(VarbitID.IRONMAN);
        onClientThread.set(false);
    }

    @Test
    public void queuedReadFromDisabledEnableCannotRunAgainstNextPanel() throws Exception
    {
        SwingUtilities.invokeAndWait(plugin::startUp);
        SwingUtilities.invokeAndWait(plugin::shutDown);
        drainClientQueue();
        verify(assembler, never()).read();
        SwingUtilities.invokeAndWait(plugin::startUp);
        SwingUtilities.invokeAndWait(plugin::shutDown);
        SwingUtilities.invokeAndWait(plugin::startUp);
        drainClientQueue();
        verify(assembler, times(1)).read();
        SwingUtilities.invokeAndWait(plugin::shutDown);
    }

    @Test
    public void cosmeticTextSizeChangeDoesNotScheduleAFullLiveRead() throws Exception
    {
        SwingUtilities.invokeAndWait(plugin::startUp);
        drainClientQueue();
        ConfigChanged event = new ConfigChanged();
        event.setGroup(OsrsStrategistConfig.GROUP);
        event.setKey(CompassConfigKeys.SIDEBAR_TEXT_SIZE);
        SwingUtilities.invokeAndWait(() -> plugin.onConfigChanged(event));
        verify(assembler, times(1)).read();
        drainClientQueue();
        verify(assembler, times(1)).read();

        // A genuine panel refresh still schedules the client-thread read.
        Method refresh = OsrsStrategistPlugin.class.getDeclaredMethod("updateAccountPanel");
        refresh.setAccessible(true);
        SwingUtilities.invokeAndWait(() -> {
            try { refresh.invoke(plugin); }
            catch (ReflectiveOperationException e) { throw new AssertionError(e); }
        });
        verify(assembler, times(1)).read();
        drainClientQueue();
        verify(assembler, times(2)).read();
        SwingUtilities.invokeAndWait(plugin::shutDown);
    }

    @Test
    public void loggedOutStartupKeepsConfigAndSidebarAvailable() throws Exception
    {
        onClientThread.set(true);
        doReturn(GameState.LOGIN_SCREEN).when(client).getGameState();
        onClientThread.set(false);
        ConfigManager manager = mock(ConfigManager.class);
        OsrsStrategistConfig config = new OsrsStrategistConfig() { };
        when(manager.getConfig(OsrsStrategistConfig.class)).thenReturn(config);
        assertSame(config, plugin.provideConfig(manager));
        SwingUtilities.invokeAndWait(plugin::startUp);
        drainClientQueue();
        assertNotNull(get(plugin, "navButton"));
        onClientThread.set(true);
        verify(client, never()).getVarbitValue(anyInt());
        onClientThread.set(false);
        SwingUtilities.invokeAndWait(plugin::shutDown);
    }

    @Test
    public void queuedProgressUpdateCannotMutateNextEnablePanel() throws Exception
    {
        SwingUtilities.invokeAndWait(plugin::startUp);
        ProgressAnalyticsService progress = (ProgressAnalyticsService) get(
                plugin, "progressAnalyticsService");
        clearInvocations(progress);

        CountDownLatch edtBlocked = new CountDownLatch(1);
        CountDownLatch releaseEdt = new CountDownLatch(1);
        SwingUtilities.invokeLater(() ->
        {
            edtBlocked.countDown();
            try { releaseEdt.await(5, TimeUnit.SECONDS); }
            catch (InterruptedException interrupted)
            {
                Thread.currentThread().interrupt();
            }
        });
        assertTrue(edtBlocked.await(5, TimeUnit.SECONDS));

        Method update = OsrsStrategistPlugin.class.getDeclaredMethod(
                "updateProgressPanel");
        update.setAccessible(true);
        try
        {
            SwingUtilities.invokeLater(plugin::shutDown);
            SwingUtilities.invokeLater(plugin::startUp);
            update.invoke(plugin);
        }
        finally
        {
            releaseEdt.countDown();
        }
        SwingUtilities.invokeAndWait(() -> { });
        try
        {
            verify(progress, never()).snapshot();
        }
        finally
        {
            SwingUtilities.invokeAndWait(plugin::shutDown);
        }
    }

    @Test
    public void profileChangeRejectsQueuedProgressAndClearsRenderedCharacter()
            throws Exception
    {
        SwingUtilities.invokeAndWait(plugin::startUp);
        drainClientQueue();
        OsrsStrategistPanel activePanel = (OsrsStrategistPanel) get(
                plugin, "panel");
        ProgressAnalyticsService progress = (ProgressAnalyticsService) get(
                plugin, "progressAnalyticsService");
        SwingUtilities.invokeAndWait(() -> activePanel.updateAccount(
                "Character A", "Main", "Members", 2000));
        assertTrue(((JLabel) get(activePanel, "accountName"))
                .getText().contains("Character A"));
        clearInvocations(progress);

        CountDownLatch edtBlocked = new CountDownLatch(1);
        CountDownLatch releaseEdt = new CountDownLatch(1);
        SwingUtilities.invokeLater(() ->
        {
            edtBlocked.countDown();
            try { releaseEdt.await(5, TimeUnit.SECONDS); }
            catch (InterruptedException interrupted)
            {
                Thread.currentThread().interrupt();
            }
        });
        assertTrue(edtBlocked.await(5, TimeUnit.SECONDS));

        Method update = OsrsStrategistPlugin.class.getDeclaredMethod(
                "updateProgressPanel");
        update.setAccessible(true);
        try
        {
            update.invoke(plugin);
            plugin.onRuneScapeProfileChanged(null);
        }
        finally
        {
            releaseEdt.countDown();
        }
        SwingUtilities.invokeAndWait(() -> { });

        verify(progress, never()).snapshot();
        assertFalse(((JLabel) get(activePanel, "accountName"))
                .getText().contains("Character A"));

        clearInvocations(progress);
        update.invoke(plugin);
        SwingUtilities.invokeAndWait(() -> { });
        verify(progress, times(1)).snapshot();
        SwingUtilities.invokeAndWait(plugin::shutDown);
    }

    @Test
    public void profileChangeRejectsQueuedImmediateStrategyResult()
            throws Exception
    {
        SwingUtilities.invokeAndWait(plugin::startUp);
        drainClientQueue();
        OsrsStrategistPanel activePanel = (OsrsStrategistPanel) get(
                plugin, "panel");
        ProgressAnalyticsService progress = (ProgressAnalyticsService) get(
                plugin, "progressAnalyticsService");
        StrategyEngine engine = (StrategyEngine) get(plugin, "strategyEngine");
        GameData data = GameData.builder(null).build();
        StrategyResult characterA = strategyResult("Character A strategy");
        StrategyResult characterB = strategyResult("Character B strategy");
        when(engine.evaluate(any(), any(), any(), any(), any(), anyBoolean(),
                anyBoolean(), anyBoolean(), any())).thenReturn(characterA,
                        characterB);
        set(plugin, "latestData", data);
        clearInvocations(progress);

        CountDownLatch edtBlocked = new CountDownLatch(1);
        CountDownLatch releaseEdt = new CountDownLatch(1);
        SwingUtilities.invokeLater(() ->
        {
            edtBlocked.countDown();
            try { releaseEdt.await(5, TimeUnit.SECONDS); }
            catch (InterruptedException interrupted)
            {
                Thread.currentThread().interrupt();
            }
        });
        assertTrue(edtBlocked.await(5, TimeUnit.SECONDS));
        Method refresh = OsrsStrategistPlugin.class.getDeclaredMethod(
                "refreshStrategyImmediately");
        refresh.setAccessible(true);
        try
        {
            refresh.invoke(plugin);
            plugin.onRuneScapeProfileChanged(null);
        }
        finally
        {
            releaseEdt.countDown();
        }
        SwingUtilities.invokeAndWait(() -> { });

        verify(progress, never()).snapshot();
        assertFalse(((JTextArea) get(activePanel, "recommendationTitle"))
                .getText().contains("Character A strategy"));

        set(plugin, "latestData", data);
        refresh.invoke(plugin);
        SwingUtilities.invokeAndWait(() -> { });
        verify(progress, times(1)).snapshot();
        assertTrue(((JTextArea) get(activePanel, "recommendationTitle"))
                .getText().contains("Character B strategy"));
        SwingUtilities.invokeAndWait(plugin::shutDown);
    }

    @Test
    public void profileChangeRejectsQueuedFullAccountResult() throws Exception
    {
        SwingUtilities.invokeAndWait(plugin::startUp);
        drainClientQueue();
        OsrsStrategistPanel activePanel = (OsrsStrategistPanel) get(
                plugin, "panel");
        ProgressAnalyticsService progress = (ProgressAnalyticsService) get(
                plugin, "progressAnalyticsService");
        StrategyEngine engine = (StrategyEngine) get(plugin, "strategyEngine");
        GameData characterA = GameData.builder(account("Character A")).build();
        GameData characterB = GameData.builder(account("Character B")).build();
        doReturn(characterA, characterB).when(assembler).read();
        when(engine.evaluate(any(), any(), any(), any(), any(), anyBoolean(),
                anyBoolean(), anyBoolean(), any())).thenReturn(
                        strategyResult("Character A strategy"),
                        strategyResult("Character B strategy"));
        clearInvocations(progress);

        CountDownLatch edtBlocked = new CountDownLatch(1);
        CountDownLatch releaseEdt = new CountDownLatch(1);
        SwingUtilities.invokeLater(() ->
        {
            edtBlocked.countDown();
            try { releaseEdt.await(5, TimeUnit.SECONDS); }
            catch (InterruptedException interrupted)
            {
                Thread.currentThread().interrupt();
            }
        });
        assertTrue(edtBlocked.await(5, TimeUnit.SECONDS));
        Method refresh = OsrsStrategistPlugin.class.getDeclaredMethod(
                "updateAccountPanelOnClientThread");
        refresh.setAccessible(true);
        try
        {
            refresh.invoke(plugin);
            plugin.onRuneScapeProfileChanged(null);
        }
        finally
        {
            releaseEdt.countDown();
        }
        SwingUtilities.invokeAndWait(() -> { });

        verify(progress, never()).snapshot();
        assertFalse(((JLabel) get(activePanel, "accountName"))
                .getText().contains("Character A"));
        assertFalse(((JTextArea) get(activePanel, "recommendationTitle"))
                .getText().contains("Character A strategy"));

        refresh.invoke(plugin);
        SwingUtilities.invokeAndWait(() -> { });
        verify(progress, times(1)).snapshot();
        assertTrue(((JLabel) get(activePanel, "accountName"))
                .getText().contains("Character B"));
        assertTrue(((JTextArea) get(activePanel, "recommendationTitle"))
                .getText().contains("Character B strategy"));
        SwingUtilities.invokeAndWait(plugin::shutDown);
    }

    @Test
    public void profileChangeClearsEveryCharacterOwnedOverlay()
            throws Exception
    {
        StrategicPlanStep step = new StrategicPlanStep(
                "action:character-a", GoalNodeKind.ACTIVITY,
                "Character A action", "Test plan", CompletionRule.none(),
                "candidate:character-a");
        set(plugin, "latestPlan", new StrategicPlan(
                GoalType.MAX, account("Character A"),
                java.util.Collections.singletonList(step), 0, 1L));
        MilestoneRewardOverlay milestone = (MilestoneRewardOverlay) get(
                plugin, "milestoneRewardOverlay");
        MethodGuidanceOverlay guidance = (MethodGuidanceOverlay) get(
                plugin, "methodGuidanceOverlay");
        RecommendationDetailsOverlay details =
                (RecommendationDetailsOverlay) get(
                        plugin, "recommendationDetailsOverlay");
        clearInvocations(milestone, guidance, details);

        plugin.onRuneScapeProfileChanged(null);

        verify(milestone).clear();
        verify(guidance).clear();
        verify(details).clear();
        assertNull(get(plugin, "latestPlan"));
    }

    @Test
    public void completedPlanStepCheckpointsOnlyWhenMilestoneIsNew()
            throws Exception
    {
        AccountSnapshot account = account("Planner", 2);
        GameData data = GameData.builder(account).build();
        PlayerStrategyProfile profile = profile(GoalType.BARROWS_GLOVES);
        StrategicPlanStep completed = new StrategicPlanStep(
                "skill:fishing:2", GoalNodeKind.SKILL_LEVEL,
                "Fishing 1 → 2", "Goal path",
                CompletionRule.skillLevel(Skill.FISHING, 2),
                "skill:fishing");
        StrategicPlanStep next = new StrategicPlanStep(
                "quest:heroes-quest", GoalNodeKind.QUEST,
                "Heroes' Quest", "Goal path", CompletionRule.none(), null);
        StrategicPlan previous = new StrategicPlan(
                GoalType.BARROWS_GLOVES, account,
                Arrays.asList(completed, next), 0, 1L);
        StrategicPlan rebuilt = new StrategicPlan(
                GoalType.BARROWS_GLOVES, account,
                Collections.singletonList(next), 0, 2L);
        StrategyResult fresh = new StrategyResult(
                Collections.singletonList(new Recommendation(
                        "quest:heroes-quest", "Complete Heroes' Quest",
                        "Goal path", 10, Confidence.VERIFIED, null,
                        Safety.verifiedSafe(false))),
                Collections.emptyList(), rebuilt);
        StrategyEngine engine = (StrategyEngine) get(plugin, "strategyEngine");
        ProgressAnalyticsService progress = (ProgressAnalyticsService) get(
                plugin, "progressAnalyticsService");
        when(engine.evaluate(any(), any(), any(), any(), any(), anyBoolean(),
                anyBoolean(), anyBoolean(), any())).thenReturn(fresh);
        when(progress.recordMilestone(any())).thenReturn(false, true);
        Method evaluate = OsrsStrategistPlugin.class.getDeclaredMethod(
                "evaluateAndStabilize", GameData.class,
                PlayerStrategyProfile.class);
        evaluate.setAccessible(true);

        set(plugin, "latestPlan", previous);
        StrategyResult rejected = (StrategyResult) evaluate.invoke(
                plugin, data, profile);
        assertEquals(next.getId(), rejected.getPlan().getCurrentStep().getId());
        assertFalse((boolean) get(plugin, "progressCheckpointPending"));

        set(plugin, "latestPlan", previous);
        StrategyResult accepted = (StrategyResult) evaluate.invoke(
                plugin, data, profile);
        assertEquals(next.getId(), accepted.getPlan().getCurrentStep().getId());
        assertTrue((boolean) get(plugin, "progressCheckpointPending"));

        evaluate.invoke(plugin, data, profile);
        ArgumentCaptor<ProgressMilestone> milestones =
                ArgumentCaptor.forClass(ProgressMilestone.class);
        verify(progress, times(2)).recordMilestone(milestones.capture());
        ProgressMilestone milestone = milestones.getAllValues().get(1);
        assertEquals("plan-step:skill:fishing:2", milestone.getId());
        assertEquals(ProgressMilestoneType.PLAN_STEP, milestone.getType());
        assertEquals("Fishing 1 → 2 complete", milestone.getTitle());
        assertEquals(GoalType.BARROWS_GLOVES.name(), milestone.getGoalId());
    }

    @Test
    public void incompletePlanStepDoesNotRecordMilestone() throws Exception
    {
        AccountSnapshot account = account("Planner", 2);
        GameData data = GameData.builder(account).build();
        PlayerStrategyProfile profile = profile(GoalType.BARROWS_GLOVES);
        StrategicPlanStep current = new StrategicPlanStep(
                "skill:fishing:3", GoalNodeKind.SKILL_LEVEL,
                "Fishing 2 → 3", "Goal path",
                CompletionRule.skillLevel(Skill.FISHING, 3),
                "skill:fishing");
        StrategicPlan plan = new StrategicPlan(
                GoalType.BARROWS_GLOVES, account,
                Collections.singletonList(current), 0, 1L);
        StrategyResult fresh = new StrategyResult(
                Collections.singletonList(new Recommendation(
                        "skill:fishing", "Train Fishing to 3", "Goal path",
                        10, Confidence.VERIFIED, null,
                        Safety.verifiedSafe(false))),
                Collections.emptyList(), plan);
        StrategyEngine engine = (StrategyEngine) get(plugin, "strategyEngine");
        ProgressAnalyticsService progress = (ProgressAnalyticsService) get(
                plugin, "progressAnalyticsService");
        when(engine.evaluate(any(), any(), any(), any(), any(), anyBoolean(),
                anyBoolean(), anyBoolean(), any())).thenReturn(fresh);
        set(plugin, "latestPlan", plan);
        Method evaluate = OsrsStrategistPlugin.class.getDeclaredMethod(
                "evaluateAndStabilize", GameData.class,
                PlayerStrategyProfile.class);
        evaluate.setAccessible(true);

        evaluate.invoke(plugin, data, profile);

        verify(progress, never()).recordMilestone(any());
        assertFalse((boolean) get(plugin, "progressCheckpointPending"));
    }

    @Test
    public void acceptedPlanMilestoneCheckpointsOnceToActiveProfile()
            throws Exception
    {
        AccountProfileStore store = (AccountProfileStore) get(
                plugin, "accountProfileStore");
        ProgressAnalyticsService progress = (ProgressAnalyticsService) get(
                plugin, "progressAnalyticsService");
        ProgressAnalyticsService observed = new ProgressAnalyticsService();
        observed.reset(1L);
        observed.recordMilestone(new ProgressMilestone(
                "plan-step:skill:fishing:2", ProgressMilestoneType.PLAN_STEP,
                "Fishing 1 → 2 complete", "Plan step complete",
                GoalType.BARROWS_GLOVES.name(), 2L));
        when(store.activeProfileKey()).thenReturn("profile-a");
        when(progress.snapshot(anyLong())).thenReturn(observed.snapshot(2L));
        set(plugin, "loadedProgressProfileKey", "profile-a");
        set(plugin, "progressCheckpointPending", true);
        set(plugin, "lastProgressCheckpointAtMillis", 0L);
        Method checkpoint = OsrsStrategistPlugin.class.getDeclaredMethod(
                "checkpointProgressSession");
        checkpoint.setAccessible(true);

        checkpoint.invoke(plugin);
        long checkpointAt = (long) get(
                plugin, "lastProgressCheckpointAtMillis");
        checkpoint.invoke(plugin);

        ArgumentCaptor<ProgressHistory> saved =
                ArgumentCaptor.forClass(ProgressHistory.class);
        verify(store, times(1)).saveProgress(saved.capture());
        assertEquals("plan-step:skill:fishing:2",
                saved.getValue().getMilestones().get(0).getId());
        assertFalse((boolean) get(plugin, "progressCheckpointPending"));
        assertTrue(checkpointAt > 0L);
        assertEquals(checkpointAt,
                (long) get(plugin, "lastProgressCheckpointAtMillis"));
        assertFalse((boolean) get(plugin, "savingProfileConfiguration"));
    }

    @Test
    public void changedOrMissingProfileCannotReceivePendingCheckpoint()
            throws Exception
    {
        AccountProfileStore store = (AccountProfileStore) get(
                plugin, "accountProfileStore");
        ProgressAnalyticsService progress = (ProgressAnalyticsService) get(
                plugin, "progressAnalyticsService");
        Method checkpoint = OsrsStrategistPlugin.class.getDeclaredMethod(
                "checkpointProgressSession");
        checkpoint.setAccessible(true);

        for (String active : Arrays.asList("profile-b", null))
        {
            clearInvocations(store, progress);
            when(store.activeProfileKey()).thenReturn(active);
            set(plugin, "loadedProgressProfileKey", "profile-a");
            set(plugin, "progressCheckpointPending", true);
            set(plugin, "lastProgressCheckpointAtMillis", 7L);

            checkpoint.invoke(plugin);

            verify(store, never()).saveProgress(any());
            verify(progress, never()).snapshot(anyLong());
            assertTrue((boolean) get(plugin, "progressCheckpointPending"));
            assertEquals(7L,
                    (long) get(plugin, "lastProgressCheckpointAtMillis"));
        }
    }

    @Test
    public void profileChangeArchivesMatchingSessionExactlyOnce()
            throws Exception
    {
        AccountProfileStore store = (AccountProfileStore) get(
                plugin, "accountProfileStore");
        ProgressAnalyticsService progress = (ProgressAnalyticsService) get(
                plugin, "progressAnalyticsService");
        ProgressAnalyticsService observed = new ProgressAnalyticsService();
        observed.reset(1L);
        observed.recordMilestone(new ProgressMilestone(
                "plan-step:skill:fishing:2", ProgressMilestoneType.PLAN_STEP,
                "Fishing 1 → 2 complete", "Plan step complete",
                GoalType.BARROWS_GLOVES.name(), 2L));
        when(store.activeProfileKey()).thenReturn("profile-a");
        when(progress.snapshot()).thenReturn(observed.snapshot(2L));
        set(plugin, "loadedProgressProfileKey", "profile-a");
        set(plugin, "progressCheckpointPending", true);
        set(plugin, "lastProgressCheckpointAtMillis", 7L);

        plugin.onRuneScapeProfileChanged(null);

        ArgumentCaptor<ProgressHistory> saved =
                ArgumentCaptor.forClass(ProgressHistory.class);
        verify(store, times(1)).saveProgress(saved.capture());
        verify(progress, times(1)).snapshot();
        verify(progress, times(2)).reset();
        assertEquals("plan-step:skill:fishing:2",
                saved.getValue().getMilestones().get(0).getId());
        assertNull(get(plugin, "loadedProgressProfileKey"));
        assertFalse((boolean) get(plugin, "progressCheckpointPending"));
        assertEquals(0L,
                (long) get(plugin, "lastProgressCheckpointAtMillis"));
        assertTrue(((ProgressHistory) get(plugin, "progressHistory"))
                .getSessions().isEmpty());
        assertFalse((boolean) get(plugin, "savingProfileConfiguration"));

        clearInvocations(progress);
        plugin.onRuneScapeProfileChanged(null);

        verify(store, times(1)).saveProgress(any());
        verify(progress, never()).snapshot();
        verify(progress, times(1)).reset();
    }

    @Test
    public void changedOrMissingProfileCannotReceiveTerminalArchive()
            throws Exception
    {
        AccountProfileStore store = (AccountProfileStore) get(
                plugin, "accountProfileStore");
        ProgressAnalyticsService progress = (ProgressAnalyticsService) get(
                plugin, "progressAnalyticsService");

        for (String active : Arrays.asList("profile-b", null))
        {
            clearInvocations(store, progress);
            when(store.activeProfileKey()).thenReturn(active);
            set(plugin, "loadedProgressProfileKey", "profile-a");
            set(plugin, "progressCheckpointPending", true);
            set(plugin, "lastProgressCheckpointAtMillis", 7L);

            plugin.onRuneScapeProfileChanged(null);

            verify(store, never()).saveProgress(any());
            verify(progress, never()).snapshot();
            verify(progress, times(1)).reset();
            assertNull(get(plugin, "loadedProgressProfileKey"));
            assertFalse((boolean) get(plugin, "progressCheckpointPending"));
            assertEquals(0L,
                    (long) get(plugin, "lastProgressCheckpointAtMillis"));
            assertTrue(((ProgressHistory) get(plugin, "progressHistory"))
                    .getSessions().isEmpty());
            assertFalse((boolean) get(plugin, "savingProfileConfiguration"));
        }
    }

    @Test
    public void shutdownSerializesMatchingArchiveBeforeClearingHistory()
            throws Exception
    {
        SwingUtilities.invokeAndWait(plugin::startUp);
        drainClientQueue();
        AccountProfileStore store = (AccountProfileStore) get(
                plugin, "accountProfileStore");
        ProgressAnalyticsService progress = (ProgressAnalyticsService) get(
                plugin, "progressAnalyticsService");
        ProgressAnalyticsService observed = new ProgressAnalyticsService();
        observed.reset(1L);
        observed.recordMilestone(new ProgressMilestone(
                "plan-step:skill:fishing:2", ProgressMilestoneType.PLAN_STEP,
                "Fishing 1 → 2 complete", "Plan step complete",
                GoalType.BARROWS_GLOVES.name(), 2L));
        AtomicBoolean payloadObserved = new AtomicBoolean();
        when(store.activeProfileKey()).thenReturn("profile-a");
        when(progress.snapshot()).thenReturn(observed.snapshot(2L));
        doAnswer(invocation ->
        {
            ProgressHistory saved = invocation.getArgument(0);
            assertEquals("plan-step:skill:fishing:2",
                    saved.getMilestones().get(0).getId());
            payloadObserved.set(true);
            return null;
        }).when(store).saveProgress(any());
        set(plugin, "loadedProgressProfileKey", "profile-a");
        set(plugin, "progressCheckpointPending", true);
        set(plugin, "lastProgressCheckpointAtMillis", 7L);
        clearInvocations(progress);

        SwingUtilities.invokeAndWait(plugin::shutDown);

        assertTrue(payloadObserved.get());
        verify(store, times(1)).saveProgress(any());
        verify(progress, times(1)).snapshot();
        verify(progress, times(2)).reset();
        assertNull(get(plugin, "loadedProgressProfileKey"));
        assertFalse((boolean) get(plugin, "progressCheckpointPending"));
        assertEquals(0L,
                (long) get(plugin, "lastProgressCheckpointAtMillis"));
        assertTrue(((ProgressHistory) get(plugin, "progressHistory"))
                .getMilestones().isEmpty());
        assertNull(get(plugin, "panel"));
        assertNull(get(plugin, "navButton"));
        assertFalse((boolean) get(plugin, "savingProfileConfiguration"));

        clearInvocations(progress);
        SwingUtilities.invokeAndWait(plugin::shutDown);

        verify(store, times(1)).saveProgress(any());
        verify(progress, never()).snapshot();
        verify(progress, times(1)).reset();
    }

    @Test
    public void changedOrMissingProfileCannotReceiveShutdownArchive()
            throws Exception
    {
        AccountProfileStore store = (AccountProfileStore) get(
                plugin, "accountProfileStore");
        ProgressAnalyticsService progress = (ProgressAnalyticsService) get(
                plugin, "progressAnalyticsService");

        for (String active : Arrays.asList("profile-b", null))
        {
            clearInvocations(store, progress);
            when(store.activeProfileKey()).thenReturn(active);
            set(plugin, "loadedProgressProfileKey", "profile-a");
            set(plugin, "progressCheckpointPending", true);
            set(plugin, "lastProgressCheckpointAtMillis", 7L);

            SwingUtilities.invokeAndWait(plugin::shutDown);

            verify(store, never()).saveProgress(any());
            verify(progress, never()).snapshot();
            verify(progress, times(1)).reset();
            assertNull(get(plugin, "loadedProgressProfileKey"));
            assertFalse((boolean) get(plugin, "progressCheckpointPending"));
            assertEquals(0L,
                    (long) get(plugin, "lastProgressCheckpointAtMillis"));
            assertTrue(((ProgressHistory) get(plugin, "progressHistory"))
                    .getMilestones().isEmpty());
            assertFalse((boolean) get(plugin, "savingProfileConfiguration"));
        }
    }

    @Test
    public void logoutDataNullRefreshClearsEveryCharacterOwnedOverlay()
            throws Exception
    {
        set(plugin, "config", new MutableOverlayConfig());
        SwingUtilities.invokeAndWait(plugin::startUp);
        drainClientQueue();
        set(plugin, "latestData", GameData.builder(null).build());
        doReturn(null).when(assembler).read();
        MilestoneRewardOverlay milestone = (MilestoneRewardOverlay) get(
                plugin, "milestoneRewardOverlay");
        MethodGuidanceOverlay guidance = (MethodGuidanceOverlay) get(
                plugin, "methodGuidanceOverlay");
        RecommendationDetailsOverlay details =
                (RecommendationDetailsOverlay) get(
                        plugin, "recommendationDetailsOverlay");
        clearInvocations(milestone, guidance, details);
        GameStateChanged loggedOut = new GameStateChanged();
        loggedOut.setGameState(GameState.LOGIN_SCREEN);

        plugin.onGameStateChanged(loggedOut);
        drainClientQueue();

        verify(milestone).clear();
        verify(guidance).clear();
        verify(details).clear();

        GameData characterB = GameData.builder(account("Character B")).build();
        StrategyResult resultB = strategyResult("Character B strategy");
        Recommendation recommendationB = resultB.recommendations.get(0);
        GuidanceChecklist checklistB = new GuidanceChecklist(
                recommendationB.id, recommendationB.title,
                "Character B method", java.util.Collections.emptyList(),
                "B supplies", "B location", "B action", "B review", null);
        StrategyEngine engine = (StrategyEngine) get(plugin, "strategyEngine");
        MethodGuidanceService service = (MethodGuidanceService) get(
                plugin, "methodGuidanceService");
        doReturn(characterB).when(assembler).read();
        when(engine.evaluate(any(), any(), any(), any(), any(), anyBoolean(),
                anyBoolean(), anyBoolean(), any())).thenReturn(resultB);
        when(service.build(recommendationB, characterB)).thenReturn(checklistB);
        clearInvocations(assembler, milestone, guidance, details, service);
        GameStateChanged loggedIn = new GameStateChanged();
        loggedIn.setGameState(GameState.LOGGED_IN);
        plugin.onGameStateChanged(loggedIn);
        set(plugin, "lastStrategyRefreshAtMillis", Long.MIN_VALUE);

        onClientThread.set(true);
        try { plugin.onGameTick(new GameTick()); }
        finally { onClientThread.set(false); }
        SwingUtilities.invokeAndWait(() -> { });

        verify(assembler, times(1)).read();
        verify(guidance).update(checklistB);
        verifyNoInteractions(milestone);
        verify(details, never()).showRecommendation(any(), any());
        OsrsStrategistPanel activePanel = (OsrsStrategistPanel) get(
                plugin, "panel");
        assertTrue(((JLabel) get(activePanel, "accountName"))
                .getText().contains("Character B"));
        assertTrue(((JTextArea) get(activePanel, "recommendationTitle"))
                .getText().contains("Character B strategy"));
        SwingUtilities.invokeAndWait(plugin::shutDown);
    }

    @Test
    public void strategicEventBurstPerformsOneFullReadAtGameTickBoundary()
            throws Exception
    {
        SwingUtilities.invokeAndWait(plugin::startUp);
        drainClientQueue();
        clearInvocations(assembler);
        set(plugin, "lastStrategyRefreshAtMillis", Long.MIN_VALUE);

        plugin.onVarbitChanged(null);
        plugin.onVarbitChanged(null);
        plugin.onVarbitChanged(null);
        onClientThread.set(true);
        try
        {
            plugin.onGameTick(new GameTick());
            plugin.onGameTick(new GameTick());
        }
        finally
        {
            onClientThread.set(false);
        }
        SwingUtilities.invokeAndWait(() -> { });

        verify(assembler, times(1)).read();
        verify(assembler, times(2)).observeAccess();
        verify(assembler, times(1)).observeFarmingPatches();
        verify(assembler, times(1)).observePoh();
        verifyNoMoreInteractions(assembler);
        SwingUtilities.invokeAndWait(plugin::shutDown);
    }

    @Test
    public void overlayConfigTransitionsClearStaleOwnerWithoutReranking()
            throws Exception
    {
        MutableOverlayConfig config = new MutableOverlayConfig();
        set(plugin, "config", config);
        GameData data = GameData.builder(null).build();
        Recommendation recommendation = new Recommendation(
                "skill:fletching", "Train Fletching", "Test route", 10,
                Confidence.VERIFIED,
                new Guidance("Fletch the verified batch.", "Knife and logs.",
                        "A safe bank.", "Stop at the checkpoint."),
                Safety.unknown());
        GuidanceChecklist checklist = new GuidanceChecklist(
                recommendation.getId(), recommendation.getTitle(),
                "Verified method", java.util.Collections.emptyList(),
                "Knife and logs.", "A safe bank.",
                "Fletch the verified batch.", "Review at the checkpoint.",
                null);

        MethodGuidanceService service = (MethodGuidanceService) get(
                plugin, "methodGuidanceService");
        MethodGuidanceOverlay guidance = (MethodGuidanceOverlay) get(
                plugin, "methodGuidanceOverlay");
        RecommendationDetailsOverlay details =
                (RecommendationDetailsOverlay) get(
                        plugin, "recommendationDetailsOverlay");
        StrategyEngine engine = (StrategyEngine) get(plugin, "strategyEngine");
        when(service.build(recommendation, data)).thenReturn(checklist);
        set(plugin, "latestData", data);
        set(plugin, "latestRecommendations",
                java.util.Collections.singletonList(recommendation));

        clearInvocations(assembler, engine, service, guidance, details);
        plugin.onConfigChanged(configEvent(CompassConfigKeys.METHOD_OVERLAY));
        verify(guidance).update(checklist);
        verify(details, never()).showRecommendation(any(), any());

        clearInvocations(service, guidance, details);
        Method showDetails = OsrsStrategistPlugin.class.getDeclaredMethod(
                "updateRecommendationDetails", Recommendation.class);
        showDetails.setAccessible(true);
        showDetails.invoke(plugin, recommendation);
        verify(details).showRecommendation(eq(recommendation),
                nullable(GoalRecommendationContext.class));
        verify(guidance).clear();
        verify(service, never()).build(any(), any());

        clearInvocations(service, guidance, details);
        when(details.hasRecommendation()).thenReturn(true);
        plugin.onConfigChanged(configEvent(CompassConfigKeys.METHOD_OVERLAY));
        verify(details).hasRecommendation();
        verify(guidance).clear();
        verify(guidance, never()).update(any());
        verify(service, never()).build(any(), any());

        clearInvocations(service, guidance, details);
        config.details = false;
        when(details.hasRecommendation()).thenReturn(false);
        plugin.onConfigChanged(configEvent(CompassConfigKeys.DETAILS_OVERLAY));
        verify(details).clear();
        verify(details).hasRecommendation();
        verify(guidance).update(checklist);

        clearInvocations(service, guidance, details);
        config.method = false;
        plugin.onConfigChanged(configEvent(CompassConfigKeys.METHOD_OVERLAY));
        verify(details).clear();
        verify(guidance).clear();
        verify(service, never()).build(any(), any());

        clearInvocations(service, guidance, details);
        config.details = true;
        config.method = true;
        showDetails.invoke(plugin, recommendation);
        clearInvocations(service, guidance, details);
        showDetails.invoke(plugin, new Object[] { null });
        verify(details).clear();
        verify(details).hasRecommendation();
        verify(guidance).update(checklist);

        verifyNoInteractions(assembler, engine);
    }

    private void drainClientQueue() throws Exception
    {
        onClientThread.set(true);
        try
        {
            Method drain = ClientThread.class.getDeclaredMethod("invoke");
            drain.setAccessible(true);
            drain.invoke(clientThread);
        }
        finally { onClientThread.set(false); }
        SwingUtilities.invokeAndWait(() -> { });
    }

    private static Object get(Object target, String name) throws Exception
    {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    private static void set(Object target, String name, Object value) throws Exception
    {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    private static ConfigChanged configEvent(String key)
    {
        ConfigChanged event = new ConfigChanged();
        event.setGroup(OsrsStrategistConfig.GROUP);
        event.setKey(key);
        return event;
    }

    private static StrategyResult strategyResult(String title)
    {
        Recommendation recommendation = new Recommendation(
                "skill:test", title, "Profile isolation test", 10,
                Confidence.VERIFIED, null, Safety.unknown());
        return new StrategyResult(java.util.Collections.singletonList(
                recommendation), java.util.Collections.emptyList(), null);
    }

    private static AccountSnapshot account(String name)
    {
        return account(name, 1);
    }

    private static AccountSnapshot account(String name, int fishing)
    {
        EnumMap<Skill, Integer> levels = new EnumMap<>(Skill.class);
        levels.put(Skill.FISHING, fishing);
        return new AccountSnapshot(name, 1L, 0, "Main", Membership.P2P,
                1, 100, 0L, levels, Collections.emptyMap());
    }

    private static PlayerStrategyProfile profile(GoalType goal)
    {
        return new PlayerStrategyProfile(StrategyMode.BALANCED,
                SessionIntent.PICK_FOR_ME, QuestTolerance.NORMAL, goal,
                false, false, false);
    }

    private static final class MutableOverlayConfig
            implements OsrsStrategistConfig
    {
        private boolean details = true;
        private boolean method = true;

        @Override
        public boolean showDetailsOverlay() { return details; }

        @Override
        public boolean showInGameGuidance() { return method; }
    }
}
