package compass;
import lombok.*;
import static net.runelite.api.gameval.ItemID.*;
import static net.runelite.api.Skill.*;
import static java.util.Collections.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.*;
import javax.inject.*;
import net.runelite.api.*;
import net.runelite.client.game.ItemManager;
import net.runelite.client.hiscore.HiscoreSkill;
import net.runelite.client.hiscore.HiscoreSkillType;
import net.runelite.client.plugins.skillcalculator.skills.*;
import static compass.Text.get;

/** High-value abilities loaded from the bundled catalog. */
@Singleton
final class AbilityUnlockCatalog extends IndexedCatalog<AbilityUnlockDefinition>
{
    public static final String PROVENANCE =
            Text.get(129);
    public AbilityUnlockCatalog()
    {
        super(Text.get(130), AbilityUnlockDefinition[].class,
                value -> value.id, Names::slug);
    }
    public AbilityUnlockDefinition get(String id)
    {
        return indexed(Names.slug(id));
    }
    public List<AbilityUnlockDefinition> all() { return values; }
}

/** Sourced activity strategy profiles loaded from the bundled catalog. */
@Singleton
final class ActivityStrategyKnowledgeCatalog
{
    private final List<ActivityStrategyProfile> profiles = unmodifiableList(Arrays.asList(
            BundledCatalogLoader.array(Text.get(88),
                    ActivityStrategyProfile[].class)));

    public ActivityStrategyProfile profileFor(String candidateId, AccountMode mode)
    {
        if (candidateId == null || mode == null) return null;
        ActivityStrategyProfile best = null;
        for (ActivityStrategyProfile profile : profiles)
        {
            if (!profile.supports(mode)
                    || !candidateId.startsWith(profile.getCandidatePrefix())) continue;
            if (best == null || profile.getCandidatePrefix().length()
                    > best.getCandidatePrefix().length()) best = profile;
        }
        return best;
    }
    public List<ActivityStrategyProfile> all() { return profiles; }
}

/** Verified course access data loaded from the bundled catalog. */
@Singleton
class AgilityCourseCatalog extends CatalogStore<AgilityCourseDefinition>
{
    public AgilityCourseCatalog() { super(Text.get(1605), AgilityCourseDefinition[].class); }

    public AgilityCourseDefinition wildernessCourse()
    {
        return find(AgilityCourseDefinition::isWilderness);
    }

}

/** Complete pinned RuneLite diary task/prerequisite catalogue. */
@Singleton
final class DiaryTaskCatalog
{
    public static final int EXPECTED_TASKS = 378;
    public static final String PROVENANCE =
            Text.get(213);
    private static final Pattern SKILL = Pattern.compile(
            Text.get(1616));
    private static final Pattern QUEST = Pattern.compile(
            Text.get(1617));
    private static final Pattern COMBAT = Pattern.compile(
            Text.get(1618));
    private static final Pattern QUEST_POINTS = Pattern.compile(
            Text.get(1619));

    private final List<DiaryTaskDefinition> tasks;

    public DiaryTaskCatalog()
    {
        tasks = unmodifiableList(load());
        if (tasks.size() != EXPECTED_TASKS)
            throw new IllegalStateException("Expected " + EXPECTED_TASKS
                    + Text.get(1128) + tasks.size());
    }

    public List<DiaryTaskDefinition> all() { return tasks; }

    public List<DiaryTaskDefinition> forTier(String region, DiaryTier tier)
    {
        List<DiaryTaskDefinition> result = new ArrayList<>();
        for (DiaryTaskDefinition task : tasks)
            if (task.getRegion().equalsIgnoreCase(region)
                    && task.tier == tier) result.add(task);
        return unmodifiableList(result);
    }

    private static List<DiaryTaskDefinition> load()
    {
        InputStream stream = DiaryTaskCatalog.class.getResourceAsStream(
                Text.get(1620));
        if (stream == null)
            throw new IllegalStateException(Text.get(1129));
        List<DiaryTaskDefinition> result = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                stream, StandardCharsets.UTF_8)))
        {
            String line;
            var number = 0;
            while ((line = reader.readLine()) != null)
            {
                number++;
                if (line.trim().isEmpty() || line.startsWith("#")) continue;
                var fields = line.split("\\t", 4);
                if (fields.length != 4)
                    throw new IllegalStateException(Text.get(1130)
                            + number);
                DiaryTier tier = DiaryTier.valueOf(
                        fields[1].toUpperCase(Locale.ROOT));
                result.add(new DiaryTaskDefinition(fields[0], tier, fields[2],
                        requirements(fields[3])));
            }
        }
        catch (IOException | IllegalArgumentException ex)
        {
            throw new IllegalStateException(Text.get(1131), ex);
        }
        return result;
    }

    private static List<DiaryTaskRequirement> requirements(String raw)
    {
        List<DiaryTaskRequirement> result = new ArrayList<>();
        if (raw.contains(Text.get(1621)))
        {
            result.add(DiaryTaskRequirement.alternative(
                    Text.get(214) + raw));
            return result;
        }
        var skill = SKILL.matcher(raw);
        while (skill.find())
            result.add(DiaryTaskRequirement.skill(
                    Skill.valueOf(skill.group(1)),
                    Integer.parseInt(skill.group(2))));
        var quest = QUEST.matcher(raw);
        while (quest.find())
        {
            var identity = Quest.valueOf(quest.group(1));
            result.add(DiaryTaskRequirement.quest(identity.getName(),
                    Boolean.parseBoolean(quest.group(2))));
        }
        var combat = COMBAT.matcher(raw);
        while (combat.find()) result.add(DiaryTaskRequirement.combat(
                Integer.parseInt(combat.group(1))));
        var points = QUEST_POINTS.matcher(raw);
        while (points.find()) result.add(DiaryTaskRequirement.questPoints(
                Integer.parseInt(points.group(1))));
        return result;
    }
}

