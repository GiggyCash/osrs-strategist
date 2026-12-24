package compass;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.Skill;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class SkillingXpModifierServiceTest extends CatalogHostTest
{
    @Test
    public void onlyCompleteObservedSkillingOutfitsApplyTheFullSetBonus()
    {
        Object[][] outfits = {
                {Skill.FISHING, "Angler hat", "Angler top",
                        "Angler waders", "Angler boots"},
                {Skill.MINING, "Prospector helmet", "Prospector jacket",
                        "Prospector legs", "Prospector boots"},
                {Skill.WOODCUTTING, "Lumberjack hat", "Lumberjack top",
                        "Lumberjack legs", "Lumberjack boots"},
                {Skill.FARMING, "Farmer's strawhat", "Farmer's jacket",
                        "Farmer's boro trousers", "Farmer's boots"},
                {Skill.FIREMAKING, "Pyromancer hood", "Pyromancer garb",
                        "Pyromancer robe", "Pyromancer boots"},
                {Skill.CONSTRUCTION, "Carpenter's helmet", "Carpenter's shirt",
                        "Carpenter's trousers", "Carpenter's boots"}
        };
        SkillingXpModifierService service = new SkillingXpModifierService();

        for (Object[] outfit : outfits)
        {
            Skill skill = (Skill) outfit[0];
            List<ItemState> pieces = new ArrayList<>();
            for (int i = 1; i < outfit.length; i++)
                pieces.add(new ItemState(i, (String) outfit[i], 1));

            SkillingXpModifier complete = service.modifier(
                    data(pieces), skill, false);
            assertEquals(skill.name(), 1.025, complete.getMultiplier(), 0.0);
            assertNotNull(skill.name(), complete.getLabel());

            SkillingXpModifier partial = service.modifier(
                    data(pieces.subList(0, pieces.size() - 1)), skill, false);
            assertEquals(skill.name(), 1.0, partial.getMultiplier(), 0.0);
            assertNull(skill.name(), partial.getLabel());
        }
    }

    private static GameData data(List<ItemState> equipment)
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
        AccountSnapshot account = new AccountSnapshot(
                "Outfit Test", 0L, 0, "Main", Membership.P2P,
                1, 0, 0L, levels, xp);
        return GameData.builder(account)
                .equipment(new ItemsState(equipment))
                .build();
    }
}
