package compass;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import net.runelite.api.Experience;
import net.runelite.api.Skill;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class CombatGuidanceServiceTest extends CatalogHostTest
{
    private final CombatGuidanceService service = new CombatGuidanceService();

    @Test
    public void defencePureUsesObservedNoAttackWeaponAndDefensiveStyle()
    {
        AccountSnapshot account = defencePure();
        GameData data = GameData.builder(account)
                .bank(new ItemsState(Collections.singletonList(
                        new ItemState(24219, "Swift blade", 1)), 1L))
                .inventory(new ItemsState(Collections.emptyList()))
                .equipment(new ItemsState(Collections.emptyList()))
                .build();

        Guidance guidance = service.build(
                data,
                Skill.DEFENCE,
                75,
                80,
                plan("defence_crabs", Skill.DEFENCE),
                SessionIntent.PICK_FOR_ME,
                true);

        assertNotNull(guidance);
        assertTrue(guidance.getAction().contains("Defensive / Defence XP"));
        assertTrue(guidance.getAction().contains("Swift blade"));
        assertTrue(Presentation.compactSentence(
                guidance.getAction(), 150).contains("Fight sand crabs"));
        assertTrue(guidance.getAction().contains("successful damage dealt"));
        assertTrue(guidance.getLocation().toLowerCase().contains("sand crab"));
        assertTrue(guidance.getAction().toLowerCase().contains("fight sand crabs"));
        assertTrue(guidance.getNote().contains("Defence pure"));
    }

    @Test
    public void strengthPlannerDoesNotRecommendWhipForDedicatedStrengthXp()
    {
        AccountSnapshot account = standard(70);
        GameData data = GameData.builder(account)
                .bank(new ItemsState(Collections.singletonList(
                        new ItemState(4151, "Abyssal whip", 1)), 1L))
                .inventory(new ItemsState(Collections.emptyList()))
                .equipment(new ItemsState(Collections.emptyList()))
                .build();

        Guidance guidance = service.build(
                data,
                Skill.STRENGTH,
                70,
                80,
                plan("strength_crabs", Skill.STRENGTH),
                SessionIntent.PICK_FOR_ME,
                true);

        assertNull("A whip-only setup cannot execute dedicated Strength XP",
                guidance);
    }

    @Test
    public void afkGemstoneCrabUsesItsReducedXpPerDamage()
    {
        AccountSnapshot account = standard(70);
        Map<String, QuestStatus> quests = new HashMap<>();
        quests.put("Children of the Sun", QuestStatus.COMPLETE);
        GameData data = GameData.builder(account)
                .bank(new ItemsState(Collections.singletonList(
                        new ItemState(4151, "Abyssal whip", 1)), 1L))
                .quests(new QuestSnapshot(quests))
                .build();

        Guidance guidance = service.build(
                data,
                Skill.ATTACK,
                70,
                80,
                plan("attack_crabs", Skill.ATTACK),
                SessionIntent.AFK,
                true);

        assertNotNull(guidance);
        assertTrue(guidance.getLocation().contains("Gemstone Crab"));
        assertTrue(guidance.getAction().contains("follow it through the cave"));
        assertTrue(guidance.getAction().contains("3.5 XP per damage"));
    }

    @Test
    public void unknownMembershipCannotReceiveCombatRouteGuidanceDirectly()
    {
        AccountSnapshot p2p = standard(70);
        AccountSnapshot unknown = new AccountSnapshot(p2p.getPlayerName(), 0L, p2p.getAccountTypeCode(), p2p.getAccountTypeName(), Membership.UNKNOWN, 0, p2p.getTotalLevel(), p2p.getTotalExperience(), p2p.getSkillLevels(), p2p.getSkillExperience());
        Guidance guidance = service.build(
                GameData.builder(unknown).build(), Skill.ATTACK,
                70, 80, plan("attack_crabs", Skill.ATTACK),
                SessionIntent.AFK, true);
        assertTrue(guidance == null);
    }

    @Test
    public void scurriusNamesObservedFoodInsteadOfDelegatingSupplies()
    {
        AccountSnapshot account = standard(70);
        GameData data = GameData.builder(account)
                .bank(new ItemsState(java.util.Arrays.asList(
                        new ItemState(4151, "Abyssal whip", 1),
                        new ItemState(385, "Shark", 20)), 1L))
                .inventory(new ItemsState(Collections.emptyList()))
                .equipment(new ItemsState(Collections.emptyList()))
                .build();

        Guidance guidance = service.build(data, Skill.ATTACK,
                70, 71, plan("attack_scurrius", Skill.ATTACK),
                SessionIntent.ONE_HOUR, true);

        assertNotNull(guidance);
        assertTrue(guidance.getSupplies().contains("observed Shark"));
        assertFalse(guidance.getSupplies().contains("appropriate"));
    }

    @Test
    public void scurriusWithoutObservedHealingStaysHidden()
    {
        AccountSnapshot account = standard(70);
        GameData data = GameData.builder(account)
                .bank(new ItemsState(Collections.singletonList(
                        new ItemState(4151, "Abyssal whip", 1)), 1L))
                .inventory(new ItemsState(Collections.emptyList()))
                .equipment(new ItemsState(Collections.emptyList()))
                .build();

        assertNull(service.build(data, Skill.ATTACK, 70, 71,
                plan("attack_scurrius", Skill.ATTACK),
                SessionIntent.ONE_HOUR, true));
    }

    @Test
    public void f2pLevelBandsSelectOneConcreteRouteEach()
    {
        int[] levels = {10, 25, 45};
        String[] locations = {"Edgeville Monastery", "Giant frogs",
                "Flesh Crawlers"};
        for (int i = 0; i < levels.length; i++)
        {
            AccountSnapshot account = account(Membership.F2P, levels[i]);
            Guidance guidance = service.build(
                    data(account, Collections.emptyMap(), "Bronze scimitar"),
                    Skill.ATTACK, levels[i], levels[i] + 1,
                    plan("attack_f2p", Skill.ATTACK),
                    SessionIntent.PICK_FOR_ME, false);
            assertNotNull(guidance);
            assertTrue(guidance.getLocation().contains(locations[i]));
        }
    }

    @Test
    public void p2pCrabRouteUsesObservedQuestAndSessionEvidence()
    {
        AccountSnapshot account = standard(70);
        Map<String, QuestStatus> boneVoyage = new HashMap<>();
        boneVoyage.put("Bone Voyage", QuestStatus.COMPLETE);
        Map<String, QuestStatus> gemstone = new HashMap<>(boneVoyage);
        gemstone.put("Children of the Sun", QuestStatus.COMPLETE);

        Guidance sand = combat(data(account, Collections.emptyMap(),
                "Abyssal whip"), Skill.ATTACK, "attack_crabs",
                SessionIntent.PICK_FOR_ME);
        Guidance ammonite = combat(data(account, boneVoyage, "Abyssal whip"),
                Skill.ATTACK, "attack_crabs", SessionIntent.PICK_FOR_ME);
        Guidance gem = combat(data(account, gemstone, "Abyssal whip"),
                Skill.ATTACK, "attack_crabs", SessionIntent.AFK);

        assertTrue(sand.getLocation().contains("Sand crab"));
        assertTrue(ammonite.getLocation().contains("Ammonite Crab"));
        assertTrue(gem.getLocation().contains("Gemstone Crab"));
    }

    @Test
    public void methodIdentityPinsDelegationNightmareZoneAndF2pGiants()
    {
        GameData data = data(standard(70), Collections.emptyMap(),
                "Abyssal whip");
        assertNull(combat(data, Skill.ATTACK, "attack_slayer",
                SessionIntent.PICK_FOR_ME));
        assertTrue(combat(data, Skill.ATTACK, "attack_nmz",
                SessionIntent.PICK_FOR_ME).getLocation()
                .contains("Nightmare Zone"));
        assertTrue(combat(data, Skill.ATTACK, "attack_f2p_giants",
                SessionIntent.PICK_FOR_ME).getLocation()
                .contains("Hill giants"));
    }

    @Test
    public void rangedWeaponsRequireMatchingObservedAmmunition()
    {
        assertSupplies("Shortbow", "Bronze arrow", "Bronze arrow");
        assertNull(ranged("Shortbow", "Steel arrow"));
        assertSupplies("Oak shortbow", "Steel arrow", "Steel arrow");
        assertNull(ranged("Oak shortbow", "Mithril arrow"));
        assertSupplies("Willow shortbow", "Mithril arrow", "Mithril arrow");
        assertNull(ranged("Willow shortbow", "Adamant arrow"));
        assertSupplies("Magic shortbow", "Amethyst arrow", "Amethyst arrow");
        assertNull(ranged("Magic shortbow", "Dragon arrow"));
        assertSupplies("Magic shortbow (i)", "Amethyst arrow", "Amethyst arrow");
        assertNull(ranged("Magic shortbow (i)", "Dragon arrow"));
        assertSupplies("Rune crossbow", "Bronze bolts", "Bronze bolts");
        assertNull(ranged("Rune crossbow", "Dragon bolts"));
        assertSupplies("Rune crossbow", "Runite bolts", "Runite bolts");
        assertSupplies("Dorgeshuun crossbow", "Bone bolts", "Bone bolts");

        assertNull(ranged("Shortbow"));
        assertNull(ranged("Rune crossbow"));
        assertNull(ranged("Dorgeshuun crossbow"));
    }

    @Test
    public void chargedAndUnobservableChargeWeaponsFailClosedPrecisely()
    {
        Guidance charged = ranged("Bow of faerdhinen (c)");
        assertNotNull(charged);
        assertTrue(charged.getSupplies().contains("supplies its own ammunition"));

        assertNull(ranged("Bow of faerdhinen"));
        assertNull(ranged("Venator bow", "Dragon arrow"));
        assertNull(ranged("Toxic blowpipe"));
    }

    @Test
    public void targetRestrictedBoneShortbowCannotLeadCrabTraining()
    {
        assertNull(ranged("Bone shortbow", "Amethyst arrow"));
        assertNull(ranged("Bone shortbow", "Dragon arrow"));
    }

    private void assertSupplies(String weapon, String ammunition,
            String expected)
    {
        Guidance guidance = ranged(weapon, ammunition);
        assertNotNull(guidance);
        assertTrue(guidance.getSupplies().contains(expected));
    }

    private Guidance ranged(String... items)
    {
        return combat(data(standard(70), Collections.emptyMap(), items),
                Skill.RANGED, "ranged_crabs", SessionIntent.PICK_FOR_ME);
    }

    private Guidance combat(GameData data, Skill skill, String methodId,
            SessionIntent intent)
    {
        return service.build(data, skill, 70, 71,
                plan(methodId, skill), intent, true);
    }

    private static GameData data(AccountSnapshot account,
            Map<String, QuestStatus> quests, String... names)
    {
        ArrayList<ItemState> items = new ArrayList<>();
        for (int i = 0; i < names.length; i++)
            items.add(new ItemState(10_000 + i, names[i], 1));
        return GameData.builder(account)
                .bank(new ItemsState(items, 1L))
                .inventory(new ItemsState(Collections.emptyList()))
                .equipment(new ItemsState(Collections.emptyList()))
                .quests(new QuestSnapshot(quests))
                .build();
    }

    private static TrainingPlan plan(String id, Skill skill)
    {
        TrainingMethod method = TestFixtures.trainingMethod(
                id, skill, 1, 99, id, "test",
                10, 10, 10, AttentionLevel.LOW,
                10, 1, Collections.emptyList(),
                Confidence.VERIFIED);
        return new TrainingPlan(method, "test",
                Confidence.VERIFIED,
                Collections.emptyList());
    }

    private static AccountSnapshot defencePure()
    {
        Map<Skill, Integer> levels = baseLevels(60);
        Map<Skill, Integer> xp = baseXp(60);
        levels.put(Skill.ATTACK, 1);
        levels.put(Skill.STRENGTH, 1);
        levels.put(Skill.DEFENCE, 75);
        levels.put(Skill.RANGED, 1);
        levels.put(Skill.MAGIC, 1);
        levels.put(Skill.PRAYER, 43);
        levels.put(Skill.HITPOINTS, 63);
        xp.put(Skill.DEFENCE, Experience.getXpForLevel(75));
        return new AccountSnapshot("Def pure", 0L, 0, "Main", Membership.P2P, 1, 1000, 0L, levels, xp);
    }

    private static AccountSnapshot standard(int combatLevel)
    {
        return account(Membership.P2P, combatLevel);
    }

    private static AccountSnapshot account(Membership membership,
            int combatLevel)
    {
        Map<Skill, Integer> levels = baseLevels(60);
        Map<Skill, Integer> xp = baseXp(60);
        levels.put(Skill.ATTACK, combatLevel);
        levels.put(Skill.STRENGTH, combatLevel);
        levels.put(Skill.DEFENCE, combatLevel);
        levels.put(Skill.RANGED, combatLevel);
        levels.put(Skill.MAGIC, combatLevel);
        levels.put(Skill.PRAYER, 70);
        levels.put(Skill.HITPOINTS, 80);
        xp.put(Skill.ATTACK, Experience.getXpForLevel(combatLevel));
        xp.put(Skill.STRENGTH, Experience.getXpForLevel(combatLevel));
        xp.put(Skill.DEFENCE, Experience.getXpForLevel(combatLevel));
        return new AccountSnapshot("Main", 0L, 0, "Main", membership, 1,
                1600, 0L, levels, xp);
    }

    private static Map<Skill, Integer> baseLevels(int value)
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        for (Skill skill : Skill.values()) levels.put(skill, value);
        return levels;
    }

    private static Map<Skill, Integer> baseXp(int level)
    {
        Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
        for (Skill skill : Skill.values())
            xp.put(skill, Experience.getXpForLevel(level));
        return xp;
    }
}
