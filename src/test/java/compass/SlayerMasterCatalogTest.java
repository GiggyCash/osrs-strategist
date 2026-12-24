package compass;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;

public class SlayerMasterCatalogTest extends CatalogHostTest
{
    @Test
    public void preservesSourceOrderNormalizedIdsAliasesAndImmutability()
    {
        SlayerMasterCatalog catalog = new SlayerMasterCatalog();
        SlayerMasterProfile turael = catalog.all().get(0);

        assertEquals(10, catalog.all().size());
        assertEquals("turael", turael.getId());
        assertSame(turael, catalog.byId("  TURAEL!!!  "));
        assertSame(turael, catalog.match(" Aya "));
        assertNull(catalog.byId(null));
        assertNull(catalog.match("unknown master"));
        assertThrows(UnsupportedOperationException.class, catalog.all()::clear);
    }
}
