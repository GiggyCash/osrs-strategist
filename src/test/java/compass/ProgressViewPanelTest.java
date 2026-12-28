package compass;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import net.runelite.api.Skill;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ProgressViewPanelTest extends CatalogHostTest
{
    @Test
    public void rendersRealSessionAtNarrowWidthAndLargeText()
    {
        ProgressAnalyticsService service = new ProgressAnalyticsService();
        service.reset(0L);
        service.record(Skill.AGILITY, 1_000, 10, 0L);
        service.record(Skill.AGILITY, 2_500, 12, 60_000L);
        service.setTarget(new ProgressTarget("skill:agility", "rooftop",
                Skill.AGILITY, 20));

        ProgressViewPanel panel = new ProgressViewPanel(1.6f);
        panel.setSnapshot(service.snapshot(60_000L));
        paint(panel, 140, 520);

        assertEquals("1,500 XP", panel.sessionXp.getText());
        assertTrue(panel.target.getText().contains("Agility to 20"));
        assertTrue(panel.target.getText().contains("calculating ETA"));
        assertEquals(1, panel.chart.buckets.size());
    }

    @Test
    public void emptyStateRendersWithoutFakeRateOrEta()
    {
        ProgressViewPanel panel = new ProgressViewPanel();
        panel.setSnapshot(null);
        paint(panel, 220, 420);

        assertEquals("0 XP", panel.sessionXp.getText());
        assertEquals("No progress this session", panel.sessionMeta.getText());
        assertEquals("No active skill target", panel.target.getText());
    }

    @Test
    public void lastSessionRecapUsesBoundedCharacterHistory()
    {
        ProgressHistory history = new ProgressHistory();
        history.replaceAll(Collections.singletonList(
                new ProgressSessionSummary(0L, 3_600_000L, 2_400_000L,
                        87_420L, 3,
                        Collections.singletonMap(Skill.FISHING, 87_420),
                        Collections.emptyList())),
                Collections.emptyList(), Collections.emptyList());
        ProgressViewPanel panel = new ProgressViewPanel();
        panel.setHistory(history);
        paint(panel, 220, 520);

        assertTrue(panel.lastSession.getText().contains("+87,420 XP"));
        assertTrue(panel.lastSession.getText().contains("3 levels"));
        assertTrue(panel.lastSession.getText().contains("Fishing +87,420"));
    }

    @Test
    public void milestoneOnlySessionRecapShowsAccountProgress()
    {
        ProgressMilestone milestone = new ProgressMilestone(
                "infrastructure:poh-fairy-ring",
                ProgressMilestoneType.INFRASTRUCTURE,
                "POH upgrade: fairy ring", null, GoalType.AUTOMATIC.name(),
                10L);
        ProgressSessionSummary summary = new ProgressSessionSummary(
                0L, 10L, 0L, 0L, 0, Collections.emptyMap(),
                Collections.singletonList(milestone));
        ProgressHistory history = new ProgressHistory();
        history.replaceAll(Collections.singletonList(summary),
                Collections.singletonList(milestone), Collections.emptyList());
        ProgressViewPanel panel = new ProgressViewPanel();

        panel.setHistory(history);

        assertTrue(panel.lastSession.getText().contains("+0 XP"));
        assertTrue(panel.lastSession.getText().contains(
                "Account progress: POH upgrade: fairy ring"));
    }

    @Test
    public void planProgressCountIncludesCurrentAndTargetSteps()
    {
        StrategicPlan plan = new StrategicPlan(GoalType.BARROWS_GLOVES,
                account(), Arrays.asList(
                        step("skill", "Fishing 49 → 53"),
                        step("quest", "Heroes' Quest"),
                        step("goal", "Barrows gloves")), 2, 1L);
        ProgressViewPanel panel = new ProgressViewPanel();

        panel.setPlan(plan);

        assertTrue(panel.planPath.getText().contains("Step 3 of 3"));
    }

    @Test
    public void chartCopiesAndPaintsBoundedExtremeBucketsAtMinimumWidth()
    {
        List<ProgressTimeBucket> source = new ArrayList<>();
        source.add(bucket(0));
        ProgressChartPanel chart = new ProgressChartPanel();
        chart.setBuckets(source);
        source.clear();

        assertEquals(1, chart.buckets.size());
        assertEquals(0, pixels(paint(chart, 80, 112),
                StrategistTheme.GOLD.getRGB()));

        List<ProgressTimeBucket> values = new ArrayList<>();
        for (int index = 0; index < ProgressHistory.MAX_BUCKETS; index++)
            values.add(bucket(index % 2 == 0 ? Integer.MAX_VALUE : 0));
        chart.setBuckets(values);

        assertEquals(ProgressHistory.MAX_BUCKETS, chart.buckets.size());
        assertTrue(pixels(paint(chart, 80, 112),
                StrategistTheme.GOLD.getRGB()) > 0);
    }

    @Test
    public void chartFailsClosedForMalformedBucketListsAndRecovers()
    {
        ProgressChartPanel chart = new ProgressChartPanel();
        chart.setBuckets(Arrays.asList(bucket(10), null));
        assertTrue(chart.buckets.isEmpty());
        paint(chart, 1, 1);

        chart.setBuckets(Collections.singletonList(bucket(10)));
        assertEquals(1, chart.buckets.size());
        assertTrue(pixels(paint(chart, 80, 112),
                StrategistTheme.GOLD.getRGB()) > 0);

        chart.setBuckets(null);
        assertTrue(chart.buckets.isEmpty());
    }

    @Test
    public void emptyAccountTransitionClearsAllCharacterProgressState()
            throws Exception
    {
        ProgressAnalyticsService service = new ProgressAnalyticsService();
        service.reset(0L);
        service.record(Skill.AGILITY, 1_000, 10, 0L);
        service.record(Skill.AGILITY, 2_500, 12, 60_000L);
        service.setTarget(new ProgressTarget("skill:agility", "rooftop",
                Skill.AGILITY, 20));
        service.recordMilestone(new ProgressMilestone("quest:test",
                ProgressMilestoneType.QUEST, "Prior quest", null,
                GoalType.QUEST_CAPE.name(), 60_000L));
        ProgressSessionSnapshot snapshot = service.snapshot(60_000L);
        StrategicPlan plan = new StrategicPlan(GoalType.QUEST_CAPE, account(),
                Arrays.asList(step("quest", "Prior quest"),
                        step("goal", "Quest cape")), 0, 1L);
        ProgressHistory history = new ProgressHistory();
        history.replaceAll(Collections.singletonList(
                new ProgressSessionSummary(0L, 60_000L, 60_000L,
                        1_500L, 2,
                        Collections.singletonMap(Skill.AGILITY, 1_500),
                        Collections.emptyList())), Collections.emptyList(),
                Collections.emptyList());
        ProgressViewPanel panel = new ProgressViewPanel();
        panel.setSnapshot(snapshot);
        panel.setPlan(plan);
        panel.setHistory(history);

        assertFalse(panel.chart.buckets.isEmpty());
        assertTrue(panel.planPath.getText().contains("Prior quest"));
        assertTrue(panel.lastSession.getText().contains("+1,500 XP"));

        panel.setSnapshot(null);
        panel.setPlan(null);
        panel.setHistory(null);

        assertEquals("0 XP", panel.sessionXp.getText());
        assertEquals("No progress this session", panel.sessionMeta.getText());
        assertEquals("No active skill target", panel.target.getText());
        assertEquals(Text.get(1160), panel.planPath.getText());
        assertTrue(panel.chart.buckets.isEmpty());
        assertEquals("", field(panel, "leadingSkill", JTextArea.class).getText());
        assertEquals("", field(panel, "milestones", JTextArea.class).getText());
        assertFalse(field(panel, "milestoneCard", JPanel.class).isVisible());
        assertEquals("", panel.lastSession.getText());
        assertFalse(field(panel, "lastSessionCard", JPanel.class).isVisible());
    }

    private static StrategicPlanStep step(String id, String objective)
    {
        return new StrategicPlanStep(id, GoalNodeKind.ACTIVITY, objective,
                "Proven path", CompletionRule.none(), null);
    }

    private static AccountSnapshot account()
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
        for (Skill skill : Skill.values())
        {
            levels.put(skill, 70);
            xp.put(skill, 0);
        }
        return new AccountSnapshot("Progress", 7L, 0, "MAIN",
                Membership.P2P, 1, 70 * Skill.values().length,
                0L, levels, xp);
    }

    private static ProgressTimeBucket bucket(int xp)
    {
        return new ProgressTimeBucket(0L,
                Collections.singletonMap(Skill.AGILITY, xp));
    }

    private static int pixels(BufferedImage image, int rgb)
    {
        var count = 0;
        for (int y = 0; y < image.getHeight(); y++)
            for (int x = 0; x < image.getWidth(); x++)
                if (image.getRGB(x, y) == rgb) count++;
        return count;
    }

    private static <T> T field(Object owner, String name, Class<T> type)
            throws Exception
    {
        Field field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return type.cast(field.get(owner));
    }

    private static BufferedImage paint(javax.swing.JPanel panel,
            int width, int height)
    {
        panel.setSize(width, height);
        panel.doLayout();
        BufferedImage image = new BufferedImage(width, height,
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try
        {
            panel.paint(graphics);
        }
        finally
        {
            graphics.dispose();
        }
        return image;
    }
}
