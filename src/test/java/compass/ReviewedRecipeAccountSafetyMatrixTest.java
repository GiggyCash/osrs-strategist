package compass;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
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

/** End-to-end ownership boundaries for one shared reviewed recipe contract. */
public class ReviewedRecipeAccountSafetyMatrixTest extends CatalogHostTest
{
    private static final int RAW_SALMON = 331;
    private static final String BANK_METHOD = "cooking_f2p_fish";
    private static final String CARRIED_METHOD =
            "cooking_f2p_uim_carried_fish";
    private final TrainingMethodSelector selector = TestFixtures.trainingMethodSelector(
            new TrainingMethodCatalog(), null, new TrainingMethodPolicy(),
            new MethodStrategyKnowledgeCatalog(),
            new UimInventoryResolutionService(),
            new MethodReadinessService(new MethodIntelligenceCatalog(),
                    new MethodPreparationService(
                            MethodIntelligenceTest.resources(0, 0))));
    private final ActionabilityPolicy actionability =
            new ActionabilityPolicy();

    @Test
    public void reviewedSalmonRecipeRespectsAccountAndObservationBoundaries()
    {
        ItemsState emptyInventory = new ItemsState(
                Collections.emptyList(), true);
        ItemsState observedStock = new ItemsState(salmon(4),
                System.currentTimeMillis());

        assertTrue(actionable(data(0, emptyInventory, observedStock, null),
                BANK_METHOD, false));
        assertTrue(actionable(data(1, emptyInventory, observedStock, null),
                BANK_METHOD, false));

        // A UIM cannot borrow a conventional bank route, but the same reviewed
        // input is executable when its complete carried state is observed.
        assertFalse(actionable(data(2, emptyInventory, observedStock, null),
                BANK_METHOD, false));
        assertTrue(actionable(data(2, new ItemsState(
                MethodIntelligenceTest.carried(
                        RAW_SALMON, "Raw salmon", 4), true), null,
                null), CARRIED_METHOD, false));

        ItemsState freshGroup = new ItemsState(true, salmon(4));
        TrainingPlan groupPlan = plan(data(4, emptyInventory, null,
                freshGroup), BANK_METHOD, true);
        assertNotNull(groupPlan);
        assertTrue(groupPlan.readiness.actionable());
        assertTrue(groupPlan.readiness.preparation.steps.stream().anyMatch(
                step -> step.kind == MethodPreparation.Kind.RETRIEVE));

        assertFalse(actionable(data(4, emptyInventory, null, freshGroup),
                BANK_METHOD, false));
        ItemsState staleGroup = new ItemsState(true, salmon(4),
                System.currentTimeMillis() - ItemsState.FRESH_FOR_MILLIS - 1);
        assertFalse(actionable(data(4, emptyInventory, null, staleGroup),
                BANK_METHOD, true));

        assertFalse(actionable(data(0, emptyInventory, ItemsState.unknown(),
                null), BANK_METHOD, false));
        assertFalse(actionable(data(1, emptyInventory, ItemsState.unknown(),
                null), BANK_METHOD, false));
        assertFalse(actionable(data(0, ItemsState.unknown(), observedStock,
                null), BANK_METHOD, false));
    }

