package compass;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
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
        List<CuratedTrainingMethod> expected = new ArrayList<>();
        int sourceCount = 0;
        for (Skill skill : Skill.values())
        {
            List<CuratedTrainingMethod> source = new ArrayList<>();
            source.addAll(catalog.curatedFor(skill));
            source.addAll(catalog.f2pFor(skill));
            sourceCount += source.size();
            for (CuratedTrainingMethod candidate : source)
                if (staticallyUimEligible(candidate)) expected.add(candidate);
        }

        Field field = UimRecurringPressureService.class.getDeclaredField(
                "skillingMethods");
        field.setAccessible(true);
        assertEquals(expected, field.get(service));
        assertTrue(expected.size() < sourceCount);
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
