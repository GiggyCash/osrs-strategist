package compass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import net.runelite.api.Skill;
import net.runelite.api.gameval.ObjectID;
import org.junit.Test;

public class InfrastructureCandidateProviderTest extends CatalogHostTest
{
    private final InfrastructureMilestoneCatalog catalog =
            new InfrastructureMilestoneCatalog();
    private final InfrastructureCandidateProvider provider =
            new InfrastructureCandidateProvider(catalog,
                    new InfrastructureUnlockValueService(), pressureService());

    @Test
    public void unknownPohGetsOneOwnershipSafeVerificationAction()
    {
        Recommendation candidate = provider.candidates(context(
                AccountMode.ULTIMATE_IRONMAN, Membership.P2P,
                46, 25, null)).get(0);

        assertEquals("verify:poh-build-mode", candidate.getId());
        assertTrue(candidate.getGuidance().getAction().contains("Build mode"));
        assertTrue(new ActionabilityPolicy().canLeadQueue(
                candidate));
    }

    @Test
    public void observedMissingArmourCaseBecomesExactPreparation()
    {
        PohSnapshot roomOnly = LivePohStateReader.snapshotForObjectIds(
                java.util.Collections.singleton(
                        ObjectID.POH_COS_ROOM_ARMOUR_CASE_HOTSPOT));
        List<Recommendation> candidates = provider.candidates(context(
                AccountMode.ULTIMATE_IRONMAN, Membership.P2P,
                46, 25, roomOnly));
        Recommendation armour = candidates.stream()
                .filter(value -> value.getId().endsWith("poh-armour-case"))
                .findFirst().orElseThrow(AssertionError::new);

        assertEquals("Build Oak armour case", armour.getTitle());
        assertTrue(armour.getGuidance().getSupplies().contains("3 oak planks"));
        assertEquals(Confidence.CHECK_NEEDED,
                armour.getConfidence());
        assertTrue(new ActionabilityPolicy().canLeadQueue(
                armour));
    }

    @Test
    public void identicalInfrastructurePropertiesCarryMoreUimValue()
    {
        PohSnapshot empty = LivePohStateReader.snapshotForObjectIds(
                java.util.Collections.emptySet());
        Recommendation main = find(provider.candidates(context(
                AccountMode.MAIN, Membership.P2P, 50, 25, empty)),
                "poh-costume-room");
        Recommendation uim = find(provider.candidates(context(
                AccountMode.ULTIMATE_IRONMAN, Membership.P2P,
                50, 25, empty)), "poh-costume-room");

        assertTrue(uim.getScore() > main.getScore());
        assertTrue(uim.getStrategicValue().getAccountModeFit()
                > main.getStrategicValue().getAccountModeFit());
    }

    @Test
    public void f2pNeverReceivesPohCandidates()
    {
        assertTrue(provider.candidates(context(AccountMode.MAIN,
                Membership.F2P, 99, 99, null)).isEmpty());
    }

    @Test
    public void nonUimAccountsBypassRecurringPressureObservation()
    {
        CountingPressureService pressure = new CountingPressureService();
        InfrastructureCandidateProvider measured =
                new InfrastructureCandidateProvider(catalog,
                        new InfrastructureUnlockValueService(), pressure);
        PohSnapshot empty = LivePohStateReader.snapshotForObjectIds(
                Collections.emptySet());

        for (AccountMode mode : new AccountMode[]{AccountMode.MAIN,
                AccountMode.IRONMAN, AccountMode.HARDCORE_IRONMAN,
                AccountMode.GROUP_IRONMAN})
            assertTrue(!measured.candidates(context(mode, Membership.P2P,
                    50, 25, empty)).isEmpty());

        assertEquals(0, pressure.observations);
    }

    @Test
    public void distinctCrossDomainPressureRaisesOnlyStorageInfrastructure()
    {
        PohSnapshot roomOnly = LivePohStateReader.snapshotForObjectIds(
                Collections.singleton(
                        ObjectID.POH_COS_ROOM_ARMOUR_CASE_HOTSPOT));
        Recommendation firstArmour = find(provider.candidates(
                pressureContext(10_000, roomOnly)), "poh-armour-case");
        Recommendation firstPortal = find(provider.candidates(
                pressureContext(10_000, roomOnly)), "poh-portal-chamber");
        Recommendation secondArmour = find(provider.candidates(
                pressureContext(20_000, roomOnly)), "poh-armour-case");
        Recommendation secondPortal = find(provider.candidates(
                pressureContext(20_000, roomOnly)), "poh-portal-chamber");

        assertTrue(secondArmour.getScore() > firstArmour.getScore());
        assertTrue(secondArmour.getStrategicValue().getEvidenceIds().contains(
                "uim:recurring-inventory-pressure"));
        assertEquals(firstPortal.getScore(), secondPortal.getScore(), 0.001);
    }

    private static Recommendation find(List<Recommendation> values,
            String suffix)
    {
        return values.stream().filter(value -> value.getId().endsWith(suffix))
                .findFirst().orElseThrow(AssertionError::new);
    }

    private static StrategyContext context(AccountMode mode,
            Membership membership, int construction, int magic,
            PohSnapshot poh)
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
        for (Skill skill : Skill.values())
        {
            levels.put(skill, 1);
            xp.put(skill, 0);
        }
        levels.put(Skill.CONSTRUCTION, construction);
        levels.put(Skill.MAGIC, magic);
        AccountSnapshot account = new AccountSnapshot("Infrastructure", 88L,
                type(mode), mode.name(), membership, 1, 1, 0L, levels, xp);
        GameData data = GameData.builder(account)
                .poh(poh).build();
        return new StrategyContext(data, StrategyMode.BALANCED,
                SessionIntent.PICK_FOR_ME, QuestTolerance.NORMAL,
                GoalType.AUTOMATIC, false, false, false,
                new PreferenceProfile());
    }

    private static StrategyContext pressureContext(int firstItemId,
            PohSnapshot poh)
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
        for (Skill skill : Skill.values())
        {
            levels.put(skill, 80);
            xp.put(skill, 0);
        }
        AccountSnapshot account = new AccountSnapshot("Infrastructure", 88L,
                type(AccountMode.ULTIMATE_IRONMAN), "ULTIMATE_IRONMAN",
                Membership.P2P, 1, 1, 0L, levels, xp);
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
                .poh(poh)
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

    private static int type(AccountMode mode)
    {
        for (int type = 0; type <= 6; type++)
            if (AccountMode.fromTypeCode(type) == mode) return type;
        return -1;
    }

    private static UimRecurringPressureService pressureService()
    {
        return new UimRecurringPressureService(
                new ActivityStrategyKnowledgeCatalog(),
                new MethodStrategyKnowledgeCatalog(),
                new TrainingMethodCatalog());
    }

    private static final class CountingPressureService
            extends UimRecurringPressureService
    {
        int observations;

        CountingPressureService()
        {
            super(new ActivityStrategyKnowledgeCatalog(),
                    new MethodStrategyKnowledgeCatalog(),
                    new TrainingMethodCatalog());
        }

        @Override
        public UimRecurringPressureAssessment observe(StrategyContext context)
        {
            observations++;
            return super.observe(context);
        }
    }
}
