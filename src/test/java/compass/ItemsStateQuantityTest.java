package compass;

import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class ItemsStateQuantityTest extends CatalogHostTest
{
    @Test
    public void repeatedRequestedIdsCannotReuseTheSameStack()
    {
        ItemsState items = new ItemsState(Arrays.asList(new ItemState(1, "Input", 3),
                new ItemState(2, "Other", 4)));
        assertEquals(3, items.quantityOf(1, 1));
        assertEquals(7, items.quantityOf(1, 2, 1));
        assertEquals(0, items.quantityOf((int[]) null));
    }

    @Test
    public void allQuantityQueriesClampOverflowAndIgnoreInvalidStacks()
    {
        ItemsState items = new ItemsState(Arrays.asList(null, new ItemState(1, "Input", -1),
                new ItemState(1, "Input", Integer.MAX_VALUE), new ItemState(1, "INPUT", 10)));
        assertEquals(Integer.MAX_VALUE, items.quantityOf(1));
        assertEquals(Integer.MAX_VALUE, items.quantityOf(1, 1));
        assertEquals(Integer.MAX_VALUE, items.quantityNamed("input", "INPUT"));
        assertEquals(Integer.MAX_VALUE, items.quantityWhere(name -> name.equals("input")));
        assertEquals(0, items.quantityWhere(null));
        assertEquals(0, new ItemsState(Collections.singletonList(new ItemState(1, "Input", -10))).quantityOf(1));
    }

    @Test
    public void overflowingObservedOwnershipCannotBecomePreparationShortfall()
    {
        GameData data = MethodIntelligenceTest.data(1, -1, Arrays.asList(
                new ItemState(1511, "Logs", Integer.MAX_VALUE), new ItemState(1511, "Logs", 1)),
                Collections.emptyList());
        MethodPreparation preparation = new MethodPreparationService(null).evaluate(data,
                Collections.singletonList(new MethodInput("Logs", 1511, 10)),
                false, true, false, Collections.emptySet());
        assertEquals(MethodPreparation.State.READY, preparation.state);
        assertEquals(1, preparation.steps.size());
        assertEquals(MethodPreparation.Kind.CARRIED, preparation.steps.get(0).kind);
        assertEquals(10, preparation.steps.get(0).input.quantity);
    }

    @Test
    public void nameQueriesExcludeNotedStacksFromUsableInventory()
    {
        ItemsState items = new ItemsState(Collections.singletonList(
                new ItemState(1520, "Willow logs", 100, -1, true)));

        assertEquals(0, items.quantityNamed("Willow logs"));
        assertEquals(0, items.quantityWhere(name -> name.endsWith(" logs")));
        assertEquals(100, items.quantityOf(1520));
    }

    @Test
    public void storageQuantitiesClampOverflowAndIgnoreInvalidStacks()
    {
        Map<StorageKind, Capability> states = new EnumMap<>(StorageKind.class);
        states.put(StorageKind.RUNE_POUCH, Capability.VERIFIED);
        Map<StorageKind, List<ItemState>> contents = new EnumMap<>(StorageKind.class);
        contents.put(StorageKind.RUNE_POUCH, Arrays.asList(null,
                new ItemState(561, "Nature rune", -10),
                new ItemState(561, "Nature rune", Integer.MAX_VALUE),
                new ItemState(561, "Nature rune", 10)));
        StorageSnapshot storage = new StorageSnapshot(states, contents);

        assertEquals(Integer.MAX_VALUE,
                storage.quantityOf(StorageKind.RUNE_POUCH, 561));
        assertEquals(0, storage.quantityOf(StorageKind.RUNE_POUCH, 554));
        assertEquals(0, storage.quantityOf(StorageKind.DEATH_STORAGE, 561));
    }

    @Test
    public void deathStoragePresenceUsesOnlyObservedDangerousContents()
    {
        for (StorageKind kind : Arrays.asList(StorageKind.DEATH_STORAGE,
                StorageKind.HESPORI_ITEM_RETRIEVAL,
                StorageKind.ZULRAH_ITEM_RETRIEVAL,
                StorageKind.VOLCANIC_MINE_ITEM_RETRIEVAL))
        {
            Map<StorageKind, List<ItemState>> contents = new EnumMap<>(StorageKind.class);
            contents.put(kind, Collections.singletonList(
                    new ItemState(1, "Stored item", 1)));
            assertTrue(kind.name(), new StorageSnapshot(
                    Collections.emptyMap(), contents).hasDeathStorageItems());
        }

        Map<StorageKind, List<ItemState>> unrelated = new EnumMap<>(StorageKind.class);
        unrelated.put(StorageKind.DEATHPILE,
                Collections.singletonList(new ItemState(1, "Deathpile item", 1)));
        unrelated.put(StorageKind.RUNE_POUCH,
                Collections.singletonList(new ItemState(561, "Nature rune", 1)));
        assertFalse(new StorageSnapshot(Collections.emptyMap(), unrelated)
                .hasDeathStorageItems());
    }
}
