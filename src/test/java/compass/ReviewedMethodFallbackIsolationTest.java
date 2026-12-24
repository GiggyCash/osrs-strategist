package compass;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.runelite.api.Skill;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** Pins the reviewed-contract boundary before obsolete legacy branches are removed. */
public class ReviewedMethodFallbackIsolationTest extends CatalogHostTest
{
    private final MethodIntelligenceCatalog intelligence =
            new MethodIntelligenceCatalog();

    @Test
    public void everyReviewedMethodBypassesLegacyRequirementEvidence()
    {
        CountingEvidence legacy = new CountingEvidence();
        for (String id : intelligence.methodIds())
        {
            GameData data = MethodIntelligenceTest.data(
                    id.contains("uim") ? 2 : 0, 100_000,
                    Collections.emptyList(), Collections.emptyList());
            TrainingMethod method = productionMethod(id);
            TrainingMethodSelector selector = selector(method, legacy);
            List<TrainingPlan> plans = selector.rankedCandidates(data,
                    method.getSkill(), method.getMinLevel(),
                    StrategyMode.BALANCED, SessionIntent.ONE_HOUR,
                    false, false);
            assertFalse(id, plans.isEmpty());
            assertNotNull(id, plans.get(0).readiness);
        }
        assertEquals(0, legacy.calls);
    }

    @Test
    public void everyReviewedMethodBypassesDownstreamGuidanceFallbacks()
    {
        AdaptiveMilestoneGuidanceService adaptive =
                mock(AdaptiveMilestoneGuidanceService.class);
        VariableMethodGuidanceService variable =
                mock(VariableMethodGuidanceService.class);
        UniversalSkillActionGuidanceService universal =
                mock(UniversalSkillActionGuidanceService.class);
        RecommendationGuidanceService guidance =
                TestFixtures.recommendationGuidanceService(
                        adaptive, variable, universal);
        GameData data = MethodIntelligenceTest.data(0, 100_000,
                Collections.emptyList(), Collections.emptyList());

        for (String id : intelligence.methodIds())
        {
            TrainingMethod method = productionMethod(id);
            TrainingPlan plan = new TrainingPlan(method, "test",
                    Confidence.VERIFIED, Collections.emptyList());
            guidance.build(data, method.getSkill(), method.getMinLevel(),
                    Math.min(method.getMaxLevel(), method.getMinLevel() + 1),
                    plan, false);
        }

        verifyNoInteractions(adaptive, variable, universal);
    }

    @Test
    public void unreviewedMethodsStillReachBothFallbackBoundaries()
    {
        TrainingMethod method = productionMethod("firemaking_campfires");
        CountingEvidence legacy = new CountingEvidence();
        GameData data = MethodIntelligenceTest.data(0, 100_000,
                Collections.emptyList(), Collections.emptyList());
        List<TrainingPlan> plans = selector(method, legacy).rankedCandidates(
                data, method.getSkill(), method.getMinLevel(),
                StrategyMode.BALANCED, SessionIntent.ONE_HOUR, false, false);
        assertFalse(plans.isEmpty());
        assertEquals(1, legacy.calls);
        assertEquals("fallback:observed", plans.get(0)
                .getRequirementChecks().get(0).getId());

        Guidance expected = new Guidance("fallback", "", "", "");
        AdaptiveMilestoneGuidanceService adaptive =
                mock(AdaptiveMilestoneGuidanceService.class);
        when(adaptive.build(any(), any(), anyInt(), anyInt(), any(), anyBoolean()))
                .thenReturn(expected);
        VariableMethodGuidanceService variable =
                mock(VariableMethodGuidanceService.class);
        UniversalSkillActionGuidanceService universal =
                mock(UniversalSkillActionGuidanceService.class);
        RecommendationGuidanceService guidance =
                TestFixtures.recommendationGuidanceService(
                        adaptive, variable, universal);
        TrainingPlan plan = new TrainingPlan(method, "test",
                Confidence.VERIFIED, Collections.emptyList());
        assertSame(expected, guidance.build(data, method.getSkill(),
                method.getMinLevel(), method.getMinLevel() + 1, plan, false));
        verify(adaptive).build(any(), eq(method.getSkill()), anyInt(),
                anyInt(), same(plan), eq(false));
        verifyNoInteractions(variable, universal);
    }

    private TrainingMethodSelector selector(TrainingMethod method,
            RequirementEvidenceEngine legacy)
    {
        CuratedTrainingMethod only = new CuratedTrainingMethod(method,
                TrainingMethodMetadata.legacy(method));
        TrainingMethodCatalog methods = new TrainingMethodCatalog()
        {
            @Override public List<TrainingMethod> legacyFor(Skill skill)
            {
                return Collections.emptyList();
            }

            @Override public List<CuratedTrainingMethod> curatedFor(Skill skill)
            {
                return skill == method.getSkill()
                        ? Collections.singletonList(only)
                        : Collections.emptyList();
            }

            @Override public List<CuratedTrainingMethod> f2pFor(Skill skill)
            {
                return Collections.emptyList();
            }
        };
        AccountResourcePlanner resources = MethodIntelligenceTest.resources(100, 0);
        return TestFixtures.trainingMethodSelector(methods, legacy,
                new TrainingMethodPolicy(), new MethodStrategyKnowledgeCatalog(),
                new UimInventoryResolutionService(), new MethodReadinessService(
                        intelligence, new MethodPreparationService(resources)));
    }

    private static TrainingMethod productionMethod(String id)
    {
        TrainingMethodCatalog methods = new TrainingMethodCatalog();
        for (Skill skill : Skill.values())
        {
            List<CuratedTrainingMethod> candidates = new ArrayList<>();
            candidates.addAll(methods.curatedFor(skill));
            candidates.addAll(methods.f2pFor(skill));
            for (CuratedTrainingMethod candidate : candidates)
                if (id.equals(candidate.method().id)) return candidate.method();
        }
        throw new AssertionError("Missing production method: " + id);
    }

    private static final class CountingEvidence
            extends RequirementEvidenceEngine
    {
        private int calls;

        private CountingEvidence()
        {
            super(new FarmingAccessEvaluator(new FarmingAccessCatalog()),
                    new AgilityAccessEvaluator(new AgilityCourseCatalog()),
                    new SkillSupplyCatalog());
        }

        @Override
        public List<EvidenceCheck> evaluate(GameData data, TrainingMethod method)
        {
            calls++;
            return Collections.singletonList(new EvidenceCheck(
                    "fallback:observed", "Fallback observed",
                    RequirementState.VERIFIED, "Legacy fallback executed."));
        }

        @Override
        public List<EvidenceCheck> evaluate(GameData data, TrainingMethod method,
                boolean group)
        {
            return evaluate(data, method);
        }
    }
}
