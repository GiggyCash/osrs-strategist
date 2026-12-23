package compass;
import static java.util.Collections.*;

import static compass.Text.get;

import com.google.gson.*;
import java.util.*;

/** Explicit profile JSON decoding without plugin-side reflection or TypeToken. */
final class ProfileJsonCodec
{
    private ProfileJsonCodec() { }

    static Map<String, Double> doubles(Gson gson, String json)
    {
        var object = object(gson, json);
        if (object == null) return emptyMap();
        Map<String, Double> result = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : object.entrySet())
        {
            var value = finiteDouble(entry.getValue());
            if (value != null) result.put(entry.getKey(), value);
        }
        return result;
    }

    static Map<String, Long> longs(Gson gson, String json)
    {
        var object = object(gson, json);
        if (object == null) return emptyMap();
        Map<String, Long> result = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : object.entrySet())
        {
            var value = exactLong(entry.getValue());
            if (value != null) result.put(entry.getKey(), value);
        }
        return result;
    }

    static Map<String, TimedScoreAdjustment> timedAdjustments(
            Gson gson, String json)
    {
        var object = object(gson, json);
        if (object == null) return emptyMap();
        Map<String, TimedScoreAdjustment> result = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : object.entrySet())
        {
            var value = asObject(entry.getValue());
            if (value == null) continue;
            var score = finiteDouble(value.get("scoreDelta"));
            var expires = exactLong(value.get("expiresAtMillis"));
            if (score == null || expires == null) continue;
            result.put(entry.getKey(), new TimedScoreAdjustment(score,
                    expires));
        }
        return result;
    }

    static Map<String, ObservedFarmingPatchState> farmingStates(
            Gson gson, String json)
    {
        var object = object(gson, json);
        if (object == null) return emptyMap();
        Map<String, ObservedFarmingPatchState> result = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : object.entrySet())
        {
            var value = asObject(entry.getValue());
            if (value == null) continue;
            var stateName = string(value.get("state"));
            var observedAt = exactLong(value.get(get(1909)));
            if (stateName == null || observedAt == null) continue;
            try
            {
                PatchState state = PatchState.valueOf(stateName);
                if (state != PatchState.UNKNOWN)
                    result.put(entry.getKey(), new ObservedFarmingPatchState(
                            state, observedAt));
            }
            catch (IllegalArgumentException ignored)
            {
                // A removed or corrupt enum value is unknown, never evidence.
            }
        }
        return result;
    }

    private static JsonObject object(Gson gson, String json)
    {
        try
        {
            return gson == null || json == null ? null
                    : gson.fromJson(json, JsonObject.class);
        }
        catch (RuntimeException ignored)
        {
            return null;
        }
    }

    private static JsonObject asObject(JsonElement value)
    {
        return value != null && value.isJsonObject()
                ? value.getAsJsonObject() : null;
    }

    private static boolean number(JsonElement value)
    {
        return value != null && value.isJsonPrimitive()
                && value.getAsJsonPrimitive().isNumber();
    }

    private static Double finiteDouble(JsonElement value)
    {
        if (!number(value)) return null;
        var result = value.getAsDouble();
        return Double.isFinite(result) ? result : null;
    }

    private static Long exactLong(JsonElement value)
    {
        try
        {
            return number(value)
                    ? value.getAsBigDecimal().longValueExact() : null;
        }
        catch (ArithmeticException ignored)
        {
            return null;
        }
    }

    private static String string(JsonElement value)
    {
        return value != null && value.isJsonPrimitive()
                && value.getAsJsonPrimitive().isString()
                ? value.getAsString() : null;
    }
}
