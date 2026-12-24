package compass;

import com.google.gson.Gson;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import org.junit.Test;

import static org.junit.Assert.*;

public class AccountProfileStoreTest extends CatalogHostTest
{
    private final FakeProfileConfiguration config =
            new FakeProfileConfiguration();
    private final AccountProfileStore store =
            new AccountProfileStore(config, new Gson());

    @Test
    public void malformedStrategyFallsBackToCurrentDefaults()
    {
        PlayerStrategyProfile defaults = new PlayerStrategyProfile(
                StrategyMode.RELAXED, SessionIntent.AFK,
                QuestTolerance.LOW, GoalType.FIRE_CAPE,
                false, false, false);
        config.put(Text.get(1613), "{");

        assertSame(defaults, store.loadStrategy(defaults));
    }

    @Test
    public void malformedMilestoneFailsClosedToAbsent()
    {
        config.put("activeMilestone", "{");

        assertNull(store.loadMilestone());
    }

    @Test
    public void malformedRecommendationHistoryFailsClosedToEmpty()
    {
        RecommendationHistory history = new RecommendationHistory();
        history.add("old", "Old", RecommendationHistoryAction.LATER);
        config.put(Text.get(1614), "{");

        store.loadRecommendations(history);

        assertTrue(history.snapshot().isEmpty());
    }

    @Test
    public void validDocumentsStillRoundTrip()
    {
        PlayerStrategyProfile profile = new PlayerStrategyProfile(
                StrategyMode.EFFICIENT, SessionIntent.ONE_HOUR,
                QuestTolerance.HIGH, GoalType.MOONS_GRIND_READY,
                true, true, false);
        TrackedMilestone milestone = new TrackedMilestone(
                "activity", "Title", "ATTACK", 50, 60, true);
        RecommendationHistory history = new RecommendationHistory();
        history.add("activity", "Title", RecommendationHistoryAction.COMPLETED);

        store.saveStrategy(profile);
        store.saveMilestone(milestone);
        store.saveRecommendations(history);

        assertEquals(StrategyMode.EFFICIENT,
                store.loadStrategy(null).getStrategyMode());
        assertEquals(GoalType.MOONS_GRIND_READY,
                store.loadStrategy(null).getActiveGoal());
        assertEquals("activity", store.loadMilestone().getActivityId());
        RecommendationHistory restored = new RecommendationHistory();
        store.loadRecommendations(restored);
        assertEquals(1, restored.snapshot().size());
        assertEquals(RecommendationHistoryAction.COMPLETED,
                restored.snapshot().get(0).getAction());
    }

    @Test
    public void characterWritesFailClosedWithoutAnActiveProfile()
    {
        FakeProfileConfiguration inactive = new FakeProfileConfiguration(null);
        AccountProfileStore inactiveStore = new AccountProfileStore(
                inactive, new Gson());
        PreferenceProfile preferences = new PreferenceProfile();
        preferences.apply("skill:mining", FeedbackAction.DISLIKE);
        PlayerStrategyProfile profile = new PlayerStrategyProfile(
                StrategyMode.RELAXED, SessionIntent.AFK,
                QuestTolerance.LOW, GoalType.FIRE_CAPE,
                false, false, false);
        TrackedMilestone milestone = new TrackedMilestone(
                "activity", "Title", "ATTACK", 50, 60, true);
        RecommendationHistory history = new RecommendationHistory();
        history.add("activity", "Title", RecommendationHistoryAction.LATER);

        inactiveStore.savePreferences(preferences);
        inactiveStore.saveStrategy(profile);
        inactiveStore.saveMilestone(milestone);
        inactiveStore.saveRecommendations(history);
        inactiveStore.saveProgress(new ProgressHistory());
        inactiveStore.clearPreferences();

        assertEquals(0, inactive.setCount);
        assertEquals(0, inactive.unsetCount);
        assertTrue(inactive.values.isEmpty());
    }

