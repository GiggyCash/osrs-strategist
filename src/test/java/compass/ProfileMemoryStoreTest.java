package compass;

import com.google.gson.Gson;
import java.util.concurrent.atomic.AtomicReference;
import net.runelite.client.config.ConfigManager;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ProfileMemoryStoreTest extends CatalogHostTest
{
    @Test
    public void accessMemorySwitchesProfilesAndSuppressesDuplicateWrites()
    {
        ConfigManager config = mock(ConfigManager.class);
        AtomicReference<String> active = new AtomicReference<>("profile-a");
        when(config.getRSProfileKey()).thenAnswer(call -> active.get());
        when(config.getConfiguration(
                eq(AccountAccessMemoryStore.GROUP), anyString(),
                eq("accessMemory")))
                .thenAnswer(call -> "profile-a".equals(call.getArgument(1))
                        ? "{\"access:a\":123}" : "{\"access:b\":456}");
        AccountAccessMemoryStore store = new AccountAccessMemoryStore(
                config, new Gson());

        assertTrue(store.snapshot().hasObserved("access:a"));
        assertFalse(store.remember("access:a"));
        verify(config, never()).setRSProfileConfiguration(
                anyString(), anyString(), anyString());

        assertTrue(store.remember("access:new"));
        verify(config).setConfiguration(
                eq(AccountAccessMemoryStore.GROUP), eq("profile-a"),
                eq("accessMemory"),
                contains("access:new"));

        active.set("profile-b");
        assertFalse(store.snapshot().hasObserved("access:a"));
        assertTrue(store.snapshot().hasObserved("access:b"));
        store.clearCacheForAccountChange();
        assertTrue(store.snapshot().hasObserved("access:b"));
    }

    @Test
    public void farmingMemorySwitchesProfilesAndReplacesChangedState()
    {
        ConfigManager config = mock(ConfigManager.class);
        AtomicReference<String> active = new AtomicReference<>("profile-a");
        String key = Text.get(1705);
        when(config.getRSProfileKey()).thenAnswer(call -> active.get());
        when(config.getConfiguration(
                eq(FarmingRunStateStore.GROUP), anyString(), eq(key)))
                .thenAnswer(call -> "profile-a".equals(call.getArgument(1))
                        ? "{\"patch-a\":{\"state\":\"READY\","
                        + "\"observedAtMillis\":123}}"
                        : "{\"patch-b\":{\"state\":\"GROWING\","
                        + "\"observedAtMillis\":456}}");
        FarmingRunStateStore store = new FarmingRunStateStore(
                config, new Gson());

        assertEquals(PatchState.READY,
                store.snapshot().stateOf("patch-a").getState());
        assertFalse(store.remember("patch-a", PatchState.READY));
        assertTrue(store.remember("patch-a", PatchState.DISEASED));
        verify(config).setConfiguration(
                eq(FarmingRunStateStore.GROUP), eq("profile-a"), eq(key),
                contains("DISEASED"));

        active.set("profile-b");
        assertNull(store.snapshot().stateOf("patch-a"));
        assertEquals(PatchState.GROWING,
                store.snapshot().stateOf("patch-b").getState());
        store.clearCacheForAccountChange();
        assertEquals(PatchState.GROWING,
                store.snapshot().stateOf("patch-b").getState());
    }

    @Test
    public void accessMemoryRejectsObservationWithoutAnActiveProfile()
    {
        ConfigManager config = mock(ConfigManager.class);
        AccountAccessMemoryStore store = new AccountAccessMemoryStore(
                config, new Gson());

        assertFalse(store.remember("access:new"));
        verify(config, never()).setRSProfileConfiguration(
                anyString(), anyString(), anyString());
        verify(config, never()).setConfiguration(
                anyString(), anyString(), anyString(), anyString());
        assertFalse(store.snapshot().hasObserved("access:new"));
    }

    @Test
    public void farmingMemoryRejectsObservationWithoutAnActiveProfile()
    {
        ConfigManager config = mock(ConfigManager.class);
        FarmingRunStateStore store = new FarmingRunStateStore(
                config, new Gson());

        assertFalse(store.remember("patch-a", PatchState.READY));
        verify(config, never()).setRSProfileConfiguration(
                anyString(), anyString(), anyString());
        verify(config, never()).setConfiguration(
                anyString(), anyString(), anyString(), anyString());
        assertNull(store.snapshot().stateOf("patch-a"));
    }

    @Test
    public void accessMemoryWriteKeepsTheProfileThatWasSynchronized()
    {
        ConfigManager config = mock(ConfigManager.class);
        when(config.getRSProfileKey()).thenReturn("profile-a", "profile-b");
        AccountAccessMemoryStore store = new AccountAccessMemoryStore(
                config, new Gson());

        assertTrue(store.remember("access:new"));

        verify(config).setConfiguration(eq(AccountAccessMemoryStore.GROUP),
                eq("profile-a"), eq("accessMemory"), contains("access:new"));
    }

    @Test
    public void farmingMemoryWriteKeepsTheProfileThatWasSynchronized()
    {
        ConfigManager config = mock(ConfigManager.class);
        when(config.getRSProfileKey()).thenReturn("profile-a", "profile-b");
        String key = Text.get(1705);
        FarmingRunStateStore store = new FarmingRunStateStore(
                config, new Gson());

        assertTrue(store.remember("patch-a", PatchState.READY));

        verify(config).setConfiguration(eq(FarmingRunStateStore.GROUP),
                eq("profile-a"), eq(key), contains("READY"));
    }

    @Test
    public void accessMemoryReadKeepsTheProfileThatWasSynchronized()
    {
        ConfigManager config = mock(ConfigManager.class);
        AtomicReference<String> active = new AtomicReference<>("profile-a");
        when(config.getRSProfileKey()).thenAnswer(call -> active.get());
        when(config.getRSProfileConfiguration(
                AccountAccessMemoryStore.GROUP, "accessMemory"))
                .thenAnswer(call -> {
                    active.set("profile-b");
                    return "{\"access:b\":456}";
                });
        when(config.getConfiguration(AccountAccessMemoryStore.GROUP,
                "profile-a", "accessMemory")).thenAnswer(call -> {
                    active.set("profile-b");
                    return "{\"access:a\":123}";
                });
        AccountAccessMemoryStore store = new AccountAccessMemoryStore(
                config, new Gson());

        AccessMemorySnapshot snapshot = store.snapshot();

        assertTrue(snapshot.hasObserved("access:a"));
        assertFalse(snapshot.hasObserved("access:b"));
        verify(config).getConfiguration(AccountAccessMemoryStore.GROUP,
                "profile-a", "accessMemory");
    }

    @Test
    public void farmingMemoryReadKeepsTheProfileThatWasSynchronized()
    {
        ConfigManager config = mock(ConfigManager.class);
        AtomicReference<String> active = new AtomicReference<>("profile-a");
        String key = Text.get(1705);
        when(config.getRSProfileKey()).thenAnswer(call -> active.get());
        when(config.getRSProfileConfiguration(
                FarmingRunStateStore.GROUP, key)).thenAnswer(call -> {
                    active.set("profile-b");
                    return "{\"patch-b\":{\"state\":\"GROWING\","
                            + "\"observedAtMillis\":456}}";
                });
        when(config.getConfiguration(FarmingRunStateStore.GROUP,
                "profile-a", key)).thenAnswer(call -> {
                    active.set("profile-b");
                    return "{\"patch-a\":{\"state\":\"READY\","
                            + "\"observedAtMillis\":123}}";
                });
        FarmingRunStateStore store = new FarmingRunStateStore(
                config, new Gson());

        FarmingRunSnapshot snapshot = store.snapshot();

        assertEquals(PatchState.READY,
                snapshot.stateOf("patch-a").getState());
        assertNull(snapshot.stateOf("patch-b"));
        verify(config).getConfiguration(FarmingRunStateStore.GROUP,
                "profile-a", key);
    }
}
