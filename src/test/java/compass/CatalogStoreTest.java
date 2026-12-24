package compass;

import java.util.*;
import org.junit.Test;

import static org.junit.Assert.*;

public class CatalogStoreTest extends CatalogHostTest
{
    private static final String VALUES = "/catalog-tests/catalog-store-values.json";

    @Test
    public void plainStorePreservesOrderAndReturnsImmutableViews()
    {
        CatalogStore<String> store = new CatalogStore<>(VALUES, String[].class);

        assertEquals(Arrays.asList("first", "second", "third"), store.all());
        assertEquals("second", store.find("second"::equals));
        assertNull(store.find("missing"::equals));
        assertEquals(Arrays.asList("first", "third"),
                store.filter(value -> value.contains("i") && !value.equals("second")));
        assertThrows(UnsupportedOperationException.class, store.all()::clear);
        assertThrows(UnsupportedOperationException.class,
                () -> store.filter(value -> true).add("fourth"));
    }

    @Test
    public void indexedStorePreservesOrderAndOwnsImmutableIndex()
    {
        IndexedCatalog<String> store = new IndexedCatalog<>(VALUES, String[].class,
                value -> value, value -> value.toUpperCase(Locale.ROOT));

        assertEquals(Arrays.asList("first", "second", "third"), store.values);
        assertEquals(Arrays.asList("FIRST", "SECOND", "THIRD"),
                new ArrayList<>(store.index.keySet()));
        assertEquals("second", store.indexed("SECOND"));
        assertNull(store.indexed(null));
        assertNull(store.indexed("missing"));
        assertThrows(UnsupportedOperationException.class,
                () -> store.index.put("FOURTH", "fourth"));
        assertThrows(UnsupportedOperationException.class, store.values::clear);
    }

    @Test
    public void indexedStoreRejectsInvalidAndCollidingKeys()
    {
        assertInvalid("/catalog-tests/catalog-store-blank.json", value -> value);
        assertInvalid(VALUES, value -> value.equals("second") ? " " : value);
        assertInvalid(VALUES, value -> value.equals("second") ? null : value);
        assertInvalid("/catalog-tests/catalog-store-duplicate.json", value -> value);
        assertInvalid("/catalog-tests/catalog-store-collision.json",
                value -> value.trim().toLowerCase(Locale.ROOT));
    }

    private static void assertInvalid(String resource,
            java.util.function.Function<String, String> normalize)
    {
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> new IndexedCatalog<>(resource, String[].class,
                        value -> value, normalize));
        assertEquals("Invalid or duplicate catalog key in " + resource,
                error.getMessage());
    }
}
