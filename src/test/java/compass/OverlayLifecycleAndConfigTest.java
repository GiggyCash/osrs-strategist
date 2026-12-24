package compass;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.runelite.client.config.ConfigItem;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class OverlayLifecycleAndConfigTest extends CatalogHostTest
{
    @Test
    public void allFourIndependentOverlayStatesAreSupported()
    {
        assertState(true, true);
        assertState(true, false);
        assertState(false, true);
        assertState(false, false);
    }

    @Test
    public void visibleDetailsSuppressDuplicateMethodOverlay()
    {
        OverlayDisplayState state = new OverlayDisplayState(true, true);
        assertTrue(state.showsMethodGuidance(false));
        assertFalse(state.showsMethodGuidance(true));
    }

    @Test
    public void lifecycleRegistrationAndRemovalAreIdempotent()
    {
        OverlayLifecycleGuard guard = new OverlayLifecycleGuard();
        assertTrue(guard.beginRegistration());
        assertFalse(guard.beginRegistration());
        assertTrue(guard.isRegistered());
        assertTrue(guard.beginRemoval());
        assertFalse(guard.beginRemoval());
        assertFalse(guard.isRegistered());
    }

    @Test
    public void planningChangesAreExactlyPersistedProfileChanges()
    {
        String[] profileKeys = {
                CompassConfigKeys.STRATEGY_MODE,
                CompassConfigKeys.SESSION_INTENT,
                CompassConfigKeys.ACTIVE_GOAL,
                CompassConfigKeys.QUEST_TOLERANCE,
                CompassConfigKeys.ALLOW_WILDERNESS,
                CompassConfigKeys.USE_GROUP_STORAGE,
                CompassConfigKeys.COLLECTIONIST};
        for (String key : profileKeys)
            assertTrue(key, CompassConfigKeys.changesPlanning(key));

        String[] excluded = {
                CompassConfigKeys.DETAILS_OVERLAY,
                CompassConfigKeys.METHOD_OVERLAY,
                CompassConfigKeys.SIDEBAR_TEXT_SIZE,
                CompassConfigKeys.FIRST_USE_COMPLETE,
                CompassConfigKeys.RESET_LEARNED_FEEDBACK,
                "birdhouseReminders", null};
        for (String key : excluded)
            assertFalse(String.valueOf(key),
                    CompassConfigKeys.changesPlanning(key));
    }

    @Test
    public void everyConfigKeyHasAnExplicitRoutingClassification()
    {
        Set<String> declared = new HashSet<>();
        for (var method : OsrsStrategistConfig.class.getMethods())
        {
            ConfigItem item = method.getAnnotation(ConfigItem.class);
            if (item != null) declared.add(item.keyName());
        }
        Set<String> expected = new HashSet<>(Arrays.asList(
                CompassConfigKeys.STRATEGY_MODE,
                CompassConfigKeys.SESSION_INTENT,
                CompassConfigKeys.ACTIVE_GOAL,
                CompassConfigKeys.QUEST_TOLERANCE,
                CompassConfigKeys.ALLOW_WILDERNESS,
                CompassConfigKeys.USE_GROUP_STORAGE,
                CompassConfigKeys.COLLECTIONIST,
                CompassConfigKeys.DETAILS_OVERLAY,
                CompassConfigKeys.METHOD_OVERLAY,
                CompassConfigKeys.SIDEBAR_TEXT_SIZE,
                CompassConfigKeys.FIRST_USE_COMPLETE,
                CompassConfigKeys.RESET_LEARNED_FEEDBACK));
        assertEquals(expected, declared);

        Set<String> overlays = new HashSet<>(Arrays.asList(
                CompassConfigKeys.DETAILS_OVERLAY,
                CompassConfigKeys.METHOD_OVERLAY));
        Set<String> firstUse = new HashSet<>(Arrays.asList(
                CompassConfigKeys.STRATEGY_MODE,
                CompassConfigKeys.SESSION_INTENT,
                CompassConfigKeys.ACTIVE_GOAL));
        for (String key : declared)
        {
            assertEquals(key, overlays.contains(key),
                    CompassConfigKeys.isOverlay(key));
            assertEquals(key, firstUse.contains(key),
                    CompassConfigKeys.acknowledgesFirstUse(key));
        }
        for (String invalid : Arrays.asList("unknown", "", null))
        {
            assertFalse(CompassConfigKeys.changesPlanning(invalid));
            assertFalse(CompassConfigKeys.isOverlay(invalid));
            assertFalse(CompassConfigKeys.acknowledgesFirstUse(invalid));
        }
    }

    private static void assertState(boolean details, boolean method)
    {
        OverlayDisplayState state = new OverlayDisplayState(details, method);
        if (details) assertTrue(state.showsDetails());
        else assertFalse(state.showsDetails());
        if (method) assertTrue(state.showsMethodGuidance());
        else assertFalse(state.showsMethodGuidance());
    }
}
