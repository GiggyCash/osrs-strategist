package compass;

import java.util.HashSet;
import java.util.Set;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class SlayerTaskProfileCatalogTest extends CatalogHostTest
{
    @Test
    public void everyReviewedAliasRoundTripsWithoutCollisions()
    {
        SlayerTaskProfileCatalog catalog = new SlayerTaskProfileCatalog();
        Set<String> ids = new HashSet<>();
        Set<String> aliases = new HashSet<>();

        assertEquals(147, catalog.all().size());
        for (SlayerTaskProfile profile : catalog.all())
        {
            assertTrue(profile.getId(), ids.add(profile.getId()));
            for (String alias : profile.getAliases())
            {
                assertTrue(alias, aliases.add(Names.lower(alias)));
                assertSame(alias, profile, catalog.profileFor(alias));
            }
        }

        assertEquals("abyssal-demons",
                catalog.profileFor("Abyssal demons").getId());
        assertEquals("black-demons",
                catalog.profileFor("Black demons").getId());
        assertEquals("greater-demons",
                catalog.profileFor("Greater demons").getId());
        assertEquals("dust-devils",
                catalog.profileFor("Task: Dust devils").getId());
        assertNull(catalog.profileFor(null));
        assertNull(catalog.profileFor("not a reviewed assignment"));
        assertThrows(UnsupportedOperationException.class, catalog.all()::clear);
    }
}
