package compass;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class SnapshotCollectionsTest extends CatalogHostTest
{
    @Test
    public void diarySnapshotDefensivelyCopiesNestedMaps()
    {
        Map<DiaryTier, Boolean> sourceRegion = new EnumMap<>(DiaryTier.class);
        sourceRegion.put(DiaryTier.EASY, true);
        Map<String, Map<DiaryTier, Boolean>> source = new HashMap<>();
        source.put("Varrock", sourceRegion);
        source.put("Lumbridge", null);

        DiarySnapshot snapshot = new DiarySnapshot(Collections.emptyMap(),
                Collections.emptyMap(), source, Collections.emptyMap());
        sourceRegion.put(DiaryTier.EASY, false);
        source.clear();

        assertEquals(Boolean.TRUE, snapshot.completedTiersByRegion
                .get("Varrock").get(DiaryTier.EASY));
        assertTrue(snapshot.completedTiersByRegion.get("Lumbridge").isEmpty());
        assertThrows(UnsupportedOperationException.class,
                () -> snapshot.completedTiersByRegion.clear());
        assertThrows(UnsupportedOperationException.class,
                () -> snapshot.completedTiersByRegion.get("Varrock")
                        .put(DiaryTier.MEDIUM, true));
        assertTrue(new DiarySnapshot(Collections.emptyMap(),
                Collections.emptyMap(), null, Collections.emptyMap())
                .completedTiersByRegion.isEmpty());
    }

    @Test
    public void storageSnapshotDefensivelyCopiesNestedLists()
    {
        List<ItemState> sourceItems = new ArrayList<>();
        sourceItems.add(new ItemState(561, "Nature rune", 2));
        Map<StorageKind, List<ItemState>> source =
                new EnumMap<>(StorageKind.class);
        source.put(StorageKind.RUNE_POUCH, sourceItems);
        source.put(StorageKind.DEATH_STORAGE, null);

        StorageSnapshot snapshot = new StorageSnapshot(
                Collections.emptyMap(), source);
        sourceItems.clear();
        source.clear();

        assertEquals(1, snapshot.contentsOf(StorageKind.RUNE_POUCH).size());
        assertTrue(snapshot.contentsOf(StorageKind.DEATH_STORAGE).isEmpty());
        assertThrows(UnsupportedOperationException.class,
                () -> snapshot.getObservedContents().clear());
        assertThrows(UnsupportedOperationException.class,
                () -> snapshot.contentsOf(StorageKind.RUNE_POUCH)
                        .add(new ItemState(554, "Fire rune", 1)));
        assertTrue(new StorageSnapshot(Collections.emptyMap(), null)
                .getObservedContents().isEmpty());
    }
}