/** Verified Farming access evidence loaded from the bundled catalog. */
@Singleton
class FarmingAccessCatalog extends CatalogStore<FarmingAccessDefinition>
{
    public FarmingAccessCatalog() { super(Text.get(1704), FarmingAccessDefinition[].class); }

    public FarmingAccessDefinition forRegion(int regionId)
    {
        return find(value -> value.getRegionIds().contains(regionId));
    }

}

/** Farming run patches loaded from the bundled catalog. */
@Singleton
class FarmingRunCatalog extends CatalogStore<FarmingRunPatchDefinition>
{
    public FarmingRunCatalog() { super(Text.get(218), FarmingRunPatchDefinition[].class); }
    public List<FarmingRunPatchDefinition> forRegion(int regionId)
    {
        return filter(patch -> patch.matchesRegion(regionId));
    }
}

/** Reviewed skill-supply identities; selection and account policy stay in Java. */
@Singleton
class SkillSupplyCatalog extends IndexedCatalog<SkillSupplyCatalog.Definition>
{
    SkillSupplyCatalog()
    {
        super("/content/catalogs/skill-supplies.json", Definition[].class,
                value -> value.key);
        for (Definition value : values) value.validate();
    }

    ResourceRequirement rake() { return fixed("rake"); }
    ResourceRequirement dibber() { return fixed("dibber"); }
    ResourceRequirement spade() { return fixed("spade"); }
    ResourceRequirement potatoSeeds() { return fixed("potato-seeds"); }
    ResourceRequirement watermelonSeeds() { return fixed("watermelon-seeds"); }
    ResourceRequirement runeEssence() { return fixed("rune-essence"); }
    ResourceRequirement herbSeedsForLevel(int level)
    { return unlocked("herb-seeds", level); }
    ResourceRequirement treeSaplingsForLevel(int level)
    { return unlocked("tree-saplings", level); }

    ResourceRequirement altarEntryFor(String methodId)
    {
        Definition value = indexed(methodId);
        return value == null || !methodId.startsWith("runecraft_f2p_")
                ? null : value.requirement();
    }

    private ResourceRequirement fixed(String key)
    {
        return indexed(key).requirement();
    }

    private ResourceRequirement unlocked(String key, int level)
    {
        Definition value = indexed(key);
        if (value == null || value.minimumLevels == null)
            throw new IllegalStateException("Invalid skill supply");
        int count = 0;
        while (count < value.minimumLevels.length
                && level >= value.minimumLevels[count]) count++;
        return new ResourceRequirement(value.id, value.label, value.quantity,
                Arrays.copyOf(value.itemIds, count));
    }

    static final class Definition
    {
        String key, id, label, provenance;
        int quantity;
        int[] itemIds, minimumLevels;

        ResourceRequirement requirement()
        { return new ResourceRequirement(id, label, quantity, itemIds); }

        void validate()
        {
            if (Arrays.asList(key, id, label, provenance).stream()
                    .anyMatch(value -> value == null || value.isBlank())
                    || quantity < 1 || itemIds == null || itemIds.length == 0
                    || Arrays.stream(itemIds).anyMatch(itemId -> itemId <= 0)
                    || minimumLevels != null
                    && (minimumLevels.length != itemIds.length
                    || Arrays.stream(minimumLevels).anyMatch(level -> level < 1)))
                throw new IllegalStateException("Invalid skill-supply definition");
        }
    }
}

/** Gear acquisition chains loaded from the bundled catalog. */
@Singleton
class GearAcquisitionCatalog extends IndexedCatalog<GearAcquisitionRoute>
{
    public static final String PROVENANCE = Text.get(249);
    public GearAcquisitionCatalog()
    {
        super(Text.get(250), GearAcquisitionRoute[].class,
                GearAcquisitionRoute::getItemName, Names::words);
    }
    public GearAcquisitionRoute forItem(String itemName) { return indexed(Names.words(itemName)); }
    public List<GearAcquisitionRoute> all() { return values; }

}

/** Encounter-context gear progression loaded from the bundled catalog. */
@Singleton
class GearProgressionCatalog extends CatalogStore<GearProgressionEntry>
{
    public GearProgressionCatalog() { super(Text.get(295), GearProgressionEntry[].class); }
}

/**
 * Executable subset of the pinned authoritative quest item evidence.
 * Complex prose remains visible as explicit verification rather than guessed.
 */
final class ImportedQuestItemRequirementCatalog extends IndexedCatalog<
        ImportedQuestItemRequirementCatalog.Entry>
{
    private static final String RESOURCE = Text.get(1725);

    public ImportedQuestItemRequirementCatalog()
    {
        super(RESOURCE, Entry[].class, entry -> entry.quest, Names::words);
        for (Entry entry : values)
        {
            if (entry.result == null)
                throw new IllegalStateException(Text.get(1137) + RESOURCE);
            entry.result.freeze();
        }
    }

    public Result resultFor(String questName)
    {
        Entry entry = indexed(Names.words(questName));
        return entry == null ? null : entry.result;
    }

    static final class Entry
    {
        private String quest;
        private Result result;
    }

    /** Immutable executable evidence generated from the pinned source snapshot. */
    public static final class Result
    {
        @Getter private ItemRule expression;
        @Getter private List<String> unresolved;

        private void freeze()
        {
            expression = expression == null ? null : expression.freeze();
            unresolved = unresolved == null ? emptyList()
                    : unmodifiableList(new ArrayList<>(unresolved));
        }

    }
}

