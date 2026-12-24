package compass;

import java.util.Collections;
import net.runelite.api.Skill;
import org.junit.Test;

import static org.junit.Assert.assertTrue;

public class ProgressionProtectedMilestoneTest extends CatalogHostTest
{
    @Test
    public void gracefulStyleMethodProtectsTrackedCheckpointFromVarietyRotation()
    {
        TrainingMethod method = TestFixtures.trainingMethod(
                "agility_rooftop", Skill.AGILITY, 1, 99,
                "Rooftops", "Keep earning marks.",
                10, 10, 10, AttentionLevel.ACTIVE, 20, 2,
                Collections.emptyList(), Confidence.VERIFIED,
                false, false, true);
        TrainingPlan plan = new TrainingPlan(
                method, "Graceful progression", Confidence.VERIFIED,
                Collections.emptyList());
        Recommendation recommendation = TestFixtures.recommendation(
                "skill:agility", "Train Agility to 60", "Graceful",
                50.0, plan, Confidence.VERIFIED, 59, 60, null);

        TrackedMilestone tracked = TestFixtures.milestoneTracker().fromRecommendations(
                Collections.singletonList(recommendation));
        assertTrue(tracked.isProgressionProtected());
    }
}
