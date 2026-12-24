package compass;

import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;

public class QuestKnowledgeCatalogTest extends CatalogHostTest
{
    @Test
    public void preservesSourceOrderNormalizedLookupAndImmutableExposure()
    {
        QuestKnowledgeCatalog catalog = new QuestKnowledgeCatalog();
        Map<String, QuestDefinition> definitions = catalog.all();

        assertEquals(221, definitions.size());
        assertEquals("rune mysteries", definitions.keySet().iterator().next());

        QuestDefinition quest = catalog.definitionFor(
                "  KING\u2019S RANSOM!!!  ");
        assertEquals("King's Ransom", quest.getName());
        assertEquals("Talk to the Gossip outside Sinclair Mansion.",
                quest.getStartLocation());
        assertSame(quest, definitions.get("king s ransom"));
        assertNull(catalog.definitionFor(null));
        assertThrows(UnsupportedOperationException.class, definitions::clear);
    }
}
