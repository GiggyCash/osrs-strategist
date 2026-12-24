package compass;

import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import java.util.Collections;
import static java.util.Collections.emptyList;

/** Test-only compatibility wiring for production constructors intentionally kept lean. */
final class TestFixtures
{
    private TestFixtures() { }

    static ItemRule allOf(ItemRule... children)
    {
        return composite(ItemRule.Kind.ALL_OF, children);
    }

    static ItemRule anyOf(ItemRule... children)
    {
        return composite(ItemRule.Kind.ANY_OF, children);
    }

    private static ItemRule composite(ItemRule.Kind kind,
            ItemRule... children)
    {
        return new ItemRule(kind, null, 1,
                ItemQuantityMode.EXACT, null, null, null, null,
                children == null ? emptyList() : Arrays.asList(children));
    }

    static DependencyRequirement dependencyResource(ResourceNeed need)
    {
        return new DependencyRequirement("resource:" + need.itemId,
                need.itemName, DependencyRequirement.Kind.RESOURCE,
                need, null, 0);
    }

    static DependencyRequirement dependencyGear(String name)
    {
        String id = name == null ? "unknown" : name.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        return new DependencyRequirement("gear:" + id, name,
                DependencyRequirement.Kind.GEAR, null, null, 0);
    }

    static String detailedHtml(Recommendation recommendation,
            GoalRecommendationContext goalContext)
    {
        var text = new StringBuilder();
        for (Presentation.Section section
                : Presentation.detailsSections(recommendation, goalContext))
        {
            if (text.length() > 0) text.append("<br><br>");
            text.append("<b>").append(escape(section.heading))
                    .append("</b><br>").append(escape(section.getValue()));
        }
        return text.toString();
    }

    static String detailedText(Recommendation recommendation,
            GoalRecommendationContext goalContext)
    {
        return Presentation.toPlainText(
                detailedHtml(recommendation, goalContext));
    }

