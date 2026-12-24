package compass;

import net.runelite.api.gameval.ItemID;
import org.junit.Test;

import static org.junit.Assert.*;

public class SkillSupplyCatalogTest extends CatalogHostTest
{
    @Test
    public void farmingRequirementsPreserveQuantitiesAndLevelOrder()
    {
        SkillSupplyCatalog catalog = new SkillSupplyCatalog();
        assertEquals(14, catalog.values.size());
        assertRequirement(catalog.rake(), "resource:rake", "Rake", 1,
                ItemID.RAKE);
        assertRequirement(catalog.dibber(), "resource:dibber", "Seed dibber",
                1, ItemID.DIBBER);
        assertRequirement(catalog.spade(), "resource:spade", "Spade", 1,
                ItemID.SPADE);
        assertRequirement(catalog.potatoSeeds(), "resource:potato_seeds",
                "Three potato seeds", 3, ItemID.POTATO_SEED);
        assertRequirement(catalog.watermelonSeeds(),
                "resource:watermelon_seeds", "Three watermelon seeds", 3,
                ItemID.WATERMELON_SEED);

        assertArrayEquals(new int[0], catalog.herbSeedsForLevel(8).getItemIds());
        assertArrayEquals(new int[]{ItemID.GUAM_SEED},
                catalog.herbSeedsForLevel(9).getItemIds());
        assertArrayEquals(new int[]{ItemID.GUAM_SEED, ItemID.MARRENTILL_SEED},
                catalog.herbSeedsForLevel(14).getItemIds());
        assertArrayEquals(new int[]{ItemID.GUAM_SEED, ItemID.MARRENTILL_SEED,
                ItemID.TARROMIN_SEED, ItemID.HARRALANDER_SEED,
                ItemID.RANARR_SEED, ItemID.TOADFLAX_SEED, ItemID.IRIT_SEED,
                ItemID.AVANTOE_SEED, ItemID.KWUARM_SEED,
                ItemID.SNAPDRAGON_SEED, ItemID.CADANTINE_SEED,
                ItemID.LANTADYME_SEED, ItemID.DWARF_WEED_SEED,
                ItemID.TORSTOL_SEED}, catalog.herbSeedsForLevel(85).getItemIds());
        assertArrayEquals(new int[0],
                catalog.treeSaplingsForLevel(14).getItemIds());
        assertArrayEquals(new int[]{ItemID.PLANTPOT_OAK_SAPLING},
                catalog.treeSaplingsForLevel(15).getItemIds());
        assertArrayEquals(new int[]{ItemID.PLANTPOT_OAK_SAPLING,
                ItemID.PLANTPOT_WILLOW_SAPLING,
                ItemID.PLANTPOT_MAPLE_SAPLING,
                ItemID.PLANTPOT_YEW_SAPLING,
                ItemID.PLANTPOT_MAGIC_TREE_SAPLING},
                catalog.treeSaplingsForLevel(75).getItemIds());
    }

    @Test
    public void runecraftRequirementsPreserveEverySupportedAltar()
    {
        SkillSupplyCatalog catalog = new SkillSupplyCatalog();
        assertRequirement(catalog.runeEssence(), "resource:runecraft_essence",
                "Rune or pure essence", 1, ItemID.BLANKRUNE,
                ItemID.BLANKRUNE_HIGH);
        assertAltar(catalog, "runecraft_f2p_air", "Air talisman or air tiara",
                ItemID.AIR_TALISMAN, ItemID.TIARA_AIR);
        assertAltar(catalog, "runecraft_f2p_mind", "Mind talisman or mind tiara",
                ItemID.MIND_TALISMAN, ItemID.TIARA_MIND);
        assertAltar(catalog, "runecraft_f2p_water",
                "Water talisman or water tiara", ItemID.WATER_TALISMAN,
                ItemID.TIARA_WATER);
        assertAltar(catalog, "runecraft_f2p_earth",
                "Earth talisman or earth tiara", ItemID.EARTH_TALISMAN,
                ItemID.TIARA_EARTH);
        assertAltar(catalog, "runecraft_f2p_fire", "Fire talisman or fire tiara",
                ItemID.FIRE_TALISMAN, ItemID.TIARA_FIRE);
        assertAltar(catalog, "runecraft_f2p_body", "Body talisman or body tiara",
                ItemID.BODY_TALISMAN, ItemID.TIARA_BODY);
        assertNull(catalog.altarEntryFor("runecraft_gotr"));
    }

    @Test
    public void catalogRejectsInvalidDefinitionsAndDuplicateKeys()
    {
        SkillSupplyCatalog.Definition invalid = BundledCatalogLoader.array(
                "/catalog-tests/skill-supplies-invalid.json",
                SkillSupplyCatalog.Definition[].class)[0];
        assertThrows(IllegalStateException.class, invalid::validate);
        assertThrows(IllegalStateException.class, () -> new IndexedCatalog<>(
                "/catalog-tests/skill-supplies-duplicate.json",
                SkillSupplyCatalog.Definition[].class,
                value -> value.key));
    }

    private static void assertAltar(SkillSupplyCatalog catalog,
            String methodId, String label, int talisman, int tiara)
    {
        assertRequirement(catalog.altarEntryFor(methodId),
                "resource:" + methodId.replace("f2p_", "") + "_entry",
                label, 1, talisman, tiara);
    }

    private static void assertRequirement(ResourceRequirement actual,
            String id, String label, int quantity, int... itemIds)
    {
        assertNotNull(actual);
        assertEquals(id, actual.getId());
        assertEquals(label, actual.getLabel());
        assertEquals(quantity, actual.getRequiredQuantity());
        assertArrayEquals(itemIds, actual.getItemIds());
    }
}