    @Test
    public void finalQueueFailsClosedForHardcoreGroupAndUnknownModes()
    {
        ItemsState emptyInventory = new ItemsState(
                Collections.emptyList(), true);
        ItemsState observedStock = new ItemsState(salmon(4),
                System.currentTimeMillis());

        Recommendation hardcore = reviewedCooking(queue(
                finalQueueData(3, emptyInventory, observedStock, null),
                false));
        assertNotNull(hardcore);
        assertTrue(actionability.canLeadQueue(hardcore));
        assertFalse(allGuidance(hardcore).contains("Grand Exchange"));

        ItemsState freshGroup = new ItemsState(true, salmon(4));
        Recommendation hardcoreGroup = reviewedCooking(queue(
                finalQueueData(5, emptyInventory, null, freshGroup), true));
        assertNotNull(hardcoreGroup);
        assertTrue(actionability.canLeadQueue(hardcoreGroup));
        assertTrue(hardcoreGroup.plan().readiness.preparation.steps.stream()
                .anyMatch(step -> step.kind
                        == MethodPreparation.Kind.RETRIEVE));
        assertFalse(allGuidance(hardcoreGroup).contains("Grand Exchange"));

        ItemsState staleGroup = new ItemsState(true, salmon(4),
                System.currentTimeMillis() - ItemsState.FRESH_FOR_MILLIS - 1);
        assertFalse(hasReviewedCooking(queue(finalQueueData(5,
                emptyInventory, null, staleGroup), true)));
        assertFalse(hasReviewedCooking(queue(finalQueueData(-1,
                emptyInventory, observedStock, null), false)));
    }

    @Test
    public void returningMainUnknownBankCannotLeadWithBankDependentRecipe()
    {
        ItemsState emptyInventory = new ItemsState(
                Collections.emptyList(), true);
        GameData data = finalQueueData(0, emptyInventory,
                ItemsState.unknown(), null);

        ItemIndex items = new ItemIndex(data, false);
        assertFalse(items.bankObserved());
        assertFalse(items.primaryOwnershipObserved());
        EvidenceCheck salmon = items.check(new ResourceRequirement(
                "raw-salmon", "Raw salmon", 4, RAW_SALMON));
        assertEquals(RequirementState.CHECK_NEEDED, salmon.getState());

        TrainingPlan unresolved = plan(data, BANK_METHOD, false);
        assertTrue(unresolved == null || !unresolved.readiness.actionable());

        List<Recommendation> queue = queue(data, false);
        assertFalse(queue.isEmpty());
        assertTrue(actionability.canLeadQueue(queue.get(0)));
        assertFalse(queue.stream().anyMatch(candidate -> candidate.plan() != null
                && candidate.plan().method() != null
                && BANK_METHOD.equals(candidate.plan().method().id)));

        String visible = Presentation.compactText(queue.get(0), null);
        assertFalse(visible.contains("observed bank stock"));
        assertFalse(visible.contains("already carried"));
    }

    @Test
    public void returningIronUnknownBankCannotLeadOrSuggestBuying()
    {
        ItemsState emptyInventory = new ItemsState(
                Collections.emptyList(), true);
        GameData data = finalQueueData(1, emptyInventory,
                ItemsState.unknown(), null);
        assertEquals(AccountMode.IRONMAN, AccountMode.from(data));

        ItemIndex items = new ItemIndex(data, false);
        assertFalse(items.bankObserved());
        assertFalse(items.primaryOwnershipObserved());
        EvidenceCheck salmon = items.check(new ResourceRequirement(
                "raw-salmon", "Raw salmon", 4, RAW_SALMON));
        assertEquals(RequirementState.CHECK_NEEDED, salmon.getState());

        TrainingPlan unresolved = plan(data, BANK_METHOD, false);
        assertTrue(unresolved == null || !unresolved.readiness.actionable());

        List<Recommendation> queue = queue(data, false);
        assertFalse(queue.isEmpty());
        Recommendation lead = queue.get(0);
        assertTrue(actionability.canLeadQueue(lead));
        assertFalse(queue.stream().anyMatch(candidate -> candidate.plan() != null
                && candidate.plan().method() != null
                && BANK_METHOD.equals(candidate.plan().method().id)));

        String visible = Presentation.compactText(lead, null);
        assertFalse(visible.contains("observed bank stock"));
        assertFalse(visible.contains("already carried"));
        assertFalse(visible.contains("Grand Exchange"));
        assertFalse(visible.contains("Buy "));
    }

