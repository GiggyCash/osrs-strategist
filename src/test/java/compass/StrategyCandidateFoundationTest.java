package compass;

import java.util.EnumMap;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.runelite.api.Skill;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class StrategyCandidateFoundationTest extends CatalogHostTest
{
    @Test
    public void tierOnlyClueAsksForOneConcreteObservation()
    {
        GameData data = GameData.builder(account())
                .clue(new ClueSnapshot(
                        true, "Hard", System.currentTimeMillis(),
                        Confidence.VERIFIED, null))
                .build();
        StrategyContext context = new StrategyContext(
                data, StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.MAX,
                false, false, false, new PreferenceProfile());

        Recommendation candidate = new ClueCandidateProvider()
                .candidates(context).get(0);
        Recommendation recommendation = candidate;

        assertEquals("verify:clue-current-step", recommendation.getId());
        assertTrue(recommendation.getGuidance().getAction()
                .contains("Open the clue scroll once"));
        assertEquals(0, recommendation.getCurrentLevel());
        String compact = Presentation.compactHtml(recommendation, null);
        assertTrue(compact.contains("ACTIVITY"));
        assertTrue(compact.contains("DO"));
    }

    @Test
    public void observedStepProducesOneCoherentPrepPlan()
    {
        ClueStepSnapshot step = new ClueStepSnapshot("emote step",
                "Cheer in Catherby bank wearing the listed equipment.",
                "Catherby bank", Arrays.asList("Maple longbow",
                        "Green d'hide chaps", "Iron med helm"),
                false, false, null, false, "outside catherby bank");
        Recommendation candidate = new ClueCandidateProvider().candidates(
                context(new ClueSnapshot(true, "medium", 1L,
                        Confidence.VERIFIED, step),
                        AccountMode.MAIN, false)).get(0);

        assertEquals("prepare:clue-current-step", candidate.getId());
        assertTrue(candidate.getTitle().contains("emote step"));
        assertEquals("Catherby bank", candidate.getGuidance().getLocation());
        assertTrue(candidate.getGuidance().getSupplies()
                .contains("Maple longbow"));
        assertTrue(candidate.getGuidance().getAction().contains("Cheer"));
        assertEquals(Confidence.CHECK_NEEDED,
                candidate.getConfidence());
    }

    @Test
    public void clueOpportunityAndCandidatePreserveSharedAndSpecificSetup()
    {
        ClueStepSnapshot step = new ClueStepSnapshot("coordinate step",
                "Dig on RuneLite's marked coordinate tile.",
                "RuneLite's marked tile", Collections.singletonList(
                        "Maple longbow"), true, true,
                "Saradomin wizard", true, "wilderness stash unit");
        ClueSnapshot clue = new ClueSnapshot(true, "hard", 1L,
                Confidence.VERIFIED, step);
        StrategyContext context = context(clue, AccountMode.MAIN, true);

        Recommendation candidate = new ClueCandidateProvider()
                .candidates(context).get(0);
        Opportunity opportunity = new OpportunityEngine()
                .evaluate(context.data()).stream()
                .filter(value -> value.getType() == OpportunityType.CLUE)
                .findFirst().get();

        for (String shared : Arrays.asList(
                "Maple longbow", "Spade", "Light source"))
        {
            assertTrue(candidate.getGuidance().getSupplies().contains(shared));
            assertTrue(opportunity.getPreparation().contains(shared));
        }
        assertTrue(candidate.getGuidance().getSupplies()
                .contains("Saradomin wizard"));
        assertTrue(opportunity.getPreparation().stream()
                .anyMatch(value -> value.contains("Saradomin wizard")));
        assertTrue(candidate.getGuidance().getNote().contains("STASH"));
        assertTrue(candidate.getGuidance().getNote().contains("Wilderness"));
        assertTrue(opportunity.getPreparation().stream()
                .anyMatch(value -> value.contains("Wilderness")));
        assertTrue(opportunity.getPreparation().stream()
                .anyMatch(value -> value.contains("stash unit")));
        assertEquals("RuneLite's marked tile",
                candidate.getGuidance().getLocation());
        assertEquals(Confidence.CHECK_NEEDED, candidate.getConfidence());
        assertEquals(Safety.BuildEffect.POTENTIALLY_IRREVERSIBLE,
                candidate.getSafetyEvidence().getBuildEffect());
        assertEquals(Safety.BuildEffect.POTENTIALLY_IRREVERSIBLE,
                opportunity.getSafetyEvidence().getBuildEffect());
    }

    @Test
    public void wildernessStepIsHeldWhenRiskIsDisabled()
    {
        ClueStepSnapshot step = new ClueStepSnapshot("coordinate step",
                "Dig on RuneLite's marked coordinate tile.",
                "RuneLite's marked tile", Collections.emptyList(), true,
                false, null, true, null);
        Recommendation candidate = new ClueCandidateProvider().candidates(
                context(new ClueSnapshot(true, "hard", 1L,
                        Confidence.VERIFIED, step),
                        AccountMode.MAIN, false)).get(0);

        assertTrue(candidate.getTitle().startsWith("Hold hard clue"));
        assertTrue(candidate.getGuidance().getAction().startsWith("Bank"));
        assertFalse(candidate.getConfidence()
                == Confidence.VERIFIED);
    }

    @Test
    public void wildernessClueHoldRespectsHardcoreAndUimFinalSafety()
    {
        ClueStepSnapshot step = new ClueStepSnapshot("coordinate step",
                "Dig on RuneLite's marked coordinate tile.",
                "RuneLite's marked tile", Collections.singletonList("Spade"),
                true, false, "Saradomin wizard", true, null);
        ClueSnapshot clue = new ClueSnapshot(true, "hard", 1L,
                Confidence.VERIFIED, step);
        StrategyEngine engine = TestFixtures.strategyEngine(
                null, null, null, null, new ActionabilityPolicy());

        StrategyContext hardcore = context(clue,
                AccountMode.HARDCORE_IRONMAN, true);
        Recommendation dangerousHold = new ClueCandidateProvider()
                .candidates(hardcore).get(0);
        assertEquals("prepare:clue-wilderness-hold", dangerousHold.getId());
        assertEquals(Safety.BuildEffect.POTENTIALLY_IRREVERSIBLE,
                dangerousHold.getSafetyEvidence().getBuildEffect());
        assertTrue(engine.buildPlayerQueue(
                Collections.singletonList(dangerousHold), hardcore).isEmpty());

        StrategyContext uim = context(clue,
                AccountMode.ULTIMATE_IRONMAN, false);
        Recommendation safeHold = new ClueCandidateProvider()
                .candidates(uim).get(0);
        assertEquals("prepare:clue-wilderness-hold", safeHold.getId());
        assertEquals(Confidence.CHECK_NEEDED, safeHold.getConfidence());
        assertTrue(safeHold.getTitle().startsWith("Hold hard clue"));
        String guidance = String.join(" ", Arrays.asList(
                safeHold.getGuidance().getAction(),
                safeHold.getGuidance().getSupplies(),
                safeHold.getGuidance().getNote())).toLowerCase(Locale.ROOT);
        assertTrue(guidance.contains("keep the clue in inventory"));
        assertFalse(guidance.contains("bank"));
        assertFalse(guidance.contains("owned"));
        assertFalse(guidance.contains("available"));

        List<Recommendation> queue = engine.buildPlayerQueue(
                Collections.singletonList(safeHold), uim);
        assertEquals(1, queue.size());
        assertEquals(safeHold.getId(), queue.get(0).getId());
    }

    @Test
    public void setupFreeBeginnerStepCanLeadWithoutInventedRequirements()
    {
        ClueStepSnapshot step = new ClueStepSnapshot("emote step",
                "Bow to Brugsen Bursen at the Grand Exchange.",
                "Grand Exchange", Collections.emptyList(), false, false,
                null, false, null);
        Recommendation candidate = new ClueCandidateProvider().candidates(
                context(new ClueSnapshot(true, "beginner", 1L,
                        Confidence.VERIFIED, step),
                        AccountMode.MAIN, false)).get(0);

        assertEquals(Confidence.VERIFIED,
                candidate.getConfidence());
        assertTrue(new ActionabilityPolicy()
                .canLeadQueue(candidate));
    }

    private static StrategyContext context(ClueSnapshot clue,
            AccountMode mode, boolean wilderness)
    {
        AccountSnapshot base = account(70);
        AccountSnapshot selected = new AccountSnapshot("Test", 99L,
                modeCode(mode), mode.name(),
                Membership.P2P, 1, 1, 0L,
                base.getSkillLevels(), base.getSkillExperience());
        return new StrategyContext(GameData.builder(selected)
                .clue(clue).build(), StrategyMode.BALANCED,
                SessionIntent.PICK_FOR_ME, QuestTolerance.NORMAL, GoalType.MAX,
                false, false, wilderness, new PreferenceProfile());
    }

    private static AccountSnapshot account()
    {
        return account(1);
    }

    private static AccountSnapshot account(int level)
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
        for (Skill skill : Skill.values())
        {
            levels.put(skill, level);
            xp.put(skill, 0);
        }
        return new AccountSnapshot("Test", 0L, 0, "Main", Membership.P2P, 1, 1, 0L, levels, xp);
    }

    private static int modeCode(AccountMode mode)
    {
        for (int code = 0; code <= 6; code++)
            if (AccountMode.fromTypeCode(code) == mode) return code;
        return -1;
    }
}
