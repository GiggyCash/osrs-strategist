package compass;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class FarmingPatchStateDecoderTest extends CatalogHostTest
{
    private final FarmingPatchStateDecoder decoder = new FarmingPatchStateDecoder();

    @Test
    public void herbPatchTurnsCompleteWhenGrowing()
    {
        assertEquals(PatchState.EMPTY,
                decoder.decode(FarmingPatchKind.HERB, 0));
        assertEquals(PatchState.GROWING,
                decoder.decode(FarmingPatchKind.HERB, 4));
        assertEquals(PatchState.READY,
                decoder.decode(FarmingPatchKind.HERB, 8));
        assertEquals(PatchState.DISEASED,
                decoder.decode(FarmingPatchKind.HERB, 128));
        assertEquals(PatchState.DEAD,
                decoder.decode(FarmingPatchKind.HERB, 170));
    }

    @Test
    public void treePatchTracksPlantAndReplantCycle()
    {
        assertEquals(PatchState.EMPTY,
                decoder.decode(FarmingPatchKind.TREE, 0));
        assertEquals(PatchState.GROWING,
                decoder.decode(FarmingPatchKind.TREE, 8));
        assertEquals(PatchState.READY,
                decoder.decode(FarmingPatchKind.TREE, 13));
        assertEquals(PatchState.DISEASED,
                decoder.decode(FarmingPatchKind.TREE, 73));
        assertEquals(PatchState.DEAD,
                decoder.decode(FarmingPatchKind.TREE, 137));
    }

    @Test
    public void everyHerbVarbitValueMatchesTheReviewedStateTable()
    {
        for (int value = 0; value <= 255; value++)
            assertEquals("Herb varbit " + value, expectedHerb(value),
                    decoder.decode(FarmingPatchKind.HERB, value));
    }

    private static PatchState expectedHerb(int value)
    {
        if (between(value, 0, 3) || value == 67
                || between(value, 176, 191)
                || between(value, 204, 219)
                || between(value, 221, 255))
            return PatchState.EMPTY;
        if (between(value, 128, 169) || between(value, 173, 175)
                || between(value, 198, 200))
            return PatchState.DISEASED;
        if (between(value, 170, 172) || between(value, 201, 203))
            return PatchState.DEAD;
        if (inRanges(value,
                8,10, 15,17, 22,24, 29,31, 36,38, 43,45,
                50,52, 57,59, 64,66, 72,74, 79,81, 86,88,
                93,95, 100,102, 107,109, 196,197))
            return PatchState.READY;
        if (inRanges(value,
                4,7, 11,14, 18,21, 25,28, 32,35, 39,42,
                46,49, 53,56, 60,63, 68,71, 75,78, 82,85,
                89,92, 96,99, 103,106, 192,195))
            return PatchState.GROWING;
        return PatchState.UNKNOWN;
    }

    private static boolean inRanges(int value, int... endpoints)
    {
        for (int index = 0; index < endpoints.length; index += 2)
            if (between(value, endpoints[index], endpoints[index + 1]))
                return true;
        return false;
    }

    private static boolean between(int value, int minimum, int maximum)
    {
        return value >= minimum && value <= maximum;
    }
}