/** Audited infrastructure milestones loaded from the bundled catalog. */
@Singleton
final class InfrastructureMilestoneCatalog
        extends IndexedCatalog<InfrastructureMilestone>
{
    public static final String AUDITED_AT = "2026-08-29";
    public static final List<String> PROVENANCE_URLS = unmodifiableList(Arrays.asList(
            Text.get(317),
            Text.get(319),
            Text.get(320),
            Text.get(321),
            Text.get(322),
            Text.get(323),
            Text.get(324),
            Text.get(325),
            Text.get(326)));
    public InfrastructureMilestoneCatalog()
    {
        super(Text.get(318), InfrastructureMilestone[].class,
                InfrastructureMilestone::getId);
    }

    public InfrastructureMilestone get(String id)
    {
        return indexed(id);
    }

    public List<InfrastructureMilestone> all()
    {
        return unmodifiableList(new ArrayList<>(values));
    }
}

/** Deterministic execution profiles loaded from the required bundled catalog. */
@Singleton
class MethodExecutionProfileCatalog extends IndexedCatalog<MethodProfile>
{
    private static final String RESOURCE = Text.get(371);
    public MethodExecutionProfileCatalog()
    {
        super(RESOURCE, MethodProfile[].class, MethodProfile::getMethodId);
        ReviewedActionRecipeCatalog recipes = new ReviewedActionRecipeCatalog();
        for (MethodProfile profile : values)
        {
            if (!profile.validDefinition())
                throw new IllegalStateException(Text.get(1224) + RESOURCE);
            if (profile.reviewedRecipes != null)
            {
                Set<String> seen = new HashSet<>();
                for (String key : profile.reviewedRecipes)
                    if (recipes.recipe(key) == null || !seen.add(key))
                        throw new IllegalStateException("Invalid profile recipe reference: " + key);
            }
            profile.actionTerms = List.copyOf(profile.actionTerms);
            profile.inputs = List.copyOf(profile.inputs);
            if (profile.reviewedRecipes != null)
                profile.reviewedRecipes = List.copyOf(profile.reviewedRecipes);
        }
    }

    public MethodProfile forMethod(String methodId) { return indexed(methodId); }
    public Map<String, MethodProfile> all() { return index; }
}

/** Audited route locations loaded from the bundled catalog. */
@Singleton
final class MethodLocationCatalog extends IndexedCatalog<MethodLocationProfile>
{
    public static final String ECTOFUNTUS_SOURCE = Text.get(373);
    public static final String FRUIT_TREE_SOURCE = Text.get(374);
    public static final String TREE_PATCH_SOURCE = Text.get(375);
    public static final String FLY_FISHING_SOURCE = Text.get(376);
    public MethodLocationCatalog()
    {
        super(Text.get(377), MethodLocationProfile[].class,
                MethodLocationProfile::getMethodId);
    }
    public MethodLocationProfile forMethod(String methodId)
    {
        return indexed(methodId);
    }
    public Map<String, MethodLocationProfile> all() { return index; }
}

/**
 * Indexed sourced method strategy. Shared methods stay shared; material
 * account differences are represented before ranking.
 */
@Singleton
final class MethodStrategyKnowledgeCatalog
{
    private static final Set<AccountMode> ALL_KNOWN =
            EnumSet.allOf(AccountMode.class);
    private final Map<String, List<MethodStrategyProfile>> exact =
            new HashMap<>();
    private final Map<String, MethodStrategyProfile> generated =
            new ConcurrentHashMap<>();
    private final MethodExecutionProfileCatalog executionProfiles =
            new MethodExecutionProfileCatalog();

    public MethodStrategyKnowledgeCatalog()
    {
        for (MethodStrategyProfile profile : BundledCatalogLoader.array(
                Text.get(384),
                MethodStrategyProfile[].class))
        {
            if (profile.methodId == null || profile.tier == null)
                throw new IllegalStateException(Text.get(385));
            addExact(profile);
        }
    }

    public MethodStrategyProfile profileFor(TrainingMethod method,
            TrainingMethodMetadata metadata, AccountMode mode)
    {
        return profileFor(method, metadata, mode, null);
    }

    public MethodStrategyProfile profileFor(TrainingMethod method,
            TrainingMethodMetadata metadata, AccountMode mode,
            BankingMode reviewedBanking)
    {
        if (method == null || metadata == null || mode == null) return null;
        List<MethodStrategyProfile> specific = exact.get(
                method.id);
        if (specific != null)
        {
            MethodStrategyProfile selected = null;
            for (MethodStrategyProfile profile : specific)
                if (profile.supports(mode)
                        && (selected == null || profile.tier.ordinal()
                                < selected.tier.ordinal()))
                    selected = profile;
            if (selected == null || reviewedBanking == null
                    || selected.bankingBehavior == reviewedBanking) return selected;
            return new MethodStrategyProfile(selected.methodId, selected.tier,
                    selected.accountModes, reviewedBanking, selected.inventoryFootprint,
                    selected.accountValueFit, selected.playerReason, selected.sources);
        }

        var bankLoop = reviewedBanking == BankingMode.CONVENTIONAL_BANK_LOOP
                || reviewedBanking == null && method.conventionalBankLoop;
        if (mode == AccountMode.UNKNOWN && bankLoop) return null;
        if (mode.isUltimateIronman()
                && (bankLoop || !metadata.uimFriendly)) return null;

        var modes = EnumSet.copyOf(ALL_KNOWN);
        if (!metadata.uimFriendly || bankLoop)
            modes.remove(AccountMode.ULTIMATE_IRONMAN);
        if (!modes.contains(mode)) return null;

        var banking = reviewedBanking == null
                ? bankLoop ? BankingMode.CONVENTIONAL_BANK_LOOP : BankingMode.NONE
                : reviewedBanking;
        var key = mode.name() + ':' + banking + ':' + method.id;
        return generated.computeIfAbsent(key, ignored -> genericProfile(
                method, metadata, mode, banking, modes,
                executionProfiles.forMethod(method.id)));
    }

