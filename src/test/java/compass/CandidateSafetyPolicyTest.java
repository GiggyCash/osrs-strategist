package compass;

import java.util.EnumMap;
import java.util.Map;
import net.runelite.api.Skill;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CandidateSafetyPolicyTest extends CatalogHostTest
{
    private final CandidateSafetyPolicy policy = new CandidateSafetyPolicy();

    @Test
    public void protectedBuildsCannotReceiveUnprovenIrreversibleFamilies()
    {
        assertProtected(account(60, 60, 1, 60, 43, 60, 70, 40)); // 1 Defence
        assertProtected(account(1, 1, 60, 1, 43, 1, 70, 40)); // Defence pure
        assertProtected(account(1, 1, 1, 1, 1, 1, 10, 50)); // level 3 skiller
        assertProtected(account(1, 1, 1, 1, 20, 1, 10, 50)); // Prayer skiller
        assertProtected(account(1, 1, 1, 20, 20, 1, 10, 50)); // 10 HP
    }

    @Test
    public void harmlessWorkRemainsAvailableAndStandardMainIsUnrestricted()
    {
        StrategyContext skiller = context(account(1, 1, 1, 1, 1, 1, 10, 50));
        assertTrue(policy.isAllowed(recommendation("money:f2p-iron",
                Safety.skill(true, Skill.MINING)), skiller));
        assertTrue(policy.isAllowed(recommendation("detour:tempoross-planks",
                Safety.skill(false, Skill.FISHING)), skiller));

        StrategyContext main = context(account(70, 70, 70, 70, 70, 70, 70, 70));
        assertTrue(policy.isAllowed(recommendation("pvm:test"), main));
        assertTrue(policy.isAllowed(recommendation("combat-achievements:easy"), main));
    }

    @Test
    public void unknownAccountModeCannotReceiveUnprovenIrreversibleWork()
    {
        AccountSnapshot unknown = account(99,
                70, 70, 70, 70, 70, 70, 70, 70);

        assertFalse(policy.isAllowed(recommendation("pvm:test"),
                context(unknown)));
        assertTrue(policy.isAllowed(recommendation("safe:test",
                Safety.harmless(false)), context(unknown)));
    }

    @Test
    public void cappedBuildRejectsSkillTargetsBeyondItsLimit()
    {
        StrategyContext pure = context(account(
                60, 70, 12, 70, 43, 70, 70, 99));

        assertTrue(policy.isAllowed(recommendation("skill:defence",
                Safety.skill(false, Skill.DEFENCE), 12, 13), pure));
        assertFalse(policy.isAllowed(recommendation("skill:defence",
                Safety.skill(false, Skill.DEFENCE), 12, 40), pure));
    }

    private void assertProtected(AccountSnapshot account)
    {
        StrategyContext context = context(account);
        assertFalse(policy.isAllowed(recommendation("pvm:test"), context));
        assertFalse(policy.isAllowed(recommendation("combat-achievements:easy"), context));
        assertFalse(policy.isAllowed(recommendation("diary:test"), context));
        assertFalse(policy.isAllowed(recommendation("clue:test"), context));
        assertFalse(policy.isAllowed(recommendation("upgrade:test"), context));
        assertFalse(policy.isAllowed(recommendation("minigame:pest-control"), context));
        assertFalse(policy.isAllowed(recommendation("opportunity:tears-of-guthix"), context));
        assertTrue(policy.isAllowed(recommendation("opportunity:herb-run",
                Safety.skill(false, Skill.FARMING)), context));
    }

    private static Recommendation recommendation(String id)
    {
        return recommendation(id, Safety.unknown());
    }

    private static Recommendation recommendation(String id,
            Safety evidence)
    {
        return recommendation(id, evidence, 0, 0);
    }

    private static Recommendation recommendation(String id,
            Safety evidence, int currentLevel, int targetLevel)
    {
        return new Recommendation(id, id, "test", 10, null,
                Confidence.VERIFIED, currentLevel, targetLevel,
                new Guidance("Do it.", "Prepare.", "Safe area.", "Test."),
                evidence);
    }

    private static StrategyContext context(AccountSnapshot account)
    {
        return new StrategyContext(GameData.builder(account).build(),
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.MAX, false, false, false,
                new PreferenceProfile());
    }

    private static AccountSnapshot account(int attack, int strength, int defence,
            int ranged, int prayer, int magic, int hp, int nonCombat)
    {
        return account(0, attack, strength, defence, ranged, prayer, magic,
                hp, nonCombat);
    }

    private static AccountSnapshot account(int modeCode, int attack,
            int strength, int defence, int ranged, int prayer, int magic,
            int hp, int nonCombat)
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
        for (Skill skill : Skill.values()) { levels.put(skill, nonCombat); xp.put(skill, 0); }
        levels.put(Skill.ATTACK, attack); levels.put(Skill.STRENGTH, strength);
        levels.put(Skill.DEFENCE, defence); levels.put(Skill.RANGED, ranged);
        levels.put(Skill.PRAYER, prayer); levels.put(Skill.MAGIC, magic);
        levels.put(Skill.HITPOINTS, hp); levels.put(Skill.SLAYER, 1);
        return new AccountSnapshot("Safety", 0L, modeCode,
                AccountMode.fromTypeCode(modeCode).name(), Membership.P2P,
                1, 1000, 0L, levels, xp);
    }
}