    @Test
    public void activeProfileAcceptsEveryCharacterWriteAndClear()
    {
        PreferenceProfile preferences = new PreferenceProfile();
        PlayerStrategyProfile profile = new PlayerStrategyProfile(
                StrategyMode.RELAXED, SessionIntent.AFK,
                QuestTolerance.LOW, GoalType.FIRE_CAPE,
                false, false, false);
        TrackedMilestone milestone = new TrackedMilestone(
                "activity", "Title", "ATTACK", 50, 60, true);
        RecommendationHistory history = new RecommendationHistory();

        store.savePreferences(preferences);
        store.saveStrategy(profile);
        store.saveMilestone(milestone);
        store.saveRecommendations(history);
        store.saveProgress(new ProgressHistory());

        assertEquals(7, config.setCount);
        store.clearPreferences();
        assertEquals(3, config.unsetCount);
    }

    @Test
    public void characterWritesStayWithTheProfileThatStartedThem()
    {
        assertOwnedByStartingProfile(3, store -> store.savePreferences(
                new PreferenceProfile()));
        assertOwnedByStartingProfile(1, store -> store.saveStrategy(
                new PlayerStrategyProfile(StrategyMode.RELAXED,
                        SessionIntent.AFK, QuestTolerance.LOW,
                        GoalType.FIRE_CAPE, false, false, false)));
        assertOwnedByStartingProfile(1, store -> store.saveMilestone(
                new TrackedMilestone("activity", "Title", "ATTACK",
                        50, 60, true)));
        assertOwnedByStartingProfile(1, store -> store.saveRecommendations(
                new RecommendationHistory()));
        assertOwnedByStartingProfile(1, store -> store.saveProgress(
                new ProgressHistory()));
        assertOwnedByStartingProfile(3, AccountProfileStore::clearPreferences);
    }

    @Test
    public void characterReadsStayWithTheProfileThatStartedThem()
    {
        List<List<String>> owners = List.of(
                readOwners(store -> store.loadPreferences(
                        new PreferenceProfile())),
                readOwners(store -> store.loadStrategy(null)),
                readOwners(AccountProfileStore::loadMilestone),
                readOwners(store -> store.loadRecommendations(
                        new RecommendationHistory())),
                readOwners(AccountProfileStore::loadProgress));

        assertEquals(List.of(
                java.util.Collections.nCopies(3, "profile-a"),
                List.of("profile-a"),
                List.of("profile-a"),
                List.of("profile-a"),
                List.of("profile-a")), owners);
    }

    private static void assertOwnedByStartingProfile(int writeCount,
            Consumer<AccountProfileStore> action)
    {
        SwitchingProfileConfiguration config =
                new SwitchingProfileConfiguration();
        action.accept(new AccountProfileStore(config, new Gson()));
        assertEquals(java.util.Collections.nCopies(writeCount, "profile-a"),
                config.owners);
    }

    private static List<String> readOwners(
            Consumer<AccountProfileStore> action)
    {
        SwitchingProfileConfiguration config =
                new SwitchingProfileConfiguration();
        action.accept(new AccountProfileStore(config, new Gson()));
        return config.readOwners;
    }

    private static final class FakeProfileConfiguration
            implements AccountProfileStore.ProfileConfiguration
    {
        private final Map<String, String> values = new HashMap<>();
        private final String active;
        private int setCount;
        private int unsetCount;

        private FakeProfileConfiguration()
        {
            this("profile");
        }

        private FakeProfileConfiguration(String active)
        {
            this.active = active;
        }

        void put(String key, String value)
        {
            values.put(key, value);
        }

        public String activeProfileKey() { return active; }
        public String get(String profileKey, String group, String key)
        { return values.get(key); }
        public void set(String profileKey, String group, String key, String value)
        {
            setCount++;
            values.put(key, value);
        }
        public void unset(String profileKey, String group, String key)
        {
            unsetCount++;
            values.remove(key);
        }
    }

    private static final class SwitchingProfileConfiguration
            implements AccountProfileStore.ProfileConfiguration
    {
        private final List<String> owners = new ArrayList<>();
        private final List<String> readOwners = new ArrayList<>();
        private String active = "profile-a";
        private boolean switchOnRead = true;

        public String activeProfileKey()
        {
            String result = active;
            if (switchOnRead)
            {
                active = "profile-b";
                switchOnRead = false;
            }
            return result;
        }

        public String get(String profileKey, String group, String key)
        {
            readOwners.add(profileKey);
            return null;
        }
        public void set(String profileKey, String group, String key, String value)
        { owners.add(profileKey); }
        public void unset(String profileKey, String group, String key)
        { owners.add(profileKey); }
    }
}