    private static MethodStrategyProfile genericProfile(TrainingMethod method,
            TrainingMethodMetadata metadata, AccountMode mode,
            BankingMode banking, Set<AccountMode> modes,
            MethodProfile executionProfile)
    {
        Source source = accountSkillSource(
                method.getSkill(), mode, metadata.isFreeToPlayAllowed());
        String reason = metadata.selfSourceFriendly && mode.isIronLike()
                ? Text.get(386)
                : Text.get(387);
        return new MethodStrategyProfile(method.id,
                KnowledgeTier.VERIFIED_SHARED, modes,
                banking,
                typedFootprint(method, metadata, executionProfile),
                metadata.selfSourceFriendly && mode.isIronLike() ? 0.55 : 0.35,
                reason, singletonList(source));
    }

    /**
     * Conservative family defaults use typed skill/input/setup properties.
     * Account-specific routes with materially different behavior stay in the
     * exact sourced records above; method names and IDs never change a
     * footprint.
     */
    private static InventoryFootprint typedFootprint(
            TrainingMethod method, TrainingMethodMetadata metadata,
            MethodProfile executionProfile)
    {
        var tearsDown = method.getSetupMinutes() >= 8;
        switch (method.getSkill())
        {
            case AGILITY:
            case ATTACK:
            case STRENGTH:
            case DEFENCE:
            case HITPOINTS:
            case RANGED:
            case MAGIC:
            case SLAYER:
            case THIEVING:
                return new InventoryFootprint(0, 0, 0,
                        InventoryFlow.NEUTRAL, tearsDown);
            case MINING:
            case FISHING:
            case WOODCUTTING:
                return new InventoryFootprint(1, 1, 0,
                        InventoryFlow.GROWS_NONSTACKABLE_OUTPUTS, tearsDown);
            case HUNTER:
                return new InventoryFootprint(3, 2, 1,
                        InventoryFlow.GROWS_NONSTACKABLE_OUTPUTS, tearsDown);
            default:
                break;
        }
        boolean consumesInputs = executionProfile != null
                && !executionProfile.inputs.isEmpty();
        return new InventoryFootprint(2, 1, 1,
                consumesInputs ? InventoryFlow.REPLACES_INPUTS_WITH_OUTPUTS
                        : InventoryFlow.NEUTRAL,
                tearsDown);
    }

    private static Source accountSkillSource(
            Skill skill, AccountMode mode, boolean f2p)
    {
        if (skill == Skill.SAILING)
            return Source.SAILING_TRAINING;
        if (skill == null || mode == null || !mode.isIronLike())
            return f2p ? Source.F2P_SKILL_TRAINING
                    : Source.GENERAL_SKILL_TRAINING;
        var prefix = mode.isUltimateIronman()
                ? "UIM_" : "IRONMAN_";
        try
        {
            return Source.valueOf(prefix + skill.name());
        }
        catch (IllegalArgumentException absentSpecializedGuide)
        {
            return mode.isUltimateIronman()
                    ? Source.UIM_SKILL_GUIDES
                    : Source.IRONMAN_SKILL_GUIDES;
        }
    }

    private void addExact(MethodStrategyProfile profile)
    {
        exact.computeIfAbsent(profile.methodId,
                ignored -> new ArrayList<>()).add(profile);
    }
}

/** Minigame definitions loaded from the bundled catalog. */
@Singleton
class MinigameCatalog extends CatalogStore<MinigameDefinition>
{
    public MinigameCatalog() { super(Text.get(1808), MinigameDefinition[].class); }
    public MinigameDefinition byId(String id)
    {
        return id == null ? null : find(value -> id.equals(value.id));
    }
}

/** Exact minigame setup profiles loaded from the bundled catalog. */
final class MinigameSetupCatalog extends IndexedCatalog<MinigameSetupProfile>
{
    public MinigameSetupCatalog()
    {
        super(Text.get(383), MinigameSetupProfile[].class,
                MinigameSetupProfile::getActivityId);
    }

    public MinigameSetupProfile forActivity(String id) { return indexed(id); }
    public int size() { return index.size(); }
}

/** Qualitative money-making methods loaded from the bundled catalog. */
@Singleton
class MoneyMakingCatalog extends CatalogStore<MoneyMakingDefinition>
{
    public MoneyMakingCatalog() { super(Text.get(1734), MoneyMakingDefinition[].class); }
    public List<MoneyMakingDefinition> forAccount(AccountMode mode)
    {
        return filter(method -> method.supports(mode));
    }
}

/** Persistent method objectives loaded from the bundled catalog. */
@Singleton
class ProgressionObjectiveCatalog extends CatalogStore<ProgressionObjectiveDefinition>
{
    public ProgressionObjectiveCatalog() { super(Text.get(440), ProgressionObjectiveDefinition[].class); }
    public ProgressionObjectiveDefinition forMethod(String methodId)
    {
        return methodId == null ? null
                : find(value -> methodId.equals(value.methodId));
    }
}

