package compass;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class ImportedQuestItemRequirementCatalogTest extends CatalogHostTest
{
    @Test
    public void freezesImportedExpressionsAndNormalizesQuestNames()
    {
        ImportedQuestItemRequirementCatalog catalog =
                new ImportedQuestItemRequirementCatalog();
        ImportedQuestItemRequirementCatalog.Result result = catalog.resultFor(
                "  KING\u2019S RANSOM!!!  ");

        assertNotNull(result);
        assertTrue(result.getUnresolved().isEmpty());
        ItemRule expression = result.getExpression();
        assertEquals(ItemRule.Kind.ALL_OF, expression.getKind());
        assertEquals(6, expression.getChildren().size());
        assertEquals("Granite", expression.getChildren().get(0)
                .getItemNames().get(0));
        assertThrows(UnsupportedOperationException.class,
                expression.getChildren()::clear);
        assertThrows(UnsupportedOperationException.class,
                result.getUnresolved()::clear);

        assertNull(catalog.resultFor(null));
        assertNull(catalog.resultFor("Lair of Tarn Razorlor").getExpression());
    }
}
