package compass;

import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

public class QuestPriorityCatalogTest extends CatalogHostTest
{
    @Test
    public void normalizesNamesAndExposesAnImmutableReviewedSnapshot()
    {
        QuestPriorityCatalog catalog = new QuestPriorityCatalog();
        QuestPriorityCatalog.QuestPriority priority = catalog.priorityFor(
                "  KING\u2019S RANSOM!!!  ");

        assertEquals("King's Ransom", priority.getName());
        assertEquals(13.0, priority.getScoreBonus(), 0.0);
        assertEquals("Unlocks the route to Chivalry and Piety",
                priority.getReason());
        assertNull(catalog.priorityFor(null));

        Map<String, QuestPriorityCatalog.QuestPriority> snapshot =
                catalog.snapshot();
        assertEquals(42, snapshot.size());
        assertEquals(priority, snapshot.get("king s ransom"));
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
    }
}
