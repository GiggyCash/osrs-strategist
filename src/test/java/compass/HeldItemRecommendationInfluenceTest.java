package compass;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.Skill;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/** Owned inventory/bank supplies must change method choice and DO NEXT order. */
public class HeldItemRecommendationInfluenceTest extends CatalogHostTest
{
    private static final int RAW_SALMON = 331;
    private static final int LOGS = 1511;
    private static final int TINDERBOX = 590;
    private final MethodIntelligenceCatalog catalog = new MethodIntelligenceCatalog();
    private final MethodReadinessService readiness = new MethodReadinessService(
            catalog, new MethodPreparationService(MethodIntelligenceTest.resources(100, 0)));
    private final TrainingMethodSelector selector = TestFixtures.trainingMethodSelector(
            new TrainingMethodCatalog(),
            new RequirementEvidenceEngine(new FarmingAccessEvaluator(new FarmingAccessCatalog()),
                    new AgilityAccessEvaluator(new AgilityCourseCatalog()), new SkillSupplyCatalog()),
            new TrainingMethodPolicy(), new MethodStrategyKnowledgeCatalog(),
            new UimInventoryResolutionService(), readiness);
    private final RecommendationIntelligenceService intelligence =
            TestFixtures.recommendationIntelligenceService();
    private final ActionabilityPolicy actionability = new ActionabilityPolicy();

    @Test
    public void notedFishCannotProveCookingReadinessOrCapacity()
    {
        List<ItemState> notes = Collections.singletonList(
                new ItemState(RAW_SALMON, "Raw salmon", 8, 0, true));
        MethodReadiness noted = evaluate(data(0, notes, Collections.emptyList()),
                "cooking_f2p_uim_carried_fish");
        assertFalse(noted.actionable());
        MethodReadiness unnoted = evaluate(data(0,
                MethodIntelligenceTest.carried(RAW_SALMON, "Raw salmon", 8),
                Collections.emptyList()), "cooking_f2p_uim_carried_fish");
        assertTrue(unnoted.actionable());
        assertEquals(MethodPreparation.State.READY, unnoted.preparation.state);
    }

    @Test
    public void bankedSalmonRaisesMainAndIronCookingRankWithoutBuying()
    {
        for (int mode : new int[] {0, 1})
        {
            GameData empty = queueData(mode, emptyInv(), observed(Collections.emptyList()));
            GameData stocked = queueData(mode, emptyInv(), observed(salmon(8)));
            TrainingPlan emptyPlan = cookingPlan(empty);
            TrainingPlan stockedPlan = cookingPlan(stocked);
            assertNotNull(stockedPlan);
            assertTrue(stockedPlan.readiness.actionable());
            assertTrue(stockedPlan.readiness.preparation.steps.stream()
                    .anyMatch(step -> step.kind == MethodPreparation.Kind.RETRIEVE));
            assertFalse(stockedPlan.readiness.preparation.steps.stream()
                    .anyMatch(step -> step.kind == MethodPreparation.Kind.BUY));
            if (mode == 1)
                assertTrue(emptyPlan == null || !emptyPlan.readiness.actionable());

            Recommendation stockedCooking = cookingRecommendation(stocked);
            Recommendation emptyCooking = cookingRecommendation(empty);
            if (stockedCooking != null && emptyCooking != null)
                assertTrue(intelligence.rankScore(stockedCooking, context(stocked))
                        > intelligence.rankScore(emptyCooking, context(empty)));
            List<Recommendation> queue = queue(stocked);
            assertFalse(queue.isEmpty());
            assertTrue(actionability.canLeadQueue(queue.get(0)));
            Recommendation leadCooking = cookingFrom(queue);
            assertNotNull(leadCooking);
            assertTrue(actionability.canLeadQueue(leadCooking));
        }
    }

