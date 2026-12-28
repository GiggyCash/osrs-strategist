package compass;

import java.awt.Dimension;
import java.util.Collections;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Layout, wrapping, and refresh regressions for the compact sidebar. */
public class SidebarLayoutRefreshTest extends CatalogHostTest
{
    @Test
    public void progressPlanTextWrapsInsideSidebarBudget()
    {
        ProgressViewPanel panel = new ProgressViewPanel();
        StrategicPlan plan = new StrategicPlan(GoalType.QUEST_CAPE, account(),
                java.util.Arrays.asList(
                        step("Train Cooking with a very long reviewed method name that must wrap"),
                        step("Complete Recipe for Disaster and keep every supply listed"),
                        step("Quest cape")), 0, 1L);
        panel.setPlan(plan);
        panel.setSize(225, 640);
        panel.doLayout();

        assertTrue(panel.planPath.getPreferredSize().width <= 175);
        assertTrue(panel.planPath.getPreferredSize().height
                >= panel.planPath.getLineCount()
                * panel.planPath.getFontMetrics(panel.planPath.getFont()).getHeight());
        SidebarAccessibility.apply(panel, SidebarTextSize.EXTRA_LARGE);
        assertTrue(panel.planPath.getPreferredSize().width <= 175);
        assertTrue(panel.planPath.getPreferredSize().height > 20);
    }

    @Test
    public void extraLargeFeedbackControlsAreNotClippedByAFixedGrid()
    {
        OsrsStrategistPanel panel = panel();
        panel.updateRecommendations(Collections.singletonList(recommendation()));
        SidebarAccessibility.apply(panel, SidebarTextSize.EXTRA_LARGE);
        panel.setSize(225, 900);
        panel.doLayout();

        assertTrue(panel.laterButton.getPreferredSize().height >= 34);
        assertTrue(panel.feedbackPanel.getPreferredSize().height
                >= panel.laterButton.getPreferredSize().height * 2);
        assertTrue(panel.recommendationBody.getPreferredSize().width <= 175);
    }

    @Test
    public void emptyOpportunitiesRelayoutAndSameIdRefreshKeepsScroll()
            throws Exception
    {
        OsrsStrategistPanel panel = panel();
        Recommendation recommendation = recommendation();
        panel.updateRecommendations(Collections.singletonList(recommendation));
        panel.updateOpportunities(Collections.singletonList(
                new Opportunity("opportunity:herb-run", OpportunityType.HERB_RUN,
                        "Herb run", true, Confidence.VERIFIED,
                        Collections.emptyList(), true, Safety.unknown())));
        assertTrue(panel.opportunitiesCard.isVisible());
        panel.updateOpportunities(Collections.emptyList());
        assertFalse(panel.opportunitiesCard.isVisible());

        JScrollPane scroll = new JScrollPane(panel);
        scroll.setSize(new Dimension(242, 280));
        scroll.doLayout();
        panel.setSize(225, Math.max(900, panel.getPreferredSize().height));
        panel.doLayout();
        scroll.getVerticalScrollBar().setValue(80);
        int before = scroll.getVerticalScrollBar().getValue();
        panel.updateRecommendations(Collections.singletonList(recommendation()));
        SwingUtilities.invokeAndWait(() -> { });
        assertEquals(before, scroll.getVerticalScrollBar().getValue());
    }

    private static OsrsStrategistPanel panel()
    {
        return new OsrsStrategistPanel((id, feedback) -> { }, null,
                recommendation -> { }, () -> { }, () -> { }, "", value -> { });
    }

    private static Recommendation recommendation()
    {
        TrainingMethod method = TestFixtures.trainingMethod(
                "cooking_f2p_uim_carried",
                net.runelite.api.Skill.COOKING,
                1, 99, "Cook carried fish without banking",
                "Cook the carried raw fish on the permanent fire.",
                10, 10, 10, AttentionLevel.LOW, 10, 0,
                Collections.emptyList(), Confidence.VERIFIED);
        TrainingPlan plan = new TrainingPlan(method,
                "Use the observed raw fish without creating a bank loop.",
                Confidence.VERIFIED, Collections.emptyList())
                .withCurrentStageTargetLevel(20);
        Guidance guidance = new Guidance(
                "Cook the carried raw fish",
                "Bring the carried raw fish",
                "Barbarian Village river / permanent fire",
                null, BankingMode.LOCAL_PROCESSING).withProgress("19 → 20");
        return new Recommendation("skill:cooking", "Train Cooking to 20",
                "Finish the current Cooking checkpoint.", 50, plan,
                Confidence.VERIFIED, 19, 20, guidance,
                Safety.skill(true, net.runelite.api.Skill.COOKING));
    }

    private static StrategicPlanStep step(String objective)
    {
        return new StrategicPlanStep("skill", GoalNodeKind.ACTIVITY, objective,
                "Proven path", CompletionRule.none(), null);
    }

    private static AccountSnapshot account()
    {
        java.util.Map<net.runelite.api.Skill, Integer> levels =
                new java.util.EnumMap<>(net.runelite.api.Skill.class);
        java.util.Map<net.runelite.api.Skill, Integer> xp =
                new java.util.EnumMap<>(net.runelite.api.Skill.class);
        for (net.runelite.api.Skill skill : net.runelite.api.Skill.values())
        {
            levels.put(skill, 70);
            xp.put(skill, 0);
        }
        return new AccountSnapshot("Progress", 7L, 0, "MAIN",
                Membership.P2P, 1, 70 * net.runelite.api.Skill.values().length,
                0L, levels, xp);
    }
}
