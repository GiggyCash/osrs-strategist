package compass;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import net.runelite.api.Experience;
import net.runelite.api.Skill;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class SlayerStrategistTest extends CatalogHostTest
{
    private final SlayerStrategist strategist = TestFixtures.slayerStrategist();

    @Test
    public void unknownLiveStateIsNotTreatedAsNoTask()
    {
        SlayerDecisionResult result = strategist.assess(context(0,
                SlayerSnapshot.unknown(), StrategyMode.EFFICIENT,
                SessionIntent.PICK_FOR_ME, GoalType.SLAYER_85,
                false, Collections.emptyList(), null));

        assertEquals(SlayerState.UNKNOWN, result.getAssignmentState());
        assertEquals(SlayerDecision.PREP_FIRST, result.getDecision());
        assertEquals(Confidence.CHECK_NEEDED,
                result.getConfidence());
        assertTrue(result.getGuidance().getNote().contains("kept unknown"));
    }

    @Test
    public void unknownLiveStateLeadsOnlyAsExplicitSafeVerification()
    {
        StrategyContext context = context(0, SlayerSnapshot.unknown(),
                StrategyMode.EFFICIENT, SessionIntent.PICK_FOR_ME,
                GoalType.SLAYER_85, false, Collections.emptyList(), null);
        java.util.List<Recommendation> candidates =
                TestFixtures.slayerCandidateProvider().candidates(context);

        assertEquals(1, candidates.size());
        Recommendation verification = candidates.get(0);
        assertEquals("verify:slayer-assignment", verification.getId());
        assertEquals(Confidence.CHECK_NEEDED, verification.getConfidence());
        assertTrue(verification.getGuidance().getAction()
                .contains("Turael or Aya"));
        assertTrue(verification.getGuidance().getSupplies()
                .contains("Do not prepare a task-specific loadout"));
        assertTrue(new ActionabilityPolicy().canLeadQueue(verification));

        java.util.List<Recommendation> queue = TestFixtures.strategyEngine(
                null, null, null, null, new ActionabilityPolicy())
                .buildPlayerQueue(candidates, context);
        assertEquals(1, queue.size());
        assertEquals("verify:slayer-assignment", queue.get(0).getId());
    }

    @Test
    public void mortimerLiveChoiceIsResolvedFromTaskAndModifierProperties()
    {
        SlayerSnapshot choice = TestFixtures.slayerSnapshot(null, 0, "Mortimer", null,
                250, null, 300, 2, 0, null, Arrays.asList(
                        new SlayerTaskOffer("Dust devils", "Slayer XP", 20, false),
                        new SlayerTaskOffer("Hellhounds", "Quantity", 10, false)),
                true, Confidence.VERIFIED);
        StrategyContext context = context(0, choice, StrategyMode.EFFICIENT,
                SessionIntent.LONG_SESSION, GoalType.SLAYER_85, false,
                Collections.emptyList(), null);

        SlayerDecisionResult result = strategist.assess(context);

        assertEquals(SlayerState.CHOICE_PENDING,
                result.getAssignmentState());
        assertEquals("Dust devils", result.getRecommendedOffer().getTaskName());
        assertTrue(result.getGuidance().getAction().contains("Slayer XP"));
        Recommendation candidate = TestFixtures.slayerCandidateProvider()
                .candidates(context).get(0);
        assertEquals("slayer:choose-task", candidate.getId());
        assertEquals("Choose Dust devils from Mortimer", candidate.getTitle());
    }

    @Test
    public void incompleteMortimerChoiceFailsClosedInsteadOfHidingAnOption()
    {
        SlayerSnapshot choice = TestFixtures.slayerSnapshot(null, 0, "Mortimer", null,
                250, null, 300, 2, 0, null, Arrays.asList(
                        new SlayerTaskOffer("Dust devils", "Slayer XP", 20, false),
                        new SlayerTaskOffer(null, null, 0, false)),
                true, Confidence.VERIFIED);

        SlayerDecisionResult result = strategist.assess(context(0, choice,
                StrategyMode.EFFICIENT, SessionIntent.LONG_SESSION,
                GoalType.SLAYER_85, false, Collections.emptyList(), null));

        assertEquals(Confidence.CHECK_NEEDED,
                result.getConfidence());
        assertNull(result.getRecommendedOffer());
        assertTrue(result.getGuidance().getAction().contains("Keep Mortimer"));
    }

    @Test
    public void incompleteMortimerChoiceLeadsOnlyAsSafeVerification()
    {
        SlayerSnapshot choice = TestFixtures.slayerSnapshot(null, 0,
                "Mortimer", null, 250, null, 300, 2, 0, null,
                Arrays.asList(
                        new SlayerTaskOffer("Dust devils", "Slayer XP", 20,
                                false),
                        new SlayerTaskOffer(null, null, 0, false)),
                true, Confidence.VERIFIED);
        StrategyContext context = context(0, choice, StrategyMode.EFFICIENT,
                SessionIntent.LONG_SESSION, GoalType.SLAYER_85, false,
                Collections.emptyList(), null);
        Recommendation verification = TestFixtures.slayerCandidateProvider()
                .candidates(context).get(0);

        assertEquals("verify:slayer-choice", verification.getId());
        assertEquals(Confidence.CHECK_NEEDED, verification.getConfidence());
        assertTrue(verification.getGuidance().getAction()
                .contains("Keep Mortimer's task-choice interface open"));
        assertTrue(verification.getGuidance().getSupplies()
                .contains("Do not select a task"));
        assertTrue(new ActionabilityPolicy().canLeadQueue(verification));

        java.util.List<Recommendation> queue = TestFixtures.strategyEngine(
                null, null, null, null, new ActionabilityPolicy())
                .buildPlayerQueue(Collections.singletonList(verification),
                        context);
        assertEquals(1, queue.size());
        assertEquals("verify:slayer-choice", queue.get(0).getId());
    }

    @Test
    public void unreviewedLiveTaskLeadsOnlyAsExplicitPreparationCheck()
    {
        SlayerSnapshot task = snapshot("Unreviewed future beasts", 42,
                "Duradel", null, 500, 21, 300, 6, 2);
        StrategyContext context = context(0, task, StrategyMode.EFFICIENT,
                SessionIntent.LONG_SESSION, GoalType.SLAYER_85, false,
                Collections.emptyList(), null);

        SlayerDecisionResult result = strategist.assess(context);
        assertEquals(SlayerDecision.PREP_FIRST, result.getDecision());
        assertEquals(Confidence.CHECK_NEEDED, result.getConfidence());
        assertNull(result.getTaskProfile());
        assertNull(result.getSelectedAlternativeName());
        assertNull(result.getRecommendedReward());
        assertNull(result.getRecommendedOffer());
        assertTrue(result.getGuidance().getAction()
                .contains("enchanted gem"));
        assertTrue(result.getGuidance().getSupplies()
                .contains("Do not assume protection, weapon or supply"));
        assertTrue(result.getGuidance().getLocation()
                .contains("live assignment interface"));

        Recommendation verification = TestFixtures.slayerCandidateProvider()
                .candidates(context).get(0);
        assertEquals("prepare:slayer-task", verification.getId());
        assertEquals("Prepare for Unreviewed future beasts",
                verification.getTitle());
        assertTrue(new ActionabilityPolicy().canLeadQueue(verification));
        java.util.List<Recommendation> queue = TestFixtures.strategyEngine(
                null, null, null, null, new ActionabilityPolicy())
                .buildPlayerQueue(Collections.singletonList(verification),
                        context);
        assertEquals(1, queue.size());
        assertEquals("prepare:slayer-task", queue.get(0).getId());
    }

    @Test
    public void directBossTaskRequiresEncounterReadinessNotGenericSlayerGear()
    {
        SlayerSnapshot task = snapshot("Vorkath", 12, "Duradel", null,
                500, 21, 300, 6, 2);

        SlayerDecisionResult result = strategist.assess(context(0, task,
                StrategyMode.BALANCED, SessionIntent.LONG_SESSION,
                GoalType.GEAR_TARGET, false, Collections.emptyList(), null));

        assertEquals(SlayerDecision.PREP_FIRST, result.getDecision());
        assertTrue(result.getGuidance().getAction().contains("Vorkath"));
        assertTrue(result.getGuidance().getSupplies().contains("generic Slayer"));
    }

    @Test
    public void mortimerCancellationUsesItsHundredPointEconomy()
    {
        SlayerSnapshot lowPoints = snapshot("Hellhounds", 180, "Mortimer",
                null, 150, null, 300, 2, 2);
        SlayerDecisionResult keep = strategist.assess(context(0, lowPoints,
                StrategyMode.EFFICIENT, SessionIntent.QUICK_20_MIN,
                GoalType.AUTOMATIC, false, Collections.emptyList(), null));
        assertEquals(SlayerDecision.DO, keep.getDecision());

        SlayerSnapshot sustainable = snapshot("Hellhounds", 180, "Mortimer",
                null, 200, null, 300, 2, 2);
        SlayerDecisionResult skip = strategist.assess(context(0, sustainable,
                StrategyMode.EFFICIENT, SessionIntent.QUICK_20_MIN,
                GoalType.AUTOMATIC, false, Collections.emptyList(), null));
        assertEquals(SlayerDecision.SKIP, skip.getDecision());
        assertTrue(skip.getGuidance().getAction().contains("100 Slayer points"));
    }

    @Test
    public void ordinaryNoTaskSelectionUsesMasterProperties()
    {
        SlayerSnapshot noTask = snapshot(null, 0, null, null,
                500, 20, 300, 6, 2);
        SlayerDecisionResult result = strategist.assess(context(0, noTask,
                StrategyMode.EFFICIENT, SessionIntent.LONG_SESSION,
                GoalType.SLAYER_85, false, Collections.emptyList(), null));

        assertEquals(SlayerState.NO_TASK, result.getAssignmentState());
        assertNull(result.getDecision());
        assertEquals("duradel", result.getMaster().getId());
        assertTrue(result.getGuidance().getAction().contains("Duradel/Kuradal"));
    }

    @Test
    public void currentSpecialMasterRulesRemainDistinct()
    {
        SlayerMasterCatalog catalog = new SlayerMasterCatalog();
        SlayerMasterProfile spria = catalog.byId("spria");
        SlayerMasterProfile mortimer = catalog.byId("mortimer");

        assertEquals(0, spria.getNormalPoints());
        assertEquals(40, spria.getBlockCost());
        assertEquals(100, mortimer.getCancelCost());
        assertEquals(120, mortimer.getBlockCost());
        StrategyContext eligible = context(0, snapshot(null, 0, null, null,
                0, 0, 300, 6, 0), StrategyMode.BALANCED,
                SessionIntent.PICK_FOR_ME, GoalType.AUTOMATIC, false,
                Collections.emptyList(), null);
        assertTrue(catalog.eligible(eligible).stream()
                .anyMatch(p -> "mortimer".equals(p.getId())));
        assertFalse(catalog.eligible(eligible).stream()
                .anyMatch(p -> "spria".equals(p.getId())));
    }

    @Test
    public void liveLockedRewardCanLeadBeforeTheNextAssignment()
    {
        EnumMap<SlayerReward, Capability> rewardStates =
                new EnumMap<>(SlayerReward.class);
        for (SlayerReward reward : SlayerReward.values())
            rewardStates.put(reward, Capability.BLOCKED);
        SlayerSnapshot noTask = TestFixtures.slayerSnapshot(null, 0, null, null,
                100, 20, 300, 6, null,
                new SlayerRewardSnapshot(rewardStates),
                Confidence.VERIFIED);

        StrategyContext context = context(1, noTask, StrategyMode.EFFICIENT,
                SessionIntent.LONG_SESSION, GoalType.SLAYER_85, false,
                Collections.emptyList(), null);
        SlayerDecisionResult result = strategist.assess(context);

        assertEquals(SlayerReward.BIGGER_AND_BADDER,
                result.getRecommendedReward());
        assertTrue(result.getGuidance().getAction()
                .contains("Bigger and Badder"));
        assertTrue(result.getGuidance().getNote().contains("30-point"));
        Recommendation candidate = TestFixtures.slayerCandidateProvider()
                .candidates(context).get(0);
        assertEquals("slayer:unlock:bigger-and-badder", candidate.getId());
    }

    @Test
    public void uimTaskStoragePurchaseSurvivesTheFinalQueueWithoutBankingClaims()
    {
        EnumMap<SlayerReward, Capability> rewardStates =
                new EnumMap<>(SlayerReward.class);
        for (SlayerReward reward : SlayerReward.values())
            rewardStates.put(reward, Capability.VERIFIED);
        rewardStates.put(SlayerReward.TASK_STORAGE, Capability.BLOCKED);
        SlayerSnapshot noTask = TestFixtures.slayerSnapshot(null, 0, null, null,
                1000, 20, 300, 6, null,
                new SlayerRewardSnapshot(rewardStates), Confidence.VERIFIED);
        StrategyContext uim = context(2, noTask, StrategyMode.BALANCED,
                SessionIntent.PICK_FOR_ME, GoalType.AUTOMATIC, false,
                Collections.emptyList(), null);

        SlayerCandidateProvider provider = TestFixtures.slayerCandidateProvider();
        Recommendation purchase = provider.candidates(uim).get(0);

        assertEquals("slayer:unlock:task-storage", purchase.getId());
        assertEquals(Confidence.VERIFIED, purchase.getConfidence());
        assertTrue(purchase.getGuidance().getAction()
                .contains("Buy Task Storage for 500"));
        assertTrue(purchase.getGuidance().getNote().contains("30-point"));
        assertTrue(new ActionabilityPolicy().canLeadQueue(purchase));
        assertTrue(new CandidateSafetyPolicy().isAllowed(purchase, uim));

        String playerText = (purchase.getTitle() + " " + purchase.getReason()
                + " " + purchase.getGuidance().getAction() + " "
                + purchase.getGuidance().getSupplies() + " "
                + purchase.getGuidance().getLocation() + " "
                + purchase.getGuidance().getNote()).toLowerCase();
        assertFalse(playerText.contains("conventional bank"));
        assertFalse(playerText.contains("grand exchange"));
        assertFalse(playerText.contains("buy from"));
        assertFalse(playerText.contains("purchase from"));

        java.util.List<Recommendation> queue = TestFixtures.strategyEngine(
                null, null, null, null, new ActionabilityPolicy())
                .buildPlayerQueue(Collections.singletonList(purchase), uim);
        assertEquals(1, queue.size());
        assertEquals("slayer:unlock:task-storage", queue.get(0).getId());

        StrategyContext main = context(0, noTask, StrategyMode.BALANCED,
                SessionIntent.PICK_FOR_ME, GoalType.AUTOMATIC, false,
                Collections.emptyList(), null);
        java.util.List<Recommendation> mainCandidates = provider.candidates(main);
        assertEquals(1, mainCandidates.size());
        assertEquals("slayer:get-task", mainCandidates.get(0).getId());
        assertFalse(mainCandidates.stream().anyMatch(candidate ->
                "slayer:unlock:task-storage".equals(candidate.getId())));
    }

    @Test
    public void mainQuickSessionTaskStorageRequiresTheFullReserveBoundary()
    {
        EnumMap<SlayerReward, Capability> rewardStates =
                new EnumMap<>(SlayerReward.class);
        for (SlayerReward reward : SlayerReward.values())
            rewardStates.put(reward, Capability.VERIFIED);
        rewardStates.put(SlayerReward.TASK_STORAGE, Capability.BLOCKED);
        int threshold = SlayerReward.TASK_STORAGE.getPointCost()
                + SlayerPointEconomy.SKIP_COST;
        assertEquals(530, threshold);

        SlayerSnapshot eligible = TestFixtures.slayerSnapshot(null, 0, null,
                null, threshold, 20, 300, 6, null,
                new SlayerRewardSnapshot(rewardStates), Confidence.VERIFIED);
        StrategyContext quick = context(0, eligible, StrategyMode.BALANCED,
                SessionIntent.QUICK_20_MIN, GoalType.AUTOMATIC, false,
                Collections.emptyList(), null);
        SlayerCandidateProvider provider = TestFixtures.slayerCandidateProvider();
        Recommendation purchase = provider.candidates(quick).get(0);

        assertEquals("slayer:unlock:task-storage", purchase.getId());
        assertEquals(Confidence.VERIFIED, purchase.getConfidence());
        assertTrue(purchase.getGuidance().getAction()
                .contains("Buy Task Storage for 500"));
        assertTrue(purchase.getGuidance().getNote().contains("30-point"));
        assertTrue(new ActionabilityPolicy().canLeadQueue(purchase));
        assertTrue(new CandidateSafetyPolicy().isAllowed(purchase, quick));
        java.util.List<Recommendation> queue = TestFixtures.strategyEngine(
                null, null, null, null, new ActionabilityPolicy())
                .buildPlayerQueue(Collections.singletonList(purchase), quick);
        assertEquals("slayer:unlock:task-storage", queue.get(0).getId());

        SlayerSnapshot belowReserve = TestFixtures.slayerSnapshot(null, 0,
                null, null, threshold - 1, 20, 300, 6, null,
                new SlayerRewardSnapshot(rewardStates), Confidence.VERIFIED);
        StrategyContext underfunded = context(0, belowReserve,
                StrategyMode.BALANCED, SessionIntent.QUICK_20_MIN,
                GoalType.AUTOMATIC, false, Collections.emptyList(), null);
        assertEquals("slayer:get-task",
                provider.candidates(underfunded).get(0).getId());

        StrategyContext ordinary = context(0, eligible, StrategyMode.BALANCED,
                SessionIntent.PICK_FOR_ME, GoalType.AUTOMATIC, false,
                Collections.emptyList(), null);
        assertEquals("slayer:get-task",
                provider.candidates(ordinary).get(0).getId());
    }

    @Test
    public void unknownRewardOwnershipDoesNotCreateAPurchaseClaim()
    {
        SlayerSnapshot noTask = snapshot(null, 0, null, null,
                500, 20, 300, 6, null);
        SlayerDecisionResult result = strategist.assess(context(0, noTask,
                StrategyMode.EFFICIENT, SessionIntent.LONG_SESSION,
                GoalType.SLAYER_85, false, Collections.emptyList(), null));

        assertNull(result.getRecommendedReward());
        assertEquals("duradel", result.getMaster().getId());
    }

    @Test
    public void verifiedAndUnknownRewardsReturnToTheMasterFinalQueue()
    {
        EnumMap<SlayerReward, Capability> verified =
                new EnumMap<>(SlayerReward.class);
        for (SlayerReward reward : SlayerReward.values())
            verified.put(reward, Capability.VERIFIED);
        EnumMap<SlayerReward, Capability> unknown =
                new EnumMap<>(SlayerReward.class);
        SlayerCandidateProvider provider = TestFixtures.slayerCandidateProvider();

        for (Map<SlayerReward, Capability> rewardStates
                : Arrays.asList(verified, unknown))
        {
            SlayerSnapshot noTask = TestFixtures.slayerSnapshot(null, 0, null,
                    null, 1000, 20, 300, 6, null,
                    new SlayerRewardSnapshot(rewardStates), Confidence.VERIFIED);
            StrategyContext context = context(0, noTask,
                    StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                    GoalType.AUTOMATIC, false, Collections.emptyList(), null);
            Recommendation candidate = provider.candidates(context).get(0);

            assertEquals("slayer:get-task", candidate.getId());
            assertEquals(Confidence.VERIFIED, candidate.getConfidence());
            assertFalse(candidate.getId().startsWith("slayer:unlock:"));
            String playerText = (candidate.getTitle() + " "
                    + candidate.getReason() + " "
                    + candidate.getGuidance().getAction()).toLowerCase();
            assertFalse(playerText.contains("buy "));
            assertFalse(playerText.contains("purchase"));
            assertTrue(new ActionabilityPolicy().canLeadQueue(candidate));
            assertTrue(new CandidateSafetyPolicy().isAllowed(candidate,
                    context));

            java.util.List<Recommendation> queue = TestFixtures.strategyEngine(
                    null, null, null, null, new ActionabilityPolicy())
                    .buildPlayerQueue(Collections.singletonList(candidate),
                            context);
            assertEquals(1, queue.size());
            assertEquals("slayer:get-task", queue.get(0).getId());
        }
    }

    @Test
    public void extensionPurchaseRequiresMatchingGoalSessionAndLiveLockState()
    {
        EnumMap<SlayerReward, Capability> rewardStates =
                new EnumMap<>(SlayerReward.class);
        for (SlayerReward reward : SlayerReward.values())
            rewardStates.put(reward, Capability.VERIFIED);
        rewardStates.put(SlayerReward.EXTEND_NECHRYAELS,
                Capability.BLOCKED);
        SlayerSnapshot noTask = TestFixtures.slayerSnapshot(null, 0, null, null,
                200, 20, 300, 6, null,
                new SlayerRewardSnapshot(rewardStates),
                Confidence.VERIFIED);

        SlayerDecisionResult longSession = strategist.assess(context(1,
                noTask, StrategyMode.EFFICIENT, SessionIntent.LONG_SESSION,
                GoalType.SLAYER_85, false, Collections.emptyList(), null));
        assertEquals(SlayerReward.EXTEND_NECHRYAELS,
                longSession.getRecommendedReward());
        assertTrue(longSession.getGuidance().getNote()
                .contains("cancellation reserve"));

        SlayerDecisionResult quickSession = strategist.assess(context(1,
                noTask, StrategyMode.EFFICIENT, SessionIntent.QUICK_20_MIN,
                GoalType.SLAYER_85, false, Collections.emptyList(), null));
        assertNull(quickSession.getRecommendedReward());
    }

    @Test
    public void milestonePointEconomyMateriallyInfluencesMasterScore()
    {
        SlayerSnapshot noTask = snapshot(null, 0, null, null,
                500, 9, 300, 6, 2);
        SlayerDecisionResult milestone = strategist.assess(context(0, noTask,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                GoalType.AUTOMATIC, false, Collections.emptyList(), null));
        SlayerSnapshot ordinaryState = snapshot(null, 0, null, null,
                500, 20, 300, 6, 2);
        SlayerDecisionResult ordinary = strategist.assess(context(0,
                ordinaryState, StrategyMode.BALANCED,
                SessionIntent.PICK_FOR_ME, GoalType.AUTOMATIC, false,
                Collections.emptyList(), null));

        assertEquals("duradel", milestone.getMaster().getId());
        assertTrue(milestone.getReason().contains("task 10"));
        assertTrue(milestone.getScore() > ordinary.getScore() + 50.0);
    }

    @Test
    public void mandatoryProtectionShortfallProducesPreparation()
    {
        SlayerSnapshot task = snapshot("Dust devils", 140, "Duradel",
                null, 500, 21, 300, 6, 2);
        SlayerDecisionResult result = strategist.assess(context(0, task,
                StrategyMode.EFFICIENT, SessionIntent.LONG_SESSION,
                GoalType.SLAYER_85, false, Collections.emptyList(), null));

        assertEquals(SlayerDecision.PREP_FIRST, result.getDecision());
        assertEquals(Confidence.CHECK_NEEDED,
                result.getConfidence());
        assertTrue(result.getReason().contains("mandatory"));
    }

    @Test
    public void verifiedDustDevilProtectionAllowsDoDecision()
    {
        SlayerSnapshot task = snapshot("Dust devils", 140, "Duradel",
                null, 500, 21, 300, 6, 2);
        SlayerDecisionResult result = strategist.assess(context(0, task,
                StrategyMode.EFFICIENT, SessionIntent.LONG_SESSION,
                GoalType.SLAYER_85, false,
                Collections.singletonList(new ItemState(
                        4164, "Facemask", 1,
                        net.runelite.api.EquipmentInventorySlot.HEAD.getSlotIdx())), null));

        assertEquals(SlayerDecision.DO, result.getDecision());
        assertEquals(Confidence.VERIFIED,
                result.getConfidence());
        assertTrue(result.getGuidance().getAction().contains("remaining 140"));
        assertTrue(result.getGuidance().getAction().contains("Abyssal whip"));
        assertFalse(result.getGuidance().getAction().contains("Use any"));
        assertFalse(result.getGuidance().getAction().contains("Choose"));
        assertFalse(result.getGuidance().getAction().contains("owned gear"));
        assertTrue(result.getReason().contains("properties"));
    }

    @Test
    public void uselessNonemptyInventoryCannotVerifyDemandingTaskSupplies()
    {
        SlayerSnapshot task = snapshot("Dust devils", 140, "Duradel",
                null, 500, 21, 300, 6, 2);
        StrategyContext context = context(0, task, StrategyMode.EFFICIENT,
                SessionIntent.LONG_SESSION, GoalType.SLAYER_85, false,
                Collections.singletonList(new ItemState(
                        4164, "Facemask", 1,
                        net.runelite.api.EquipmentInventorySlot.HEAD.getSlotIdx())),
                Collections.singletonList(new ItemState(
                        952, "Spade", 1)), null);

        SlayerDecisionResult result = strategist.assess(context);

        assertEquals(SlayerDecision.PREP_FIRST, result.getDecision());
        assertTrue(result.getReason().contains("no recognised healing"));
        assertFalse(result.getGuidance().getSupplies().contains(
                "Keep the currently carried inventory"));
    }

    @Test
    public void preparationUsesBestObservedFoodAndRejectsIngredientNames()
    {
        SlayerSnapshot task = snapshot("Dust devils", 140, "Duradel",
                null, 500, 21, 300, 6, 2);
        java.util.List<ItemState> bank = Arrays.asList(
                new ItemState(1887, "Cake tin", 1),
                new ItemState(331, "Raw salmon", 20),
                new ItemState(333, "Trout", 10),
                new ItemState(385, "Shark", 5));
        StrategyContext context = contextWithBank(0, task,
                StrategyMode.EFFICIENT, SessionIntent.LONG_SESSION,
                GoalType.SLAYER_85, false,
                Collections.singletonList(new ItemState(
                        4164, "Facemask", 1,
                        net.runelite.api.EquipmentInventorySlot.HEAD.getSlotIdx())),
                Collections.singletonList(new ItemState(
                        952, "Spade", 1)), bank, null);

        SlayerDecisionResult result = strategist.assess(context);

        assertEquals(SlayerDecision.PREP_FIRST, result.getDecision());
        assertTrue(result.getGuidance().getAction().contains("withdraw Shark"));
        assertFalse(result.getGuidance().getAction().contains("Cake tin"));
        assertFalse(result.getGuidance().getAction().contains("Raw salmon"));
    }

    @Test
    public void magicOnlyTaskRejectsObservedMeleeWeaponBeforeDoDecision()
    {
        SlayerSnapshot task = snapshot("Cave krakens", 110, "Duradel",
                null, 500, 21, 300, 6, 2);
        SlayerDecisionResult result = strategist.assess(context(0, task,
                StrategyMode.EFFICIENT, SessionIntent.LONG_SESSION,
                GoalType.SLAYER_85, false, Collections.emptyList(), null));

        assertEquals(SlayerDecision.PREP_FIRST, result.getDecision());
        assertTrue(result.getReason().contains("Magic-only"));
        assertTrue(result.getReason().contains("Abyssal whip"));
    }

    @Test
    public void highWeightLowValueTaskBlocksOnlyWithPointAndSlotEvidence()
    {
        SlayerSnapshot task = snapshot("Hellhounds", 180, "Duradel",
                null, 500, 21, 300, 6, 5);
        SlayerDecisionResult result = strategist.assess(context(0, task,
                StrategyMode.EFFICIENT, SessionIntent.QUICK_20_MIN,
                GoalType.AUTOMATIC, false, Collections.emptyList(), null));

        assertEquals(SlayerDecision.BLOCK, result.getDecision());
        assertTrue(result.getGuidance().getNote().contains("weight 10"));
        assertTrue(result.getGuidance().getSupplies().contains("100 Slayer points"));
    }

    @Test
    public void fullBlockListFallsBackToSkipInsteadOfClaimingCapacity()
    {
        SlayerSnapshot task = snapshot("Hellhounds", 180, "Duradel",
                null, 500, 21, 300, 6, 6);
        SlayerDecisionResult result = strategist.assess(context(0, task,
                StrategyMode.EFFICIENT, SessionIntent.QUICK_20_MIN,
                GoalType.AUTOMATIC, false, Collections.emptyList(), null));

        assertEquals(SlayerDecision.SKIP, result.getDecision());
        assertFalse(result.getGuidance().getNote().toLowerCase()
                .contains("free slot"));
    }

    @Test
    public void pointMilestonePreservesOtherwiseWeakTask()
    {
        SlayerSnapshot task = snapshot("Hellhounds", 180, "Duradel",
                null, 500, 9, 300, 6, 5);
        SlayerDecisionResult result = strategist.assess(context(0, task,
                StrategyMode.EFFICIENT, SessionIntent.QUICK_20_MIN,
                GoalType.AUTOMATIC, false, Collections.emptyList(), null));

        assertEquals(SlayerDecision.DO, result.getDecision());
        assertTrue(result.getReason().contains("milestone"));
    }

    @Test
    public void relaxedAfkIntentCanKeepLowAttentionTaskByProperties()
    {
        SlayerSnapshot task = snapshot("Hellhounds", 180, "Duradel",
                null, 500, 21, 300, 6, 5);
        SlayerDecisionResult result = strategist.assess(context(0, task,
                StrategyMode.RELAXED, SessionIntent.AFK,
                GoalType.AUTOMATIC, false, Collections.emptyList(), null));

        assertEquals(SlayerDecision.DO, result.getDecision());
    }

    @Test
    public void bossAlternativeRequiresVerifiedPvmReadiness()
    {
        SlayerSnapshot task = snapshot("Hellhounds", 180, "Duradel",
                null, 500, 21, 300, 6, 5);
        Map<String, PvmReadiness> readiness = new HashMap<>();
        readiness.put("pvm:cerberus", new PvmReadiness("pvm:cerberus",
                true, Confidence.VERIFIED,
                Collections.emptyList()));
        SlayerDecisionResult result = strategist.assess(context(1, task,
                StrategyMode.BALANCED, SessionIntent.LONG_SESSION,
                GoalType.GEAR_TARGET, false, Collections.emptyList(),
                new PvmSnapshot(readiness)));

        assertEquals(SlayerDecision.ALTERNATIVE, result.getDecision());
        assertEquals("Cerberus", result.getSelectedAlternativeName());
        assertTrue(result.getGuidance().getAction().contains("Cerberus"));

        readiness.put("pvm:cerberus", new PvmReadiness("pvm:cerberus",
                false, Confidence.CHECK_NEEDED,
                Arrays.asList("Prayer", "gear")));
        result = strategist.assess(context(1, task,
                StrategyMode.BALANCED, SessionIntent.LONG_SESSION,
                GoalType.GEAR_TARGET, false, Collections.emptyList(),
                new PvmSnapshot(readiness)));
        assertFalse(result.getDecision() == SlayerDecision.ALTERNATIVE);
    }

    @Test
    public void hardcoreWildernessAssignmentIsReplacedBeforeLoadoutSelection()
    {
        SlayerSnapshot task = snapshot("Greater demons", 100, "Krystilia",
                "Wilderness Slayer Cave", 500, 21, 300, 6, 1);
        SlayerDecisionResult result = strategist.assess(context(3, task,
                StrategyMode.EFFICIENT, SessionIntent.LONG_SESSION,
                GoalType.SLAYER_85, true, Collections.emptyList(), null));

        assertEquals(SlayerDecision.ALTERNATIVE, result.getDecision());
        assertNull(result.getSelectedAlternativeName());
        assertTrue(result.getGuidance().getAction().contains("Do not enter"));
        assertTrue(result.getGuidance().getAction().contains("30 Slayer points"));
        Recommendation candidate = TestFixtures.slayerCandidateProvider()
                .candidates(context(3, task, StrategyMode.EFFICIENT,
                        SessionIntent.LONG_SESSION, GoalType.SLAYER_85,
                        true, Collections.emptyList(), null)).get(0);
        assertEquals("Replace the risky Slayer task", candidate.getTitle());
    }

    @Test
    public void intrinsicallyWildernessTaskIsRejectedWithoutLocationText()
    {
        SlayerSnapshot task = snapshot("Green dragons", 60, "Vannaka",
                null, 500, 21, 300, 6, 1);
        SlayerDecisionResult result = strategist.assess(context(0, task,
                StrategyMode.BALANCED, SessionIntent.LONG_SESSION,
                GoalType.AUTOMATIC, false, Collections.emptyList(), null));

        assertEquals(SlayerDecision.ALTERNATIVE, result.getDecision());
        assertTrue(result.getGuidance().getAction().contains("Do not enter"));
    }

    @Test
    public void lowPointBalanceDoesNotSpendTheLastSkipOnOrdinaryDislike()
    {
        SlayerSnapshot task = snapshot("Hellhounds", 180, "Duradel",
                null, 30, 21, 300, 6, 6);
        SlayerDecisionResult result = strategist.assess(context(0, task,
                StrategyMode.EFFICIENT, SessionIntent.QUICK_20_MIN,
                GoalType.AUTOMATIC, false, Collections.emptyList(), null));

        assertEquals(SlayerDecision.DO, result.getDecision());
    }

    @Test
    public void candidateProviderProducesExecutableQueueAction()
    {
        SlayerSnapshot task = snapshot("Dust devils", 140, "Duradel",
                null, 500, 21, 300, 6, 2);
        StrategyContext context = context(0, task, StrategyMode.EFFICIENT,
                SessionIntent.LONG_SESSION, GoalType.SLAYER_85, false,
                Collections.singletonList(new ItemState(
                        4164, "Facemask", 1,
                        net.runelite.api.EquipmentInventorySlot.HEAD.getSlotIdx())), null);
        Recommendation candidate = TestFixtures.slayerCandidateProvider()
                .candidates(context).get(0);

        assertEquals("slayer:do-task", candidate.getId());
        assertTrue(new ActionabilityPolicy()
                .canLeadQueue(candidate));
    }

    @Test
    public void f2pAndRestrictedBuildsDoNotProduceSlayerCandidates()
    {
        AccountSnapshot member = account(0);
        AccountSnapshot f2p = new AccountSnapshot(member.getPlayerName(), 0L, member.getAccountTypeCode(), member.getAccountTypeName(), Membership.F2P, 0, member.getTotalLevel(), member.getTotalExperience(), member.getSkillLevels(), member.getSkillExperience());
        GameData data = GameData.builder(f2p)
                .slayer(SlayerSnapshot.unknown()).build();
        StrategyContext context = new StrategyContext(data,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.AUTOMATIC, false, false,
                false, new PreferenceProfile());
        assertTrue(TestFixtures.slayerCandidateProvider()
                .candidates(context).isEmpty());
    }

    @Test
    public void pointRulesCoverInitialAndMilestoneEconomy()
    {
        assertEquals(0, SlayerPointEconomy.pointMultiplier(4));
        assertEquals(1, SlayerPointEconomy.pointMultiplier(5));
        assertEquals(5, SlayerPointEconomy.pointMultiplier(10));
        assertEquals(15, SlayerPointEconomy.pointMultiplier(50));
        assertEquals(50, SlayerPointEconomy.pointMultiplier(1000));
        assertEquals(6, SlayerPointEconomy.blockCapacity(300, false));
        assertEquals(7, SlayerPointEconomy.blockCapacity(300, true));
        assertFalse(SlayerPointEconomy.hasSustainableSkipBalance(30));
        assertTrue(SlayerPointEconomy.hasSustainableSkipBalance(60));
        assertFalse(SlayerPointEconomy.hasSustainableSkipBalance(150, 100));
        assertTrue(SlayerPointEconomy.hasSustainableSkipBalance(200, 100));
    }

    private static StrategyContext context(int typeCode, SlayerSnapshot slayer,
            StrategyMode mode, SessionIntent intent, GoalType goal,
            boolean wilderness, java.util.List<ItemState> items,
            PvmSnapshot pvm)
    {
        return context(typeCode, slayer, mode, intent, goal, wilderness,
                items, Arrays.asList(
                        new ItemState(385, "Shark", 1),
                        new ItemState(385, "Shark", 1),
                        new ItemState(385, "Shark", 1)), pvm);
    }

    private static StrategyContext context(int typeCode, SlayerSnapshot slayer,
            StrategyMode mode, SessionIntent intent, GoalType goal,
            boolean wilderness, java.util.List<ItemState> items,
            java.util.List<ItemState> inventoryItems,
            PvmSnapshot pvm)
    {
        return contextWithBank(typeCode, slayer, mode, intent, goal,
                wilderness, items, inventoryItems, Collections.emptyList(), pvm);
    }

    private static StrategyContext contextWithBank(int typeCode,
            SlayerSnapshot slayer, StrategyMode mode, SessionIntent intent,
            GoalType goal, boolean wilderness,
            java.util.List<ItemState> items,
            java.util.List<ItemState> inventoryItems,
            java.util.List<ItemState> bankItems,
            PvmSnapshot pvm)
    {
        Map<String, QuestStatus> quests = new HashMap<>();
        quests.put("Shilo Village", QuestStatus.COMPLETE);
        quests.put("Lost City", QuestStatus.COMPLETE);
        quests.put("Priest in Peril", QuestStatus.COMPLETE);
        quests.put("Fallen From Grace", QuestStatus.IN_PROGRESS);
        java.util.List<ItemState> equipment = new java.util.ArrayList<>();
        equipment.add(new ItemState(4151, "Abyssal whip", 1,
                net.runelite.api.EquipmentInventorySlot.WEAPON.getSlotIdx()));
        equipment.addAll(items);
        GameData data = GameData.builder(account(typeCode))
                .slayer(slayer)
                .quests(new QuestSnapshot(quests))
                .bank(new ItemsState(bankItems, 1L))
                .inventory(new ItemsState(inventoryItems))
                .equipment(new ItemsState(equipment))
                .pvm(pvm)
                .build();
        return new StrategyContext(data, mode, intent, QuestTolerance.NORMAL,
                goal, false, false, wilderness, new PreferenceProfile());
    }

    private static SlayerSnapshot snapshot(String task, int remaining,
            String master, String location, int points, Integer streak,
            Integer questPoints, Integer capacity, Integer occupied)
    {
        return TestFixtures.slayerSnapshot(task, remaining, master, location, points,
                streak, questPoints, capacity, occupied,
                Confidence.VERIFIED);
    }

    private static AccountSnapshot account(int typeCode)
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
        int total = 0;
        long totalXp = 0;
        for (Skill skill : Skill.values())
        {
            int level = skill == Skill.HITPOINTS ? 99 : 95;
            levels.put(skill, level);
            int value = Experience.getXpForLevel(level);
            xp.put(skill, value);
            total += level;
            totalXp += value;
        }
        return new AccountSnapshot("Slayer strategist", 0L, typeCode, AccountMode.fromTypeCode(typeCode).name(), Membership.P2P, 1, total, totalXp, levels, xp);
    }
}