    @Test
    public void carriedLogsAndTinderboxBeatMissingFiremakingSupplies()
    {
        List<ItemState> ready = new ArrayList<>(
                MethodIntelligenceTest.carried(LOGS, "Logs", 8));
        ready.add(new ItemState(TINDERBOX, "Tinderbox", 1));
        GameData held = data(0, ready, Collections.emptyList());
        GameData missingTool = data(0,
                MethodIntelligenceTest.carried(LOGS, "Logs", 8),
                Collections.emptyList());
        MethodReadiness readyFire = evaluate(held, "firemaking_f2p_logs");
        MethodReadiness missing = evaluate(missingTool, "firemaking_f2p_logs");
        assertTrue(readyFire.actionable());
        assertEquals(MethodPreparation.State.READY, readyFire.preparation.state);
        assertTrue(readyFire.adjustment() > missing.adjustment()
                || !missing.actionable());
        TrainingPlan winner = selector.select(held, Skill.FIREMAKING, 80,
                StrategyMode.BALANCED, SessionIntent.ONE_HOUR);
        assertNotNull(winner);
        assertEquals("firemaking_f2p_logs", winner.method().id);
        assertTrue(winner.readiness.actionable());
    }

    @Test
    public void uimBankStockNeverCountsWhileCarriedFishDoes()
    {
        GameData bankOnly = data(2, Collections.emptyList(), salmon(8));
        GameData carried = data(2,
                MethodIntelligenceTest.carried(RAW_SALMON, "Raw salmon", 8),
                salmon(8));
        assertFalse(evaluate(bankOnly, "cooking_f2p_fish").actionable());
        assertFalse(evaluate(bankOnly, "cooking_f2p_uim_carried_fish").actionable());
        MethodReadiness held = evaluate(carried, "cooking_f2p_uim_carried_fish");
        assertTrue(held.actionable());
        assertEquals(MethodPreparation.State.READY, held.preparation.state);
        assertTrue(held.preparation.steps.stream()
                .noneMatch(step -> step.kind == MethodPreparation.Kind.RETRIEVE));

        List<Recommendation> bankQueue = queue(queueData(2, emptyInv(), observed(salmon(8))));
        assertFalse(bankQueue.stream().anyMatch(candidate -> candidate.plan() != null
                && candidate.plan().method() != null
                && "cooking_f2p_fish".equals(candidate.plan().method().id)
                && candidate.plan().readiness != null
                && candidate.plan().readiness.actionable()));
        Recommendation carriedLead = cookingFrom(queue(queueData(2,
                new ItemsState(MethodIntelligenceTest.carried(
                        RAW_SALMON, "Raw salmon", 8), true),
                observed(salmon(8)))));
        if (carriedLead != null)
        {
            assertTrue(carriedLead.plan().readiness.actionable());
            assertEquals("cooking_f2p_uim_carried_fish",
                    carriedLead.plan().method().id);
        }
    }

    @Test
    public void unknownBankFailsClosedAndDoesNotInventSupplies()
    {
        GameData unknown = queueData(0, emptyInv(), ItemsState.unknown());
        TrainingPlan plan = cookingPlan(unknown);
        assertTrue(plan == null || !plan.readiness.actionable());
        List<Recommendation> queue = queue(unknown);
        assertFalse(queue.isEmpty());
        assertTrue(actionability.canLeadQueue(queue.get(0)));
        assertFalse(queue.stream().anyMatch(candidate -> candidate.plan() != null
                && candidate.plan().method() != null
                && "cooking_f2p_fish".equals(candidate.plan().method().id)));
    }

    @Test
    public void readyHeldSuppliesOutrankBuyPreparationInFinalScore()
    {
        GameData readyData = data(0,
                MethodIntelligenceTest.carried(RAW_SALMON, "Raw salmon", 8),
                Collections.emptyList());
        GameData buyData = GameData.builder(MethodIntelligenceTest.account(0))
                .inventory(emptyInv())
                .equipment(new ItemsState(Collections.emptyList(), true))
                .bank(observed(Collections.emptyList()))
                .economy(new AccountEconomySnapshot(10_000, 0, Confidence.VERIFIED))
                .build();
        MethodReadiness ready = evaluate(readyData, "cooking_f2p_fish");
        MethodReadiness buy = evaluate(buyData, "cooking_f2p_fish");
        assertTrue(ready.actionable());
        assertTrue(buy.actionable());
        assertEquals(MethodPreparation.State.READY, ready.preparation.state);
        assertTrue(buy.preparation.steps.stream()
                .anyMatch(step -> step.kind == MethodPreparation.Kind.BUY));
        assertTrue(ready.adjustment() > buy.adjustment());

        Recommendation readyRec = recommendation(readyData, ready);
        Recommendation buyRec = recommendation(buyData, buy);
        assertTrue(intelligence.rankScore(readyRec, context(readyData))
                > intelligence.rankScore(buyRec, context(buyData)));
    }

