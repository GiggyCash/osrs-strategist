package compass;

import java.util.Arrays;
import java.util.List;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class StrategyEngineActionabilityTest extends CatalogHostTest
{
    @Test
    public void highScoreNeedsInfoCannotBeatReadyActionAndEmptyPlaceholderIsHidden()
    {
        Recommendation ready = TestFixtures.recommendation(
                "skill:defence",
                "Train Defence to 80",
                "Protected build progression",
                40.0,
                null,
                Confidence.VERIFIED,
                75,
                80,
                new Guidance(
                        "Train Defence using a legal defensive style.",
                        "Use your current best legal gear.",
                        "Safe combat target",
                        "Preserve restricted combat stats."));
        Recommendation unresolved = TestFixtures.recommendation(
                "quest:pandemonium",
                "Quest: Pandemonium",
                "Unknown requirements",
                500.0,
                null,
                Confidence.CHECK_NEEDED,
                0,
                0,
                null);

        StrategyEngine engine = TestFixtures.strategyEngine(
                null,
                null,
                null,
                null,
                new ActionabilityPolicy());
        List<Recommendation> queue = engine.buildPlayerQueue(
                Arrays.asList(unresolved, ready), null);

        assertEquals(1, queue.size());
        assertEquals("skill:defence", queue.get(0).getId());
    }

    @Test
    public void unresolvedPriceCheckIsHiddenFromOtherGoodOptions()
    {
        Recommendation ready = TestFixtures.recommendation(
                "skill:defence", "Train Defence to 80", "Ready", 40.0,
                null, Confidence.VERIFIED, 75, 80,
                new Guidance(
                        "Train Defence.", "Use legal gear.", "Safe target.", "Safe."));
        Recommendation unresolved = TestFixtures.recommendation(
                "upgrade:whip", "Get an Abyssal whip", "Needs live price", 500.0,
                null, Confidence.CHECK_NEEDED, 0, 0,
                new Guidance(
                        "Buy the whip after live price and affordability are verified.",
                        "Live price/cash check is still required.",
                        "Grand Exchange.",
                        "This remains secondary until verified."));

        StrategyEngine engine = TestFixtures.strategyEngine(
                null, null, null, null,
                new ActionabilityPolicy());
        List<Recommendation> queue = engine.buildPlayerQueue(
                Arrays.asList(unresolved, ready), null);

        assertEquals(1, queue.size());
        assertEquals("skill:defence", queue.get(0).getId());
    }

    @Test
    public void noReadyActionProducesNoPrimaryRecommendation()
    {
        Recommendation unresolved = TestFixtures.recommendation(
                "quest:test",
                "Quest: Test",
                "Unknown requirements",
                500.0,
                null,
                Confidence.CHECK_NEEDED,
                0,
                0,
                null);
        StrategyEngine engine = TestFixtures.strategyEngine(
                null,
                null,
                null,
                null,
                new ActionabilityPolicy());

        assertEquals(0, engine.buildPlayerQueue(
                java.util.Collections.singletonList(unresolved), null).size());
    }
}