/** RuneLite boss identities enriched by the audited bundled safety catalog. */
@Singleton
class PvmActivityCatalog extends IndexedCatalog<PvmActivity>
{
    private static final Set<String> PREPARATION_IDS =
            new PvmPreparationProfileCatalog().index.keySet();
    public PvmActivityCatalog()
    {
        super(Text.get(1831), PvmActivity[].class, PvmActivity::getId);
        Set<String> currentBosses = new HashSet<>();
        for (HiscoreSkill skill : HiscoreSkill.values())
            if (skill.getType() == HiscoreSkillType.BOSS)
                currentBosses.add("pvm:" + skill.name().toLowerCase(Locale.ROOT));
        // New RuneLite identities stay unavailable until reviewed; a removed
        // identity still fails so stale bundled guidance cannot silently ship.
        if (!currentBosses.containsAll(index.keySet()))
            throw new IllegalStateException(Text.get(1201));
        for (PvmActivity value : values)
            if (value.curatedReadinessProfile
                    && !PREPARATION_IDS.contains(value.id))
                throw new IllegalStateException(value.id);
    }

    public List<PvmActivity> all() { return values; }
    public PvmActivity byId(String id) { return indexed(id); }
    public PvmActivity match(String raw)
    {
        if (raw == null) return null;
        var key = normalize(raw);
        for (PvmActivity value : values)
            if (normalize(value.id).equals(key)
                    || normalize(value.getName()).equals(key)) return value;
        return null;
    }
    public boolean hasCuratedReadinessProfile(String id)
    {
        PvmActivity value = id == null ? null
                : indexed(id.toLowerCase(Locale.ROOT));
        return value != null && value.curatedReadinessProfile;
    }
    public int curatedReadinessProfileCount()
    {
        int count = 0;
        for (PvmActivity value : values)
            if (value.curatedReadinessProfile) count++;
        return count;
    }
    private static String normalize(String value)
    {
        return value.toLowerCase(Locale.ROOT).replace("pvm:", "")
                .replaceAll("[^a-z0-9]+", "_").replaceAll("_+", "_")
                .replaceAll("^_|_$", "");
    }
}

/** Fully locally-verifiable subset; other encounters retain readiness floors. */
@Singleton
class PvmEvidenceProfileCatalog extends IndexedCatalog<PvmEvidenceProfile>
{
    public PvmEvidenceProfileCatalog()
    {
        super("/content/catalogs/pvm-evidence-profiles.json",
                PvmEvidenceProfile[].class,
                PvmEvidenceProfile::getActivityId,
                value -> value.toLowerCase(Locale.ROOT));
        for (PvmEvidenceProfile profile : values) profile.freeze();
    }

    public PvmEvidenceProfile forActivity(String id)
    {
        return id == null ? null : indexed(id.toLowerCase(Locale.ROOT));
    }

    public int size() { return values.size(); }
}

/** Reviewable PvM preparation evidence loaded from the bundled catalog. */
@Singleton
class PvmPreparationProfileCatalog extends IndexedCatalog<PvmPreparationProfile>
{
    public static final String PROVENANCE =
            Text.get(441);
    private static final String RESOURCE = Text.get(442);
    public PvmPreparationProfileCatalog()
    {
        super(RESOURCE, PvmPreparationProfile[].class,
                PvmPreparationProfile::getActivityId);
        for (PvmPreparationProfile profile : values) if (profile.getChecks() == null
                || invalidLevels(profile.readinessSkills)
                || invalidLevels(profile.alternativeReadinessSkills))
            throw new IllegalStateException(Text.get(1164) + RESOURCE);
    }

    public PvmPreparationProfile forActivity(String id) { return indexed(id); }
    public Map<String, PvmPreparationProfile> all() { return index; }

    private static boolean invalidLevels(Map<Skill, Integer> levels)
    {
        return levels != null && (levels.isEmpty() || levels.entrySet().stream()
                .anyMatch(entry -> entry.getKey() == null
                        || entry.getValue() == null || entry.getValue() <= 1));
    }
}

/** Curated quest knowledge plus fail-closed authoritative enrichment. */
@Singleton
class QuestKnowledgeCatalog extends IndexedCatalog<QuestDefinition>
{
    private static final String RESOURCE = Text.get(558);

    public QuestKnowledgeCatalog()
    {
        super(RESOURCE, QuestDefinition[].class,
                QuestDefinition::getName, Names::words);
    }

    public QuestDefinition definitionFor(String name)
    {
        return indexed(Names.words(name));
    }
    public Map<String, QuestDefinition> all() { return index; }

}

/** High-value quest weighting loaded from the bundled catalog. */
@Singleton
class QuestPriorityCatalog
        extends IndexedCatalog<QuestPriorityCatalog.QuestPriority>
{
    public QuestPriorityCatalog()
    {
        super(Text.get(559), QuestPriority[].class,
                QuestPriority::getName, Names::words);
    }

    public QuestPriority priorityFor(String questName)
    {
        return indexed(Names.words(questName));
    }
    public Map<String, QuestPriority> snapshot() { return index; }


    @Getter
    public static final class QuestPriority
    {
        private String name;
        private double scoreBonus;
        private String reason;
    }
}

/** Deterministic recipe graph loaded from the bundled catalog. */
@Singleton
class ResourceDependencyCatalog
{
    private final Map<Integer, ResourceDependency> definitions;
    private final Map<String, ResourceDependency> definitionsByName;

    public ResourceDependencyCatalog()
    {
        this(Arrays.asList(BundledCatalogLoader.array(
                Text.get(598),
                ResourceDependency[].class)));
    }

