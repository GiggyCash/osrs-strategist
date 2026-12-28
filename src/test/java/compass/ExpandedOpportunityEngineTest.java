package compass;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Arrays;
import java.util.HashSet;
import net.runelite.api.Skill;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ExpandedOpportunityEngineTest extends CatalogHostTest
{
    @Test
    public void extraDailyContentOnlyAppearsAfterItsTimerWasObserved()
    {
        Map<String, Long> timers = new HashMap<>();
        timers.put("opportunity:battlestaves", 0L);
        timers.put("opportunity:dynamite", 0L);
        GameData data = GameData.builder(account())
                .recurringOpportunities(new RecurringOpportunitySnapshot(timers))
                .build();

        java.util.List<Opportunity> result = new OpportunityEngine().evaluate(data);
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(
                value -> value.getType() == OpportunityType.BATTLESTAVES));
        assertTrue(result.stream().anyMatch(
                value -> value.getType() == OpportunityType.DYNAMITE));
    }

    @Test
    public void preparedTimersPreserveReviewedIdentityOrderAndMembership()
    {
        String[] ids = {
                "opportunity:tree-run", "opportunity:farming-contract",
                "opportunity:tears-of-guthix", "opportunity:kingdom",
                "opportunity:kingdom-approval", "opportunity:battlestaves",
                "opportunity:dynamite", "opportunity:diary-daily"};
        OpportunityType[] types = {
                OpportunityType.TREE_RUN, OpportunityType.FARMING_CONTRACT,
                OpportunityType.TEARS_OF_GUTHIX, OpportunityType.KINGDOM,
                OpportunityType.KINGDOM_APPROVAL, OpportunityType.BATTLESTAVES,
                OpportunityType.DYNAMITE, OpportunityType.DAILY_DIARY_REWARD};
        String[] titles = {
                "Tree run", "Farming contract", "Tears of Guthix", "Kingdom",
                "Kingdom approval", "Daily battlestaves", "Daily dynamite",
                "Daily diary reward"};
        Map<String, Long> timers = new HashMap<>();
        for (String id : ids) timers.put(id, 0L);

        List<Opportunity> result = new OpportunityEngine().evaluate(
                GameData.builder(account())
                        .recurringOpportunities(
                                new RecurringOpportunitySnapshot(timers))
                        .build());
        assertEquals(ids.length, result.size());
        for (int i = 0; i < ids.length; i++)
        {
            Opportunity opportunity = result.get(i);
            assertEquals(ids[i], opportunity.getId());
            assertEquals(types[i], opportunity.getType());
            assertEquals(titles[i], opportunity.getTitle());
            assertEquals(Confidence.VERIFIED, opportunity.getConfidence());
            assertTrue(opportunity.isReady());
            assertTrue(opportunity.getPreparation().isEmpty());
            assertTrue(!opportunity.isSetupVerified());
        }

        for (Membership membership : Arrays.asList(
                Membership.F2P, Membership.UNKNOWN))
            assertTrue(new OpportunityEngine().evaluate(
                    GameData.builder(account(membership))
                            .recurringOpportunities(
                                    new RecurringOpportunitySnapshot(timers))
                            .build()).isEmpty());
    }

    @Test
    public void preparedTimerSidebarRespectsRestrictedBuildSafety()
    {
        String[] ids = {
                "opportunity:tree-run", "opportunity:farming-contract",
                "opportunity:tears-of-guthix", "opportunity:kingdom",
                "opportunity:kingdom-approval", "opportunity:battlestaves",
                "opportunity:dynamite", "opportunity:diary-daily"};
        Map<String, Long> timers = new HashMap<>();
        for (String id : ids) timers.put(id, 0L);
        StrategyEngine engine = TestFixtures.strategyEngine(null,
                new OpportunityEngine(), null, null,
                new ActionabilityPolicy());

        assertEquals(new HashSet<>(Arrays.asList(ids)), opportunityIds(
                engine, account(Membership.P2P, 50, 50, 50), timers));
        assertEquals(new HashSet<>(Arrays.asList(
                "opportunity:tree-run", "opportunity:farming-contract",
                "opportunity:kingdom", "opportunity:kingdom-approval",
                "opportunity:battlestaves", "opportunity:dynamite")),
                opportunityIds(engine,
                        account(Membership.P2P, 1, 10, 50), timers));
        assertEquals(new HashSet<>(Arrays.asList(
                "opportunity:kingdom", "opportunity:kingdom-approval",
                "opportunity:battlestaves", "opportunity:dynamite")),
                opportunityIds(engine,
                        account(Membership.P2P, 50, 50, 1), timers));
        assertTrue(opportunityIds(engine,
                account(Membership.F2P, 50, 50, 50), timers).isEmpty());
        assertTrue(opportunityIds(engine,
                account(Membership.UNKNOWN, 50, 50, 50), timers).isEmpty());
    }

    @Test
    public void unobservedDailyContentDoesNotInventReminder()
    {
        GameData data = GameData.builder(account())
                .recurringOpportunities(RecurringOpportunitySnapshot.unknown())
                .build();
        assertTrue(new OpportunityEngine().evaluate(data).isEmpty());
    }

    @Test
    public void herbRunNeedsPositiveCarriedSetupAndHerbPatchEvidence()
    {
        Map<String, Long> timers = new HashMap<>();
        timers.put("opportunity:herb-run", 0L);
        GameData unresolved = GameData.builder(account())
                .recurringOpportunities(new RecurringOpportunitySnapshot(timers))
                .inventory(new ItemsState(Collections.emptyList()))
                .farming(FarmingSnapshot.unknown()).build();
        Opportunity missing = new OpportunityEngine().evaluate(unresolved).get(0);
        assertTrue(!missing.isSetupVerified());
        assertTrue(missing.getPreparation().contains("Carry a spade"));

        GameData wrongSeed = GameData.builder(account())
                .recurringOpportunities(new RecurringOpportunitySnapshot(timers))
                .inventory(new ItemsState(Arrays.asList(
                        item("Spade"), item("Seed dibber"),
                        new ItemState(ItemID.ACORN, "Acorn", 1))))
                .farming(new FarmingSnapshot(
                        new HashSet<>(Collections.singletonList("falador")),
                        Collections.emptyMap(), Collections.emptyMap())).build();
        assertTrue(new OpportunityEngine().evaluate(wrongSeed).get(0)
                .getPreparation().contains("Carry one guam seed"));

        GameData ready = GameData.builder(account())
                .recurringOpportunities(new RecurringOpportunitySnapshot(timers))
                .inventory(new ItemsState(Arrays.asList(
                        item("Spade"), item("Seed dibber"),
                        new ItemState(ItemID.GUAM_SEED, "Guam seed", 1))))
                .farming(new FarmingSnapshot(
                        new HashSet<>(Collections.singletonList("falador")),
                        Collections.emptyMap(), Collections.emptyMap())).build();
        Opportunity verified = new OpportunityEngine().evaluate(ready).get(0);
        assertTrue(verified.isSetupVerified());
        assertTrue(verified.getPreparation().isEmpty());
    }

    @Test
    public void birdhouseTimerNeedsQuestLevelsAndCarriedSetup()
    {
        Map<String, Long> timers = Collections.singletonMap(
                "opportunity:birdhouse", 0L);
        GameData unresolved = GameData.builder(account())
                .recurringOpportunities(new RecurringOpportunitySnapshot(timers))
                .inventory(new ItemsState(Collections.emptyList()))
                .quests(new QuestSnapshot(Collections.emptyMap())).build();
        Opportunity missing = new OpportunityEngine().evaluate(unresolved).get(0);
        assertTrue(!missing.isSetupVerified());
        assertTrue(missing.getPreparation().contains(
                "Complete Bone Voyage for Fossil Island access"));
        assertTrue(missing.getPreparation().contains("Carry 4 regular logs"));
        assertTrue(missing.getPreparation().contains("Carry 40 barley seeds"));

        GameData treeSeeds = GameData.builder(account())
                .recurringOpportunities(new RecurringOpportunitySnapshot(timers))
                .quests(new QuestSnapshot(Collections.singletonMap(
                        "Bone Voyage", QuestStatus.COMPLETE)))
                .inventory(new ItemsState(Arrays.asList(
                        item("Hammer"), item("Chisel"),
                        new ItemState(1, "Clockwork", 4),
                        new ItemState(2, "Logs", 4),
                        new ItemState(ItemID.ACORN, "Acorn", 40)))).build();
        assertTrue(!new OpportunityEngine().evaluate(treeSeeds).get(0)
                .isSetupVerified());

        GameData notedSetup = GameData.builder(account())
                .recurringOpportunities(new RecurringOpportunitySnapshot(timers))
                .quests(new QuestSnapshot(Collections.singletonMap(
                        "Bone Voyage", QuestStatus.COMPLETE)))
                .inventory(new ItemsState(Arrays.asList(
                        item("Hammer"), item("Chisel"),
                        new ItemState(1, "Clockwork", 4),
                        new ItemState(2, "Logs", 4, -1, true),
                        new ItemState(3, "Guam seed", 40, -1, true)))).build();
        Opportunity notes = new OpportunityEngine().evaluate(notedSetup).get(0);
        assertTrue(!notes.isSetupVerified());
        assertTrue(notes.getPreparation().contains("Carry 4 regular logs"));
        assertTrue(notes.getPreparation().contains("Carry 40 barley seeds"));

        GameData ready = GameData.builder(account())
                .recurringOpportunities(new RecurringOpportunitySnapshot(timers))
                .quests(new QuestSnapshot(Collections.singletonMap(
                        "Bone Voyage", QuestStatus.COMPLETE)))
                .inventory(new ItemsState(Arrays.asList(
                        item("Hammer"), item("Chisel"),
                        new ItemState(1, "Clockwork", 4),
                        new ItemState(2, "Logs", 4),
                        new ItemState(3, "Guam seed", 40)))).build();
        assertTrue(new OpportunityEngine().evaluate(ready).get(0).isSetupVerified());
    }

    private static ItemState item(String name)
    {
        return new ItemState(1, name, 1);
    }

    private static AccountSnapshot account()
    {
        return account(Membership.P2P);
    }

    private static AccountSnapshot account(Membership membership)
    {
        return account(membership, 50, 50, 50);
    }

    private static AccountSnapshot account(Membership membership,
            int combat, int hitpoints, int nonCombat)
    {
        Map<Skill, Integer> levels = new java.util.EnumMap<>(Skill.class);
        Map<Skill, Integer> xp = new java.util.EnumMap<>(Skill.class);
        for (Skill skill : Skill.values())
        {
            levels.put(skill, nonCombat);
            xp.put(skill, 0);
        }
        for (Skill skill : Arrays.asList(Skill.ATTACK, Skill.STRENGTH,
                Skill.DEFENCE, Skill.RANGED, Skill.PRAYER, Skill.MAGIC))
            levels.put(skill, combat);
        levels.put(Skill.HITPOINTS, hitpoints);
        return new AccountSnapshot("Test", 0L, 0, "Main", membership, 1, 1, 0L, levels, xp);
    }

    private static java.util.Set<String> opportunityIds(StrategyEngine engine,
            AccountSnapshot account, Map<String, Long> timers)
    {
        StrategyResult result = engine.evaluate(GameData.builder(account)
                        .recurringOpportunities(
                                new RecurringOpportunitySnapshot(timers)).build(),
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.MAX,
                false, false, false, new PreferenceProfile());
        java.util.Set<String> ids = new HashSet<>();
        for (Opportunity opportunity : result.getOpportunities())
            ids.add(opportunity.getId());
        return ids;
    }
}