    @Test
    public void returningHardcoreUnknownBankKeepsOnlySafeActionableLead()
    {
        ItemsState emptyInventory = new ItemsState(
                Collections.emptyList(), true);
        GameData data = finalQueueData(3, emptyInventory,
                ItemsState.unknown(), null);
        assertEquals(AccountMode.HARDCORE_IRONMAN, AccountMode.from(data));

        ItemIndex items = new ItemIndex(data, false);
        assertFalse(items.bankObserved());
        assertFalse(items.primaryOwnershipObserved());
        EvidenceCheck salmon = items.check(new ResourceRequirement(
                "raw-salmon", "Raw salmon", 4, RAW_SALMON));
        assertEquals(RequirementState.CHECK_NEEDED, salmon.getState());

        List<Recommendation> queue = queue(data, false);
        assertFalse(hasMethod(queue, BANK_METHOD));
        assertFalse(queue.isEmpty());
        Recommendation lead = queue.get(0);
        assertTrue(actionability.canLeadQueue(lead));
        StrategyContext context = new StrategyContext(data,
                StrategyMode.BALANCED, SessionIntent.ONE_HOUR,
                QuestTolerance.NORMAL, GoalType.MAX,
                false, false, false, new PreferenceProfile());
        assertTrue(new CandidateSafetyPolicy().isAllowed(lead, context));

        String visible = Presentation.compactText(lead, null);
        assertFalse(visible.contains("observed bank stock"));
        assertFalse(visible.contains("already carried"));
        assertFalse(visible.contains("Grand Exchange"));
        assertFalse(visible.contains("Buy "));
    }

    @Test
    public void enabledUnobservedGroupStorageCannotEnableReviewedBankRecipe()
    {
        ItemsState emptyInventory = new ItemsState(
                Collections.emptyList(), true);
        ItemsState observedBank = new ItemsState(Collections.singletonList(
                new ItemState(1511, "Logs", 4)), true);
        GameData data = finalQueueData(4, Skill.FLETCHING, 80,
                emptyInventory, observedBank, null);

        assertEquals(AccountMode.GROUP_IRONMAN, AccountMode.from(data));
        assertTrue(new ItemIndex(data, false).usableOwnershipObserved());
        assertFalse(new ItemIndex(data, true).usableOwnershipObserved());

        TrainingPlan enabled = plan(data, Skill.FLETCHING,
                85, "fletching_bows", null, true);
        assertTrue(enabled == null || !enabled.readiness.actionable());
        assertFalse(hasMethod(queue(data, true), "fletching_bows"));

        TrainingPlan disabled = plan(data, Skill.FLETCHING,
                85, "fletching_bows", null, false);
        assertNotNull(disabled);
        assertTrue(disabled.readiness.actionable());
        assertTrue(disabled.readiness.preparation.steps.stream().anyMatch(
                step -> step.kind == MethodPreparation.Kind.RETRIEVE));
        assertTrue(disabled.readiness.preparation.steps.stream().anyMatch(
                step -> step.kind == MethodPreparation.Kind.ACQUIRE));

        Recommendation recommendation = queue(data, false).stream()
                .filter(candidate -> candidate.plan() != null
                        && candidate.plan().method() != null
                        && "fletching_bows".equals(
                                candidate.plan().method().id))
                .findFirst().orElse(null);
        assertNotNull(recommendation);
        assertTrue(actionability.canLeadQueue(recommendation));
        assertFalse(Presentation.compactText(recommendation, null)
                .contains("Grand Exchange"));
    }