    ResourceDependencyCatalog(List<ResourceDependency> values)
    {
        Map<Integer, ResourceDependency> byId = new LinkedHashMap<>();
        Map<String, ResourceDependency> byName = new LinkedHashMap<>();
        if (values != null)
            for (ResourceDependency value : values)
            {
                if (value == null) continue;
                if (byId.put(value.itemId, value) != null)
                    throw new IllegalStateException(Text.get(1170) + value.itemId);
                var name = Names.words(value.itemName);
                if (!name.isEmpty()) byName.put(name, value);
            }
        definitions = unmodifiableMap(byId);
        definitionsByName = unmodifiableMap(byName);
    }

    public ResourceDependency forItem(int itemId) { return definitions.get(itemId); }
    public ResourceDependency forItemName(String itemName)
    {
        return definitionsByName.get(Names.words(itemName));
    }
    public int size() { return definitions.size(); }

}

/** Common progression resource routes loaded from the bundled catalog. */
@Singleton
class ResourceSourceCatalog extends CatalogStore<ResourceSource>
{
    private static final String RESOURCE = Text.get(708);

    public ResourceSourceCatalog()
    {
        super(RESOURCE, ResourceSource[].class);
        for (ResourceSource source : values)
            if (source.id == null || source.getNameTokens() == null)
                throw new IllegalStateException(Text.get(1171) + RESOURCE);
    }

    public List<ResourceSource> match(String itemName)
    {
        var normalized = normalize(itemName);
        if (normalized.isEmpty()) return emptyList();
        List<ResourceSource> result = new ArrayList<>();
        for (ResourceSource source : values)
        {
            if ("raw-fish".equals(source.id) && !normalized.startsWith("raw ")) continue;
            if ("cooked-food".equals(source.id) && normalized.startsWith("raw ")) continue;
            for (String token : source.getNameTokens())
                if (containsPhrase(normalized, normalize(token)))
                {
                    result.add(source);
                    break;
                }
        }
        return unmodifiableList(result);
    }

    public List<String> suggestions(String itemName, AccountMode mode,
            Membership membership, boolean allowWilderness)
    {
        List<String> result = new ArrayList<>();
        for (ResourceSource source : match(itemName))
        {
            if (source.wilderness && !allowWilderness) continue;
            if (mode.isHardcore()
                    && source.riskLevel == RiskLevel.HIGH) continue;
            String route = membership == Membership.P2P
                    ? memberRoute(source, mode) : freeToPlayRoute(source, itemName, mode);
            if (route != null && !route.trim().isEmpty() && !result.contains(route))
                result.add(route);
            if (result.size() >= 4) break;
        }
        return unmodifiableList(result);
    }

    private static String memberRoute(ResourceSource source, AccountMode mode)
    {
        if (mode.isUltimateIronman()) return source.getUimRoute();
        if (mode != null && mode.isIronLike()) return source.getIronRoute();
        return source.getMainRoute();
    }

    private static String freeToPlayRoute(ResourceSource source,
            String itemName, AccountMode mode)
    {
        var normalized = normalize(itemName);
        var explicitlySafe = false;
        for (String safeName : source.getFreeToPlayItemNames())
            if (normalized.equals(normalize(safeName)))
            {
                explicitlySafe = true;
                break;
            }
        if (!explicitlySafe) return null;
        if (mode.isUltimateIronman()) return source.getFreeToPlayUimRoute();
        if (mode != null && mode.isIronLike()) return source.getFreeToPlayIronRoute();
        return source.getFreeToPlayMainRoute();
    }

    private static boolean containsPhrase(String value, String phrase)
    {
        if (phrase.isEmpty()) return false;
        return (" " + value + " ").contains(" " + phrase + " ");
    }

    private static String normalize(String value)
    {
        return value == null ? "" : value.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9']+", " ").trim();
    }
}

/**
 * Adapts RuneLite's maintained skill-calculator action enums into Compass.
 * The enum types are wired explicitly because Plugin Hub review forbids Java
 * reflection; their maintained {@code values()} still provide the full catalog.
 */
@Singleton
class RuneLiteSkillActionCatalog
{
    private final ItemManager itemManager;
    private final Map<Skill, SkillAction[]> actionsBySkill = new LinkedHashMap<>();

    @Inject
    public RuneLiteSkillActionCatalog(ItemManager itemManager)
    {
        this.itemManager = itemManager;
        seedClassMap();
    }

    /** Test/diagnostic constructor. Membership remains UNKNOWN without ItemManager. */
    public RuneLiteSkillActionCatalog()
    {
        this.itemManager = null;
        seedClassMap();
    }

    public List<ActionDef> actionsFor(Skill skill)
    {
        var constants = actionsBySkill.get(skill);
        if (constants == null) return emptyList();
        List<ActionDef> actions = new ArrayList<>();
        for (SkillAction action : constants)
        {
            var enumValue = (Enum<?>) action;
            String id = "runelite:" + skill.name().toLowerCase(Locale.ROOT)
                    + ":" + enumValue.name().toLowerCase(Locale.ROOT);
            String name = itemManager == null ? pretty(skill, enumValue.name())
                    : action.getName(itemManager);
            Membership membership = itemManager == null
                    ? Membership.UNKNOWN
                    : action.isMembers(itemManager)
                            ? Membership.P2P : Membership.F2P;
            actions.add(new ActionDef(
                    skill,
                    id,
                    name,
                    CurrentLiveSkillActionOverrides.level(id, action.getLevel()),
                    CurrentLiveSkillActionOverrides.xp(id, action.getXp()),
                    null,
                    membership,
                    action.getIcon()));
        }
        return unmodifiableList(actions);
    }