    private MethodReadiness evaluate(GameData data, String methodId)
    {
        return readiness.evaluate(data, method(methodId), false);
    }

    private TrainingPlan cookingPlan(GameData data)
    {
        return selector.rankedCandidates(data, Skill.COOKING, 80,
                StrategyMode.BALANCED, SessionIntent.ONE_HOUR, false, false)
                .stream()
                .filter(plan -> plan.readiness != null && plan.readiness.recipe != null
                        && "salmon".equals(plan.readiness.recipe.id))
                .findFirst().orElse(null);
    }

    private Recommendation cookingRecommendation(GameData data)
    {
        return cookingFrom(TestFixtures.recommendationEngine(selector)
                .recommendAll(data, StrategyMode.BALANCED, SessionIntent.ONE_HOUR,
                        false, false, GoalType.MAX, new PreferenceProfile()));
    }

    private List<Recommendation> queue(GameData data)
    {
        return TestFixtures.strategyEngine(
                TestFixtures.recommendationEngine(selector), null, null,
                null, actionability)
                .evaluate(data, StrategyMode.BALANCED, SessionIntent.ONE_HOUR,
                        QuestTolerance.NORMAL, GoalType.MAX, false, false, false,
                        new PreferenceProfile())
                .getRecommendations();
    }

    private static Recommendation cookingFrom(List<Recommendation> queue)
    {
        return queue.stream().filter(candidate -> candidate.plan() != null
                && candidate.plan().method() != null
                && candidate.plan().method().getSkill() == Skill.COOKING
                && candidate.plan().readiness != null)
                .findFirst().orElse(null);
    }

    private Recommendation recommendation(GameData data, MethodReadiness value)
    {
        TrainingPlan plan = cookingPlan(data);
        assertNotNull(plan);
        return new Recommendation("skill:cooking", "Train Cooking to 85",
                "Held supplies", 40.0, plan.withReadiness(value),
                Confidence.VERIFIED, 80, 85, value.guidance(85),
                Safety.skill(true, Skill.COOKING));
    }

    private static StrategyContext context(GameData data)
    {
        return new StrategyContext(data, StrategyMode.BALANCED,
                SessionIntent.ONE_HOUR, QuestTolerance.NORMAL, GoalType.MAX,
                false, false, false, new PreferenceProfile());
    }

    private TrainingMethod method(String id)
    {
        TrainingMethodCatalog all = new TrainingMethodCatalog();
        List<CuratedTrainingMethod> methods = new ArrayList<>(all.curatedFor(Skill.COOKING));
        methods.addAll(all.f2pFor(Skill.COOKING));
        methods.addAll(all.curatedFor(Skill.FIREMAKING));
        methods.addAll(all.f2pFor(Skill.FIREMAKING));
        for (CuratedTrainingMethod candidate : methods)
            if (id.equals(candidate.method().id)) return candidate.method();
        throw new AssertionError(id);
    }

    private static GameData data(int mode, List<ItemState> inventory, List<ItemState> bank)
    {
        return GameData.builder(MethodIntelligenceTest.account(mode))
                .inventory(new ItemsState(inventory, true))
                .equipment(new ItemsState(Collections.emptyList(), true))
                .bank(observed(bank))
                .economy(new AccountEconomySnapshot(0, 0, Confidence.VERIFIED))
                .build();
    }

    private static GameData queueData(int mode, ItemsState inventory, ItemsState bank)
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        for (Skill skill : Skill.values()) levels.put(skill, 99);
        levels.put(Skill.COOKING, 80);
        AccountSnapshot account = new AccountSnapshot("Held items", 1, mode,
                AccountMode.fromTypeCode(mode).name(), Membership.P2P, 1,
                99 * Skill.values().length - 19, 0, levels, Collections.emptyMap());
        return GameData.builder(account)
                .inventory(inventory)
                .equipment(new ItemsState(Collections.emptyList(), true))
                .bank(bank)
                .economy(new AccountEconomySnapshot(0, 0, Confidence.VERIFIED))
                .build();
    }

    private static ItemsState emptyInv()
    {
        return new ItemsState(Collections.emptyList(), true);
    }

    private static ItemsState observed(List<ItemState> items)
    {
        return new ItemsState(items, System.currentTimeMillis());
    }

    private static List<ItemState> salmon(int quantity)
    {
        return Collections.singletonList(new ItemState(RAW_SALMON, "Raw salmon", quantity));
    }
}
