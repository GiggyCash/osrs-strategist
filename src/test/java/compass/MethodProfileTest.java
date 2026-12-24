package compass;

import java.util.*;
import org.junit.Test;

import static org.junit.Assert.*;

public class MethodProfileTest extends CatalogHostTest
{
    @Test
    public void blankActionTermsCannotMatchEveryAction()
    {
        ActionDef action = new ActionDef(null, "test:logs", "Logs", 1, 25,
                "Woodcutting", Membership.F2P);

        assertFalse(AdaptiveActionSelector.matches(action, null));
        assertFalse(AdaptiveActionSelector.matches(action, Collections.emptyList()));
        assertFalse(AdaptiveActionSelector.matches(action,
                Collections.singletonList(null)));
        assertFalse(AdaptiveActionSelector.matches(action,
                Collections.singletonList(" ")));
    }

    @Test
    public void bundledProfileListsAreImmutableAndUnitsUseExactSingularBoundary()
    {
        MethodExecutionProfileCatalog catalog = new MethodExecutionProfileCatalog();
        MethodProfile profile = catalog.forMethod("fletching_darts");

        assertEquals(profile.getUnitSingular(), profile.unit(1));
        assertEquals(profile.getUnitPlural(), profile.unit(0));
        assertEquals(profile.getUnitPlural(), profile.unit(2));
        assertEquals(profile.getUnitPlural(), profile.unit(-1));
        assertThrows(UnsupportedOperationException.class,
                () -> profile.getActionTerms().clear());
        assertThrows(UnsupportedOperationException.class,
                () -> profile.getInputs().clear());
        assertThrows(UnsupportedOperationException.class,
                () -> profile.getReviewedRecipes().clear());
    }

    @Test
    public void definitionValidityRejectsUnsafeExecutionShapes()
    {
        MethodProfile profile = validProfile();
        assertTrue(profile.validDefinition());

        profile.actionTerms = Collections.singletonList(" ");
        assertFalse(profile.validDefinition());
        profile = validProfile();
        profile.xpMultiplier = Double.NaN;
        assertFalse(profile.validDefinition());
        profile = validProfile();
        profile.progressEstimateMode = null;
        assertFalse(profile.validDefinition());
        profile = validProfile();
        profile.unitPlural = " ";
        assertFalse(profile.validDefinition());
        profile = validProfile();
        profile.reviewedRecipes = Collections.emptyList();
        profile.inputs = Collections.singletonList(
                new MethodInputRule(MethodProfile.InputMode.NONE, null, 0));
        assertFalse(profile.validDefinition());
    }

    private static MethodProfile validProfile()
    {
        MethodProfile profile = new MethodProfile();
        profile.methodId = "test_method";
        profile.actionTerms = Collections.singletonList("logs");
        profile.unitSingular = "log";
        profile.unitPlural = "logs";
        profile.xpMultiplier = 1;
        profile.inputs = Collections.emptyList();
        profile.progressEstimateMode = MethodProfile.ProgressEstimateMode.EXACT_ACTIONS;
        return profile;
    }
}