    private void seedClassMap()
    {
        actionsBySkill.put(Skill.AGILITY, AgilityAction.values());
        actionsBySkill.put(COOKING, CookingAction.values());
        actionsBySkill.put(CONSTRUCTION, ConstructionAction.values());
        actionsBySkill.put(CRAFTING, CraftingAction.values());
        actionsBySkill.put(FARMING, FarmingAction.values());
        actionsBySkill.put(FIREMAKING, FiremakingAction.values());
        actionsBySkill.put(Skill.FISHING, FishingAction.values());
        actionsBySkill.put(FLETCHING, FletchingAction.values());
        actionsBySkill.put(HERBLORE, HerbloreAction.values());
        actionsBySkill.put(Skill.HUNTER, HunterAction.values());
        actionsBySkill.put(Skill.MAGIC, MagicAction.values());
        actionsBySkill.put(Skill.MINING, MiningAction.values());
        actionsBySkill.put(PRAYER, PrayerAction.values());
        actionsBySkill.put(RUNECRAFT, RunecraftAction.values());
        actionsBySkill.put(SMITHING, SmithingAction.values());
        actionsBySkill.put(Skill.THIEVING, ThievingAction.values());
        actionsBySkill.put(Skill.WOODCUTTING, WoodcuttingAction.values());
    }

    private static String pretty(Skill skill, String value)
    {
        var text = value.toLowerCase(Locale.ROOT).replace('_', ' ');
        if (skill == HERBLORE
                && (text.endsWith(" 3") || text.endsWith(" 4")))
            text = text.substring(0, text.length() - 2)
                    + "(" + text.charAt(text.length() - 1) + ")";
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}

/**
 * Current standard Slayer-master requirements and point economics.
 *
 * <p>Sources: https://oldschool.runescape.wiki/w/Slayer_Master and
 * https://oldschool.runescape.wiki/w/Slayer_training (verified 2026-08-28).
 * Diary point boosts are intentionally not assumed without live diary state.</p>
 */
@Singleton
class SlayerMasterCatalog extends CatalogStore<SlayerMasterProfile>
{
    public SlayerMasterCatalog()
    {
        super(Text.get(1948), SlayerMasterProfile[].class);
    }

    public List<SlayerMasterProfile> all()
    {
        return values;
    }

    public SlayerMasterProfile byId(String id)
    {
        var key = Names.words(id);
        for (SlayerMasterProfile profile : values)
            if (Names.words(profile.id).equals(key)) return profile;
        return null;
    }

    public SlayerMasterProfile match(String name)
    {
        var key = Names.words(name);
        if (key.isEmpty()) return null;
        for (SlayerMasterProfile profile : values)
        {
            if (Names.words(profile.id).equals(key)) return profile;
            for (String alias : profile.getNames())
                if (Names.words(alias).equals(key)) return profile;
        }
        return null;
    }

    public List<SlayerMasterProfile> eligible(StrategyContext context)
    {
        if (context == null || context.data() == null
                || context.data().account() == null) return emptyList();
        var account = context.data().account();
        if (account.membership() != Membership.P2P)
            return emptyList();
        var combat = combatLevel(account);
        var slayer = account.level(SLAYER);
        var quests = context.data().quests();
        List<SlayerMasterProfile> result = new ArrayList<>();
        for (SlayerMasterProfile profile : values)
        {
            // Spria has Turael's zero-point pool plus Sourhogs but cannot
            // replace another master's task. Without a proximity goal Turael's
            // replacement flexibility strictly dominates her for a new task.
            if ("spria".equals(profile.id)) continue;
            if (profile.wilderness && !context.allowsWilderness()) continue;
            if ("mortimer".equals(profile.id))
            {
                var live = context.data().slayer();
                boolean capeIntroduction = slayer >= 99 && live != null
                        && Boolean.TRUE.equals(live.isMortimerIntroduced());
                if (!capeIntroduction && (combat < profile.getMinimumCombat()
                        || slayer < profile.getMinimumSlayer())) continue;
            }
            else if (combat < profile.getMinimumCombat()
                    || slayer < profile.getMinimumSlayer()) continue;
            if (profile.requiredQuest != null
                    && !questRequirementMet(profile, quests)) continue;
            result.add(profile);
        }
        return result;
    }

    private static boolean questRequirementMet(SlayerMasterProfile profile,
            QuestSnapshot quests)
    {
        if (quests == null) return false;
        var status = quests.statusOf(profile.requiredQuest);
        return status == QuestStatus.COMPLETE
                || profile.isQuestStartSufficient()
                && status == QuestStatus.IN_PROGRESS;
    }

    static int combatLevel(AccountSnapshot account)
    {
        double base = .25 * (account.level(DEFENCE) + account.level(HITPOINTS)
                + Math.floor(account.level(PRAYER) / 2.0));
        double melee = .325 * (account.level(ATTACK) + account.level(STRENGTH));
        double ranged = .325 * Math.floor(account.level(RANGED) * 1.5);
        double magic = .325 * Math.floor(account.level(MAGIC) * 1.5);
        return (int) Math.floor(base + Math.max(melee, Math.max(ranged, magic)));
    }

}

/** Stable task mechanics loaded from the required bundled catalog. */
@Singleton
class SlayerTaskProfileCatalog extends CatalogStore<SlayerTaskProfile>
{
    private static final String RESOURCE = Text.get(892);

    public SlayerTaskProfileCatalog()
    {
        super(RESOURCE, SlayerTaskProfile[].class);
        for (SlayerTaskProfile profile : values)
            if (profile.id == null || profile.getAliases() == null
                    || profile.getAliases().isEmpty())
                throw new IllegalStateException(Text.get(1184) + RESOURCE);
    }

