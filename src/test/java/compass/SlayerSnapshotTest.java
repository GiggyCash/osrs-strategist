package compass;

import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class SlayerSnapshotTest extends CatalogHostTest
{
    @Test
    public void malformedNumbersAndNullEvidenceNormalizeToUnknown()
    {
        SlayerSnapshot snapshot = snapshot(" ", -4, -9, -1, -2, -3, -4,
                null, null, null, null);

        assertEquals(0, snapshot.getRemaining());
        assertEquals(0, snapshot.getPoints());
        assertEquals(Integer.valueOf(0), snapshot.getTaskStreak());
        assertEquals(Integer.valueOf(0), snapshot.getQuestPoints());
        assertEquals(Integer.valueOf(0), snapshot.getBlockSlotCapacity());
        assertEquals(Integer.valueOf(0), snapshot.getOccupiedBlockSlots());
        assertEquals(Confidence.CHECK_NEEDED, snapshot.getConfidence());
        assertEquals(Capability.UNKNOWN,
                snapshot.getRewards().stateOf(SlayerReward.BIGGER_AND_BADDER));
        assertTrue(snapshot.getTaskOffers().isEmpty());
        assertNull(snapshot.isMortimerIntroduced());
        assertEquals(SlayerState.UNKNOWN, snapshot.getAssignmentState());
    }

    @Test
    public void taskOffersAreDefensivelyOwnedAndAssignmentPrecedenceIsExplicit()
    {
        List<SlayerTaskOffer> offers = new ArrayList<>(Collections.singletonList(
                new SlayerTaskOffer("Dust devils", "Slayer XP", 20, false)));
        SlayerSnapshot choice = snapshot(null, 0, 0, null, null, 2, 0,
                offers, false, Confidence.VERIFIED, null);
        offers.add(new SlayerTaskOffer("Hellhounds", "Quantity", 10, false));

        assertEquals(1, choice.getTaskOffers().size());
        assertEquals(SlayerState.CHOICE_PENDING, choice.getAssignmentState());
        assertThrows(UnsupportedOperationException.class,
                () -> choice.getTaskOffers().clear());
        assertEquals(SlayerState.ASSIGNED,
                snapshot("Dust devils", 30, 0, null, null, 2, 0,
                        choice.getTaskOffers(), true, Confidence.VERIFIED, null)
                        .getAssignmentState());
        assertEquals(SlayerState.NO_TASK,
                snapshot(null, 0, 0, null, null, 2, 0,
                        Collections.emptyList(), true, Confidence.VERIFIED, null)
                        .getAssignmentState());
        assertEquals(SlayerState.UNKNOWN, SlayerSnapshot.unknown().getAssignmentState());
    }

    @Test
    public void freeBlockSlotRequiresBothValuesAndStrictRemainingCapacity()
    {
        assertTrue(snapshot(null, 0, 0, null, null, 2, 1,
                null, null, null, null).hasKnownFreeBlockSlot());
        assertFalse(snapshot(null, 0, 0, null, null, 2, 2,
                null, null, null, null).hasKnownFreeBlockSlot());
        assertFalse(snapshot(null, 0, 0, null, null, null, 0,
                null, null, null, null).hasKnownFreeBlockSlot());
        assertFalse(snapshot(null, 0, 0, null, null, 2, null,
                null, null, null, null).hasKnownFreeBlockSlot());
    }

    @Test
    public void mortimerIntroductionRemainsTriStateEvidence()
    {
        assertNull(snapshot(null, 0, 0, null, null, null, null,
                null, null, null, null).isMortimerIntroduced());
        assertFalse(snapshot(null, 0, 0, null, null, null, null,
                null, false, null, null).isMortimerIntroduced());
        assertTrue(snapshot(null, 0, 0, null, null, null, null,
                null, true, null, null).isMortimerIntroduced());
    }

    private static SlayerSnapshot snapshot(String task, int remaining, int points,
            Integer streak, Integer questPoints, Integer capacity, Integer occupied,
            List<SlayerTaskOffer> offers, Boolean introduced, Confidence confidence,
            SlayerRewardSnapshot rewards)
    {
        return new SlayerSnapshot(task, remaining, "Master", null, points,
                streak, questPoints, capacity, occupied, rewards, offers,
                introduced, confidence);
    }
}