    @Test
    public void reviewedBatchMergesFreshBankAndGroupStorageExactlyOnce()
    {
        ItemsState emptyInventory = new ItemsState(
                Collections.emptyList(), true);
        ItemsState bank = new ItemsState(salmon(2),
                System.currentTimeMillis());
        ItemsState group = new ItemsState(true, salmon(2));
        GameData split = finalQueueData(4, emptyInventory, bank, group);

        TrainingPlan plan = plan(split, BANK_METHOD, true);
        assertNotNull(plan);
        assertTrue(plan.readiness.actionable());
        List<MethodPreparation.Step> retrieval = new java.util.ArrayList<>();
        for (MethodPreparation.Step step : plan.readiness.preparation.steps)
            if (step.kind == MethodPreparation.Kind.RETRIEVE)
                retrieval.add(step);
        assertEquals(2, retrieval.size());
        assertEquals(4, retrieval.stream()
                .mapToInt(step -> step.input.quantity).sum());
        assertTrue(retrieval.stream().anyMatch(step -> step.input.quantity == 2
                && step.reason.contains("bank stock")));
        assertTrue(retrieval.stream().anyMatch(step -> step.input.quantity == 2
                && step.reason.contains("Group Storage")));

        Recommendation recommendation = reviewedCooking(queue(split, true));
        assertNotNull(recommendation);
        assertTrue(actionability.canLeadQueue(recommendation));
        String guidance = allGuidance(recommendation);
        assertTrue(guidance.contains("bank stock"));
        assertTrue(guidance.contains("Group Storage"));
        assertFalse(guidance.contains("Grand Exchange"));

        ItemsState staleGroup = new ItemsState(true, salmon(2),
                System.currentTimeMillis() - ItemsState.FRESH_FOR_MILLIS - 1);
        GameData stale = finalQueueData(4, emptyInventory, bank, staleGroup);
        TrainingPlan stalePlan = plan(stale, BANK_METHOD, true);
        assertTrue(stalePlan == null || !stalePlan.readiness.actionable());
        assertFalse(hasReviewedCooking(queue(stale, true)));

        GameData unknownBank = finalQueueData(4, emptyInventory,
                ItemsState.unknown(), group);
        TrainingPlan unknownPlan = plan(unknownBank, BANK_METHOD, true);
        assertTrue(unknownPlan == null || !unknownPlan.readiness.actionable());
        assertFalse(hasReviewedCooking(queue(unknownBank, true)));
    }

