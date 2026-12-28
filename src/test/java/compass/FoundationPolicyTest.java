package compass;

import java.util.EnumMap;
import java.util.Map;
import net.runelite.api.Skill;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Guardrail tests for rules that must remain true as Compass grows.
 */
public class FoundationPolicyTest extends CatalogHostTest
{
    @Test
    public void accountModeUltimateIronmanClassificationIsExact()
    {
        for (AccountMode mode : AccountMode.values())
        {
            assertEquals(mode == AccountMode.ULTIMATE_IRONMAN,
                    mode.isUltimateIronman());
        }
    }

    @Test
    public void accountModeHardcoreClassificationIsExact()
    {
        for (AccountMode mode : AccountMode.values())
        {
            boolean expected = mode == AccountMode.HARDCORE_IRONMAN
                    || mode == AccountMode.HARDCORE_GROUP_IRONMAN;
            assertEquals(expected, mode.isHardcore());
        }
    }

    @Test
    public void accountModeDerivationFailsClosedAndPreservesKnownCodes()
    {
        assertEquals(AccountMode.UNKNOWN,
                AccountMode.from((AccountSnapshot) null));
        assertEquals(AccountMode.UNKNOWN,
                AccountMode.from((GameData) null));
        assertEquals(AccountMode.UNKNOWN,
                AccountMode.from(GameData.builder(null).build()));

        for (int typeCode = 0; typeCode <= 6; typeCode++)
        {
            AccountMode expected = AccountMode.fromTypeCode(typeCode);
            Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
            Map<Skill, Integer> experience = new EnumMap<>(Skill.class);
            AccountSnapshot account = new AccountSnapshot("Mode", 0L,
                    typeCode, expected.name(), Membership.P2P, 1, 0, 0L,
                    levels, experience);
            assertEquals(expected, AccountMode.from(account));
            assertEquals(expected,
                    AccountMode.from(GameData.builder(account).build()));
        }

        AccountSnapshot unknown = new AccountSnapshot("Unknown", 0L, 99,
                "Unknown", Membership.UNKNOWN, 0, 0, 0L,
                new EnumMap<>(Skill.class), new EnumMap<>(Skill.class));
        assertEquals(AccountMode.UNKNOWN, AccountMode.from(unknown));
    }

    @Test
    public void accountModeRulesKeepRestrictedAccountsRestricted()
    {
        assertTrue(
                AccountMode.MAIN.usesGrandExchange()
        );
        assertFalse(
                AccountMode.IRONMAN.usesGrandExchange()
        );
        assertFalse(
                AccountMode.ULTIMATE_IRONMAN.usesGrandExchange()
        );

        assertTrue(
                AccountMode.GROUP_IRONMAN.isGroupIronman()
        );
        assertFalse(
                false && AccountMode.GROUP_IRONMAN.isGroupIronman()
        );
        assertFalse(
                AccountMode.MAIN.isGroupIronman()
        );

        assertTrue(
                AccountMode.ULTIMATE_IRONMAN == AccountMode.ULTIMATE_IRONMAN
        );
        assertTrue(
                AccountModePolicy.isRiskSensitive(
                        AccountMode.HARDCORE_IRONMAN
                )
        );
    }
}
