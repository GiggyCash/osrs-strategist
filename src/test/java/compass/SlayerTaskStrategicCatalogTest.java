package compass;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class SlayerTaskStrategicCatalogTest extends CatalogHostTest
{
    @Test
    public void injectedAndDefaultCatalogsPreserveEveryMechanicsLinkAndRisk()
    {
        SlayerTaskProfileCatalog mechanics = new SlayerTaskProfileCatalog();
        SlayerTaskStrategicCatalog injected =
                new SlayerTaskStrategicCatalog(mechanics);
        SlayerTaskStrategicCatalog defaults = new SlayerTaskStrategicCatalog();

        assertEquals(147, injected.size());
        assertEquals(injected.size(), defaults.size());
        for (SlayerTaskProfile profile : mechanics.all())
            assertNotNull(profile.getId(), injected.profileFor(
                    profile.getAliases().get(0)));

        assertEquals("hobgoblins", injected.profileFor("Hobgoblins")
                .getTaskProfileId());
        Set<String> expectedIntrinsic = new HashSet<>(Arrays.asList(
                "black-knights", "dark-warriors", "earth-warriors", "ents",
                "green-dragons", "lava-dragons", "magic-axes", "mammoths",
                "revenants", "rogues"));
        Set<String> actualIntrinsic = new HashSet<>();
        for (SlayerTaskProfile profile : mechanics.all())
            if (profile.isIntrinsicWilderness())
            {
                actualIntrinsic.add(profile.getId());
                assertTrue(profile.getId(), injected.isWildernessBound(
                        profile.getAliases().get(0)));
            }
        assertEquals(expectedIntrinsic, actualIntrinsic);
        assertTrue(injected.isWildernessBound("Revenants"));
        assertTrue(injected.isWildernessBound("Callisto"));
        assertFalse(injected.isWildernessBound("Dust devils"));
        assertFalse(injected.isWildernessBound("unknown assignment"));
        assertNull(injected.profileFor(null));
        assertThrows(UnsupportedOperationException.class, injected.all()::clear);
    }
}
