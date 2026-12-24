package compass;

import net.runelite.api.Quest;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class QuestRequirementCensusTest extends CatalogHostTest
{
    @Test
    public void everyCurrentQuestIsAuditedWithoutSilentParserFailure()
    {
        QuestRequirementCensus census = new QuestRequirementCensus();
        assertEquals(Quest.values().length, census.getTotalQuests());
        assertEquals(0, census.getParseFailures());
        assertEquals(0, census.getSourceMissingFields());
        assertEquals(0, census.getUnsupportedExpressions());
        assertEquals(0, census.getRawOnly());
        assertEquals(195, census.getQuestsWithItemRequirements());
        assertEquals(92, census.getFullyExecutable());
        assertEquals(129, census.getPartiallyExecutable());
        assertEquals(344, census.getExplicitCheckExpressions());
        for (QuestRequirementCensus.Unresolved entry : census.getUnresolved())
        {
            assertFalse(entry.getQuest().trim().isEmpty());
            assertFalse(entry.getField().trim().isEmpty());
            assertFalse(entry.getReason().trim().isEmpty());
        }
    }
}
