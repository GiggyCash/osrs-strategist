package compass;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.Experience;
import net.runelite.api.Skill;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class AdaptiveActionSelectorTest extends CatalogHostTest
{
    private final AdaptiveActionSelector selector =
            TestFixtures.adaptiveActionSelector();
    private final MethodProfile profile =
            new MethodExecutionProfileCatalog().forMethod("fletching_bows");

    @Test
    public void ironPrefersSuppliedWillowsOverUnsuppliedYews()
    {
        AccountSnapshot account = account(1);
        GameData data = GameData.builder(account)
                .bank(new ItemsState(
                        Collections.singletonList(
                                new ItemState(1519, "Willow logs", 10000)),
                        1L))
                .inventory(new ItemsState(Collections.emptyList()))
                .build();

        ActionDef selected = selector.select(
                data,
                profile,
                actions(),
                70,
                Membership.P2P,
                Experience.getXpForLevel(70),
                Experience.getXpForLevel(80),
                1.0,
                true);

        assertEquals("Willow longbow (u)", selected.getName());
    }

    @Test
    public void mainStillPrefersHigherXpYewRouteWhenItCanBuyInputs()
    {
        AccountSnapshot account = account(0);
        GameData data = GameData.builder(account)
                .bank(new ItemsState(
                        Collections.singletonList(
                                new ItemState(1519, "Willow logs", 10000)),
                        1L))
                .inventory(new ItemsState(Collections.emptyList()))
                .build();

        ActionDef selected = selector.select(
                data,
                profile,
                actions(),
                70,
                Membership.P2P,
                Experience.getXpForLevel(70),
                Experience.getXpForLevel(80),
                1.0,
                true);

        assertEquals("Yew longbow (u)", selected.getName());
    }

    @Test
    public void enabledUnobservedGroupStorageCannotBiasAnIronAction()
    {
        GameData data = GameData.builder(account(4))
                .bank(new ItemsState(Collections.singletonList(
                        new ItemState(1519, "Willow logs", 10000)), 1L))
                .inventory(new ItemsState(Collections.emptyList()))
                .groupStorage(ItemsState.unknown())
                .build();

        ActionDef selected = selector.select(
                data, profile, actions(), 70, Membership.P2P,
                Experience.getXpForLevel(70),
                Experience.getXpForLevel(80), 1.0, true);

        assertEquals("Yew longbow (u)", selected.getName());
    }

    @Test
    public void f2pFiremakingProfileCannotSelectPyreOrInventedLogs()
    {
        MethodProfile firemaking = new MethodExecutionProfileCatalog()
                .forMethod("firemaking_f2p_logs");
        List<ActionDef> candidates = Arrays.asList(
                new ActionDef(Skill.FIREMAKING,
                        "runelite:firemaking:logs", "Logs", 1, 40,
                        null, Membership.F2P, 1511),
                new ActionDef(Skill.FIREMAKING,
                        "runelite:firemaking:oak_pyre_logs", "Oak pyre logs",
                        35, 500, null, Membership.P2P, 3440),
                new ActionDef(Skill.FIREMAKING,
                        "runelite:firemaking:future_logs", "Future logs",
                        1, 1000, null, Membership.P2P, -1));

        ActionDef selected = selector.select(
                GameData.builder(account(0)).build(), firemaking, candidates,
                99, Membership.P2P, 0, 10000, 1.0, false);

        assertEquals("Logs", selected.getName());
    }

    private static List<ActionDef> actions()
    {
        return Arrays.asList(
                new ActionDef(
                        Skill.FLETCHING,
                        "runelite:fletching:willow_longbow_u",
                        "Willow longbow (u)",
                        40,
                        41.5f,
                        null,
                        Membership.P2P,
                        -1),
                new ActionDef(
                        Skill.FLETCHING,
                        "runelite:fletching:yew_longbow_u",
                        "Yew longbow (u)",
                        65,
                        75.0f,
                        null,
                        Membership.P2P,
                        -1));
    }

    private static AccountSnapshot account(int typeCode)
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
        for (Skill skill : Skill.values())
        {
            levels.put(skill, 60);
            xp.put(skill, Experience.getXpForLevel(60));
        }
        levels.put(Skill.FLETCHING, 70);
        xp.put(Skill.FLETCHING, Experience.getXpForLevel(70));
        return new AccountSnapshot("Selector Test", 0L, typeCode, typeCode == 0 ? "Main" : "Ironman", Membership.P2P, 1, 1500, 0L, levels, xp);
    }
}
