package compass;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.Skill;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class QuestPlanningEngineTest extends CatalogHostTest
{
    private final QuestCandidateProvider provider = TestFixtures.questCandidateProvider(
            new QuestPriorityCatalog(), new QuestKnowledgeCatalog(),
            TestFixtures.questRequirementResolver());

    @Test
    public void fullyModeledF2pQuestCanBecomeActionable()
    {
        Recommendation candidate = only(data(account(Membership.F2P,
                40, 40, 40), "Rune Mysteries", QuestStatus.NOT_STARTED,
                Collections.emptyList()));
        assertEquals(Confidence.VERIFIED, candidate.getConfidence());
        assertTrue(candidate.getGuidance().getAction().contains("Start Rune Mysteries"));
        assertTrue(candidate.getGuidance().getLocation().contains("Duke Horacio"));
        assertTrue(candidate.getGuidance().getSupplies().contains("Quest Helper"));
    }

    @Test
    public void ownedQuestItemsResolveButMissingItemsGiveConcretePreparation()
    {
        List<ItemState> allMeat = Arrays.asList(
                item("Raw bear meat"), item("Raw rat meat"),
                item("Raw beef"), item("Raw chicken"));
        Recommendation ready = only(data(account(Membership.P2P,
                40, 40, 40), "Druidic Ritual", QuestStatus.NOT_STARTED, allMeat));
        assertEquals(Confidence.VERIFIED, ready.getConfidence());

        Recommendation missing = only(data(account(Membership.P2P,
                40, 40, 40), "Druidic Ritual", QuestStatus.NOT_STARTED,
                Collections.singletonList(item("Raw chicken"))));
        assertEquals(Confidence.CHECK_NEEDED, missing.getConfidence());
        assertTrue(missing.getGuidance().getAction().contains("Obtain"));
        assertFalse(missing.getGuidance().getAction().trim().isEmpty());
    }

    @Test
    public void prerequisiteAndUnobservedAccessRemainConcreteChecks()
    {
        Map<String, QuestStatus> quests = new HashMap<>();
        quests.put("Bone Voyage", QuestStatus.NOT_STARTED);
        quests.put("The Dig Site", QuestStatus.NOT_STARTED);
        GameData data = GameData.builder(
                        account(Membership.P2P, 60, 60, 60))
                .quests(new QuestSnapshot(quests))
                .bank(new ItemsState(Arrays.asList(
                        new ItemState(1, "Vodka", 2),
                        item("Marrentill potion (unf)")), 1L)).build();
        Recommendation boneVoyage = provider.candidates(context(data)).stream()
                .filter(value -> value.getTitle().contains("Bone Voyage"))
                .findFirst().orElseThrow(AssertionError::new);
        assertEquals(Confidence.CHECK_NEEDED,
                boneVoyage.getConfidence());
        assertTrue(boneVoyage.getGuidance().getAction().contains("The Dig Site"));
    }

    @Test
    public void startedPrerequisiteAcceptsObservedProgressButFailsClosed()
    {
        QuestDefinition definition = new QuestDefinition("Started gate", false,
                Collections.emptyList(),
                Collections.singletonList("The Restless Ghost"),
                Collections.emptyMap(), Collections.emptyList(), null, 0, 0,
                Collections.emptyList(), "Test", Collections.emptyList(),
                Collections.emptyMap(), Collections.emptyList());
        QuestRequirementResolver resolver = TestFixtures.questRequirementResolver();
        AccountSnapshot account = account(Membership.P2P, 40, 40, 40);

        QuestResolution notStarted = resolver.resolve(definition, context(
                GameData.builder(account).quests(new QuestSnapshot(
                        Collections.singletonMap("The Restless Ghost",
                                QuestStatus.NOT_STARTED))).build()));
        assertEquals(Confidence.CHECK_NEEDED, notStarted.getConfidence());
        assertTrue(notStarted.getGuidance().getAction().contains(
                "Start The Restless Ghost"));

        QuestResolution inProgress = resolver.resolve(definition, context(
                GameData.builder(account).quests(new QuestSnapshot(
                        Collections.singletonMap("The Restless Ghost",
                                QuestStatus.IN_PROGRESS))).build()));
        assertEquals(Confidence.VERIFIED, inProgress.getConfidence());

        QuestResolution complete = resolver.resolve(definition, context(
                GameData.builder(account).quests(new QuestSnapshot(
                        Collections.singletonMap("The Restless Ghost",
                                QuestStatus.COMPLETE))).build()));
        assertEquals(Confidence.VERIFIED, complete.getConfidence());

        QuestResolution unknown = resolver.resolve(definition,
                context(GameData.builder(account).build()));
        assertEquals(Confidence.CHECK_NEEDED, unknown.getConfidence());
        assertTrue(unknown.getGuidance().getAction().contains(
                "Verify or start The Restless Ghost"));
    }

    @Test
    public void irreversibleRewardQuestIsExcludedForOneDefencePure()
    {
        assertTrue(provider.candidates(context(data(account(Membership.F2P,
                60, 1, 1), "Dragon Slayer I", QuestStatus.NOT_STARTED,
                Collections.emptyList()))).isEmpty());
    }

    @Test
    public void questDerivedSkillPreparationKeepsProtectedSkillSafety()
    {
        Map<Skill, Integer> requirements = new EnumMap<>(Skill.class);
        requirements.put(Skill.DEFENCE, 40);
        QuestDefinition definition = new QuestDefinition("Safe parent", true, Collections.emptyList(), Collections.emptyList(), requirements, Collections.emptyList(), null, 0, 0, Collections.emptyList(), "Varrock", Collections.singletonList("A useful unlock"), Collections.emptyMap(), Collections.emptyList());
        AccountSnapshot pure = account(Membership.F2P, 60, 60, 1);
        QuestResolution resolution = TestFixtures.questRequirementResolver().resolve(
                definition, context(GameData.builder(pure).build()));

        assertEquals(Confidence.CHECK_NEEDED,
                resolution.getConfidence());
        assertTrue(resolution.getGuidance().getAction().contains("Train Defence"));
        assertFalse(new CandidateSafetyPolicy().isAllowed(
                resolution.getSafetyEvidence(), context(
                        GameData.builder(pure).build())));
    }

    @Test
    public void observedInventoryDoesNotTurnUnobservedBankIntoMissingItems()
    {
        GameData data = GameData.builder(
                        account(Membership.P2P, 40, 40, 40))
                .quests(new QuestSnapshot(Collections.singletonMap(
                        "Druidic Ritual", QuestStatus.NOT_STARTED)))
                .inventory(new ItemsState(Collections.singletonList(
                        item("Raw chicken")))).build();
        Recommendation candidate = only(data);
        assertTrue(candidate.getGuidance().getAction()
                .contains("Verify ownership"));
    }

    @Test
    public void observedQuestPointsResolveOnlyTheRemainingGate()
    {
        QuestDefinition definition = new QuestDefinition("Quest-point test", true,
                Collections.emptyList(), Collections.emptyList(),
                Collections.emptyMap(),
                Collections.emptyList(), null, 32, 0, Collections.emptyList(),
                "Verified start", Collections.emptyList(), Collections.emptyMap(),
                Collections.emptyList());
        QuestRequirementResolver resolver = TestFixtures.questRequirementResolver();

        QuestResolution ready = resolver.resolve(definition, context(GameData.builder(
                        account(Membership.F2P, 40, 40, 40))
                .slayer(TestFixtures.slayerSnapshot(null, 0, null, null, 0,
                        null, 40, null, null, Confidence.CHECK_NEEDED))
                .build()));
        assertEquals(Confidence.VERIFIED, ready.getConfidence());

        QuestResolution shortfall = resolver.resolve(definition, context(GameData.builder(
                        account(Membership.F2P, 40, 40, 40))
                .slayer(TestFixtures.slayerSnapshot(null, 0, null, null, 0,
                        null, 20, null, null, Confidence.CHECK_NEEDED))
                .build()));
        assertEquals(Confidence.CHECK_NEEDED, shortfall.getConfidence());
        assertTrue(shortfall.getGuidance().getAction()
                .contains("Earn 12 more quest points"));
        assertTrue(shortfall.getGuidance().getSupplies().contains("20/32 observed"));

        QuestResolution unknown = resolver.resolve(definition, context(GameData.builder(
                        account(Membership.F2P, 40, 40, 40)).build()));
        assertEquals(Confidence.CHECK_NEEDED, unknown.getConfidence());
        assertTrue(unknown.getGuidance().getAction()
                .contains("Verify at least 32 quest points"));
    }

    @Test
    public void observedCombatLevelResolvesTypedQuestGate()
    {
        QuestDefinition dreamMentor = new QuestKnowledgeCatalog()
                .definitionFor("Dream Mentor");
        assertEquals(85, dreamMentor.getCombatLevelRequired());
        assertFalse(dreamMentor.getAccessChecks().stream().anyMatch(
                value -> value.contains("combat level 85")));

        QuestDefinition definition = new QuestDefinition("Combat gate", false,
                Collections.emptyList(), Collections.emptyList(),
                Collections.emptyMap(),
                Collections.emptyList(), null, 0, 85,
                Collections.emptyList(), "Verified start",
                Collections.emptyList(), Collections.emptyMap(),
                Collections.emptyList());
        QuestRequirementResolver resolver = TestFixtures.questRequirementResolver();
        AccountSnapshot low = account(Membership.P2P, 60, 60, 60);
        int observed = SlayerMasterCatalog.combatLevel(low);
        QuestResolution shortfall = resolver.resolve(definition,
                context(GameData.builder(low).build()));
        assertEquals(Confidence.CHECK_NEEDED, shortfall.getConfidence());
        assertEquals("Raise combat level from " + observed + " to 85.",
                shortfall.getGuidance().getAction());

        AccountSnapshot pure = account(Membership.P2P, 60, 60, 1);
        StrategyContext pureContext = context(GameData.builder(pure).build());
        QuestResolution unsafeForPure = resolver.resolve(definition,
                pureContext);
        assertFalse(new CandidateSafetyPolicy().isAllowed(
                unsafeForPure.getSafetyEvidence(), pureContext));

        QuestResolution ready = resolver.resolve(definition, context(
                GameData.builder(account(Membership.P2P, 70, 70, 70)).build()));
        assertEquals(Confidence.VERIFIED, ready.getConfidence());
    }

    @Test
    public void ruffSituationModelsConditionalSewingToolsWithoutGuessingFur()
    {
        QuestDefinition definition = new QuestKnowledgeCatalog()
                .definitionFor("A Ruff Situation");
        assertNotNull(definition.getItemRequirementExpression());
        GameData data = GameData.builder(account(Membership.P2P, 40, 40, 40))
                .inventory(new ItemsState(Collections.emptyList()))
                .equipment(new ItemsState(Collections.emptyList()))
                .bank(new ItemsState(Arrays.asList(
                        item("Costume needle"), item("Grain")), 1L))
                .build();

        ItemRequirementResult result = new ItemRequirementEvaluator().evaluate(
                definition.getItemRequirementExpression(), data, false);

        assertEquals(RequirementState.CHECK_NEEDED, result.getState());
        assertTrue(result.getAction().contains("one fur accepted"));
        assertFalse(result.getAction().contains("Thread"));

        GameData ordinaryNeedle = GameData.builder(
                        account(Membership.P2P, 40, 40, 40))
                .bank(new ItemsState(Arrays.asList(item("Needle"),
                        item("Thread"), item("Grain")), 1L))
                .build();
        ItemRequirementResult ordinary = new ItemRequirementEvaluator().evaluate(
                definition.getItemRequirementExpression(), ordinaryNeedle, false);
        assertEquals(RequirementState.CHECK_NEEDED, ordinary.getState());
        assertTrue(ordinary.getAction().contains("one fur accepted"));
        assertFalse(ordinary.getAction().contains("Costume needle"));
    }

    @Test
    public void bearYourSoulAcceptsObservedRouteItemsAndChecksAgilityAlternative()
    {
        QuestDefinition definition = new QuestKnowledgeCatalog()
                .definitionFor("Bear Your Soul");
        QuestRequirementResolver resolver = TestFixtures.questRequirementResolver();
        GameData keyed = GameData.builder(account(Membership.P2P, 70, 70, 70))
                .inventory(new ItemsState(Collections.emptyList()))
                .equipment(new ItemsState(Collections.emptyList()))
                .bank(new ItemsState(Arrays.asList(
                        item("Spade"), item("Dusty key")), 1L))
                .build();
        QuestResolution ready = resolver.resolve(definition, context(keyed));
        assertEquals(Confidence.VERIFIED, ready.getConfidence());

        GameData agilityRoute = GameData.builder(
                        account(Membership.P2P, 70, 70, 70))
                .inventory(new ItemsState(Collections.emptyList()))
                .equipment(new ItemsState(Collections.emptyList()))
                .bank(new ItemsState(Collections.singletonList(
                        item("Spade")), 1L))
                .build();
        QuestResolution check = resolver.resolve(definition,
                context(agilityRoute));
        assertEquals(Confidence.CHECK_NEEDED, check.getConfidence());
        assertTrue(check.getGuidance().getAction()
                .contains("boostable 70/80 Agility route"));
    }

    @Test
    public void curseOfArravAcceptsToolClassesButRejectsLoveCrossbow()
    {
        ItemRule tools = new QuestKnowledgeCatalog()
                .definitionFor("The Curse of Arrav")
                .getItemRequirementExpression();
        GameData valid = GameData.builder(account(Membership.P2P, 70, 70, 70))
                .inventory(new ItemsState(Collections.emptyList()))
                .equipment(new ItemsState(Collections.emptyList()))
                .bank(new ItemsState(Arrays.asList(
                        item("Bronze pickaxe"), item("Rune crossbow")), 1L))
                .build();
        assertEquals(RequirementState.VERIFIED,
                new ItemRequirementEvaluator().evaluate(tools, valid, false)
                        .getState());

        GameData excluded = GameData.builder(
                        account(Membership.P2P, 70, 70, 70))
                .inventory(new ItemsState(Collections.emptyList()))
                .equipment(new ItemsState(Collections.emptyList()))
                .bank(new ItemsState(Arrays.asList(
                        item("Bronze pickaxe"), item("Love crossbow")), 1L))
                .build();
        ItemRequirementResult result = new ItemRequirementEvaluator()
                .evaluate(tools, excluded, false);
        assertEquals(RequirementState.BLOCKED, result.getState());
        assertTrue(result.getAction().contains("excluding Love crossbow"));
    }

    @Test
    public void defenderOfVarrockAcceptsDepositOrPickaxeWithoutChaosCore()
    {
        ItemRule preparation = new QuestKnowledgeCatalog()
                .definitionFor("Defender of Varrock")
                .getItemRequirementExpression();
        GameData pickaxe = GameData.builder(
                        account(Membership.P2P, 70, 70, 70))
                .bank(new ItemsState(Collections.singletonList(
                        item("Rune pickaxe")), 1L))
                .build();
        assertEquals(RequirementState.VERIFIED,
                new ItemRequirementEvaluator().evaluate(
                        preparation, pickaxe, false).getState());

        GameData deposit = GameData.builder(
                        account(Membership.P2P, 70, 70, 70))
                .bank(new ItemsState(Collections.singletonList(
                        item("Barronite deposit")), 1L))
                .build();
        assertEquals(RequirementState.VERIFIED,
                new ItemRequirementEvaluator().evaluate(
                        preparation, deposit, false).getState());

        GameData neither = GameData.builder(
                        account(Membership.P2P, 70, 70, 70))
                .inventory(new ItemsState(Collections.emptyList()))
                .equipment(new ItemsState(Collections.emptyList()))
                .bank(new ItemsState(Collections.emptyList(), 1L))
                .build();
        ItemRequirementResult result = new ItemRequirementEvaluator()
                .evaluate(preparation, neither, false);
        assertEquals(RequirementState.BLOCKED, result.getState());
        assertTrue(result.getAction().contains("Barronite deposit"));
        assertTrue(result.getAction().contains("pickaxe"));
        assertFalse(result.getAction().contains("Chaos core"));
    }

    @Test
    public void hopespearsWillAcceptsEquipmentAlternativesAndChecksDiaryRoute()
    {
        ItemRule routes = new QuestKnowledgeCatalog()
                .definitionFor("Hopespear's Will")
                .getItemRequirementExpression();
        GameData valid = GameData.builder(account(Membership.P2P, 70, 70, 70))
                .inventory(new ItemsState(Collections.emptyList()))
                .equipment(new ItemsState(Collections.emptyList()))
                .bank(new ItemsState(Arrays.asList(
                        item("Morytania legs 4"), item("Ring of shadows"),
                        item("Lunar staff")), 1L))
                .build();
        assertEquals(RequirementState.VERIFIED,
                new ItemRequirementEvaluator().evaluate(routes, valid, false)
                        .getState());

        GameData diaryRoute = GameData.builder(
                        account(Membership.P2P, 70, 70, 70))
                .inventory(new ItemsState(Collections.emptyList()))
                .equipment(new ItemsState(Collections.emptyList()))
                .bank(new ItemsState(Arrays.asList(
                        item("Ghostspeak amulet"),
                        item("Ring of visibility")), 1L))
                .build();
        ItemRequirementResult result = new ItemRequirementEvaluator()
                .evaluate(routes, diaryRoute, false);
        assertEquals(RequirementState.CHECK_NEEDED, result.getState());
        assertTrue(result.getAction().contains(
                "Lumbridge & Draynor Diary is fully completed"));
    }

    @Test
    public void bloodMoonAcceptsFlailOrCoinsAndChecksQuestPickaxeSource()
    {
        ItemRule preparation = new QuestKnowledgeCatalog()
                .definitionFor("The Blood Moon Rises")
                .getItemRequirementExpression();
        GameData equipped = GameData.builder(
                        account(Membership.P2P, 80, 80, 80))
                .inventory(new ItemsState(Collections.emptyList()))
                .equipment(new ItemsState(Collections.emptyList()))
                .bank(new ItemsState(Arrays.asList(
                        item("Blisterwood flail"),
                        item("Dragon pickaxe")), 1L))
                .build();
        assertEquals(RequirementState.VERIFIED,
                new ItemRequirementEvaluator().evaluate(
                        preparation, equipped, false).getState());

        GameData questSource = GameData.builder(
                        account(Membership.P2P, 80, 80, 80))
                .inventory(new ItemsState(Collections.emptyList()))
                .equipment(new ItemsState(Collections.emptyList()))
                .bank(new ItemsState(Collections.singletonList(
                        new ItemState(1, "Coins", 40000)), 1L))
                .build();
        ItemRequirementResult result = new ItemRequirementEvaluator()
                .evaluate(preparation, questSource, false);
        assertEquals(RequirementState.CHECK_NEEDED, result.getState());
        assertTrue(result.getAction().contains(
                "bronze pickaxe from Ivan Strom"));
    }

    @Test
    public void graveyardPreparationKeepsRouteCheckAndExactQuantities()
    {
        ItemRule preparation = new QuestKnowledgeCatalog()
                .definitionFor("The Graveyard")
                .getItemRequirementExpression();
        GameData prepared = GameData.builder(
                        account(Membership.P2P, 80, 80, 80))
                .inventory(new ItemsState(Collections.emptyList()))
                .equipment(new ItemsState(Collections.emptyList()))
                .bank(new ItemsState(Arrays.asList(
                        item("Parchment (Olaf's Quest)"), item("Knife"),
                        new ItemState(1, "Arctic pine logs", 7),
                        new ItemState(2, "Soul rune", 21),
                        item("Hammer")), 1L))
                .build();
        ItemRequirementResult routeCheck = new ItemRequirementEvaluator()
                .evaluate(preparation, prepared, false);
        assertEquals(RequirementState.CHECK_NEEDED,
                routeCheck.getState());
        assertTrue(routeCheck.getAction().contains("Astral Altar"));

        GameData shortLogs = GameData.builder(
                        account(Membership.P2P, 80, 80, 80))
                .inventory(new ItemsState(Collections.emptyList()))
                .equipment(new ItemsState(Collections.emptyList()))
                .bank(new ItemsState(Arrays.asList(
                        item("Spade"), item("Fletching knife"),
                        new ItemState(1, "Arctic pine logs", 6),
                        new ItemState(2, "Soul rune", 21),
                        item("Jeweller's chisel")), 1L))
                .build();
        ItemRequirementResult blocked = new ItemRequirementEvaluator()
                .evaluate(preparation, shortLogs, false);
        assertEquals(RequirementState.BLOCKED, blocked.getState());
        assertTrue(blocked.getAction().contains("1 × Arctic pine logs"));
    }

    @Test
    public void reviewedStructuredChecksStayTypedWhileUnknownAccessStaysHidden()
    {
        String[][] reviewed = {
                {"The Blood Moon Rises",
                        "Obtain a bronze pickaxe from Ivan Strom during the quest"},
                {"Bear Your Soul",
                        "Confirm the boostable 70/80 Agility route is usable"},
                {"Hopespear's Will",
                        "Confirm the Lumbridge & Draynor Diary is fully completed"},
                {"A Ruff Situation",
                        "Verify and bring one fur accepted by A Ruff Situation."},
                {"The Graveyard",
                        "Confirm access to one runic altar using a talisman, Runecraft cape, or the Astral Altar"}
        };
        QuestKnowledgeCatalog catalog = new QuestKnowledgeCatalog();
        ActionabilityPolicy actionability = new ActionabilityPolicy();

        for (String[] expected : reviewed)
        {
            QuestDefinition definition = catalog.definitionFor(expected[0]);
            ItemRule check = firstCheck(
                    definition.getItemRequirementExpression());
            assertNotNull(expected[0], check);
            assertEquals(expected[0], expected[1], check.getCheckAction());
            Map<String, QuestStatus> quests = new HashMap<>();
            quests.put(expected[0], QuestStatus.NOT_STARTED);
            for (String prerequisite : definition.getPrerequisites())
                quests.put(prerequisite, QuestStatus.COMPLETE);
            for (String prerequisite : definition.getStartedPrerequisites())
                quests.put(prerequisite, QuestStatus.COMPLETE);
            GameData data = GameData.builder(maxAccount())
                    .inventory(new ItemsState(checkItems(expected[0]), true))
                    .equipment(new ItemsState(Collections.emptyList()))
                    .bank(new ItemsState(Collections.emptyList(), 1L))
                    .quests(new QuestSnapshot(quests)).build();
            ItemRequirementResult evaluated = new ItemRequirementEvaluator()
                    .evaluate(definition.getItemRequirementExpression(), data,
                            false);
            assertTrue(expected[0], evaluated.isExplicitCheck());

            String action = "Verify quest setup: " + expected[1]
                    + (expected[1].endsWith(".") ? "" : ".");
            StrategyContext questContext = context(data);
            Recommendation candidate = provider.candidates(questContext).stream()
                    .filter(value -> ("quest:" + Names.slug(expected[0]))
                            .equals(value.getId()))
                    .findFirst().orElse(null);
            assertNotNull(expected[0], candidate);
            assertEquals(expected[0], Confidence.CHECK_NEEDED,
                    candidate.getConfidence());
            assertEquals(expected[0], action,
                    candidate.getGuidance().getAction());
            assertTrue(expected[0], new RecommendationQualityPolicy()
                    .isPresentable(candidate));
            assertTrue(expected[0], actionability.canLeadQueue(candidate));
            assertTrue(expected[0], new CandidateSafetyPolicy()
                    .isAllowed(candidate, questContext));
        }

        QuestRequirementResolver resolver = TestFixtures.questRequirementResolver();
        StrategyContext context = context(GameData.builder(maxAccount()).build());
        QuestDefinition unknown = new QuestDefinition("Unknown access", false,
                Collections.emptyList(), Collections.emptyList(),
                Collections.emptyMap(), Collections.emptyList(), null, 0, 0,
                Collections.singletonList("Confirm access"), "Unknown location",
                Collections.emptyList(), Collections.emptyMap(),
                Collections.emptyList());
        QuestResolution unresolved = resolver.resolve(unknown, context);
        Recommendation candidate = new Recommendation("quest:unknown-access",
                "Unknown access", unresolved.getReason(), 999.0,
                unresolved.getConfidence(), unresolved.getGuidance(),
                unresolved.getSafetyEvidence());
        assertFalse(actionability.canLeadQueue(candidate));
        assertFalse(actionability.mayAppearAsAlternative(candidate));
    }

    @Test
    public void exactUimQuestSlotRequirementChangesReadiness()
    {
        QuestDefinition definition = new QuestDefinition("Slot test", false, Collections.emptyList(), Collections.emptyList(), Collections.emptyMap(), Collections.emptyList(), ItemRule.itemClass(
                        ItemRequirementClass.EMPTY_INVENTORY_SPACE, 5,
                        ItemRequirementScope.CARRIED), 0, 0, Collections.emptyList(), "Verified start", Collections.emptyList(), Collections.emptyMap(), Collections.emptyList());
        QuestRequirementResolver resolver = TestFixtures.questRequirementResolver();

        QuestResolution blocked = resolver.resolve(definition,
                context(GameData.builder(uimAccount())
                        .inventory(new ItemsState(slots(28), true))
                        .equipment(new ItemsState(
                                Collections.emptyList())).build()));
        assertEquals(Confidence.CHECK_NEEDED,
                blocked.getConfidence());
        assertTrue(blocked.getGuidance().getAction()
                .contains("requires 5 free inventory slots; only 0"));
        assertFalse(blocked.getGuidance().getAction().toLowerCase()
                .contains("make space"));

        QuestResolution ready = resolver.resolve(definition,
                context(GameData.builder(uimAccount())
                        .inventory(new ItemsState(slots(23), true))
                        .equipment(new ItemsState(
                                Collections.emptyList())).build()));
        assertEquals(Confidence.VERIFIED,
                ready.getConfidence());
        assertTrue(ready.getGuidance().getAction().contains("Start Slot test"));
    }

    @Test
    public void corpusCoversCommonTransportEquipmentAndCombatUnlockChains()
    {
        QuestKnowledgeCatalog catalog = new QuestKnowledgeCatalog();
        assertTrue(catalog.all().size() >= 20);
        assertTrue(catalog.definitionFor("Animal Magnetism").getUnlocks()
                .contains("Ava's devices"));
        assertTrue(catalog.definitionFor("Fairytale II - Cure a Queen").getUnlocks()
                .contains("Fairy ring transportation"));
        assertTrue(catalog.definitionFor("Desert Treasure I").getPrerequisites()
                .contains("Troll Stronghold"));
        assertTrue(catalog.definitionFor("Monkey Madness I").getPrerequisites()
                .contains("The Grand Tree"));
    }

    @Test
    public void targetQuestPromotesItsMissingEncodedPrerequisite()
    {
        Map<String, QuestStatus> quests = new HashMap<>();
        quests.put("Monkey Madness I", QuestStatus.NOT_STARTED);
        quests.put("The Grand Tree", QuestStatus.NOT_STARTED);
        quests.put("Tree Gnome Village", QuestStatus.COMPLETE);
        GameData data = GameData.builder(
                        account(Membership.P2P, 70, 70, 70))
                .quests(new QuestSnapshot(quests))
                .bank(new ItemsState(Collections.emptyList(), 1L)).build();

        Recommendation prerequisite = provider.candidates(context(data)).stream()
                .filter(candidate -> candidate.getTitle().contains("The Grand Tree"))
                .findFirst().orElseThrow(AssertionError::new);
        Recommendation target = provider.candidates(context(data)).stream()
                .filter(candidate -> candidate.getTitle().contains("Monkey Madness I"))
                .findFirst().orElseThrow(AssertionError::new);
        assertTrue(prerequisite.getScore() > target.getScore());
        assertTrue(target.getGuidance().getAction().contains("The Grand Tree"));
    }

    @Test
    public void lateGameBossQuestNamesItsImmediateStructuredPrerequisite()
    {
        Map<String, QuestStatus> quests = new HashMap<>();
        quests.put("Desert Treasure II - The Fallen Empire", QuestStatus.NOT_STARTED);
        quests.put("Desert Treasure I", QuestStatus.COMPLETE);
        quests.put("Secrets of the North", QuestStatus.COMPLETE);
        quests.put("Enakhra's Lament", QuestStatus.COMPLETE);
        quests.put("Temple of the Eye", QuestStatus.NOT_STARTED);
        quests.put("The Garden of Death", QuestStatus.COMPLETE);
        quests.put("Below Ice Mountain", QuestStatus.COMPLETE);
        quests.put("His Faithful Servants", QuestStatus.COMPLETE);
        GameData data = GameData.builder(
                        account(Membership.P2P, 90, 90, 90))
                .quests(new QuestSnapshot(quests))
                .bank(new ItemsState(Collections.emptyList(), 1L)).build();

        Recommendation target = provider.candidates(context(data)).stream()
                .filter(candidate -> candidate.getTitle().contains("Desert Treasure II"))
                .findFirst().orElseThrow(AssertionError::new);
        assertTrue(target.getGuidance().getAction().contains("Temple of the Eye"));
    }

    @Test
    public void practicalBetaCorpusCoversMajorEarlyAndMidgameChains()
    {
        QuestKnowledgeCatalog catalog = new QuestKnowledgeCatalog();
        assertTrue(catalog.all().size() >= 38);
        assertTrue(catalog.definitionFor("Lunar Diplomacy").getPrerequisites()
                .contains("Shilo Village"));
        assertTrue(catalog.definitionFor("Regicide").getPrerequisites()
                .contains("Underground Pass"));
        assertTrue(catalog.definitionFor("My Arm's Big Adventure").getPrerequisites()
                .contains("Eadgar's Ruse"));
        assertTrue(catalog.definitionFor("In Aid of the Myreque").getPrerequisites()
                .contains("In Search of the Myreque"));
    }

    @Test
    public void deepPlagueChainPromotesImmediateEncodedQuest()
    {
        Map<String, QuestStatus> quests = new HashMap<>();
        quests.put("Regicide", QuestStatus.NOT_STARTED);
        quests.put("Underground Pass", QuestStatus.NOT_STARTED);
        quests.put("Biohazard", QuestStatus.COMPLETE);
        quests.put("Plague City", QuestStatus.COMPLETE);
        GameData data = GameData.builder(
                        account(Membership.P2P, 70, 70, 70))
                .quests(new QuestSnapshot(quests))
                .bank(new ItemsState(Collections.emptyList(), 1L)).build();
        List<Recommendation> candidates = provider.candidates(context(data));
        Recommendation prerequisite = candidates.stream()
                .filter(value -> value.getTitle().contains("Underground Pass"))
                .findFirst().orElseThrow(AssertionError::new);
        Recommendation target = candidates.stream()
                .filter(value -> value.getTitle().contains("Regicide"))
                .findFirst().orElseThrow(AssertionError::new);
        assertTrue(prerequisite.getScore() > target.getScore());
        assertTrue(target.getGuidance().getAction().contains("Underground Pass"));
    }

    @Test
    public void expandedCorpusCoversKingdomMorytaniaDesertAndPirateChains()
    {
        QuestKnowledgeCatalog catalog = new QuestKnowledgeCatalog();
        assertTrue(catalog.all().size() >= 65);
        assertTrue(catalog.definitionFor("King's Ransom").getPrerequisites()
                .contains("Holy Grail"));
        assertTrue(catalog.definitionFor("A Taste of Hope").getPrerequisites()
                .contains("Darkness of Hallowvale"));
        assertTrue(catalog.definitionFor("Shadow of the Storm").getPrerequisites()
                .contains("The Golem"));
        assertTrue(catalog.definitionFor("Cabin Fever").getPrerequisites()
                .contains("Rum Deal"));
        assertTrue(catalog.definitionFor("Royal Trouble").getPrerequisites()
                .contains("Throne of Miscellania"));
        assertTrue(catalog.definitionFor("Watchtower").getUnlocks()
                .contains("Watchtower Teleport"));
    }

    @Test
    public void kingsRansomPromotesHolyGrailBeforeTarget()
    {
        Map<String, QuestStatus> quests = new HashMap<>();
        quests.put("King's Ransom", QuestStatus.NOT_STARTED);
        quests.put("Black Knights' Fortress", QuestStatus.COMPLETE);
        quests.put("Holy Grail", QuestStatus.NOT_STARTED);
        quests.put("Merlin's Crystal", QuestStatus.COMPLETE);
        quests.put("Murder Mystery", QuestStatus.COMPLETE);
        quests.put("One Small Favour", QuestStatus.COMPLETE);
        GameData data = GameData.builder(
                        account(Membership.P2P, 70, 70, 70))
                .quests(new QuestSnapshot(quests))
                .bank(new ItemsState(Collections.emptyList(), 1L)).build();
        List<Recommendation> candidates = provider.candidates(context(data));
        Recommendation target = candidates.stream()
                .filter(value -> value.getTitle().contains("King's Ransom"))
                .findFirst().orElseThrow(AssertionError::new);
        assertTrue(target.getGuidance().getAction().contains("Holy Grail"));
        assertTrue(candidates.stream().anyMatch(value ->
                value.getTitle().contains("Holy Grail")));
    }

    private static Recommendation only(GameData data)
    {
        List<Recommendation> candidates = TestFixtures.questCandidateProvider(
                new QuestPriorityCatalog(), new QuestKnowledgeCatalog(),
                TestFixtures.questRequirementResolver()).candidates(context(data));
        assertEquals(1, candidates.size());
        return candidates.get(0);
    }

    private static GameData data(AccountSnapshot account,
            String quest, QuestStatus status, List<ItemState> bank)
    {
        return GameData.builder(account)
                .quests(new QuestSnapshot(Collections.singletonMap(quest, status)))
                .inventory(new ItemsState(Collections.emptyList()))
                .equipment(new ItemsState(Collections.emptyList()))
                .bank(new ItemsState(bank, 1L)).build();
    }

    private static StrategyContext context(GameData data)
    {
        return new StrategyContext(data, StrategyMode.BALANCED,
                SessionIntent.PICK_FOR_ME, QuestTolerance.NORMAL,
                GoalType.QUEST_CAPE, false, false, false,
                new PreferenceProfile());
    }

    private static ItemRule firstCheck(ItemRule rule)
    {
        if (rule == null) return null;
        if (rule.getKind() == ItemRule.Kind.CHECK_NEEDED) return rule;
        for (ItemRule child : rule.getChildren())
        {
            ItemRule check = firstCheck(child);
            if (check != null) return check;
        }
        return null;
    }

    private static List<ItemState> checkItems(String quest)
    {
        if ("The Blood Moon Rises".equals(quest))
            return Collections.singletonList(item("Blisterwood flail"));
        if ("Bear Your Soul".equals(quest))
            return Collections.singletonList(item("Spade"));
        if ("Hopespear's Will".equals(quest))
            return Arrays.asList(item("Ghostspeak amulet"),
                    item("Ring of visibility"), item("Goblin potion"));
        if ("A Ruff Situation".equals(quest))
            return Arrays.asList(item("Needle"), item("Thread"), item("Grain"));
        if ("The Graveyard".equals(quest))
            return Arrays.asList(item("Spade"), item("Knife"),
                    new ItemState(2, "Arctic pine logs", 7),
                    new ItemState(3, "Soul rune", 21), item("Hammer"));
        return Collections.emptyList();
    }

    private static AccountSnapshot maxAccount()
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
        for (Skill skill : Skill.values())
        {
            levels.put(skill, 99);
            xp.put(skill, 0);
        }
        return new AccountSnapshot("Quest check", 0L, 0, "Main",
                Membership.P2P, 1, 99 * Skill.values().length, 0L,
                levels, xp);
    }

    private static ItemState item(String name)
    {
        return new ItemState(1, name, 1);
    }

    private static List<ItemState> slots(int occupied)
    {
        List<ItemState> result = new java.util.ArrayList<>();
        for (int slot = 0; slot < occupied; slot++)
            result.add(new ItemState(10_000 + slot,
                    "Setup item " + slot, 1, slot));
        return result;
    }

    private static AccountSnapshot uimAccount()
    {
        AccountSnapshot base = account(Membership.P2P, 70, 70, 70);
        return new AccountSnapshot("Quest UIM", 0L, 2, "Ultimate Ironman", Membership.P2P, 1, base.getTotalLevel(), base.getTotalExperience(), base.getSkillLevels(), base.getSkillExperience());
    }

    private static AccountSnapshot account(Membership membership,
            int attack, int strength, int defence)
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
        for (Skill skill : Skill.values()) { levels.put(skill, 50); xp.put(skill, 0); }
        levels.put(Skill.ATTACK, attack); levels.put(Skill.STRENGTH, strength);
        levels.put(Skill.DEFENCE, defence); levels.put(Skill.RANGED, attack);
        levels.put(Skill.MAGIC, attack); levels.put(Skill.HITPOINTS, 70);
        return new AccountSnapshot("Quest", 0L, 0, "Main", membership, 1, 1000, 0L, levels, xp);
    }
}