    private static String escape(String value)
    {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    static Recommendation recommendation(String id, String title, String reason,
            double score, TrainingPlan plan, Confidence confidence,
            int currentLevel, int targetLevel, Guidance guidance)
    {
        return new Recommendation(id, title, reason, score, plan, confidence,
                currentLevel, targetLevel, guidance, Safety.unknown());
    }

    static Recommendation withSafetyEvidence(Recommendation recommendation,
            Safety safety)
    {
        return new Recommendation(recommendation.id, recommendation.title,
                recommendation.reason, recommendation.score,
                recommendation.plan(), recommendation.confidence,
                recommendation.currentLevel, recommendation.targetLevel,
                recommendation.guidance, safety)
                .withGoalProvenance(recommendation.goalProvenance)
                .withStrategicValue(recommendation.strategicValue);
    }

    static GoalDependencyProvenanceService goalDependencyProvenanceService()
    {
        return new GoalDependencyProvenanceService(
                new GoalGraph(), new QuestKnowledgeCatalog());
    }

    static MethodRecommendationValueService methodRecommendationValueService()
    {
        return new MethodRecommendationValueService(
                new MethodLocationCatalog(), new TravelRouteEvidenceCatalog());
    }

    static RecommendationIntelligenceService recommendationIntelligenceService()
    {
        return new RecommendationIntelligenceService(
                new UimSetupCostService(), goalDependencyProvenanceService());
    }

    static SkillBreakpointService skillBreakpointService()
    {
        return new SkillBreakpointService(goalDependencyProvenanceService(),
                new AbilityUnlockCatalog(), new RuneLiteSkillActionCatalog(),
                new InfrastructureMilestoneCatalog(),
                new InfrastructureUnlockValueService());
    }

    static TrainingMethod trainingMethod(
            String id, net.runelite.api.Skill skill, int minLevel,
            int maxLevel, String name, String instructions,
            double efficientScore, double balancedScore, double relaxedScore,
            AttentionLevel attentionLevel, int minimumSessionMinutes,
            int setupMinutes, List<String> requirements,
            Confidence confidence)
    {
        return trainingMethod(id, skill, minLevel, maxLevel, name,
                instructions, efficientScore, balancedScore, relaxedScore,
                attentionLevel, minimumSessionMinutes, setupMinutes,
                requirements, confidence, false, false, false);
    }

    static TrainingMethod trainingMethod(
            String id, net.runelite.api.Skill skill, int minLevel,
            int maxLevel, String name, String instructions,
            double efficientScore, double balancedScore, double relaxedScore,
            AttentionLevel attentionLevel, int minimumSessionMinutes,
            int setupMinutes, List<String> requirements,
            Confidence confidence, boolean membersOnly, boolean wilderness,
            boolean progressionProtected)
    {
        return new TrainingMethod(id, skill, minLevel, maxLevel, name,
                instructions, efficientScore, balancedScore, relaxedScore,
                attentionLevel, minimumSessionMinutes, setupMinutes,
                Collections.unmodifiableList(new ArrayList<>(requirements)),
                confidence, membersOnly, wilderness,
                progressionProtected, false, false);
    }

    static TrainingMethodSelector trainingMethodSelector(
            TrainingMethodCatalog catalog,
            RequirementEvidenceEngine requirementEvidenceEngine,
            TrainingMethodPolicy methodPolicy,
            MethodStrategyKnowledgeCatalog strategyCatalog,
            UimInventoryResolutionService inventoryResolution)
    {
        return trainingMethodSelector(catalog, requirementEvidenceEngine,
                methodPolicy, strategyCatalog, inventoryResolution,
                new MethodReadinessService(new MethodIntelligenceCatalog(),
                        new MethodPreparationService(accountResourcePlanner())));
    }

    static TrainingMethodSelector trainingMethodSelector(
            TrainingMethodCatalog catalog,
            RequirementEvidenceEngine requirementEvidenceEngine,
            TrainingMethodPolicy methodPolicy,
            MethodStrategyKnowledgeCatalog strategyCatalog,
            UimInventoryResolutionService inventoryResolution,
            MethodReadinessService methodReadiness)
    {
        return new TrainingMethodSelector(catalog, requirementEvidenceEngine,
                methodPolicy, strategyCatalog, inventoryResolution,
                methodReadiness);
    }

    static TrainingPlan select(TrainingMethodSelector selector, GameData data,
            net.runelite.api.Skill skill, int level, StrategyMode mode,
            SessionIntent intent)
    {
        return select(selector, data, skill, level, mode, intent, false);
    }

    static TrainingPlan select(TrainingMethodSelector selector, GameData data,
            net.runelite.api.Skill skill, int level, StrategyMode mode,
            SessionIntent intent, boolean wilderness)
    {
        List<TrainingPlan> ranked = selector.rankedCandidates(data, skill, level,
                mode, intent, wilderness, false);
        return ranked.isEmpty() ? null : ranked.get(0);
    }

    static AccountResourcePlanner accountResourcePlanner()
    {
        return new AccountResourcePlanner(
                null, new ResourceSourceCatalog());
    }

    static FarmingRunPlanner farmingRunPlanner(FarmingRunCatalog catalog)
    {
        return new FarmingRunPlanner(catalog, new SkillSupplyCatalog());
    }

    static AdaptiveMilestoneGuidanceService adaptiveMilestoneGuidanceService(
            RuneLiteSkillActionCatalog actions,
            MethodExecutionProfileCatalog profiles)
    {
        return adaptiveMilestoneGuidanceService(actions, profiles,
                new SkillingXpModifierService());
    }

    static AdaptiveMilestoneGuidanceService adaptiveMilestoneGuidanceService(
            RuneLiteSkillActionCatalog actions,
            MethodExecutionProfileCatalog profiles,
            SkillingXpModifierService modifiers)
    {
        return new AdaptiveMilestoneGuidanceService(
                actions, profiles, modifiers,
                adaptiveActionSelector(), new UniversalActionRecipeResolver(),
                accountResourcePlanner());
    }

    static AdaptiveActionSelector adaptiveActionSelector()
    {
        return new AdaptiveActionSelector(new UniversalActionRecipeResolver(),
                new RuneLiteSkillActionCatalog(),
                new MethodExecutionProfileCatalog());
    }

    static RecommendationGuidanceService recommendationGuidanceService(
            AdaptiveMilestoneGuidanceService adaptive)
    {
        return recommendationGuidanceService(adaptive, null, null);
    }

    static RecommendationGuidanceService recommendationGuidanceService(
            AdaptiveMilestoneGuidanceService adaptive,
            VariableMethodGuidanceService variable,
            UniversalSkillActionGuidanceService universal)
    {
        return new RecommendationGuidanceService(adaptive, variable, universal,
                new MethodReadinessService(new MethodIntelligenceCatalog(),
                        new MethodPreparationService(accountResourcePlanner())));
    }

    static RecommendationGuidanceService recommendationGuidanceService()
    {
        RuneLiteSkillActionCatalog actions = new RuneLiteSkillActionCatalog();
        SkillingXpModifierService modifiers = new SkillingXpModifierService();
        return recommendationGuidanceService(
                adaptiveMilestoneGuidanceService(actions,
                        new MethodExecutionProfileCatalog(), modifiers),
                new VariableMethodGuidanceService(),
                new UniversalSkillActionGuidanceService(
                        actions, new UniversalActionRecipeResolver(), modifiers,
                        accountResourcePlanner()));
    }

    static RecommendationEngine recommendationEngine(
            TrainingMethodSelector selector)
    {
        return new RecommendationEngine(selector,
                recommendationGuidanceService(),
                new CombatGuidanceService(), new SailingGuidanceService(),
                skillBreakpointService(),
                adaptiveActionSelector(), slayerStrategist());
    }

    static RecommendationEngine recommendationEngine(
            TrainingMethodSelector selector,
            RecommendationGuidanceService guidance)
    {
        return new RecommendationEngine(selector, guidance,
                new CombatGuidanceService(), new SailingGuidanceService(),
                skillBreakpointService(),
                adaptiveActionSelector(), slayerStrategist());
    }

    static SlayerStrategist slayerStrategist()
    {
        SlayerTaskProfileCatalog mechanics = new SlayerTaskProfileCatalog();
        return new SlayerStrategist(new SlayerMasterCatalog(), mechanics,
                new SlayerTaskStrategicCatalog(mechanics),
                new SlayerRewardAdvisor());
    }

    static SlayerCandidateProvider slayerCandidateProvider()
    {
        return new SlayerCandidateProvider(slayerStrategist());
    }

    static StrategyEngine strategyEngine(
            RecommendationEngine recommendations,
            OpportunityEngine opportunities,
            Object unused,
            StrategyCandidateRegistry registry,
            ActionabilityPolicy actionability)
    {
        return new StrategyEngine(recommendations, opportunities, registry,
                actionability == null ? new ActionabilityPolicy() : actionability,
                recommendationIntelligenceService(),
                new CandidateSafetyPolicy(), goalDependencyProvenanceService(),
                methodRecommendationValueService());
    }

    static StrategyEngine strategyEngine(
            RecommendationEngine recommendations,
            OpportunityEngine opportunities,
            Object unused,
            StrategyCandidateRegistry registry,
            ActionabilityPolicy actionability,
            RecommendationIntelligenceService intelligence)
    {
        return new StrategyEngine(recommendations, opportunities, registry,
                actionability == null ? new ActionabilityPolicy() : actionability,
                intelligence == null ? recommendationIntelligenceService() : intelligence,
                new CandidateSafetyPolicy(), goalDependencyProvenanceService(),
                methodRecommendationValueService());
    }

    static StrategyEngine strategyEngine(
            RecommendationEngine recommendations,
            OpportunityEngine opportunities,
            Object unused,
            StrategyCandidateRegistry registry,
            ActionabilityPolicy actionability,
            RecommendationIntelligenceService intelligence,
            CandidateSafetyPolicy safety,
            GoalDependencyProvenanceService provenance)
    {
        return new StrategyEngine(recommendations, opportunities, registry,
                actionability == null ? new ActionabilityPolicy() : actionability,
                intelligence == null ? recommendationIntelligenceService() : intelligence,
                safety == null ? new CandidateSafetyPolicy() : safety,
                provenance == null ? goalDependencyProvenanceService() : provenance,
                methodRecommendationValueService());
    }

    static QuestRequirementResolver questRequirementResolver()
    {
        ResourceSourceCatalog sources = new ResourceSourceCatalog();
        return new QuestRequirementResolver(sources,
                new ResourceDependencyResolver(
                        sources, new ResourceDependencyCatalog()));
    }

    static QuestCandidateProvider questCandidateProvider(
            QuestPriorityCatalog priorities)
    {
        return new QuestCandidateProvider(priorities,
                new QuestKnowledgeCatalog(), questRequirementResolver(),
                goalDependencyProvenanceService());
    }

    static QuestCandidateProvider questCandidateProvider(
            QuestPriorityCatalog priorities,
            QuestKnowledgeCatalog knowledge,
            QuestRequirementResolver resolver)
    {
        return new QuestCandidateProvider(priorities, knowledge, resolver,
                goalDependencyProvenanceService());
    }

    static MilestoneTracker milestoneTracker()
    {
        return new MilestoneTracker(new ProgressionObjectiveCatalog());
    }

    static LiveClueStateReader liveClueStateReader()
    {
        return new LiveClueStateReader(null, null, null);
    }

    static StrategyDataAssembler strategyDataAssembler(
            AccountReader accounts,
            LiveItemStateReader items,
            LiveQuestStateReader quests,
            AccountAccessMemoryStore access,
            FarmingRunStateStore farmingRuns,
            FarmingAccessEvaluator farming,
            ObservedStateStore observed)
    {
        return new StrategyDataAssembler(null, accounts, items, null, quests,
                null, null, null, null, null, null, null, null, null,
                access, farmingRuns, farming, null, null, null, observed);
    }

    static SlayerSnapshot slayerSnapshot(
            String task, int remaining, String master, int points,
            Confidence confidence)
    {
        return slayerSnapshot(task, remaining, master, null, points,
                null, null, null, null, null, null, null, confidence);
    }

    static SlayerSnapshot slayerSnapshot(
            String task, int remaining, String master, String location,
            int points, Confidence confidence)
    {
        return slayerSnapshot(task, remaining, master, location, points,
                null, null, null, null, null, null, null, confidence);
    }

    static SlayerSnapshot slayerSnapshot(
            String task, int remaining, String master, String location,
            int points, Integer streak, Integer questPoints,
            Integer capacity, Integer occupied, Confidence confidence)
    {
        return slayerSnapshot(task, remaining, master, location, points,
                streak, questPoints, capacity, occupied,
                null, null, null, confidence);
    }

    static SlayerSnapshot slayerSnapshot(
            String task, int remaining, String master, String location,
            int points, Integer streak, Integer questPoints,
            Integer capacity, Integer occupied,
            SlayerRewardSnapshot rewards, Confidence confidence)
    {
        return slayerSnapshot(task, remaining, master, location, points,
                streak, questPoints, capacity, occupied,
                rewards, null, null, confidence);
    }

    static SlayerSnapshot slayerSnapshot(
            String task, int remaining, String master, String location,
            int points, Integer streak, Integer questPoints,
            Integer capacity, Integer occupied,
            SlayerRewardSnapshot rewards, List<SlayerTaskOffer> offers,
            Boolean mortimerIntroduced, Confidence confidence)
    {
        return new SlayerSnapshot(task, remaining, master, location, points,
                streak, questPoints, capacity, occupied,
                rewards, offers, mortimerIntroduced, confidence);
    }
}
