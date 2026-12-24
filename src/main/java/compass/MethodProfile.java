package compass;
import lombok.*;

import java.util.*;


/**
 * Connects a curated Compass method to a deterministic RuneLite skill action.
 *
 * <p>The method catalog decides <em>which route</em> is strategically sensible.
 * This profile describes the repeatable unit inside that route so Compass can
 * convert exact XP remaining into laps, catches, logs, casts, furniture builds,
 * items processed, etc. Methods with variable XP per completion deliberately do
 * not get a profile until a trustworthy model exists.</p>
 */
@Getter
public final class MethodProfile
{
    public enum ProgressEstimateMode
    {
        /** Every successful action represented by the chosen row awards one XP value. */
        EXACT_ACTIONS,
        /** One repeated interaction can yield several differently valued outputs. */
        VARIABLE_OUTPUT_RANGE,
        /** Only XP remaining is safe to show. */
        XP_ONLY
    }

    public enum InputMode
    {
        NONE,
        ACTION_ITEM,
        SAPLING_FOR_TREE,
        FIXED
    }

    String methodId;
    List<String> actionTerms;
    String unitSingular;
    String unitPlural;
    double xpMultiplier;
    List<MethodInputRule> inputs;
    // Null keeps legacy rules; an empty list deliberately leaves the method unresolved.
    List<String> reviewedRecipes;
    String note;
    ProgressEstimateMode progressEstimateMode;

    boolean validDefinition()
    {
        return text(methodId) && text(unitSingular) && text(unitPlural)
                && Double.isFinite(xpMultiplier) && xpMultiplier > 0
                && progressEstimateMode != null && actionTerms != null
                && !actionTerms.isEmpty()
                && actionTerms.stream().allMatch(MethodProfile::text)
                && inputs != null
                && (reviewedRecipes == null || inputs.isEmpty());
    }

    private static boolean text(String value)
    {
        return value != null && !value.trim().isEmpty();
    }

    public String unit(int count)
    {
        return count == 1 ? unitSingular : unitPlural;
    }
}
