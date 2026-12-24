package compass;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import org.junit.Test;

import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class LiveTickCacheTest extends CatalogHostTest
{
    @Test
    public void questAndSailingReuseOnlyTheCurrentLoggedInTick()
    {
        MutableClient live = new MutableClient();
        LiveQuestStateReader quests = new LiveQuestStateReader(live.client());
        QuestSnapshot firstQuest = quests.read();
        int questReads = live.evidenceReads;
        assertSame(firstQuest, quests.read());
        assertTrue(questReads > 0);
        assertTrue(questReads == live.evidenceReads);
        live.tick++;
        QuestSnapshot nextQuest = quests.read();
        assertNotSame(firstQuest, nextQuest);

        MutableClient sailingLive = new MutableClient();
        LiveSailingStateReader sailing = new LiveSailingStateReader(
                sailingLive.client());
        SailingSnapshot firstSailing = sailing.read(null);
        int sailingReads = sailingLive.evidenceReads;
        assertSame(firstSailing, sailing.read(null));
        assertTrue(sailingReads == sailingLive.evidenceReads);
        sailingLive.state = GameState.LOGIN_SCREEN;
        assertNull(sailing.read(null));
        sailingLive.state = GameState.LOGGED_IN;
        assertNotSame(firstSailing, sailing.read(null));
    }

    @Test
    public void slayerExplicitClearInvalidatesTheCurrentTick()
    {
        MutableClient live = new MutableClient();
        LiveSlayerStateReader slayer = new LiveSlayerStateReader(live.client());
        SlayerSnapshot first = slayer.read();
        int evidenceReads = live.evidenceReads;
        assertSame(first, slayer.read());
        assertTrue(evidenceReads == live.evidenceReads);

        slayer.clear();
        assertNotSame(first, slayer.read());
        live.state = GameState.LOGIN_SCREEN;
        assertNull(slayer.read());
    }

    private static final class MutableClient implements InvocationHandler
    {
        private GameState state = GameState.LOGGED_IN;
        private int tick = 31;
        private int evidenceReads;

        private Client client()
        {
            return (Client) Proxy.newProxyInstance(Client.class.getClassLoader(),
                    new Class<?>[]{Client.class}, this);
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args)
        {
            switch (method.getName())
            {
                case "getGameState": return state;
                case "getTickCount": return tick;
                case "getVarpValue":
                case "getVarbitValue":
                    evidenceReads++;
                    return 0;
                case "runScript":
                    evidenceReads++;
                    return null;
                case "getIntStack": return new int[]{0};
                case "getDBRowsByValue": return java.util.Collections.emptyList();
                default:
                    Class<?> type = method.getReturnType();
                    if (type == boolean.class) return false;
                    if (type == int.class) return 0;
                    if (type == long.class) return 0L;
                    return null;
            }
        }
    }
}
