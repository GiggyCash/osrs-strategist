package compass;

import java.util.EnumMap;
import java.util.Map;
import net.runelite.api.Experience;
import net.runelite.api.Skill;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class SlayerRewardAdvisorTest extends CatalogHostTest
{
    private final SlayerRewardAdvisor advisor = new SlayerRewardAdvisor();

    @Test
    public void rewardPurchasePreservesTheSkipReserveInclusively()
    {
        SlayerReward reward = SlayerReward.BIGGER_AND_BADDER;
        Map<SlayerReward, Capability> states = states(Capability.VERIFIED);
        states.put(reward, Capability.BLOCKED);
        int threshold = reward.getPointCost() + SlayerPointEconomy.SKIP_COST;

        assertEquals(reward, advisor.recommend(context(AccountMode.MAIN),
                snapshot(threshold, states)).getReward());
        assertNull(advisor.recommend(context(AccountMode.MAIN),
                snapshot(threshold - 1, states)));
    }

    @Test
    public void accountModesUseOnlyTheirReviewedRewardConditions()
    {
        assertEquals(SlayerReward.MALEVOLENT_MASQUERADE,
                advisor.recommend(context(AccountMode.MAIN), snapshot(1000,
                        blocked(SlayerReward.MALEVOLENT_MASQUERADE)))
                        .getReward());
        assertEquals(SlayerReward.BROADER_FLETCHING,
                advisor.recommend(context(AccountMode.IRONMAN), snapshot(1000,
                        blocked(SlayerReward.BROADER_FLETCHING)))
                        .getReward());
        assertEquals(SlayerReward.TASK_STORAGE,
                advisor.recommend(context(AccountMode.ULTIMATE_IRONMAN),
                        snapshot(1000, blocked(SlayerReward.TASK_STORAGE)))
                        .getReward());

        Map<SlayerReward, Capability> ordered = blocked(
                SlayerReward.MALEVOLENT_MASQUERADE,
                SlayerReward.BROADER_FLETCHING);
        assertEquals(SlayerReward.MALEVOLENT_MASQUERADE,
                advisor.recommend(context(AccountMode.IRONMAN),
                        snapshot(1000, ordered)).getReward());
    }

    @Test
    public void verifiedAndUnknownOwnershipNeverCreateAPurchaseClaim()
    {
        assertNull(advisor.recommend(context(AccountMode.MAIN),
                snapshot(1000, states(Capability.VERIFIED))));
        assertNull(advisor.recommend(context(AccountMode.MAIN),
                snapshot(1000, new EnumMap<>(SlayerReward.class))));
    }

    private static Map<SlayerReward, Capability> blocked(
            SlayerReward... rewards)
    {
        Map<SlayerReward, Capability> states = states(Capability.VERIFIED);
        for (SlayerReward reward : rewards) states.put(reward, Capability.BLOCKED);
        return states;
    }

    private static Map<SlayerReward, Capability> states(Capability state)
    {
        Map<SlayerReward, Capability> states =
                new EnumMap<>(SlayerReward.class);
        for (SlayerReward reward : SlayerReward.values()) states.put(reward, state);
        return states;
    }

    private static SlayerSnapshot snapshot(int points,
            Map<SlayerReward, Capability> states)
    {
        return TestFixtures.slayerSnapshot(null, 0, null, null, points,
                null, null, null, null, new SlayerRewardSnapshot(states),
                Confidence.VERIFIED);
    }

    private static StrategyContext context(AccountMode mode)
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
        int total = 0;
        long totalXp = 0;
        for (Skill skill : Skill.values())
        {
            levels.put(skill, 99);
            int skillXp = Experience.getXpForLevel(99);
            xp.put(skill, skillXp);
            total += 99;
            totalXp += skillXp;
        }
        int typeCode = mode == AccountMode.MAIN ? 0
                : mode == AccountMode.IRONMAN ? 1 : 2;
        AccountSnapshot account = new AccountSnapshot("Reward test", 0L,
                typeCode, mode.displayName, Membership.P2P, 1, total,
                totalXp, levels, xp);
        return new StrategyContext(GameData.builder(account).build(),
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.AUTOMATIC, false, false,
                false, new PreferenceProfile());
    }
}
