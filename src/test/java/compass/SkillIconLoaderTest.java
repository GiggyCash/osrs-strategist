package compass;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import net.runelite.api.Skill;
import net.runelite.client.game.SpriteManager;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class SkillIconLoaderTest extends CatalogHostTest
{
    @Test
    public void callbackFromPriorRecommendationCannotOverwriteClearedIcon()
            throws Exception
    {
        SkillIconLoader loader = new SkillIconLoader(null);
        JLabel label = new JLabel();

        loader.clear(label);
        loader.cacheAndApply(label, "MINING:26",
                new BufferedImage(25, 25, BufferedImage.TYPE_INT_ARGB), 26);
        SwingUtilities.invokeAndWait(() -> { });

        assertNull(label.getIcon());
    }

    @Test
    public void olderCallbackCannotOverwriteNewerSkillIcon() throws Exception
    {
        List<Consumer<BufferedImage>> callbacks = new ArrayList<>();
        SpriteManager sprites = capturing(callbacks);
        SkillIconLoader loader = new SkillIconLoader(sprites);
        JLabel label = new JLabel();

        loader.load(Skill.MINING, label, 26);
        loader.load(Skill.AGILITY, label, 26);
        assertEquals(2, callbacks.size());

        callbacks.get(1).accept(image());
        SwingUtilities.invokeAndWait(() -> { });
        var newest = label.getIcon();
        callbacks.get(0).accept(image());
        SwingUtilities.invokeAndWait(() -> { });

        assertSame(newest, label.getIcon());
    }

    @Test
    public void completedSpriteIsCachedAcrossLabels() throws Exception
    {
        List<Consumer<BufferedImage>> callbacks = new ArrayList<>();
        SpriteManager sprites = capturing(callbacks);
        SkillIconLoader loader = new SkillIconLoader(sprites);
        JLabel first = new JLabel();
        JLabel second = new JLabel();

        loader.load(Skill.MINING, first, 26);
        callbacks.get(0).accept(image());
        SwingUtilities.invokeAndWait(() -> { });
        loader.load(Skill.MINING, second, 26);
        SwingUtilities.invokeAndWait(() -> { });

        verify(sprites, times(1)).getSpriteAsync(anyInt(), eq(0),
                org.mockito.ArgumentMatchers.<Consumer<BufferedImage>>any());
        assertSame(first.getIcon(), second.getIcon());
    }

    private static SpriteManager capturing(
            List<Consumer<BufferedImage>> callbacks)
    {
        SpriteManager sprites = mock(SpriteManager.class);
        doAnswer(invocation ->
        {
            callbacks.add(invocation.getArgument(2));
            return null;
        }).when(sprites).getSpriteAsync(anyInt(), eq(0),
                org.mockito.ArgumentMatchers.<Consumer<BufferedImage>>any());
        return sprites;
    }

    private static BufferedImage image()
    {
        return new BufferedImage(25, 25, BufferedImage.TYPE_INT_ARGB);
    }
}
