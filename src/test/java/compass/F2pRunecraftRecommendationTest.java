package compass;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import net.runelite.api.Skill;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class F2pRunecraftRecommendationTest extends CatalogHostTest
{
    @Test
    public void levelOneF2pRunecraftGetsConcreteAirRuneMethod()
    {
        GameData data = GameData.builder(f2pAccount()).build();
        TrainingMethodSelector selector = selector();

        TrainingPlan plan = selector.select(
                data,
                Skill.RUNECRAFT,
                1,
                StrategyMode.BALANCED,
                SessionIntent.PICK_FOR_ME,
                false
        );

        assertNotNull(plan);
        assertNotNull(plan.getMethod());
        assertEquals("runecraft_f2p_air", plan.getMethod().getId());
        assertEquals("Craft air runes", plan.getMethod().getName());
        assertFalse(plan.getRequirementChecks().isEmpty());
        assertTrue(plan.getRequirementChecks().stream()
                .anyMatch(check -> "Rune or pure essence".equals(check.getLabel())));
        assertTrue(plan.getRequirementChecks().stream()
                .anyMatch(check -> "Air talisman or air tiara".equals(check.getLabel())));
    }

    @Test
    public void observedEssenceAndEquippedTiaraMakeAirRunesReady()
    {
        GameData data = GameData.builder(f2pAccount())
                .inventory(new ItemsState(Arrays.asList(
                        new ItemState(ItemID.BLANKRUNE, "Rune essence", 28))))
                .equipment(new ItemsState(Arrays.asList(
                        new ItemState(ItemID.TIARA_AIR, "Air tiara", 1))))
                .build();

        TrainingPlan plan = selector().select(
                data,
                Skill.RUNECRAFT,
                1,
                StrategyMode.BALANCED,
                SessionIntent.PICK_FOR_ME,
                false
        );

        assertNotNull(plan);
        assertEquals("runecraft_f2p_air", plan.getMethod().getId());
        assertEquals(Confidence.VERIFIED, plan.getConfidence());
        assertEquals(2, plan.getRequirementChecks().size());
        assertTrue(plan.getRequirementChecks().stream()
                .allMatch(check -> check.getState() == RequirementState.VERIFIED));
    }

    @Test
    public void p2pLevelNineUsesConcreteEarthRunesAndAcceptsPureEssence()
    {
        AccountSnapshot account = account(Membership.P2P, 9);
        GameData data = GameData.builder(account)
                .inventory(new ItemsState(Arrays.asList(
                        new ItemState(ItemID.BLANKRUNE_HIGH, "Pure essence", 174))))
                .equipment(new ItemsState(Arrays.asList(
                        new ItemState(ItemID.TIARA_EARTH, "Earth tiara", 1))))
                .build();

        TrainingPlan plan = selector().select(
                data,
                Skill.RUNECRAFT,
                9,
                StrategyMode.EFFICIENT,
                SessionIntent.PICK_FOR_ME,
                false
        );

        assertNotNull(plan);
        assertNotNull(plan.getMethod());
        assertEquals("runecraft_f2p_earth", plan.getMethod().getId());
        assertEquals("Craft earth runes", plan.getMethod().getName());
        assertTrue(plan.getMethod().getInstructions().contains("Earth Altar"));
        assertTrue(plan.getMethod().getInstructions().contains("Varrock East"));
        assertFalse(plan.getMethod().getName().toLowerCase().contains("most useful"));
        assertEquals(Confidence.VERIFIED, plan.getConfidence());
        assertTrue(plan.getRequirementChecks().stream()
                .allMatch(check -> check.getState() == RequirementState.VERIFIED));
    }

    @Test
    public void gimLevelNineCanUseRecentlyObservedSharedEssenceForEarthRunes()
    {
        GameData data = GameData.builder(
                        account(Membership.P2P, 9, 4))
                .inventory(new ItemsState(Collections.emptyList()))
                .equipment(new ItemsState(Collections.singletonList(
                        new ItemState(ItemID.TIARA_EARTH,
                                "Earth tiara", 1))))
                .groupStorage(new ItemsState(true,
                        Collections.singletonList(new ItemState(
                                ItemID.BLANKRUNE_HIGH, "Pure essence", 174))))
                .build();

        TrainingPlan plan = selector().select(data, Skill.RUNECRAFT, 9,
                StrategyMode.BALANCED, SessionIntent.ONE_HOUR,
                false, true);

        assertNotNull(plan);
        assertEquals("runecraft_f2p_earth", plan.getMethod().getId());
        assertEquals(Confidence.VERIFIED,
                plan.getConfidence());
        assertTrue(plan.getRequirementChecks().stream()
                .allMatch(check -> check.getState()
                        == RequirementState.VERIFIED));
    }

    @Test
    public void skillRecommendationsNeverLeakWithoutConcreteMethods()
    {
        GameData data = GameData.builder(f2pAccount()).build();
        RecommendationEngine engine = TestFixtures.recommendationEngine(selector());

        java.util.List<Recommendation> recommendations = engine.recommendAll(
                data,
                StrategyMode.BALANCED,
                SessionIntent.PICK_FOR_ME,
                true, false,
                GoalType.AUTOMATIC,
                new PreferenceProfile()
        );

        assertFalse(recommendations.isEmpty());
        for (Recommendation recommendation : recommendations)
        {
            assertNotNull(recommendation.getTrainingPlan());
            assertNotNull(recommendation.getTrainingPlan().getMethod());
            assertFalse(Presentation.compactHtml(recommendation, null)
                    .contains("Check needed before choosing a method"));
        }
    }

    @Test
    public void unresolvedResourcesRemainNamedOrdinaryPreparation()
    {
        GameData data = GameData.builder(f2pAccount()).build();
        TrainingPlan plan = selector().select(
                data,
                Skill.RUNECRAFT,
                1,
                StrategyMode.BALANCED,
                SessionIntent.PICK_FOR_ME,
                false
        );
        Recommendation recommendation = TestFixtures.recommendation(
                "skill:runecraft",
                "Train Runecraft to 10",
                "Opens rune options and useful training activities.",
                50.0,
                plan,
                plan.getConfidence(),
                1,
                10,
                null
        );

        assertEquals("Craft air runes", plan.getMethod().getName());
        assertTrue(plan.getRequirementChecks().stream().anyMatch(check ->
                "Rune or pure essence".equals(check.getLabel())));
        assertTrue(plan.getRequirementChecks().stream().anyMatch(check ->
                "Air talisman or air tiara".equals(check.getLabel())));
        assertFalse(RequirementActionability.hasHardUnresolvedRequirement(plan));
    }

    @Test
    public void waterRuneRouteNeverSelectsWaterTiaraAsTheAction()
    {
        RuneLiteSkillActionCatalog actions = new RuneLiteSkillActionCatalog()
        {
            @Override
            public java.util.List<ActionDef> actionsFor(
                    Skill skill)
            {
                if (skill != Skill.RUNECRAFT) return Collections.emptyList();
                return Arrays.asList(
                        new ActionDef(Skill.RUNECRAFT,
                                "runelite:runecraft:water_tiara", "Water tiara", 1, 50,
                                null, Membership.F2P),
                        new ActionDef(Skill.RUNECRAFT,
                                "runelite:runecraft:water_rune", "Water rune", 5, 5,
                                null, Membership.F2P));
            }
        };
        AccountSnapshot account = account(Membership.F2P, 5);
        GameData data = GameData.builder(account)
                .inventory(new ItemsState(Collections.singletonList(
                        new ItemState(ItemID.BLANKRUNE,
                                "Rune essence", 100))))
                .equipment(new ItemsState(Collections.singletonList(
                        new ItemState(ItemID.TIARA_WATER,
                                "Water tiara", 1))))
                .build();
        TrainingPlan plan = selector().select(data, Skill.RUNECRAFT, 5,
                StrategyMode.BALANCED, SessionIntent.ONE_HOUR, false);
        RecommendationGuidanceService guidanceService =
                TestFixtures.recommendationGuidanceService(
                        TestFixtures.adaptiveMilestoneGuidanceService(actions,
                                new MethodExecutionProfileCatalog(),
                                new SkillingXpModifierService()),
                        new VariableMethodGuidanceService(),
                        new UniversalSkillActionGuidanceService(actions,
                                new UniversalActionRecipeResolver(),
                                new SkillingXpModifierService(),
                                TestFixtures.accountResourcePlanner()));

        Guidance guidance = guidanceService.build(
                data, Skill.RUNECRAFT, 5, 10, plan, false);

        assertNotNull(guidance);
        assertTrue(guidance.getAction().contains("Water runes"));
        assertFalse(guidance.getAction().contains("Water tiara"));
    }

    @Test
    public void arceuusProfilesUseDarkEssenceAndExactActionIds()
    {
        MethodExecutionProfileCatalog profiles =
                new MethodExecutionProfileCatalog();
        UniversalActionRecipeResolver recipes =
                new UniversalActionRecipeResolver();
        AdaptiveActionSelector actions = TestFixtures.adaptiveActionSelector();
        GameData data = GameData.builder(account(Membership.P2P, 99)).build();

        MethodProfile blood = profiles.forMethod("runecraft_blood");
        ActionDef selected = actions.select(data, blood, Arrays.asList(
                new ActionDef(Skill.RUNECRAFT,
                        "runelite:runecraft:true_blood_rune", "Blood rune",
                        77, 10.5f, null, Membership.P2P),
                new ActionDef(Skill.RUNECRAFT,
                        "runelite:runecraft:zeah_blood_rune", "Blood rune",
                        77, 24.425f, null, Membership.P2P)),
                99, Membership.P2P, 0, 10000, 1.0, false);
        assertEquals("runelite:runecraft:zeah_blood_rune", selected.getId());
        assertEquals("Dark essence fragments", recipes.profileInputs(
                blood, selected, 10, Membership.P2P).get(0).getName());

        MethodProfile soul = profiles.forMethod("runecraft_soul");
        ActionDef soulAction = new ActionDef(Skill.RUNECRAFT,
                "runelite:runecraft:soul_rune", "Soul rune", 90, 30.325f,
                null, Membership.P2P);
        assertEquals("Dark essence fragments", recipes.profileInputs(
                soul, soulAction, 10, Membership.P2P).get(0).getName());
        assertNull(profiles.forMethod("runecraft_lava"));
    }

    private static TrainingMethodSelector selector()
    {
        return TestFixtures.trainingMethodSelector(
                new TrainingMethodCatalog(),
                new RequirementEvidenceEngine((FarmingAccessEvaluator) null, null, new SkillSupplyCatalog()),
                new TrainingMethodPolicy(), new MethodStrategyKnowledgeCatalog(),
                new UimInventoryResolutionService()
        );
    }

    private static AccountSnapshot f2pAccount()
    {
        return account(Membership.F2P, 1);
    }

    private static AccountSnapshot account(Membership membership, int runecraftLevel)
    {
        return account(membership, runecraftLevel, 0);
    }

    private static AccountSnapshot account(Membership membership,
            int runecraftLevel, int accountType)
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
        for (Skill skill : Skill.values())
        {
            levels.put(skill, 1);
            xp.put(skill, 0);
        }
        levels.put(Skill.RUNECRAFT, runecraftLevel);
        return new AccountSnapshot(membership == Membership.F2P ? "F2P Test" : "P2P Test", 0L, accountType, AccountMode.fromTypeCode(accountType).name(), membership, 1, 1, 0L, levels, xp);
    }
}
