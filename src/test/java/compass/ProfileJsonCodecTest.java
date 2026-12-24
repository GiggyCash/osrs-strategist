package compass;

import com.google.gson.Gson;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ProfileJsonCodecTest extends CatalogHostTest
{
    private final Gson gson = new Gson();

    @Test
    public void preservesExistingProfileJsonShapesWithoutTypeToken()
    {
        assertEquals(1.5, ProfileJsonCodec.doubles(gson,
                "{\"skill:mining\":1.5}").get("skill:mining"), 0.0);
        assertEquals(Long.valueOf(1234), ProfileJsonCodec.longs(gson,
                "{\"quest:test\":1234}").get("quest:test"));

        Map<String, TimedScoreAdjustment> timed =
                ProfileJsonCodec.timedAdjustments(gson,
                        "{\"semantic:skill:mining\":{"
                                + "\"scoreDelta\":-2.5,"
                                + "\"expiresAtMillis\":9000}}");
        assertEquals(-2.5, timed.get("semantic:skill:mining")
                .getScoreDelta(), 0.0);
        assertEquals(9000L, timed.get("semantic:skill:mining")
                .getExpiresAtMillis());

        Map<String, ObservedFarmingPatchState> farming =
                ProfileJsonCodec.farmingStates(gson,
                        "{\"falador-herb\":{"
                                + "\"state\":\"READY\","
                                + "\"observedAtMillis\":8000}}");
        assertEquals(PatchState.READY,
                farming.get("falador-herb").getState());
    }

    @Test
    public void malformedOrUnknownProfileEvidenceFailsClosed()
    {
        assertTrue(ProfileJsonCodec.doubles(gson, "not-json").isEmpty());
        assertTrue(ProfileJsonCodec.longs(gson, "[]").isEmpty());
        assertTrue(ProfileJsonCodec.timedAdjustments(gson,
                "{\"bad\":{\"scoreDelta\":\"x\"}}").isEmpty());
        Map<String, ObservedFarmingPatchState> farming =
                ProfileJsonCodec.farmingStates(gson,
                        "{\"unknown\":{"
                                + "\"state\":\"REMOVED_STATE\","
                                + "\"observedAtMillis\":1}}");
        assertFalse(farming.containsKey("unknown"));
    }

    @Test
    public void corruptEntriesDoNotAbortLaterValidProfileEvidence()
    {
        Map<String, Long> longs = ProfileJsonCodec.longs(gson,
                "{\"oversized\":1e999,\"fractional\":1.5,\"valid\":7}");
        assertEquals(Long.valueOf(7), longs.get("valid"));
        assertFalse(longs.containsKey("oversized"));
        assertFalse(longs.containsKey("fractional"));

        Map<String, TimedScoreAdjustment> timed =
                ProfileJsonCodec.timedAdjustments(gson,
                        "{\"bad\":{\"scoreDelta\":1,"
                                + "\"expiresAtMillis\":1e999},"
                                + "\"valid\":{\"scoreDelta\":-2,"
                                + "\"expiresAtMillis\":9000}}");
        assertEquals(-2.0, timed.get("valid").getScoreDelta(), 0.0);
        assertFalse(timed.containsKey("bad"));

        Map<String, ObservedFarmingPatchState> farming =
                ProfileJsonCodec.farmingStates(gson,
                        "{\"bad-state\":{\"state\":{},"
                                + "\"observedAtMillis\":1},"
                                + "\"bad-time\":{\"state\":\"READY\","
                                + "\"observedAtMillis\":1.5},"
                                + "\"valid\":{\"state\":\"READY\","
                                + "\"observedAtMillis\":8000}}");
        assertEquals(PatchState.READY, farming.get("valid").getState());
        assertFalse(farming.containsKey("bad-state"));
        assertFalse(farming.containsKey("bad-time"));
    }
}
