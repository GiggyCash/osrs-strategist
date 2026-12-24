package compass;

import java.util.EnumSet;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.api.WorldType;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class AccountReaderModeTest extends CatalogHostTest
{
    @Test
    public void liveReaderPreservesEveryAccountTypeCodeNameAndMode()
    {
        int[] codes = {0, 1, 2, 3, 4, 5, 6, 99};
        AccountMode[] modes = {
                AccountMode.MAIN,
                AccountMode.IRONMAN,
                AccountMode.ULTIMATE_IRONMAN,
                AccountMode.HARDCORE_IRONMAN,
                AccountMode.GROUP_IRONMAN,
                AccountMode.HARDCORE_GROUP_IRONMAN,
                AccountMode.UNRANKED_GROUP_IRONMAN,
                AccountMode.UNKNOWN
        };
        String[] names = {
                "Main", "Ironman", "Ultimate Ironman", "Hardcore Ironman",
                "Group Ironman", "Hardcore Group Ironman",
                "Unranked Group Ironman", "Unknown"
        };

        for (int index = 0; index < codes.length; index++)
        {
            AccountSnapshot account = read(codes[index], 1,
                    EnumSet.noneOf(WorldType.class));
            assertEquals(codes[index], account.getAccountTypeCode());
            assertEquals(names[index], account.getAccountTypeName());
            assertEquals(modes[index], AccountMode.from(account));
            assertEquals(Membership.P2P, account.membership());
            assertTrue(account.hasStableAccountIdentity());
        }
    }

    @Test
    public void liveReaderUsesCreditOrMembersWorldAsMembershipEvidence()
    {
        assertEquals(Membership.P2P, read(0, 1,
                EnumSet.noneOf(WorldType.class)).membership());
        assertEquals(Membership.P2P, read(0, 0,
                EnumSet.of(WorldType.MEMBERS)).membership());
        assertEquals(Membership.F2P, read(0, 0,
                EnumSet.noneOf(WorldType.class)).membership());
        assertEquals(Membership.F2P, read(0, 0, null).membership());
    }

    private static AccountSnapshot read(int type, int credit,
            EnumSet<WorldType> worlds)
    {
        Client client = mock(Client.class);
        Player player = mock(Player.class);
        when(player.getName()).thenReturn("Mode test");
        when(client.getGameState()).thenReturn(GameState.LOGGED_IN);
        when(client.getLocalPlayer()).thenReturn(player);
        when(client.getAccountHash()).thenReturn(42L);
        when(client.getVarbitValue(VarbitID.IRONMAN)).thenReturn(type);
        when(client.getVarpValue(VarPlayerID.ACCOUNT_CREDIT))
                .thenReturn(credit);
        when(client.getWorldType()).thenReturn(worlds);
        return new AccountReader(client).read();
    }
}
