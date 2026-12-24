package compass;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.Experience;
import net.runelite.api.Skill;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class RangedLoadoutFinalQueueTest extends CatalogHostTest
{
    @Test
    public void f2pBowRequiresObservedCompatibleAmmunition()
    {
        assertRangedQueue(Membership.F2P, false, null, null);
        assertRangedQueue(Membership.F2P, false, null, null, "Shortbow");
        assertRangedQueue(Membership.F2P, false, null, null, "Bronze arrow");
        assertRangedQueue(Membership.F2P, false, null, null,
                "Shortbow", "Steel arrow");
        assertRangedQueue(Membership.F2P, true, "Shortbow", "Bronze arrow",
                "Shortbow", "Bronze arrow");
    }

    @Test
    public void runeCrossbowRequiresObservedCompatibleBolts()
    {
        assertRangedQueue(Membership.P2P, false, null, null,
                "Rune crossbow", "Dragon bolts");
        assertRangedQueue(Membership.P2P, true, "Rune crossbow", "Runite bolts",
                "Rune crossbow", "Runite bolts");
    }

    @Test
    public void magicShortbowRequiresObservedCompatibleArrows()
    {
        assertRangedQueue(Membership.P2P, false, null, null,
                "Magic shortbow", "Dragon arrow");
        assertRangedQueue(Membership.P2P, true,
                "Magic shortbow", "Amethyst arrow",
                "Magic shortbow", "Amethyst arrow");
    }

    @Test
    public void targetRestrictedBoneShortbowCannotLeadCrabQueue()
    {
        assertRangedQueue(Membership.P2P, false, null, null,
                "Bone shortbow", "Amethyst arrow");
    }

    private static void assertRangedQueue(Membership membership,
            boolean expected, String weapon, String ammunition, String... names)
    {
        TrainingMethodSelector selector = TestFixtures.trainingMethodSelector(
                new TrainingMethodCatalog(),
                new RequirementEvidenceEngine(
                        new FarmingAccessEvaluator(new FarmingAccessCatalog()),
                        new AgilityAccessEvaluator(new AgilityCourseCatalog()),
                        new SkillSupplyCatalog()),
                new TrainingMethodPolicy(),
                new MethodStrategyKnowledgeCatalog(),
                new UimInventoryResolutionService());
        RecommendationEngine recommendations =
                TestFixtures.recommendationEngine(selector);
        GameData data = data(membership, names);
        List<Recommendation> pool = recommendations.recommendAll(data,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                false, false, GoalType.MAX, new PreferenceProfile());
        Recommendation ranged = pool.stream()
                .filter(value -> "skill:ranged".equals(value.getId()))
                .findFirst().orElse(null);
        assertNotNull(ranged);

        StrategyContext context = new StrategyContext(data,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.MAX,
                false, false, false, new PreferenceProfile());
        StrategyEngine strategy = TestFixtures.strategyEngine(
                recommendations, null, null, null,
                new ActionabilityPolicy(),
                TestFixtures.recommendationIntelligenceService());
        boolean queued = strategy.buildPlayerQueue(pool, context).stream()
                .anyMatch(value -> "skill:ranged".equals(value.getId()));
        assertTrue("Unexpected ranged queue state for "
                + java.util.Arrays.toString(names), expected == queued);
        assertTrue(expected == new ActionabilityPolicy().canLeadQueue(ranged));
        if (expected)
        {
            assertNotNull(ranged.getGuidance());
            assertTrue(ranged.getGuidance().getSupplies().contains(weapon));
            assertTrue(ranged.getGuidance().getSupplies().contains(ammunition));
        }
        else if (ranged.getGuidance() != null)
        {
            for (String name : names)
                assertFalse(ranged.getGuidance().getSupplies().contains(name));
        }
    }

    private static GameData data(Membership membership, String... names)
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        Map<Skill, Integer> experience = new EnumMap<>(Skill.class);
        int total = 0;
        long totalExperience = 0L;
        for (Skill skill : Skill.values())
        {
            int level = 50;
            int xp = Experience.getXpForLevel(level);
            levels.put(skill, level);
            experience.put(skill, xp);
            total += level;
            totalExperience += xp;
        }
        AccountSnapshot account = new AccountSnapshot(
                "Ranged loadout", 77_001L, 0, "Main", membership,
                membership == Membership.P2P ? 1 : 0,
                total, totalExperience, levels, experience);
        List<ItemState> items = new ArrayList<>();
        for (int i = 0; i < names.length; i++)
            items.add(new ItemState(30_000 + i, names[i], 100));
        return GameData.builder(account)
                .inventory(new ItemsState(Collections.emptyList()))
                .equipment(new ItemsState(Collections.emptyList()))
                .bank(new ItemsState(items, 1L))
                .quests(new QuestSnapshot(Collections.emptyMap()))
                .build();
    }
}
