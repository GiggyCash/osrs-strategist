package compass;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.runelite.api.Skill;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class UimRecurringPressureServiceTest extends CatalogHostTest
{
    @Test
    public void unchangedFullInventoryCannotManufactureRepeatedPressure()
    {
        UimRecurringPressureService service = service();
        StrategyContext first = context(10_000);

        UimRecurringPressureAssessment one = service.observe(first);
        UimRecurringPressureAssessment duplicate = service.observe(first);

        assertEquals(1, one.getDistinctObservedLayouts());
        assertFalse(one.isRepeated());
        assertEquals(1, duplicate.getDistinctObservedLayouts());
        assertFalse(duplicate.isRepeated());
        assertTrue(one.getBlockedFamilies().contains("pvm"));
        assertTrue(one.getBlockedFamilies().contains("minigames"));
    }

    @Test
    public void distinctLayoutsBlockingMultipleFamiliesBecomeRecurringEvidence()
    {
        UimRecurringPressureService service = service();
        service.observe(context(10_000));
        UimRecurringPressureAssessment repeated = service.observe(
                context(20_000));

        assertEquals(2, repeated.getDistinctObservedLayouts());
        assertTrue(repeated.isRepeated());
    }

    @Test
    public void requirementFreeSkillingAndQuestPressureCanRecur()
    {
        UimRecurringPressureService service = service();
        service.observe(skillingAndQuestContext(30_000));
        UimRecurringPressureAssessment repeated = service.observe(
                skillingAndQuestContext(40_000));

        assertTrue(repeated.getBlockedFamilies().contains("skilling"));
        assertTrue(repeated.getBlockedFamilies().contains("questing"));
        assertTrue(repeated.isRepeated());
    }

    @Test
    public void accountHistoryIsBoundedAndEvictsOldestIdentity()
    {
        UimRecurringPressureService service = service();
        service.observe(context(10_000, 1L));
        assertTrue(service.observe(context(20_000, 1L)).isRepeated());

        for (long accountHash = 2L; accountHash <= 18L; accountHash++)
            service.observe(context(30_000 + (int) accountHash, accountHash));

        assertEquals(1, service.observe(context(10_000, 1L))
                .getDistinctObservedLayouts());
        assertTrue(service.observe(context(40_000, 18L)).isRepeated());
    }

    @Test
    public void skillingViewPrecomputesStaticUimEligibility() throws Exception
    {
        TrainingMethodCatalog catalog = new TrainingMethodCatalog();
        UimRecurringPressureService service = new UimRecurringPressureService(
                new ActivityStrategyKnowledgeCatalog(),
                new MethodStrategyKnowledgeCatalog(), catalog);
        List<CuratedTrainingMethod> expected = uniqueEligible(catalog);
        int sourceCount = concatenated(catalog).size();

        Field field = UimRecurringPressureService.class.getDeclaredField(
                "skillingMethods");
        field.setAccessible(true);
        assertEquals(expected, field.get(service));
        assertTrue(expected.size() < sourceCount);
    }

    @Test
    public void skillingViewCensusRecordsDuplicateCatalogIdentities()
            throws Exception
    {
        TrainingMethodCatalog catalog = new TrainingMethodCatalog();
        List<CuratedTrainingMethod> scanned = concatenated(catalog);
        Set<String> scannedIds = ids(scanned);
        List<CuratedTrainingMethod> eligible = new ArrayList<>();
        for (CuratedTrainingMethod candidate : scanned)
            if (staticallyUimEligible(candidate)) eligible.add(candidate);

        assertEquals(210, scanned.size());
        assertEquals(207, scannedIds.size());
        assertEquals(set("firemaking_f2p_logs", "prayer_f2p_bones",
                "runecraft_f2p_body"), duplicateIds(scanned));
        assertEquals(50, eligible.size());
        assertEquals(49, ids(eligible).size());
        assertEquals(Collections.singleton("prayer_f2p_bones"),
                duplicateIds(eligible));

        List<CuratedTrainingMethod> view = skillingView();
        assertEquals(49, view.size());
        assertEquals(49, ids(view).size());
        assertTrue(ids(view).contains("prayer_f2p_bones"));
        assertTrue(ids(view).contains("firemaking_f2p_logs"));
        assertFalse(ids(view).contains("runecraft_f2p_body"));
    }

    @Test
    public void uniqueSkillingViewPreservesBlockedSkillingOutcomes()
            throws Exception
    {
        TrainingMethodCatalog catalog = new TrainingMethodCatalog();
        MethodStrategyKnowledgeCatalog profiles =
                new MethodStrategyKnowledgeCatalog();
        List<CuratedTrainingMethod> previous = new ArrayList<>();
        for (CuratedTrainingMethod candidate : concatenated(catalog))
            if (staticallyUimEligible(candidate)) previous.add(candidate);
        List<CuratedTrainingMethod> current = skillingView();

        for (AccountSnapshot account : Arrays.asList(
                uimAccount(Membership.P2P, 80, 70, 70, 70),
                uimAccount(Membership.F2P, 40, 40, 40, 40),
                uimAccount(Membership.UNKNOWN, 50, 50, 50, 50),
                uimAccount(Membership.P2P, 50, 1, 50, 10),
                uimAccount(Membership.P2P, 50, 50, 50, 50, 1, 1, 1)))
        {
            for (int free : new int[] {0, 1, 2, 4, 8, 28})
            {
                assertEquals(account.membership() + " free=" + free,
                        blockedSkilling(previous, profiles, account, free),
                        blockedSkilling(current, profiles, account, free));
            }
        }
    }

    private static StrategyContext context(int firstItemId)
    {
        return context(firstItemId, 404L);
    }

    private static UimRecurringPressureService service()
    {
        return new UimRecurringPressureService(
                new ActivityStrategyKnowledgeCatalog(),
                new MethodStrategyKnowledgeCatalog(),
                new TrainingMethodCatalog());
    }

    private static boolean staticallyUimEligible(
            CuratedTrainingMethod candidate)
    {
        TrainingMethod method = candidate == null ? null : candidate.method();
        TrainingMethodMetadata metadata = candidate == null
                ? null : candidate.getMetadata();
        return method != null && metadata != null && metadata.uimFriendly
                && method.confidence == Confidence.VERIFIED
                && method.requirements.isEmpty();
    }

    private static List<CuratedTrainingMethod> concatenated(
            TrainingMethodCatalog catalog)
    {
        List<CuratedTrainingMethod> source = new ArrayList<>();
        for (Skill skill : Skill.values())
        {
            source.addAll(catalog.curatedFor(skill));
            source.addAll(catalog.f2pFor(skill));
        }
        return source;
    }

    private static List<CuratedTrainingMethod> uniqueEligible(
            TrainingMethodCatalog catalog)
    {
        List<CuratedTrainingMethod> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (CuratedTrainingMethod candidate : concatenated(catalog))
            if (staticallyUimEligible(candidate) && seen.add(candidate.method().id))
                result.add(candidate);
        return result;
    }

    @SuppressWarnings("unchecked")
    private static List<CuratedTrainingMethod> skillingView() throws Exception
    {
        UimRecurringPressureService service = service();
        Field field = UimRecurringPressureService.class.getDeclaredField(
                "skillingMethods");
        field.setAccessible(true);
        return (List<CuratedTrainingMethod>) field.get(service);
    }

    private static Set<String> ids(List<CuratedTrainingMethod> methods)
    {
        Set<String> ids = new LinkedHashSet<>();
        for (CuratedTrainingMethod candidate : methods)
            ids.add(candidate.method().id);
        return ids;
    }

    private static Set<String> duplicateIds(List<CuratedTrainingMethod> methods)
    {
        Set<String> seen = new HashSet<>();
        Set<String> duplicates = new LinkedHashSet<>();
        for (CuratedTrainingMethod candidate : methods)
            if (!seen.add(candidate.method().id))
                duplicates.add(candidate.method().id);
        return duplicates;
    }

    private static Set<String> set(String... values)
    {
        return new LinkedHashSet<>(Arrays.asList(values));
    }

    private static boolean blockedSkilling(
            List<CuratedTrainingMethod> methods,
            MethodStrategyKnowledgeCatalog profiles,
            AccountSnapshot account, int free)
    {
        for (CuratedTrainingMethod candidate : methods)
        {
            TrainingMethod method = candidate.method();
            TrainingMethodMetadata metadata = candidate.getMetadata();
            if (!method.supportsLevel(account.level(method.getSkill()))
                    || !AccountBuildPolicy.allowsMethod(account, method)
                    || !ContentAccessRules.isMethodAvailable(method,
                            account.membership())) continue;
            MethodStrategyProfile profile = profiles.profileFor(method,
                    metadata, AccountMode.ULTIMATE_IRONMAN);
            if (profile != null && profile.inventoryFootprint != null
                    && profile.inventoryFootprint
                            .minimumPracticalFreeSlots > free)
                return true;
        }
        return false;
    }

    private static AccountSnapshot uimAccount(Membership membership,
            int prayer, int defence, int magic, int hitpoints)
    {
        return uimAccount(membership, prayer, defence, magic, hitpoints,
                80, 80, 80);
    }

    private static AccountSnapshot uimAccount(Membership membership,
            int prayer, int defence, int magic, int hitpoints,
            int attack, int strength, int ranged)
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
        for (Skill skill : Skill.values())
        {
            levels.put(skill, 50);
            xp.put(skill, 0);
        }
        levels.put(Skill.PRAYER, prayer);
        levels.put(Skill.DEFENCE, defence);
        levels.put(Skill.MAGIC, magic);
        levels.put(Skill.HITPOINTS, hitpoints);
        levels.put(Skill.ATTACK, attack);
        levels.put(Skill.STRENGTH, strength);
        levels.put(Skill.RANGED, ranged);
        return new AccountSnapshot("Pressure", 606L, 2,
                "Ultimate Ironman", membership, 1, 1, 0L, levels, xp);
    }

    private static StrategyContext context(int firstItemId, long accountHash)
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
        for (Skill skill : Skill.values())
        {
            levels.put(skill, 80);
            xp.put(skill, 0);
        }
        AccountSnapshot account = new AccountSnapshot("Pressure", accountHash, 2,
                "Ultimate Ironman", Membership.P2P, 1, 1, 0L,
                levels, xp);
        List<ItemState> inventory = new ArrayList<>();
        for (int slot = 0; slot < 24; slot++)
            inventory.add(new ItemState(firstItemId + slot,
                    "Setup " + slot, 1, slot));
        Map<String, PvmReadiness> readiness = new HashMap<>();
        readiness.put("pvm:tztok_jad", new PvmReadiness("pvm:tztok_jad",
                false, Confidence.CHECK_NEEDED,
                Collections.singletonList("Observed loadout incomplete")));
        GameData data = GameData.builder(account)
                .inventory(new ItemsState(inventory, true))
                .pvm(new PvmSnapshot(readiness))
                .minigames(new MinigameSnapshot(new HashSet<>(
                        Collections.singletonList("tithe-farm")),
                        Collections.emptyMap()))
                .build();
        return new StrategyContext(data, StrategyMode.BALANCED,
                SessionIntent.ONE_HOUR, QuestTolerance.NORMAL,
                GoalType.AUTOMATIC, false, false, false,
                new PreferenceProfile());
    }

    private static StrategyContext skillingAndQuestContext(int firstItemId)
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
        for (Skill skill : Skill.values())
        {
            levels.put(skill, 50);
            xp.put(skill, 0);
        }
        AccountSnapshot account = new AccountSnapshot("Pressure", 505L, 2,
                "Ultimate Ironman", Membership.P2P, 1, 1, 0L,
                levels, xp);
        List<ItemState> inventory = new ArrayList<>();
        for (int slot = 0; slot < 28; slot++)
            inventory.add(new ItemState(firstItemId + slot,
                    "Setup " + slot, 1, slot));
        Map<String, QuestStatus> quests = new HashMap<>();
        quests.put("Waterfall Quest", QuestStatus.NOT_STARTED);
        GameData data = GameData.builder(account)
                .inventory(new ItemsState(inventory, true))
                .quests(new QuestSnapshot(quests))
                .build();
        return new StrategyContext(data, StrategyMode.BALANCED,
                SessionIntent.ONE_HOUR, QuestTolerance.NORMAL,
                GoalType.AUTOMATIC, false, false, false,
                new PreferenceProfile());
    }
}
