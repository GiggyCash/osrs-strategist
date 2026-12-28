package compass;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.Skill;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ResourceDependencyResolverTest extends CatalogHostTest
{
    @Test
    public void catalogContainsBroadDeterministicProductionGraph()
    {
        assertEquals(41, new ResourceDependencyCatalog().size());
    }

    @Test
    public void standardArrowDependenciesUsePlayerFacingArrowtipNames()
    {
        int[] arrows = {ItemID.BRONZE_ARROW, ItemID.IRON_ARROW,
                ItemID.STEEL_ARROW, ItemID.MITHRIL_ARROW,
                ItemID.ADAMANT_ARROW, ItemID.RUNE_ARROW};
        int[] tips = {ItemID.BRONZE_ARROWHEADS, ItemID.IRON_ARROWHEADS,
                ItemID.STEEL_ARROWHEADS, ItemID.MITHRIL_ARROWHEADS,
                ItemID.ADAMANT_ARROWHEADS, ItemID.RUNE_ARROWHEADS};
        String[] names = {"Bronze arrowtips", "Iron arrowtips",
                "Steel arrowtips", "Mithril arrowtips",
                "Adamant arrowtips", "Rune arrowtips"};
        ResourceDependencyCatalog catalog = new ResourceDependencyCatalog();
        for (int i = 0; i < arrows.length; i++)
        {
            int tipId = tips[i];
            ResourceDependency dependency = catalog.forItem(arrows[i]);
            assertTrue(dependency.getAction().contains("arrowtips"));
            DependencyRequirement requirement = dependency.getPrerequisites()
                    .stream().filter(value -> value.getResource() != null
                            && value.getResource().itemId == tipId)
                    .findFirst().orElseThrow(AssertionError::new);
            assertEquals(names[i], requirement.getLabel());
            assertEquals(names[i], requirement.getResource().itemName);
        }
    }

    @Test
    public void simpleAndMultiHopIronChainsResolveInPrerequisiteOrder()
    {
        DependencyResolution simple = resolver().resolve(
                context(1, false, null, null, null),
                new ResourceNeed(ItemID.STEEL_BAR, "Steel bar", 1));
        assertTrue(ids(simple).contains("resource:" + ItemID.IRON_ORE));
        assertTrue(ids(simple).contains("resource:" + ItemID.COAL));

        DependencyResolution multi = resolver().resolve(
                context(1, false, null, null, null),
                new ResourceNeed(ItemID.MCANNONBALL, "Cannonball", 4));
        assertTrue(ids(multi).contains("quest:dwarf-cannon"));
        assertTrue(ids(multi).contains("resource:" + ItemID.STEEL_BAR));
        assertTrue(ids(multi).contains("resource:" + ItemID.IRON_ORE));
        assertEquals("quest:dwarf-cannon", multi.nextAction().getId());
    }

    @Test
    public void branchingAndRepeatedDependenciesAreDeduplicated()
    {
        int root = 900001, leaf = 900002;
        ResourceDependency definition = dependency(
                root, "Make root.", 1, Arrays.asList(
                TestFixtures.dependencyResource(new ResourceNeed(leaf, "Leaf", 1)),
                TestFixtures.dependencyResource(new ResourceNeed(leaf, "Leaf", 1)),
                TestFixtures.dependencyGear("Hammer")));
        DependencyResolution result = resolver(definition).resolve(
                context(1, false, null, null, null),
                new ResourceNeed(root, "Root", 1));
        assertEquals(1, count(ids(result), "resource:" + leaf));
        assertTrue(ids(result).contains("gear:hammer"));
    }

    @Test
    public void cyclesAndDepthLimitsTerminateDeterministically()
    {
        int a = 910001, b = 910002;
        ResourceDependency first = definition(a, b, 1);
        ResourceDependency second = definition(b, a, 1);
        DependencyResolution cycle = resolver(first, second).resolve(
                context(1, false, null, null, null),
                new ResourceNeed(a, "A", 1));
        assertTrue(cycle.isCycleDetected());
        assertTrue(cycle.getNodes().size() <= 4);

        DependencyResolution depth = new ResourceDependencyResolver(
                new ResourceSourceCatalog(),
                new ResourceDependencyCatalog(Arrays.asList(first, second)),
                1, ResourceDependencyResolver.DEFAULT_MAX_NODES)
                .resolve(context(1, false, null, null, null),
                        new ResourceNeed(a, "A", 1));
        assertTrue(depth.isDepthLimited() || depth.isCycleDetected());
    }

    @Test
    public void broadAcyclicGraphsRespectIndependentNodeLimit()
    {
        java.util.ArrayList<ResourceDependency> definitions =
                new java.util.ArrayList<>();
        java.util.ArrayList<DependencyRequirement> children =
                new java.util.ArrayList<>();
        int root = 915000;
        for (int i = 1; i <= 40; i++)
        {
            int child = root + i;
            children.add(TestFixtures.dependencyResource(
                    new ResourceNeed(child, "Child " + i, 1)));
            definitions.add(dependency(child,
                    "Resolve child " + i + ".", 1,
                    Collections.emptyList()));
        }
        definitions.add(dependency(root,
                "Resolve root.", 1, children));

        DependencyResolution result = new ResourceDependencyResolver(
                new ResourceSourceCatalog(),
                new ResourceDependencyCatalog(definitions), 8, 12)
                .resolve(context(1, false, null, null, null),
                        new ResourceNeed(root, "Root", 1));

        assertTrue(result.isNodeLimited());
        assertTrue(result.getNodes().size() <= 12);
    }

    @Test
    public void mainStopsAtPurchaseWhileUnknownIronLeafStaysCheckNeeded()
    {
        ResourceNeed need = new ResourceNeed(920001, "Uncatalogued", 1);
        DependencyResolution main = resolver().resolve(
                context(0, false,
                        new ItemsState(Collections.emptyList(), 1L),
                        null, null), need);
        assertEquals(1, main.getNodes().size());
        assertTrue(main.nextAction().getAction().contains("GE"));

        DependencyResolution iron = resolver().resolve(
                context(1, false, null, null, null), need);
        assertEquals(Confidence.CHECK_NEEDED,
                iron.nextAction().getConfidence());
        assertFalse(iron.nextAction().getAction().trim().isEmpty());
    }

    @Test
    public void groupStorageCountsOnlyWhenEnabledAndObserved()
    {
        int id = 930001;
        ItemsState observed = new ItemsState(true,
                Collections.singletonList(new ItemState(id, "Part", 2)));
        ResourceNeed need = new ResourceNeed(id, "Part", 2);
        DependencyResolution usable = resolver().resolve(
                context(4, true, null, observed, null), need);
        assertEquals(Confidence.VERIFIED,
                usable.getNodes().get(0).getConfidence());

        DependencyResolution disabled = resolver().resolve(
                context(4, false, null, observed, null), need);
        assertEquals(Confidence.CHECK_NEEDED,
                disabled.nextAction().getConfidence());
        DependencyResolution unseen = resolver().resolve(
                context(4, true, null, ItemsState.unknown(), null), need);
        assertEquals(Confidence.CHECK_NEEDED,
                unseen.nextAction().getConfidence());
    }

    @Test
    public void uimIgnoresBankAndSurfacesRetrievalOnlyStorage()
    {
        int id = 940001;
        ItemsState bank = new ItemsState(Collections.singletonList(
                new ItemState(id, "UIM part", 2)), 1L);
        Map<StorageKind, Capability> states =
                new EnumMap<>(StorageKind.class);
        states.put(StorageKind.LOOTING_BAG, Capability.VERIFIED);
        Map<StorageKind, List<ItemState>> contents =
                new EnumMap<>(StorageKind.class);
        contents.put(StorageKind.LOOTING_BAG, Collections.singletonList(
                new ItemState(id, "UIM part", 2)));
        StorageSnapshot storage = new StorageSnapshot(states, contents);

        DependencyResolution result = resolver().resolve(
                context(2, false, bank, null, storage),
                new ResourceNeed(id, "UIM part", 2));
        assertEquals(Confidence.CHECK_NEEDED,
                result.nextAction().getConfidence());
        assertTrue(result.nextAction().getAction().contains("retrieval"));
    }

    @Test
    public void typedWildernessPreferenceControlsReviewedSourceNotes()
    {
        ResourceNeed bones = new ResourceNeed(-1, "Dragon bones", 10);
        String risk = "Green dragons are optional Wilderness sourcing";

        DependencyResolution disabled = resolver().resolveKnownShortfall(
                context(1, false, null, null, null,
                        new ItemsState(Collections.emptyList()), false), bones);
        DependencyResolution enabled = resolver().resolveKnownShortfall(
                context(1, false, null, null, null,
                        new ItemsState(Collections.emptyList()), true), bones);
        DependencyResolution hardcore = resolver().resolveKnownShortfall(
                context(3, false, null, null, null,
                        new ItemsState(Collections.emptyList()), true), bones);

        assertFalse(disabled.nextAction().getAction(),
                disabled.nextAction().getAction().contains(risk));
        assertTrue(enabled.nextAction().getAction(),
                enabled.nextAction().getAction().contains(risk));
        assertFalse(hardcore.nextAction().getAction(),
                hardcore.nextAction().getAction().contains(risk));
    }

    @Test
    public void expensiveDetourIsRejectedForShortSession()
    {
        int root = 950001;
        ResourceDependency expensive = dependency(
                root, "Long detour", 90, Collections.emptyList());
        DependencyResolution result = resolver(expensive).resolve(
                context(1, false, null, null, null),
                new ResourceNeed(root, "Expensive", 1));
        assertTrue(result.isOpportunityCostRejected());
        assertTrue(result.nextAction().getAction().contains("too much"));
    }

    @Test
    public void moltenGlassChainPromotesSeaweedBeforeProcessing()
    {
        DependencyResolution result = resolver().resolve(
                context(1, false, null, null, null),
                new ResourceNeed(ItemID.MOLTEN_GLASS, "Molten glass", 1));
        assertTrue(ids(result).contains("resource:" + ItemID.SODA_ASH));
        assertTrue(ids(result).contains("resource:" + ItemID.SEAWEED));
        assertEquals("resource:" + ItemID.BUCKET_SAND,
                result.nextAction().getId());
        assertTrue(result.getNodes().size() <= 8);
    }

    @Test
    public void observedFlaxCompletesOneBranchOfBowStringChain()
    {
        ItemsState inventory = new ItemsState(
                Collections.singletonList(new ItemState(
                        ItemID.FLAX, "Flax", 1)));
        StrategyContext context = context(1, false, null, null, null,
                inventory);
        DependencyResolution result = resolver().resolve(context,
                new ResourceNeed(ItemID.BOW_STRING, "Bow string", 1));
        assertEquals(Confidence.VERIFIED,
                result.getNodes().stream()
                        .filter(value -> value.getId().equals(
                                "resource:" + ItemID.FLAX))
                        .findFirst().orElseThrow(AssertionError::new)
                        .getConfidence());
    }

    @Test
    public void deterministicRecipeYieldsScaleChildQuantities()
    {
        ItemsState inventory = new ItemsState(Arrays.asList(
                new ItemState(ItemID.STEEL_BAR, "Steel bar", 24),
                new ItemState(ItemID.IRON_ORE, "Iron ore", 1),
                new ItemState(ItemID.COAL, "Coal", 2)));
        DependencyResolution result = resolver().resolve(
                context(1, false, null, null, null, inventory),
                new ResourceNeed(ItemID.MCANNONBALL, "Cannonball", 100));
        ResolvedDependencyNode steel = result.getNodes().stream()
                .filter(value -> value.getId().equals("resource:" + ItemID.STEEL_BAR))
                .findFirst().orElseThrow(AssertionError::new);
        assertEquals(Confidence.CHECK_NEEDED, steel.getConfidence());
        assertEquals(25, steel.getRequiredQuantity());
    }

    @Test
    public void repeatedChildRequirementsAreSummedBeforeTraversal()
    {
        int root = 960001, leaf = 960002;
        ResourceDependency combined = dependency(
                root, "Combine leaf parts.", 1, Arrays.asList(
                TestFixtures.dependencyResource(new ResourceNeed(leaf, "Leaf", 2)),
                TestFixtures.dependencyResource(new ResourceNeed(leaf, "Leaf", 3))));
        ItemsState inventory = new ItemsState(
                Collections.singletonList(new ItemState(leaf, "Leaf", 4)));
        DependencyResolution result = resolver(combined).resolve(
                context(1, false, null, null, null, inventory),
                new ResourceNeed(root, "Root", 1));
        ResolvedDependencyNode node = result.getNodes().stream()
                .filter(value -> value.getId().equals("resource:" + leaf))
                .findFirst().orElseThrow(AssertionError::new);
        assertEquals(5, node.getRequiredQuantity());
    }

    @Test
    public void sharedLeafAcrossBranchesIsDeduplicatedAndSummed()
    {
        int root = 970001, left = 970002, right = 970003, leaf = 970004;
        ResourceDependency rootDefinition = dependency(
                root, "Assemble root.", 1, Arrays.asList(
                TestFixtures.dependencyResource(new ResourceNeed(left, "Left", 1)),
                TestFixtures.dependencyResource(new ResourceNeed(right, "Right", 1))));
        ResourceDependency leftDefinition = definition(left, leaf, 1);
        ResourceDependency rightDefinition = dependency(
                right, "Make right.", 1, Collections.singletonList(
                TestFixtures.dependencyResource(new ResourceNeed(leaf, "Leaf", 2))));
        DependencyResolution result = resolver(rootDefinition,
                leftDefinition, rightDefinition).resolve(
                context(1, false, null, null, null),
                new ResourceNeed(root, "Root", 1));
        assertEquals(1, count(ids(result), "resource:" + leaf));
        ResolvedDependencyNode node = result.getNodes().stream()
                .filter(value -> value.getId().equals("resource:" + leaf))
                .findFirst().orElseThrow(AssertionError::new);
        assertEquals(3, node.getRequiredQuantity());
    }

    private static ResourceDependency definition(int item, int child,
            int cost)
    {
        return dependency(item, "Make " + item, cost,
                Collections.singletonList(TestFixtures.dependencyResource(
                        new ResourceNeed(child, "Child", 1))));
    }

    private static ResourceDependency dependency(int itemId, String action,
            int cost, java.util.List<DependencyRequirement> prerequisites)
    {
        ResourceDependency value = new ResourceDependency();
        value.itemId = itemId;
        value.action = action;
        value.opportunityCost = cost;
        value.outputQuantity = 1;
        value.prerequisites = prerequisites;
        return value;
    }

    private static ResourceDependencyResolver resolver(
            ResourceDependency... definitions)
    {
        ResourceDependencyCatalog catalog = definitions.length == 0
                ? new ResourceDependencyCatalog()
                : new ResourceDependencyCatalog(Arrays.asList(definitions));
        return new ResourceDependencyResolver(new ResourceSourceCatalog(),
                catalog, 8, ResourceDependencyResolver.DEFAULT_MAX_NODES);
    }

    private static StrategyContext context(int type, boolean groupEnabled,
            ItemsState bank, ItemsState group,
            StorageSnapshot storage)
    {
        return context(type, groupEnabled, bank, group, storage,
                new ItemsState(Collections.emptyList()));
    }

    private static StrategyContext context(int type, boolean groupEnabled,
            ItemsState bank, ItemsState group,
            StorageSnapshot storage, ItemsState inventory)
    {
        return context(type, groupEnabled, bank, group, storage,
                inventory, false);
    }

    private static StrategyContext context(int type, boolean groupEnabled,
            ItemsState bank, ItemsState group,
            StorageSnapshot storage, ItemsState inventory,
            boolean allowWilderness)
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
        for (Skill skill : Skill.values()) { levels.put(skill, 50); xp.put(skill, 0); }
        AccountSnapshot account = new AccountSnapshot("Graph", 0L, type, AccountMode.fromTypeCode(type).name(), Membership.P2P, 1, 1000, 0L, levels, xp);
        GameData data = GameData.builder(account)
                .inventory(inventory)
                .bank(bank).groupStorage(group).storage(storage)
                .quests(new QuestSnapshot(Collections.emptyMap())).build();
        return new StrategyContext(data, StrategyMode.BALANCED,
                SessionIntent.QUICK_20_MIN, QuestTolerance.NORMAL, GoalType.MAX,
                groupEnabled, false, allowWilderness,
                new PreferenceProfile());
    }

    private static List<String> ids(DependencyResolution result)
    {
        java.util.ArrayList<String> ids = new java.util.ArrayList<>();
        for (ResolvedDependencyNode node : result.getNodes()) ids.add(node.getId());
        return ids;
    }

    private static int count(List<String> values, String target)
    {
        int count = 0;
        for (String value : values) if (target.equals(value)) count++;
        return count;
    }
}