    @Test
    public void reviewedActionSurvivesDetailsAndGuidanceWrappingAtSupportedTextSizes()
    {
        Recommendation recommendation = reviewedCooking(queue(
                finalQueueData(2, new ItemsState(
                        MethodIntelligenceTest.carried(
                                RAW_SALMON, "Raw salmon", 4), true),
                        null, null), false));
        assertNotNull(recommendation);

        String expected = recommendation.plan().readiness.processingAction(
                recommendation.targetLevel);
        String currentStep = Presentation.detailsSections(recommendation, null)
                .stream()
                .filter(section -> "CURRENT STEP".equals(section.heading))
                .map(Presentation.Section::getValue)
                .findFirst().orElse(null);
        assertEquals(expected, currentStep);
        assertEquals(expected, recommendation.getGuidance().getAction());

        BufferedImage image = new BufferedImage(800, 600,
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try
        {
            Font base = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
            for (SidebarTextSize size : SidebarTextSize.values())
            {
                graphics.setFont(base.deriveFont(base.getSize2D()
                        * size.getScale()));
                FontMetrics metrics = graphics.getFontMetrics();
                assertWrappedPreserving(expected,
                        RecommendationDetailsOverlay.wrap(
                                expected, metrics, 310), metrics, 310);
                assertWrappedPreserving(expected,
                        MethodGuidanceOverlay.wrap(
                                expected, metrics, 285), metrics, 285);
            }
        }
        finally
        {
            graphics.dispose();
        }
    }

    private boolean actionable(GameData data, String methodId,
            boolean useGroupStorage)
    {
        TrainingPlan plan = plan(data, methodId, useGroupStorage);
        return plan != null && plan.readiness != null
                && plan.readiness.actionable();
    }

    private TrainingPlan plan(GameData data, String methodId,
            boolean useGroupStorage)
    {
        return plan(data, Skill.COOKING, 80, methodId, "salmon",
                useGroupStorage);
    }

    private TrainingPlan plan(GameData data, Skill skill, int targetLevel,
            String methodId, String recipeId, boolean useGroupStorage)
    {
        return selector.rankedCandidates(data, skill, targetLevel,
                StrategyMode.BALANCED, SessionIntent.ONE_HOUR, false,
                useGroupStorage).stream()
                .filter(candidate -> candidate.method().id.equals(methodId)
                        && candidate.readiness != null
                        && candidate.readiness.recipe != null
                        && (recipeId == null
                        || candidate.readiness.recipe.id.equals(recipeId)))
                .findFirst().orElse(null);
    }

    private List<Recommendation> queue(GameData data,
            boolean useGroupStorage)
    {
        StrategyEngine engine = TestFixtures.strategyEngine(
                TestFixtures.recommendationEngine(selector), null, null,
                null, actionability);
        return engine.evaluate(data, StrategyMode.BALANCED,
                SessionIntent.ONE_HOUR, QuestTolerance.NORMAL,
                GoalType.MAX, useGroupStorage, false, false,
                new PreferenceProfile()).getRecommendations();
    }

    private static Recommendation reviewedCooking(
            List<Recommendation> queue)
    {
        return queue.stream().filter(candidate -> candidate.plan() != null
                && candidate.plan().method() != null
                && candidate.plan().method().getSkill() == Skill.COOKING
                && candidate.plan().readiness != null
                && candidate.plan().readiness.recipe != null
                && candidate.plan().readiness.recipe.id.equals("salmon"))
                .findFirst().orElse(null);
    }

    private static boolean hasReviewedCooking(List<Recommendation> queue)
    {
        return reviewedCooking(queue) != null;
    }

    private static boolean hasMethod(List<Recommendation> queue,
            String methodId)
    {
        return queue.stream().anyMatch(candidate -> candidate.plan() != null
                && candidate.plan().method() != null
                && methodId.equals(candidate.plan().method().id));
    }

    private static String allGuidance(Recommendation candidate)
    {
        Guidance guidance = candidate.getGuidance();
        return guidance.getAction() + " " + guidance.getSupplies() + " "
                + guidance.getLocation() + " " + guidance.getNote();
    }

    private static GameData data(int mode, ItemsState inventory,
            ItemsState bank, ItemsState groupStorage)
    {
        return GameData.builder(MethodIntelligenceTest.account(mode))
                .inventory(inventory)
                .equipment(new ItemsState(Collections.emptyList(), true))
                .bank(bank)
                .groupStorage(groupStorage)
                .build();
    }

    private static GameData finalQueueData(int mode, ItemsState inventory,
            ItemsState bank, ItemsState groupStorage)
    {
        return finalQueueData(mode, Skill.COOKING, 80,
                inventory, bank, groupStorage);
    }

    private static GameData finalQueueData(int mode, Skill selectedSkill,
            int selectedLevel, ItemsState inventory, ItemsState bank,
            ItemsState groupStorage)
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        for (Skill skill : Skill.values()) levels.put(skill, 99);
        levels.put(selectedSkill, selectedLevel);
        AccountSnapshot account = new AccountSnapshot("Recipe queue", 1,
                mode, AccountMode.fromTypeCode(mode).name(), Membership.P2P,
                1, 99 * Skill.values().length - (99 - selectedLevel),
                0, levels,
                Collections.emptyMap());
        return GameData.builder(account)
                .inventory(inventory)
                .equipment(new ItemsState(Collections.emptyList(), true))
                .bank(bank)
                .groupStorage(groupStorage)
                .build();
    }

    private static List<ItemState> salmon(int quantity)
    {
        return Collections.singletonList(new ItemState(
                RAW_SALMON, "Raw salmon", quantity));
    }

    private static void assertWrappedPreserving(String expected,
            List<String> lines, FontMetrics metrics, int width)
    {
        assertFalse(lines.isEmpty());
        assertEquals(normalize(expected), normalize(String.join(" ", lines)));
        for (String line : lines)
            assertTrue("overflow at " + width + "px: " + line,
                    metrics.stringWidth(line) <= width);
    }

    private static String normalize(String value)
    {
        return value.trim().replaceAll("\\s+", " ");
    }
}