    public SlayerTaskProfile profileFor(String taskName)
    {
        var normalized = Names.lower(taskName);
        if (normalized.isEmpty()) return null;
        // Exact aliases must win globally before compatibility substring
        // matching, otherwise "Hobgoblins" can resolve as "Goblins".
        for (SlayerTaskProfile profile : values)
            for (String alias : profile.getAliases())
                if (normalized.equals(Names.lower(alias))) return profile;
        for (SlayerTaskProfile profile : values)
            for (String alias : profile.getAliases())
                if (normalized.contains(Names.lower(alias))
                        || Names.lower(alias).contains(normalized)) return profile;
        return null;
    }

    public List<SlayerTaskProfile> all() { return values; }

}

/** Reviewed Slayer task strategy loaded from the bundled catalog. */
@Singleton
class SlayerTaskStrategicCatalog extends IndexedCatalog<SlayerStrategy>
{
    private static final String RESOURCE = Text.get(893);
    private final SlayerTaskProfileCatalog taskProfiles;

    @Inject
    public SlayerTaskStrategicCatalog(SlayerTaskProfileCatalog taskProfiles)
    {
        super(RESOURCE, SlayerStrategy[].class,
                SlayerStrategy::getTaskProfileId);
        this.taskProfiles = taskProfiles == null ? new SlayerTaskProfileCatalog() : taskProfiles;
    }

    public SlayerTaskStrategicCatalog() { this(new SlayerTaskProfileCatalog()); }

    public SlayerStrategy profileFor(String taskName)
    {
        var mechanics = taskProfiles.profileFor(taskName);
        return mechanics == null ? null : indexed(mechanics.id);
    }

    public int size() { return index.size(); }
    public Collection<SlayerStrategy> all() { return index.values(); }

    public boolean isWildernessBound(String taskName)
    {
        var mechanics = taskProfiles.profileFor(taskName);
        if (mechanics == null) return false;
        var profile = indexed(mechanics.id);
        return mechanics.isIntrinsicWilderness()
                || (profile != null && profile.isDirectEncounter()
                        && profile.inherentRisk == RiskLevel.HIGH);
    }
}

/** Single indexed source for legacy, curated, and explicitly F2P training routes. */
@Singleton
class TrainingMethodCatalog
{
    public static final String PROVENANCE = Text.get(215);
    public static final String AUDITED_THROUGH = "2026-08-25";

    private final Map<Skill, List<TrainingMethod>> legacy = new EnumMap<>(Skill.class);
    private final Map<Skill, List<CuratedTrainingMethod>> curated = new EnumMap<>(Skill.class);
    private final Map<Skill, List<CuratedTrainingMethod>> f2p = new EnumMap<>(Skill.class);

    public TrainingMethodCatalog()
    {
        for (TrainingMethod method : BundledCatalogLoader.array(
                Text.get(897), TrainingMethod[].class))
        {
            if (method.id == null || method.getSkill() == null)
                throw invalid(Text.get(897));
            legacy.computeIfAbsent(method.getSkill(), ignored -> new ArrayList<>()).add(method);
        }
        loadCurated(Text.get(216), curated, true);
        loadCurated(Text.get(217), f2p, false);
        freeze(legacy);
        freeze(curated);
        freeze(f2p);
    }

    public List<TrainingMethod> legacyFor(Skill skill)
    {
        return legacy.getOrDefault(skill, emptyList());
    }

    public List<CuratedTrainingMethod> curatedFor(Skill skill)
    {
        return curated.getOrDefault(skill, emptyList());
    }

    public List<CuratedTrainingMethod> f2pFor(Skill skill)
    {
        return f2p.getOrDefault(skill, emptyList());
    }

    boolean legacyOnly() { return false; }

    private static void loadCurated(String resource,
            Map<Skill, List<CuratedTrainingMethod>> target, boolean metadataRequired)
    {
        for (CuratedTrainingMethod value : BundledCatalogLoader.array(
                resource, CuratedTrainingMethod[].class))
        {
            TrainingMethod method = value == null ? null : value.method();
            if (method == null || method.getSkill() == null || method.id == null
                    || metadataRequired && value.getMetadata() == null)
                throw invalid(resource);
            target.computeIfAbsent(method.getSkill(), ignored -> new ArrayList<>()).add(value);
        }
    }

    private static <T> void freeze(Map<Skill, List<T>> values)
    {
        for (Map.Entry<Skill, List<T>> entry : values.entrySet())
            entry.setValue(unmodifiableList(entry.getValue()));
    }

    private static IllegalStateException invalid(String resource)
    {
        return new IllegalStateException(Text.get(1132) + resource);
    }
}

/** Audited exact routes that can be derived from ordinary live account state. */
@Singleton
final class TravelRouteEvidenceCatalog
{
    private final Map<String, RouteEvidence> definitions =
            new LinkedHashMap<>();

    public TravelRouteEvidenceCatalog()
    {
        add(new RouteEvidence(
                Text.get(1587), "The Grand Tree",
                emptyList()));
        add(new RouteEvidence("ectophial", "Ghosts Ahoy",
                Arrays.asList("Ectophial")));
    }

    public RouteEvidence get(String id)
    {
        return id == null ? null : definitions.get(id);
    }

    public Map<String, RouteEvidence> all()
    {
        return unmodifiableMap(definitions);
    }

    private void add(RouteEvidence definition)
    {
        if (definitions.put(definition.getRouteId(), definition) != null)
            throw new IllegalStateException(Text.get(1188)
                    + definition.getRouteId());
    }
}
