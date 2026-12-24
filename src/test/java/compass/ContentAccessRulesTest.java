package compass;

import java.util.*;
import net.runelite.api.Skill;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ContentAccessRulesTest extends CatalogHostTest
{
    @Test
    public void f2pAllowsCoreFreeSkillsAndBlocksMembersSkills()
    {
        assertTrue(ContentAccessRules.isSkillAvailable(
                Skill.MINING,
                Membership.F2P
        ));
        assertTrue(ContentAccessRules.isSkillAvailable(
                Skill.RUNECRAFT,
                Membership.F2P
        ));

        assertFalse(ContentAccessRules.isSkillAvailable(
                Skill.FARMING,
                Membership.F2P
        ));
        assertFalse(ContentAccessRules.isSkillAvailable(
                Skill.HERBLORE,
                Membership.F2P
        ));
        assertFalse(ContentAccessRules.isSkillAvailable(
                Skill.SAILING,
                Membership.F2P
        ));
    }

    @Test
    public void p2pAllowsMembersSkills()
    {
        assertTrue(ContentAccessRules.isSkillAvailable(
                Skill.FARMING,
                Membership.P2P
        ));
        assertTrue(ContentAccessRules.isSkillAvailable(
                Skill.SAILING,
                Membership.P2P
        ));
    }

    @Test
    public void f2pBlocksMembersActivityInsideFreeSkill()
    {
        TrainingMethod motherlode = new TrainingMethodCatalog()
                .legacyFor(Skill.MINING).stream()
                .filter(method -> "mining_mlm".equals(method.id))
                .findFirst().orElseThrow(AssertionError::new);
        TrainingMethod normalOre = method(
                "mining_ore",
                Skill.MINING,
                false
        );

        assertFalse(ContentAccessRules.isMethodAvailable(
                motherlode,
                Membership.F2P
        ));
        assertFalse(ContentAccessRules.isMethodAvailable(
                motherlode,
                Membership.UNKNOWN
        ));
        assertTrue(ContentAccessRules.isMethodAvailable(
                normalOre,
                Membership.F2P
        ));
        assertTrue(ContentAccessRules.isMethodAvailable(
                motherlode,
                Membership.P2P
        ));
    }

    @Test
    public void migratedMembersActivitiesHaveCompleteCatalogFlags()
    {
        Set<String> expected = Set.of(
                "runecraft_gotr", "mining_mlm", "smithing_foundry",
                "smithing_giants_foundry", "fishing_tempoross",
                "firemaking_wintertodt", "construction_homes",
                "construction_mahogany_homes", "herblore_mixology",
                "farming_tithe", "hunter_rumours", "hunter_herbiboar",
                "woodcutting_forestry", "thieving_pyramid",
                "thieving_varlamore");
        Set<String> found = new HashSet<>();
        TrainingMethodCatalog catalog = new TrainingMethodCatalog();
        for (Skill skill : Skill.values())
        {
            List<TrainingMethod> values = new ArrayList<>(
                    catalog.legacyFor(skill));
            catalog.curatedFor(skill).forEach(
                    value -> values.add(value.method()));
            catalog.f2pFor(skill).forEach(
                    value -> values.add(value.method()));
            for (TrainingMethod method : values)
                if (expected.contains(method.id))
                {
                    assertTrue(method.id, method.membersOnly);
                    found.add(method.id);
                }
        }
        assertEquals(expected, found);
    }

    @Test
    public void explicitMembersOnlyFlagIsFutureProof()
    {
        TrainingMethod futureMembersMethod = method(
                "future_members_method",
                Skill.MINING,
                true
        );

        assertFalse(ContentAccessRules.isMethodAvailable(
                futureMembersMethod,
                Membership.F2P
        ));
        assertTrue(ContentAccessRules.isMethodAvailable(
                futureMembersMethod,
                Membership.P2P
        ));
    }

    private static TrainingMethod method(
            String id,
            Skill skill,
            boolean membersOnly)
    {
        return TestFixtures.trainingMethod(
                id,
                skill,
                1,
                99,
                id,
                "test",
                1,
                1,
                1,
                AttentionLevel.MODERATE,
                10,
                1,
                Collections.emptyList(),
                Confidence.VERIFIED,
                membersOnly, false, false
        );
    }
}
