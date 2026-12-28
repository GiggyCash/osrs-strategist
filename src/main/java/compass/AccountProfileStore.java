package compass;
import lombok.*;
import static java.util.Collections.*;

import static compass.Text.get;

import com.google.gson.Gson;
import java.util.*;
import javax.inject.*;
import net.runelite.client.config.ConfigManager;

/** Central RuneLite character-profile persistence boundary. */
@Singleton
@RequiredArgsConstructor
public class AccountProfileStore
{
    static final String GROUP = Text.get(1609);
    private static final String PREFERENCES = "preferences";
    private static final String COOLDOWNS = "cooldowns";
    private static final String ADJUSTMENTS = Text.get(1612);
    private static final String STRATEGY = Text.get(1613);
    private static final String MILESTONE = "activeMilestone";
    private static final String RECOMMENDATIONS = Text.get(1614);
    private static final String PROGRESS = Text.get(1615);

    interface ProfileConfiguration
    {
        String activeProfileKey();
        String get(String profileKey, String group, String key);
        void set(String profileKey, String group, String key, String value);
        void unset(String profileKey, String group, String key);
    }

    private final ProfileConfiguration configuration;
    private final Gson gson;

    @Inject
    public AccountProfileStore(ConfigManager configManager, Gson gson)
    {
        this(new RuneLiteProfileConfiguration(configManager), gson);
    }
    public String activeProfileKey() { return configuration.activeProfileKey(); }

    public void loadPreferences(PreferenceProfile profile)
    {
        profile.clear();
        var profileKey = activeProfileKey();
        if (profileKey == null) return;
        var preferences = ProfileJsonCodec.doubles(
                gson, get(profileKey, PREFERENCES));
        var cooldowns = ProfileJsonCodec.longs(
                gson, get(profileKey, COOLDOWNS));
        Map<String, TimedScoreAdjustment> adjustments =
                ProfileJsonCodec.timedAdjustments(
                        gson, get(profileKey, ADJUSTMENTS));
        profile.replaceAll(preferences == null ? emptyMap() : preferences);
        profile.replaceCooldowns(cooldowns == null ? emptyMap() : cooldowns);
        profile.replaceTimedAdjustments(adjustments == null
                ? emptyMap() : adjustments);
    }

    public void savePreferences(PreferenceProfile profile)
    {
        var profileKey = activeProfileKey();
        if (profileKey == null) return;
        set(profileKey, PREFERENCES, profile.snapshot());
        set(profileKey, COOLDOWNS, profile.cooldownSnapshot());
        set(profileKey, ADJUSTMENTS, profile.timedAdjustmentSnapshot());
    }

    public void clearPreferences()
    {
        var profileKey = activeProfileKey();
        if (profileKey == null) return;
        unset(profileKey, PREFERENCES);
        unset(profileKey, COOLDOWNS);
        unset(profileKey, ADJUSTMENTS);
    }

    public PlayerStrategyProfile loadStrategy(PlayerStrategyProfile defaults)
    {
        var stored = fromJson(STRATEGY, PlayerStrategyProfile.class);
        return stored == null ? defaults : stored.sanitizedForPublicProduct();
    }

    public void saveStrategy(PlayerStrategyProfile profile)
    {
        if (profile != null) set(STRATEGY, profile);
    }

    public TrackedMilestone loadMilestone()
    {
        return fromJson(MILESTONE, TrackedMilestone.class);
    }

    public void saveMilestone(TrackedMilestone milestone)
    {
        if (milestone == null) unset(MILESTONE);
        else set(MILESTONE, milestone);
    }

    public void loadRecommendations(RecommendationHistory history)
    {
        if (history == null) return;
        history.clear();
        RecommendationHistoryDocument stored = fromJson(
                RECOMMENDATIONS, RecommendationHistoryDocument.class);
        if (stored != null) history.replaceAll(stored.getEntries());
    }

    public void saveRecommendations(RecommendationHistory history)
    {
        if (history != null) set(RECOMMENDATIONS,
                new RecommendationHistoryDocument(history.snapshot()));
    }

    public ProgressHistory loadProgress()
    {
        return ProgressHistoryCodec.decode(gson, get(PROGRESS));
    }

    public void saveProgress(ProgressHistory history)
    {
        var profileKey = activeProfileKey();
        if (history != null && profileKey != null)
            configuration.set(profileKey, GROUP, PROGRESS,
                    ProgressHistoryCodec.encode(gson, history));
    }
    private String get(String key)
    {
        var profileKey = activeProfileKey();
        return profileKey == null ? null : get(profileKey, key);
    }
    private String get(String profileKey, String key)
    {
        var json = configuration.get(profileKey, GROUP, key);
        return json == null || json.trim().isEmpty() ? null : json;
    }

    private <T> T fromJson(String key, Class<T> type)
    {
        var json = get(key);
        if (json == null) return null;
        try
        {
            return gson.fromJson(json, type);
        }
        catch (RuntimeException ignored)
        {
            // One corrupt character-local value must not interrupt startup.
            return null;
        }
    }

    private void set(String key, Object value)
    {
        var profileKey = activeProfileKey();
        if (profileKey != null) set(profileKey, key, value);
    }

    private void set(String profileKey, String key, Object value)
    {
        configuration.set(profileKey, GROUP, key, gson.toJson(value));
    }

    private void unset(String key)
    {
        var profileKey = activeProfileKey();
        if (profileKey != null) unset(profileKey, key);
    }

    private void unset(String profileKey, String key)
    {
        configuration.unset(profileKey, GROUP, key);
    }

    @RequiredArgsConstructor(access = AccessLevel.PRIVATE)

    private static final class RuneLiteProfileConfiguration
            implements ProfileConfiguration
    {
        private final ConfigManager config;
        public String activeProfileKey() { return config.getRSProfileKey(); }
        public String get(String profileKey, String group, String key)
        { return config.getConfiguration(group, profileKey, key); }
        public void set(String profileKey, String group, String key, String value)
        { config.setConfiguration(group, profileKey, key, value); }
        public void unset(String profileKey, String group, String key)
        { config.unsetConfiguration(group, profileKey, key); }
    }
}
