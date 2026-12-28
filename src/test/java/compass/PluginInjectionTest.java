package compass;

import com.google.gson.Gson;
import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Stage;
import java.lang.reflect.Constructor;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.plugins.PluginManager;
import net.runelite.client.plugins.cluescrolls.ClueScrollService;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.overlay.OverlayManager;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;

public class PluginInjectionTest extends CatalogHostTest
{
    @Test
    public void pluginDependencyGraphValidatesAfterConstruction()
    {
        // Match RuneLite's order: construct the plugin, then configure its injector.
        OsrsStrategistPlugin plugin = new OsrsStrategistPlugin();
        Guice.createInjector(Stage.TOOL, new AbstractModule()
        {
            @Override
            protected void configure()
            {
                // TOOL validates the real Compass graph without starting a game client.
                // Only services supplied by RuneLite are left unprovisioned.
                hostService(Client.class);
                hostService(ClientThread.class);
                hostService(ConfigManager.class);
                hostService(ItemManager.class);
                hostService(SpriteManager.class);
                hostService(PluginManager.class);
                hostService(ClueScrollService.class);
                hostService(ClientToolbar.class);
                hostService(OverlayManager.class);
                hostService(Gson.class);
                bind(OsrsStrategistPlugin.class).toInstance(plugin);
                install(plugin);
            }

            private <T> void hostService(Class<T> type)
            {
                bind(type).toProvider(() -> {
                    throw new AssertionError("Graph validation must not provision " + type);
                });
            }
        });
    }

    @Test
    public void guiceConstructsAnalyzerWithoutRuntimeAccountState()
    {
        // Exercise actual constructor/member injection, not a direct Java constructor.
        assertNotNull(Guice.createInjector().getInstance(PvmReadinessAnalyzer.class));
    }

    @Test
    public void guiceSuppliesRequiredCompositionDependencies() throws Exception
    {
        var injector = Guice.createInjector(new AbstractModule()
        {
            @Override
            protected void configure()
            {
                bind(ItemManager.class).toInstance(mock(ItemManager.class));
            }
        });
        for (Class<?> type : new Class<?>[] {
                ActivityStrategyKnowledgeService.class,
                GoalDependencyProvenanceService.class,
                RecommendationIntelligenceService.class,
                SkillBreakpointService.class,
                StrategicPlanService.class,
                UimInventoryResolutionService.class,
                QuestRequirementResolver.class,
                TrainingMethodSelector.class,
                RecommendationEngine.class,
                StrategyEngine.class,
                InfrastructureCandidateProvider.class,
                QuestCandidateProvider.class,
                SlayerCandidateProvider.class })
        {
            assertNotNull(type.getSimpleName(), injector.getInstance(type));
        }
        UimRecurringPressureService pressure = injector.getInstance(
                UimRecurringPressureService.class);
        assertSame(injector.getInstance(ActivityStrategyKnowledgeCatalog.class),
                field(pressure, "activityCatalog"));
        assertSame(injector.getInstance(MethodStrategyKnowledgeCatalog.class),
                field(pressure, "methodCatalog"));
    }

    @Test
    public void compositionConstructorsRemainPublicAndInjected() throws Exception
    {
        assertInjectedConstructor(ActivityStrategyKnowledgeService.class,
                ActivityStrategyKnowledgeCatalog.class,
                UimInventoryResolutionService.class);
        assertInjectedConstructor(GoalDependencyProvenanceService.class,
                GoalGraph.class, QuestKnowledgeCatalog.class);
        assertInjectedConstructor(RecommendationIntelligenceService.class,
                UimSetupCostService.class,
                GoalDependencyProvenanceService.class);
        assertInjectedConstructor(SkillBreakpointService.class,
                GoalDependencyProvenanceService.class,
                AbilityUnlockCatalog.class, RuneLiteSkillActionCatalog.class,
                InfrastructureMilestoneCatalog.class,
                InfrastructureUnlockValueService.class);
        assertInjectedConstructor(StrategicPlanService.class,
                QuestKnowledgeCatalog.class);
        assertInjectedConstructor(UimInventoryResolutionService.class,
                UimCapabilityService.class);
        assertInjectedConstructor(UimRecurringPressureService.class,
                ActivityStrategyKnowledgeCatalog.class,
                MethodStrategyKnowledgeCatalog.class,
                TrainingMethodCatalog.class);
        assertInjectedConstructor(QuestRequirementResolver.class,
                ResourceSourceCatalog.class, ResourceDependencyResolver.class);
        assertInjectedConstructor(TrainingMethodSelector.class,
                TrainingMethodCatalog.class, RequirementEvidenceEngine.class,
                TrainingMethodPolicy.class,
                MethodStrategyKnowledgeCatalog.class,
                UimInventoryResolutionService.class,
                MethodReadinessService.class);
        assertInjectedConstructor(RecommendationEngine.class,
                TrainingMethodSelector.class,
                RecommendationGuidanceService.class,
                CombatGuidanceService.class, SailingGuidanceService.class,
                SkillBreakpointService.class, AdaptiveActionSelector.class,
                SlayerStrategist.class);
        assertInjectedConstructor(StrategyEngine.class,
                RecommendationEngine.class, OpportunityEngine.class,
                StrategyCandidateRegistry.class, ActionabilityPolicy.class,
                RecommendationIntelligenceService.class,
                CandidateSafetyPolicy.class,
                GoalDependencyProvenanceService.class,
                MethodRecommendationValueService.class);
        assertInjectedConstructor(InfrastructureCandidateProvider.class,
                InfrastructureMilestoneCatalog.class,
                InfrastructureUnlockValueService.class,
                UimRecurringPressureService.class);
        assertInjectedConstructor(QuestCandidateProvider.class,
                QuestPriorityCatalog.class, QuestKnowledgeCatalog.class,
                QuestRequirementResolver.class,
                GoalDependencyProvenanceService.class);
        assertInjectedConstructor(SlayerCandidateProvider.class,
                SlayerStrategist.class);
    }

    private static void assertInjectedConstructor(
            Class<?> owner, Class<?>... parameterTypes) throws Exception
    {
        Constructor<?> constructor = owner.getConstructor(parameterTypes);
        assertTrue(owner.getSimpleName(),
                java.lang.reflect.Modifier.isPublic(constructor.getModifiers()));
        assertNotNull(owner.getSimpleName(),
                constructor.getAnnotation(Inject.class));
    }

    private static Object field(Object owner, String name) throws Exception
    {
        var field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(owner);
    }
}
