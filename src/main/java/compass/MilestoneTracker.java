package compass;
import lombok.*;

import java.util.*;
import javax.inject.*;
import net.runelite.api.Skill;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class MilestoneTracker
{
    private final ProgressionObjectiveCatalog progressionObjectives;

    public MilestoneCompletion detectCompletion(
            TrackedMilestone tracked,
            AccountSnapshot account)
    {
        if (!valid(tracked) || account == null) return null;
        var skill = tracked.getSkill();
        var currentLevel = account.level(skill);
        if (currentLevel < tracked.targetLevel) return null;
        return new MilestoneCompletion(
                tracked.activityId, tracked.title, skill,
                tracked.getStartedAtLevel(), tracked.targetLevel
        );
    }

    public TrackedMilestone fromRecommendations(
            List<Recommendation> recommendations)
    {
        return fromRecommendations(recommendations, null);
    }

    public TrackedMilestone fromRecommendations(
            List<Recommendation> recommendations,
            CollectionLogSnapshot collectionLog)
    {
        if (recommendations == null || recommendations.isEmpty()) return null;
        var best = recommendations.get(0);
        var skill = skillFor(best);
        if (skill == null
                || best.currentLevel <= 0
                || best.targetLevel <= best.currentLevel
                || best.title == null || best.title.trim().isEmpty())
        {
            return null;
        }

        var plan = best.plan();
        boolean progressionProtected = plan != null && plan.method() != null
                && protect(plan.method(), collectionLog);

        return new TrackedMilestone(
                best.id, best.title, skill.name(),
                best.currentLevel, best.targetLevel,
                progressionProtected
        );
    }

    boolean protect(TrainingMethod method,
            CollectionLogSnapshot collectionLog)
    {
        ProgressionObjectiveDefinition objective = progressionObjectives == null
                ? null : progressionObjectives.forMethod(method.id);
        return objective == null ? method.progressionProtected
                : collectionLog == null
                        || !collectionLog.isObjectiveComplete(objective.id);
    }

    public boolean sameCheckpoint(TrackedMilestone first, TrackedMilestone second)
    {
        if (first == null || second == null) return first == second;
        if (!valid(first) || !valid(second)) return false;
        return Objects.equals(first.activityId, second.activityId)
                && first.targetLevel == second.targetLevel
                && first.progressionProtected == second.progressionProtected;
    }

    public static Skill skillFor(Recommendation recommendation)
    {
        if (recommendation == null || recommendation.id == null) return null;
        var prefix = "skill:";
        if (!recommendation.id.startsWith(prefix)) return null;
        String name = recommendation.id.substring(prefix.length())
                .toUpperCase(Locale.ROOT);
        try
        {
            return Skill.valueOf(name);
        }
        catch (IllegalArgumentException ex)
        {
            return null;
        }
    }

    private static boolean valid(TrackedMilestone value)
    {
        if (value == null) return false;
        var skill = value.getSkill();
        return skill != null && value.activityId != null
                && value.activityId.equalsIgnoreCase("skill:" + skill.name())
                && value.title != null && !value.title.trim().isEmpty()
                && value.startedAtLevel > 0
                && value.targetLevel > value.startedAtLevel;
    }
}
