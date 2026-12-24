package compass;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.runelite.api.Experience;
import net.runelite.api.Skill;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class UniversalGuidanceCoherenceTest extends CatalogHostTest
{
    @Test
    public void reviewedRouteStopWordsPreserveTheExactMatchingBoundary()
    {
        Set<String> expected = new HashSet<>(Arrays.asList(
                "train", "training", "best", "sensible", "practical", "use",
                "f2p", "p2p", "expanded", "method", "route", "for", "with",
                "and", "the", "from", "into", "while", "when", "your",
                "account", "high", "low", "level", "fast", "active",
                "relaxed", "efficient"));
        assertEquals(expected, PolicyLists.normalizedSet(
                PolicyLists.DATA.universal_route_stop_words));
    }

    @Test
    public void skillNameAloneCannotTurnSlayerMagicIntoHighAlchemy()
    {
        RuneLiteSkillActionCatalog actions = new RuneLiteSkillActionCatalog()
        {
            @Override
            public List<ActionDef> actionsFor(Skill skill)
            {
                return Collections.singletonList(
                        new ActionDef(
                                Skill.MAGIC, "runelite:magic:high_alchemy",
                                "High Level Alchemy", 55, 65, "Magic",
                                Membership.P2P, -1));
            }
        };
        UniversalSkillActionGuidanceService service =
                new UniversalSkillActionGuidanceService(actions,
                        new UniversalActionRecipeResolver(),
                        new SkillingXpModifierService(),
                        TestFixtures.accountResourcePlanner());

        assertNull(service.build(data(), Skill.MAGIC, 80, 81,
                plan("magic_slayer", "Magic through Slayer",
                        "Use Magic on the live Slayer assignment."), true));
    }

    private static GameData data()
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
        for (Skill skill : Skill.values())
        {
            levels.put(skill, 80);
            xp.put(skill, Experience.getXpForLevel(80));
        }
        AccountSnapshot account = new AccountSnapshot("Coherence", 0L, 0, "Main", Membership.P2P, 1, 1920, 0L, levels, xp);
        return GameData.builder(account)
                .bank(new ItemsState(Collections.emptyList(), 1L))
                .build();
    }

    private static TrainingPlan plan(String id, String name,
            String instructions)
    {
        TrainingMethod method = TestFixtures.trainingMethod(
                id, Skill.MAGIC, 1, 99, name, instructions,
                10, 10, 10, AttentionLevel.MODERATE,
                10, 1, Collections.emptyList(),
                Confidence.VERIFIED);
        return new TrainingPlan(method, "test",
                Confidence.VERIFIED,
                Collections.emptyList());
    }
}
