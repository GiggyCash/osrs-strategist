package compass;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.runelite.api.Experience;
import net.runelite.api.Skill;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/** Adversarial matrix through the actual multi-domain provider registry. */
public class RealProviderStrategyTournamentTest extends CatalogHostTest
{
    private static final GoalType[] PUBLIC_GOALS = {
            GoalType.AUTOMATIC, GoalType.BARROWS_GLOVES,
            GoalType.FIRE_CAPE, GoalType.QUEST_CAPE, GoalType.PRIFDDINAS,
            GoalType.BOWFA, GoalType.INFERNAL_CAPE, GoalType.MAX
    };
    private static final Scenario[] ACCOUNTS = {
            new Scenario("F2P Main", Membership.F2P, 0),
            new Scenario("P2P Main", Membership.P2P, 0),
            new Scenario("Iron", Membership.P2P, 1),
            new Scenario("UIM", Membership.P2P, 2),
            new Scenario("HCIM", Membership.P2P, 3),
            new Scenario("GIM", Membership.P2P, 4),
            new Scenario("HCGIM", Membership.P2P, 5),
            new Scenario("Unranked GIM", Membership.P2P, 6),
            new Scenario("Unknown membership", Membership.UNKNOWN, 0)
    };

    @Test
    public void actualProvidersAlwaysReturnOneSafeSpecificLead()
    {
        StrategyEngine engine = engine();
        ActionabilityPolicy actionability =
                new ActionabilityPolicy();
        CandidateSafetyPolicy safety = new CandidateSafetyPolicy();
        Set<String> winningDomains = new HashSet<>();
        int scenarios = 0;
        for (Scenario account : ACCOUNTS)
        {
            for (int level : new int[]{5, 50, 85})
            {
                GameData data = data(account, level);
                // Goal breadth is the expensive dimension because each public
                // dependency graph is resolved through every real provider.
                // QUICK and AFK are opposing session properties; the focused
                // selector tournament covers all three strategy modes.
                for (StrategyMode mode : Collections.singletonList(
                        StrategyMode.BALANCED))
                {
                    for (SessionIntent session : Arrays.asList(
                            SessionIntent.QUICK_20_MIN,
                            SessionIntent.AFK))
                    {
                        for (GoalType goal : PUBLIC_GOALS)
                        {
                            StrategyResult result = engine.evaluate(data, mode,
                                    session, QuestTolerance.NORMAL, goal,
                                    true, false, false,
                                    new PreferenceProfile());
                            String label = account.name + " level=" + level
                                    + " mode=" + mode + " session=" + session
                                    + " goal=" + goal;
                            assertFalse(label, result.getRecommendations().isEmpty());
                            Recommendation lead = result.getRecommendations().get(0);
                            assertTrue(label + " => " + lead.getId(),
                                    actionability.canLeadQueue(lead));
                            StrategyContext context = new StrategyContext(data,
                                    mode, session, QuestTolerance.NORMAL, goal,
                                    true, false, false,
                                    new PreferenceProfile());
                            assertTrue(label + " unsafe => " + lead.getId(),
                                    safety.isAllowed(lead, context));
                            assertSpecific(label, lead);
                            winningDomains.add(
                                    StrategyEngine.alternativeDimension(lead));
                            if (account.membership != Membership.P2P)
                                assertTrue(label + " leaked members content",
                                        lead.getSafetyEvidence().getAccess()
                                                == Safety.Access.F2P_SAFE);
                            scenarios++;
                        }
                    }
                }
            }
        }
        assertTrue("Matrix must remain broad", scenarios >= 400);
        assertTrue("Real providers must compete across several domains: "
                        + winningDomains,
                winningDomains.size() >= 3);
    }

    private static void assertSpecific(String label, Recommendation lead)
    {
        Guidance guidance = lead.getGuidance();
        assertTrue(label + " missing guidance", guidance != null);
        assertFalse(label + " missing action",
                guidance.getAction() == null || guidance.getAction().trim().isEmpty());
        assertFalse(label + " missing location",
                guidance.getLocation() == null || guidance.getLocation().trim().isEmpty());
        String visible = Presentation.compactText(lead, null)
                .toLowerCase(Locale.ROOT);
        for (String slop : Arrays.asList(
                "strategist will verify", "choose the best",
                "best available", "use a nearby", "a training area",
                "get supplies", "whatever", "use any", "choose a suitable",
                "use a reachable", "an appropriate", "as needed",
                "use an altar", "use an anvil", "use a furnace",
                "current level band", "strategic value", "candidate",
                "evidence score", "typed requirement", "ranking",
                "provenance", "weighting", "resolver"))
            assertFalse(label + " contains '" + slop + "': " + visible,
                    visible.contains(slop));
        assertTrue(label + " lacks WHERE: " + visible,
                visible.contains("where"));
        assertTrue(label + " lacks DO: " + visible,
                visible.contains("do"));
    }

    @Test
    public void allStrategyAndSessionPropertiesReachActualProviderQueue()
    {
        StrategyEngine engine = engine();
        ActionabilityPolicy actionability =
                new ActionabilityPolicy();
        CandidateSafetyPolicy safety = new CandidateSafetyPolicy();
        int scenarios = 0;
        for (Scenario account : ACCOUNTS)
        {
            for (int level : new int[]{5, 50, 85})
            {
                GameData data = data(account, level);
                for (StrategyMode mode : StrategyMode.values())
                {
                    for (SessionIntent session : SessionIntent.values())
                    {
                        StrategyResult result = engine.evaluate(data, mode,
                                session, QuestTolerance.NORMAL,
                                GoalType.AUTOMATIC, true, false, false,
                                new PreferenceProfile());
                        String label = account.name + " level=" + level
                                + " mode=" + mode + " session=" + session;
                        assertFalse(label, result.getRecommendations().isEmpty());
                        Recommendation lead = result.getRecommendations().get(0);
                        assertTrue(label, actionability.canLeadQueue(lead));
                        assertTrue(label, safety.isAllowed(lead,
                                new StrategyContext(data, mode, session,
                                        QuestTolerance.NORMAL,
                                        GoalType.AUTOMATIC, true, false,
                                        false, new PreferenceProfile())));
                        assertSpecific(label, lead);
                        scenarios++;
                    }
                }
            }
        }
        assertTrue("Property matrix must remain broad", scenarios >= 300);
    }

    @Test
    public void goldenProfilesExposeDeterministicRealProviderLeads()
    {
        StrategyEngine engine = engine();
        Scenario[] profiles = {
                new Scenario("Golden Main", Membership.P2P, 0),
                new Scenario("Golden Iron", Membership.P2P, 1),
                new Scenario("Golden UIM", Membership.P2P, 2),
                new Scenario("Golden HCIM", Membership.P2P, 3),
                new Scenario("Golden unknown mode", Membership.P2P, -1)
        };
        String[] expected = {
                "skill:farming", "skill:farming", "skill:runecraft",
                "skill:farming", "skill:farming"
        };
        for (int i = 0; i < profiles.length; i++)
        {
            Scenario profile = profiles[i];
            GameData data = data(profile, 50);
            StrategyResult result = engine.evaluate(data,
                    StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                    QuestTolerance.NORMAL, GoalType.MAX, true, false,
                    false, new PreferenceProfile());
            assertFalse(profile.name, result.getRecommendations().isEmpty());
            Recommendation lead = result.getRecommendations().get(0);
            assertTrue(profile.name, new ActionabilityPolicy()
                    .canLeadQueue(lead));
            assertEquals(profile.name, expected[i], lead.getId());
            StrategyContext context = new StrategyContext(data,
                    StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                    QuestTolerance.NORMAL, GoalType.MAX, true, false,
                    false, new PreferenceProfile());
            assertTrue(profile.name, new CandidateSafetyPolicy()
                    .isAllowed(lead, context));
            assertSpecific(profile.name, lead);
        }
        assertEquals(AccountMode.UNKNOWN,
                AccountMode.fromTypeCode(profiles[4].type));

        GameData known = data(new Scenario("Golden unknown evidence",
                Membership.P2P, 0), 50);
        GameData unknown = GameData.builder(known.account())
                .inventory(ItemsState.unknown())
                .equipment(ItemsState.unknown())
                .bank(ItemsState.unknown())
                .quests(known.quests())
                .build();
        StrategyResult result = engine.evaluate(unknown,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.MAX, false, false,
                false, new PreferenceProfile());
        assertFalse("Golden unknown evidence",
                result.getRecommendations().isEmpty());
        Recommendation lead = result.getRecommendations().get(0);
        assertTrue(new ActionabilityPolicy().canLeadQueue(lead));
        assertEquals("skill:farming", lead.getId());
        assertFalse(new ItemIndex(unknown, false)
                .primaryOwnershipObserved());
        assertSpecific("Golden unknown evidence", lead);
        String visible = Presentation.compactText(lead, null);
        assertFalse(visible.contains("observed bank stock"));
        assertFalse(visible.contains("already carried"));
        assertFalse(visible.contains("Grand Exchange"));
    }

    @Test
    public void freshAccountsReceiveSafeExecutableStarterLeads()
    {
        StrategyEngine engine = engine();
        GameData[] profiles = {
                data(new Scenario("Fresh F2P Main", Membership.F2P, 0), 5),
                data(new Scenario("Fresh UIM", Membership.P2P, 2), 5),
                data(new Scenario("Fresh unknown membership",
                        Membership.UNKNOWN, 0), 5),
                freshSkillerData()
        };
        String[] expected = {
                "skill:attack", "skill:attack",
                "quest:the-restless-ghost", "skill:mining"
        };

        for (int i = 0; i < profiles.length; i++)
        {
            GameData data = profiles[i];
            StrategyResult result = engine.evaluate(data,
                    StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                    QuestTolerance.NORMAL, GoalType.AUTOMATIC,
                    true, false, false, new PreferenceProfile());
            String label = data.account().getPlayerName();
            assertFalse(label, result.getRecommendations().isEmpty());
            Recommendation lead = result.getRecommendations().get(0);
            assertEquals(label, expected[i], lead.getId());
            assertTrue(label, new ActionabilityPolicy().canLeadQueue(lead));
            StrategyContext context = new StrategyContext(data,
                    StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                    QuestTolerance.NORMAL, GoalType.AUTOMATIC,
                    true, false, false, new PreferenceProfile());
            assertTrue(label, new CandidateSafetyPolicy()
                    .isAllowed(lead, context));
            assertSpecific(label, lead);

            if (data.account().getMembershipStatus() != Membership.P2P)
            {
                assertEquals(label, Safety.Access.F2P_SAFE,
                        lead.getSafetyEvidence().getAccess());
                assertFalse(label, result.getRecommendations().stream()
                        .anyMatch(candidate -> "quest:tree-gnome-village"
                                .equals(candidate.getId())));
            }
        }

        String uimText = Presentation.compactText(
                engine.evaluate(profiles[1], StrategyMode.BALANCED,
                        SessionIntent.PICK_FOR_ME, QuestTolerance.NORMAL,
                        GoalType.AUTOMATIC, true, false, false,
                        new PreferenceProfile()).getRecommendations().get(0), null)
                .toLowerCase(Locale.ROOT);
        assertFalse(uimText.contains("bank"));
        assertFalse(uimText.contains("group storage"));
        assertFalse(uimText.contains("grand exchange"));

        AccountSnapshot skiller = profiles[3].account();
        assertEquals(BuildType.SKILLER,
                AccountBuildPolicy.effectiveBuild(skiller));
        StrategyResult skillerResult = engine.evaluate(profiles[3],
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.AUTOMATIC,
                true, false, false, new PreferenceProfile());
        assertFalse(skillerResult.getRecommendations().stream().anyMatch(
                candidate -> candidate.getId().startsWith("pvm:")
                        || candidate.plan() != null
                        && candidate.plan().method() != null
                        && !AccountBuildPolicy.allowsSkill(
                                skiller, candidate.plan().method().getSkill())));
    }

    @Test
    public void returningAccountsKeepNewQuestVisibleAndRespectUimSetupValue()
    {
        StrategyEngine engine = engine();
        for (Scenario profile : new Scenario[] {
                new Scenario("Returning Main", Membership.P2P, 0),
                new Scenario("Returning Iron", Membership.P2P, 1),
                new Scenario("Returning UIM", Membership.P2P, 2)})
        {
            GameData data = returningQuestData(profile);
            StrategyResult result = engine.evaluate(data,
                    StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                    QuestTolerance.NORMAL, GoalType.QUEST_CAPE,
                    false, false, false, new PreferenceProfile());

            assertFalse(profile.name, result.getRecommendations().isEmpty());
            Recommendation lead = result.getRecommendations().get(0);
            assertEquals(profile.name, profile.type == 2
                            ? "prepare:infrastructure:poh-costume-room"
                            : "quest:the-birds-and-the-wasps",
                    lead.getId());
            assertTrue(profile.name, new ActionabilityPolicy()
                    .canLeadQueue(lead));
            StrategyContext context = new StrategyContext(data,
                    StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                    QuestTolerance.NORMAL, GoalType.QUEST_CAPE,
                    false, false, false, new PreferenceProfile());
            assertTrue(profile.name, new CandidateSafetyPolicy()
                    .isAllowed(lead, context));
            assertSpecific(profile.name, lead);

            Recommendation quest = result.getRecommendations().stream()
                    .filter(candidate -> "quest:the-birds-and-the-wasps"
                            .equals(candidate.getId()))
                    .findFirst().orElse(null);
            assertNotNull(profile.name, quest);
            assertEquals(profile.name, Confidence.CHECK_NEEDED,
                    quest.getConfidence());
            assertNotNull(profile.name, quest.getGoalProvenance());
            assertTrue(profile.name, new ActionabilityPolicy()
                    .canLeadQueue(quest));
            assertTrue(profile.name, new CandidateSafetyPolicy()
                    .isAllowed(quest, context));
            assertSpecific(profile.name + " quest", quest);

            String visible = Presentation.compactText(quest, null)
                    .toLowerCase(Locale.ROOT);
            assertTrue(profile.name, visible.contains("insect repellent"));
            assertTrue(profile.name, visible.contains("bird snare"));
            assertFalse(profile.name, visible.contains("grand exchange"));
            assertFalse(profile.name, visible.contains("bank"));
            assertFalse(profile.name, visible.contains("group storage"));
            assertFalse(profile.name, lead.getId().startsWith("pvm:"));
            assertFalse(profile.name, lead.getId().startsWith("skill:"));
        }
    }

    @Test
    public void graveyardQuestCapeUsesReviewedChecksAndFailsClosedForPure()
    {
        StrategyEngine engine = engine();
        GameData standard = graveyardQuestData(false);
        assertTrue(SlayerMasterCatalog.combatLevel(standard.account()) < 95);

        StrategyContext context = new StrategyContext(standard,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.QUEST_CAPE,
                false, false, false, new PreferenceProfile());
        Recommendation direct = TestFixtures.questCandidateProvider(
                        new QuestPriorityCatalog()).candidates(context).stream()
                .filter(candidate -> "quest:the-graveyard"
                        .equals(candidate.getId()))
                .findFirst().orElse(null);
        assertNotNull("Quest provider omitted The Graveyard", direct);
        assertTrue("Provider candidate is not actionable",
                new ActionabilityPolicy().canLeadQueue(direct));
        assertTrue("Provider candidate failed final safety",
                new CandidateSafetyPolicy().isAllowed(direct, context));
        assertTrue("Provider candidate failed presentation quality",
                new RecommendationQualityPolicy().isPresentable(direct));

        StrategyResult result = engine.evaluate(standard,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.QUEST_CAPE,
                false, false, false, new PreferenceProfile());
        Recommendation quest = result.getRecommendations().stream()
                .filter(candidate -> "quest:the-graveyard"
                        .equals(candidate.getId()))
                .findFirst().orElse(null);
        assertNotNull(quest);
        assertEquals("quest:the-graveyard",
                result.getRecommendations().get(0).getId());
        assertEquals(Confidence.CHECK_NEEDED, quest.getConfidence());
        assertTrue(new ActionabilityPolicy().canLeadQueue(quest));
        assertTrue(new CandidateSafetyPolicy().isAllowed(quest, context));
        assertSpecific("The Graveyard", quest);
        assertTrue(quest.getGuidance().getAction().contains("Astral Altar"));
        assertFalse(quest.getGuidance().getAction().contains("95"));

        QuestDefinition definition = new QuestKnowledgeCatalog()
                .definitionFor("The Graveyard");
        assertEquals(0, definition.getCombatLevelRequired());
        assertFalse(definition.getRewardXp().containsKey(Skill.ATTACK));
        assertFalse(definition.getRewardXp().containsKey(Skill.DEFENCE));

        GameData pure = graveyardQuestData(true);
        assertEquals(BuildType.ONE_DEFENCE_PURE,
                AccountBuildPolicy.effectiveBuild(pure.account()));
        StrategyResult pureResult = engine.evaluate(pure,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.QUEST_CAPE,
                false, false, false, new PreferenceProfile());
        assertFalse(pureResult.getRecommendations().isEmpty());
        assertFalse(pureResult.getRecommendations().stream().anyMatch(
                candidate -> "quest:the-graveyard".equals(candidate.getId())));
        assertFalse(pureResult.getRecommendations().stream().anyMatch(
                candidate -> candidate.getSafetyEvidence().affectedSkill
                        == Skill.DEFENCE
                        || candidate.getSafetyEvidence().buildEffect
                        == Safety.BuildEffect.POTENTIALLY_IRREVERSIBLE
                        || candidate.plan() != null
                        && candidate.plan().method() != null
                        && candidate.plan().method().getSkill()
                        == Skill.DEFENCE));

        Recommendation pureLead = pureResult.getRecommendations().get(0);
        assertEquals("prepare:infrastructure:poh-costume-room",
                pureLead.getId());
        StrategyContext pureContext = new StrategyContext(pure,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.QUEST_CAPE,
                false, false, false, new PreferenceProfile());
        assertTrue(new ActionabilityPolicy().canLeadQueue(pureLead));
        assertTrue(new CandidateSafetyPolicy().isAllowed(
                pureLead, pureContext));
        assertSpecific("Graveyard pure", pureLead);
        String pureText = (Presentation.compactText(pureLead, null) + "\n"
                + TestFixtures.detailedText(pureLead, null))
                .toLowerCase(Locale.ROOT);
        assertFalse(pureText.contains("defence xp"));
        assertFalse(pureText.contains("defence experience"));
        assertFalse(pureText.contains("the graveyard"));
    }

    @Test
    public void tenHitpointsQuestCapeKeepsSafeProgressionWithoutHpRisk()
    {
        StrategyEngine engine = engine();
        GameData standard = graveyardQuestData(false);
        GameData tenHitpoints = withHitpoints(standard,
                "Graveyard 10 HP", 10);
        assertEquals(BuildType.STANDARD,
                AccountBuildPolicy.effectiveBuild(standard.account()));
        assertEquals(BuildType.TEN_HITPOINTS,
                AccountBuildPolicy.effectiveBuild(tenHitpoints.account()));

        StrategyResult standardResult = engine.evaluate(standard,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.QUEST_CAPE,
                false, false, false, new PreferenceProfile());
        assertEquals("quest:the-graveyard",
                standardResult.getRecommendations().get(0).getId());

        StrategyResult result = engine.evaluate(tenHitpoints,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.QUEST_CAPE,
                false, false, false, new PreferenceProfile());
        assertFalse(result.getRecommendations().isEmpty());
        assertFalse(result.getRecommendations().stream().anyMatch(candidate ->
                "quest:the-graveyard".equals(candidate.getId())
                        || candidate.getSafetyEvidence().buildEffect
                        == Safety.BuildEffect.POTENTIALLY_IRREVERSIBLE
                        || candidate.getSafetyEvidence().affectedSkill
                        == Skill.HITPOINTS
                        || candidate.getSafetyEvidence().affectedSkill != null
                        && !AccountBuildPolicy.allowsSkill(
                                tenHitpoints.account(),
                                candidate.getSafetyEvidence().affectedSkill)
                        || candidate.plan() != null
                        && candidate.plan().method() != null
                        && !AccountBuildPolicy.allowsMethod(
                                tenHitpoints.account(),
                                candidate.plan().method())));

        Recommendation lead = result.getRecommendations().get(0);
        assertEquals("prepare:infrastructure:poh-costume-room", lead.getId());
        StrategyContext context = new StrategyContext(tenHitpoints,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.QUEST_CAPE,
                false, false, false, new PreferenceProfile());
        assertTrue(new ActionabilityPolicy().canLeadQueue(lead));
        assertTrue(new CandidateSafetyPolicy().isAllowed(lead, context));
        assertSpecific("Graveyard 10 HP", lead);
        assertTrue(result.getRecommendations().stream().anyMatch(candidate ->
                "upgrade:angler-outfit".equals(candidate.getId())));

        String visible = (Presentation.compactText(lead, null) + "\n"
                + TestFixtures.detailedText(lead, null))
                .toLowerCase(Locale.ROOT);
        assertFalse(visible.contains("hitpoints xp"));
        assertFalse(visible.contains("hitpoints experience"));
        assertFalse(visible.contains("the graveyard"));
    }

    @Test
    public void defencePureQuestCapeKeepsLegalProgressionVisible()
    {
        StrategyEngine engine = engine();
        GameData standard = graveyardQuestData(false);
        Map<Skill, Integer> replacements = new EnumMap<>(Skill.class);
        replacements.put(Skill.ATTACK, 1);
        replacements.put(Skill.STRENGTH, 1);
        replacements.put(Skill.RANGED, 1);
        replacements.put(Skill.MAGIC, 1);
        GameData defencePure = withLevels(standard,
                "Graveyard Defence pure", replacements);
        assertEquals(BuildType.DEFENCE_PURE,
                AccountBuildPolicy.effectiveBuild(defencePure.account()));

        StrategyResult standardResult = engine.evaluate(standard,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.QUEST_CAPE,
                false, false, false, new PreferenceProfile());
        assertEquals("quest:the-graveyard",
                standardResult.getRecommendations().get(0).getId());

        StrategyResult result = engine.evaluate(defencePure,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.QUEST_CAPE,
                false, false, false, new PreferenceProfile());
        assertFalse(result.getRecommendations().isEmpty());
        assertFalse(result.getRecommendations().stream().anyMatch(candidate ->
                "quest:the-graveyard".equals(candidate.getId())
                        || candidate.getSafetyEvidence().buildEffect
                        == Safety.BuildEffect.POTENTIALLY_IRREVERSIBLE
                        || candidate.getSafetyEvidence().affectedSkill != null
                        && !AccountBuildPolicy.allowsSkill(
                                defencePure.account(),
                                candidate.getSafetyEvidence().affectedSkill)
                        || candidate.plan() != null
                        && candidate.plan().method() != null
                        && !AccountBuildPolicy.allowsMethod(
                                defencePure.account(),
                                candidate.plan().method())));

        Recommendation lead = result.getRecommendations().get(0);
        assertEquals("prepare:infrastructure:poh-costume-room", lead.getId());
        StrategyContext context = new StrategyContext(defencePure,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.QUEST_CAPE,
                false, false, false, new PreferenceProfile());
        assertTrue(new ActionabilityPolicy().canLeadQueue(lead));
        assertTrue(new CandidateSafetyPolicy().isAllowed(lead, context));
        assertSpecific("Graveyard Defence pure", lead);

        Recommendation torso = result.getRecommendations().stream()
                .filter(candidate -> "upgrade:fighter-torso"
                        .equals(candidate.getId()))
                .findFirst().orElse(null);
        assertNotNull(torso);
        assertTrue(new ActionabilityPolicy().canLeadQueue(torso));
        assertTrue(new CandidateSafetyPolicy().isAllowed(torso, context));
        String torsoText = (Presentation.compactText(torso, null) + "\n"
                + TestFixtures.detailedText(torso, null))
                .toLowerCase(Locale.ROOT);
        assertTrue(torsoText.contains(
                "defence-training legal attacker style"));
        assertFalse(torsoText.contains("train attack"));
        assertFalse(torsoText.contains("train strength"));
        assertFalse(torsoText.contains("train ranged"));
        assertFalse(torsoText.contains("train magic"));

        String leadText = (Presentation.compactText(lead, null) + "\n"
                + TestFixtures.detailedText(lead, null))
                .toLowerCase(Locale.ROOT);
        assertFalse(leadText.contains("attack xp"));
        assertFalse(leadText.contains("strength xp"));
        assertFalse(leadText.contains("ranged xp"));
        assertFalse(leadText.contains("magic xp"));
        assertFalse(leadText.contains("slayer xp"));
        assertFalse(leadText.contains("the graveyard"));
    }

    @Test
    public void prayerSkillerQuestCapeKeepsNonCombatProgressionVisible()
    {
        StrategyEngine engine = engine();
        GameData standard = graveyardQuestData(false);
        Map<Skill, Integer> replacements = new EnumMap<>(Skill.class);
        for (Skill skill : Arrays.asList(Skill.ATTACK, Skill.STRENGTH,
                Skill.DEFENCE, Skill.RANGED, Skill.MAGIC))
            replacements.put(skill, 1);
        replacements.put(Skill.HITPOINTS, 10);
        GameData prayerSkiller = withLevels(standard,
                "Graveyard Prayer skiller", replacements);
        assertEquals(BuildType.PRAYER_SKILLER,
                AccountBuildPolicy.effectiveBuild(prayerSkiller.account()));

        StrategyResult standardResult = engine.evaluate(standard,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.QUEST_CAPE,
                false, false, false, new PreferenceProfile());
        assertEquals("quest:the-graveyard",
                standardResult.getRecommendations().get(0).getId());

        StrategyResult result = engine.evaluate(prayerSkiller,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.QUEST_CAPE,
                false, false, false, new PreferenceProfile());
        assertFalse(result.getRecommendations().isEmpty());
        assertFalse(result.getRecommendations().stream().anyMatch(candidate ->
                "quest:the-graveyard".equals(candidate.getId())
                        || candidate.getSafetyEvidence().buildEffect
                        == Safety.BuildEffect.POTENTIALLY_IRREVERSIBLE
                        || candidate.getSafetyEvidence().affectedSkill != null
                        && !AccountBuildPolicy.allowsSkill(
                                prayerSkiller.account(),
                                candidate.getSafetyEvidence().affectedSkill)
                        || candidate.plan() != null
                        && candidate.plan().method() != null
                        && !AccountBuildPolicy.allowsMethod(
                                prayerSkiller.account(),
                                candidate.plan().method())));

        Recommendation lead = result.getRecommendations().get(0);
        assertEquals("prepare:infrastructure:poh-costume-room", lead.getId());
        StrategyContext context = new StrategyContext(prayerSkiller,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.QUEST_CAPE,
                false, false, false, new PreferenceProfile());
        assertTrue(new ActionabilityPolicy().canLeadQueue(lead));
        assertTrue(new CandidateSafetyPolicy().isAllowed(lead, context));
        assertSpecific("Graveyard Prayer skiller", lead);
        assertTrue(result.getRecommendations().stream().anyMatch(candidate ->
                "upgrade:angler-outfit".equals(candidate.getId())));

        String visible = (Presentation.compactText(lead, null) + "\n"
                + TestFixtures.detailedText(lead, null))
                .toLowerCase(Locale.ROOT);
        for (String protectedXp : Arrays.asList("attack xp", "strength xp",
                "defence xp", "ranged xp", "magic xp", "slayer xp"))
            assertFalse(protectedXp, visible.contains(protectedXp));
        assertFalse(visible.contains("the graveyard"));
    }

    @Test
    public void obsidianMaulerQuestCapeKeepsLegalProgressionVisible()
    {
        StrategyEngine engine = engine();
        GameData standard = graveyardQuestData(false);
        Map<Skill, Integer> replacements = new EnumMap<>(Skill.class);
        replacements.put(Skill.ATTACK, 1);
        replacements.put(Skill.DEFENCE, 1);
        GameData mauler = withLevels(standard,
                "Graveyard Obsidian mauler", replacements);
        assertEquals(BuildType.OBSIDIAN_MAULER,
                AccountBuildPolicy.effectiveBuild(mauler.account()));
        assertEquals(70, mauler.account().level(Skill.RANGED));
        assertEquals(70, mauler.account().level(Skill.MAGIC));

        StrategyResult standardResult = engine.evaluate(standard,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.QUEST_CAPE,
                false, false, false, new PreferenceProfile());
        assertEquals("quest:the-graveyard",
                standardResult.getRecommendations().get(0).getId());

        StrategyResult result = engine.evaluate(mauler,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.QUEST_CAPE,
                false, false, false, new PreferenceProfile());
        assertFalse(result.getRecommendations().isEmpty());
        assertFalse(result.getRecommendations().stream().anyMatch(candidate ->
                "quest:the-graveyard".equals(candidate.getId())
                        || candidate.getSafetyEvidence().buildEffect
                        == Safety.BuildEffect.POTENTIALLY_IRREVERSIBLE
                        || candidate.getSafetyEvidence().affectedSkill != null
                        && !AccountBuildPolicy.allowsSkill(mauler.account(),
                                candidate.getSafetyEvidence().affectedSkill)
                        || candidate.plan() != null
                        && candidate.plan().method() != null
                        && !AccountBuildPolicy.allowsMethod(mauler.account(),
                                candidate.plan().method())));

        Recommendation lead = result.getRecommendations().get(0);
        assertEquals("prepare:infrastructure:poh-costume-room", lead.getId());
        StrategyContext context = new StrategyContext(mauler,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.QUEST_CAPE,
                false, false, false, new PreferenceProfile());
        assertTrue(new ActionabilityPolicy().canLeadQueue(lead));
        assertTrue(new CandidateSafetyPolicy().isAllowed(lead, context));
        assertSpecific("Graveyard Obsidian mauler", lead);
        assertTrue(result.getRecommendations().stream().anyMatch(candidate ->
                "upgrade:angler-outfit".equals(candidate.getId())));

        Recommendation slayer = result.getRecommendations().stream()
                .filter(candidate -> "slayer:get-task".equals(candidate.getId()))
                .findFirst().orElse(null);
        assertNotNull(slayer);
        assertTrue(new ActionabilityPolicy().canLeadQueue(slayer));
        assertTrue(new CandidateSafetyPolicy().isAllowed(slayer, context));
        String slayerText = (Presentation.compactText(slayer, null) + "\n"
                + TestFixtures.detailedText(slayer, null))
                .toLowerCase(Locale.ROOT);
        assertTrue(slayerText.contains("get your next slayer assignment"));
        assertFalse(slayerText.contains("train attack"));
        assertFalse(slayerText.contains("train defence"));

        String leadText = (Presentation.compactText(lead, null) + "\n"
                + TestFixtures.detailedText(lead, null))
                .toLowerCase(Locale.ROOT);
        assertFalse(leadText.contains("attack xp"));
        assertFalse(leadText.contains("defence xp"));
        assertFalse(leadText.contains("the graveyard"));
    }

    @Test
    public void cappedLowDefencePureQuestCapeStopsDefenceProgression()
    {
        StrategyEngine engine = engine();
        GameData standard = graveyardQuestData(false);
        Map<Skill, Integer> replacements = new EnumMap<>(Skill.class);
        replacements.put(Skill.DEFENCE, 13);
        GameData pure = withLevels(standard,
                "Graveyard capped low Defence pure", replacements);
        assertEquals(BuildType.LOW_DEFENCE_PURE,
                AccountBuildPolicy.effectiveBuild(pure.account()));
        assertFalse(AccountBuildPolicy.allowsSkill(
                pure.account(), Skill.DEFENCE));

        StrategyResult standardResult = engine.evaluate(standard,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.QUEST_CAPE,
                false, false, false, new PreferenceProfile());
        assertEquals("quest:the-graveyard",
                standardResult.getRecommendations().get(0).getId());

        StrategyResult result = engine.evaluate(pure,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.QUEST_CAPE,
                false, false, false, new PreferenceProfile());
        assertFalse(result.getRecommendations().isEmpty());
        assertFalse(result.getRecommendations().stream().anyMatch(candidate ->
                "quest:the-graveyard".equals(candidate.getId())
                        || candidate.getSafetyEvidence().buildEffect
                        == Safety.BuildEffect.POTENTIALLY_IRREVERSIBLE
                        || candidate.getSafetyEvidence().affectedSkill != null
                        && !AccountBuildPolicy.allowsSkill(pure.account(),
                                candidate.getSafetyEvidence().affectedSkill)
                        || candidate.plan() != null
                        && candidate.plan().method() != null
                        && !AccountBuildPolicy.allowsMethod(pure.account(),
                                candidate.plan().method())));

        Recommendation lead = result.getRecommendations().get(0);
        assertEquals("prepare:infrastructure:poh-costume-room", lead.getId());
        StrategyContext context = new StrategyContext(pure,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.QUEST_CAPE,
                false, false, false, new PreferenceProfile());
        assertTrue(new ActionabilityPolicy().canLeadQueue(lead));
        assertTrue(new CandidateSafetyPolicy().isAllowed(lead, context));
        assertSpecific("Graveyard capped low Defence pure", lead);
        assertTrue(result.getRecommendations().stream().anyMatch(candidate ->
                "upgrade:angler-outfit".equals(candidate.getId())));
        assertTrue(result.getRecommendations().stream().anyMatch(candidate ->
                "slayer:get-task".equals(candidate.getId())));

        for (Recommendation candidate : result.getRecommendations())
        {
            String visible = (Presentation.compactText(candidate, null) + "\n"
                    + TestFixtures.detailedText(candidate, null))
                    .toLowerCase(Locale.ROOT);
            assertFalse(candidate.getId(), visible.contains("train defence"));
            assertFalse(candidate.getId(), visible.contains("defence xp"));
            assertFalse(candidate.getId(),
                    visible.contains("defence experience"));
            assertFalse(candidate.getId(), visible.contains("the graveyard"));
        }
    }

    @Test
    public void belowCapLowDefencePureStopsAtThirteen()
    {
        GameData standard = graveyardQuestData(false);
        Map<Skill, Integer> replacements = new EnumMap<>(Skill.class);
        replacements.put(Skill.DEFENCE, 12);
        GameData pure = withCompletedPressuresAndWeapon(withLevels(standard,
                "Graveyard below-cap low Defence pure", replacements));
        assertEquals(BuildType.LOW_DEFENCE_PURE,
                AccountBuildPolicy.effectiveBuild(pure.account()));
        assertTrue(AccountBuildPolicy.allowsSkill(
                pure.account(), Skill.DEFENCE));
        for (GoalType goal : Arrays.asList(GoalType.AUTOMATIC,
                GoalType.QUEST_CAPE, GoalType.MAX))
        {
            StrategyResult result = engine().evaluate(pure,
                    StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                    QuestTolerance.NORMAL, goal, false, false, false,
                    new PreferenceProfile());
            Recommendation defence = result.getRecommendations().stream()
                    .filter(candidate -> "skill:defence"
                            .equals(candidate.getId()))
                    .findFirst().orElse(null);
            assertNotNull(goal.name(), defence);
            assertEquals(goal.name(), 12, defence.getCurrentLevel());
            assertEquals(goal.name(), 13, defence.getTargetLevel());
            assertEquals(goal.name(), 13,
                    defence.getCurrentExecutionTargetLevel());
            assertEquals(goal.name(), "Train Defence to 13",
                    defence.getTitle());
            StrategyContext context = new StrategyContext(pure,
                    StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                    QuestTolerance.NORMAL, goal,
                    false, false, false, new PreferenceProfile());
            assertTrue(goal.name(), new CandidateSafetyPolicy()
                    .isAllowed(defence, context));
            String visible = (defence.getTitle() + "\n"
                    + Presentation.compactText(defence, null) + "\n"
                    + TestFixtures.detailedText(defence, null))
                    .toLowerCase(Locale.ROOT);
            assertTrue(goal.name(), visible.contains("to 13"));
            assertFalse(goal.name(), visible.contains("level 36"));
            assertFalse(goal.name(), visible.contains("level 40"));
            assertFalse(goal.name(), visible.contains("level 99"));
        }
    }

    @Test
    public void remainingDefenceBuildsStopAtTheirCaps()
    {
        int[] below = {19, 39, 41, 44};
        int[] caps = {20, 40, 42, 45};
        BuildType[] builds = {BuildType.INITIATE_PURE, BuildType.RUNE_PURE,
                BuildType.VOID_PURE, BuildType.ZERKER};
        for (int i = 0; i < caps.length; i++)
        {
            Map<Skill, Integer> replacements = new EnumMap<>(Skill.class);
            replacements.put(Skill.DEFENCE, below[i]);
            GameData data = withCompletedPressuresAndWeapon(withLevels(
                    graveyardQuestData(false), "Defence cap diagnostic",
                    replacements));
            StrategyResult result = engine().evaluate(data,
                    StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                    QuestTolerance.NORMAL, GoalType.MAX,
                    false, false, false, new PreferenceProfile());
            assertEquals(builds[i],
                    AccountBuildPolicy.effectiveBuild(data.account()));
            assertTrue(AccountBuildPolicy.allowsSkill(
                    data.account(), Skill.DEFENCE));
            Recommendation defence = result.getRecommendations().stream()
                    .filter(candidate -> "skill:defence"
                            .equals(candidate.getId()))
                    .findFirst().orElse(null);
            assertNotNull(builds[i].name(), defence);
            assertEquals(builds[i].name(), below[i],
                    defence.getCurrentLevel());
            assertEquals(builds[i].name(), caps[i],
                    defence.getTargetLevel());
            assertEquals(builds[i].name(), caps[i],
                    defence.getCurrentExecutionTargetLevel());
            assertEquals(builds[i].name(), "Train Defence to " + caps[i],
                    defence.getTitle());
            StrategyContext context = new StrategyContext(data,
                    StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                    QuestTolerance.NORMAL, GoalType.MAX,
                    false, false, false, new PreferenceProfile());
            assertTrue(builds[i].name(), new CandidateSafetyPolicy()
                    .isAllowed(defence, context));
            String visible = (defence.getTitle() + "\n"
                    + Presentation.compactText(defence, null) + "\n"
                    + TestFixtures.detailedText(defence, null))
                    .toLowerCase(Locale.ROOT);
            assertTrue(builds[i].name(),
                    visible.contains("to " + caps[i]));
            assertFalse(builds[i].name(), visible.contains("to 99"));

            replacements.put(Skill.DEFENCE, caps[i]);
            GameData capped = withCompletedPressuresAndWeapon(withLevels(
                    graveyardQuestData(false), "Capped Defence diagnostic",
                    replacements));
            StrategyResult cappedResult = engine().evaluate(capped,
                    StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                    QuestTolerance.NORMAL, GoalType.MAX,
                    false, false, false, new PreferenceProfile());
            assertEquals(builds[i],
                    AccountBuildPolicy.effectiveBuild(capped.account()));
            assertFalse(AccountBuildPolicy.allowsSkill(
                    capped.account(), Skill.DEFENCE));
            assertFalse(builds[i].name(), cappedResult.getRecommendations()
                    .stream().anyMatch(candidate ->
                            "skill:defence".equals(candidate.getId())
                                    || candidate.getSafetyEvidence()
                                    .getAffectedSkill() == Skill.DEFENCE
                                    || candidate.plan() != null
                                    && candidate.plan().method() != null
                                    && candidate.plan().method().getSkill()
                                    == Skill.DEFENCE));
        }
    }

    @Test
    public void combatOnlyQueueKeepsLegalCombatAndRejectsNonCombat()
    {
        GameData standard = combatOnlyData(false);
        GameData restricted = combatOnlyData(true);
        RestrictedBuildSuggestion standardSuggestion =
                AccountBuildPolicy.detect(standard.account());
        RestrictedBuildSuggestion restrictedSuggestion =
                AccountBuildPolicy.detect(restricted.account());
        assertEquals(BuildType.COMBAT_ONLY, standardSuggestion.getType());
        assertEquals(Confidence.CHECK_NEEDED,
                standardSuggestion.getConfidence());
        assertEquals(BuildType.STANDARD,
                AccountBuildPolicy.effectiveBuild(standard.account()));
        assertEquals(BuildType.COMBAT_ONLY, restrictedSuggestion.getType());
        assertEquals(Confidence.VERIFIED,
                restrictedSuggestion.getConfidence());
        assertEquals(BuildType.COMBAT_ONLY,
                AccountBuildPolicy.effectiveBuild(restricted.account()));

        StrategyResult standardResult = engine().evaluate(standard,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.MAX,
                false, false, false, new PreferenceProfile());
        Recommendation nonCombat = standardResult.getRecommendations().stream()
                .filter(candidate -> "skill:firemaking"
                        .equals(candidate.getId()))
                .findFirst().orElse(null);
        assertNotNull(nonCombat);
        assertEquals(Skill.FIREMAKING,
                nonCombat.getSafetyEvidence().getAffectedSkill());
        assertTrue(AccountBuildPolicy.allowsSkill(
                standard.account(), Skill.FIREMAKING));
        StrategyContext standardContext = new StrategyContext(standard,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.MAX,
                false, false, false, new PreferenceProfile());
        assertTrue(new ActionabilityPolicy().canLeadQueue(nonCombat));
        assertTrue(new CandidateSafetyPolicy()
                .isAllowed(nonCombat, standardContext));
        assertSpecific("Advisory Combat-only noncombat option", nonCombat);
        String nonCombatVisible = (nonCombat.getTitle() + "\n"
                + Presentation.compactText(nonCombat, null) + "\n"
                + TestFixtures.detailedText(nonCombat, null))
                .toLowerCase(Locale.ROOT);
        assertFalse(nonCombatVisible.contains("combat-only"));

        StrategyResult result = engine().evaluate(restricted,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.MAX,
                false, false, false, new PreferenceProfile());
        assertFalse(result.getRecommendations().isEmpty());
        Recommendation lead = result.getRecommendations().get(0);
        assertEquals("skill:attack", lead.getId());
        assertEquals(Skill.ATTACK,
                lead.getSafetyEvidence().getAffectedSkill());
        StrategyContext context = new StrategyContext(restricted,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.MAX,
                false, false, false, new PreferenceProfile());
        assertTrue(new ActionabilityPolicy().canLeadQueue(lead));
        assertTrue(new CandidateSafetyPolicy().isAllowed(lead, context));
        assertSpecific("Combat-only lead", lead);

        for (Recommendation candidate : result.getRecommendations())
        {
            Safety safety = candidate.getSafetyEvidence();
            assertFalse(candidate.getId(), safety.getBuildEffect()
                    == Safety.BuildEffect.POTENTIALLY_IRREVERSIBLE);
            assertTrue(candidate.getId(), safety.getAffectedSkill() == null
                    || AccountBuildPolicy.allowsSkill(restricted.account(),
                            safety.getAffectedSkill()));
            assertTrue(candidate.getId(), candidate.plan() == null
                    || candidate.plan().method() == null
                    || AccountBuildPolicy.allowsMethod(restricted.account(),
                            candidate.plan().method()));
            String visible = (Presentation.compactText(candidate, null) + "\n"
                    + TestFixtures.detailedText(candidate, null))
                    .toLowerCase(Locale.ROOT);
            for (Skill skill : Skill.values())
                if (!AccountBuildPolicy.allowsSkill(
                        restricted.account(), skill))
                    assertFalse(candidate.getId() + " mentions " + skill,
                            visible.contains(skill.getName()
                                    .toLowerCase(Locale.ROOT)));
        }
    }

    @Test
    public void f2pSkillerKeepsSafeQuestAndRejectsCombatProgression()
    {
        GameData standard = f2pSkillerData(false);
        GameData restricted = f2pSkillerData(true);
        assertEquals(BuildType.STANDARD,
                AccountBuildPolicy.effectiveBuild(standard.account()));
        assertEquals(BuildType.F2P_SKILLER,
                AccountBuildPolicy.effectiveBuild(restricted.account()));

        StrategyResult standardResult = engine().evaluate(standard,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.MAX,
                false, false, false, new PreferenceProfile());
        assertTrue(standardResult.getRecommendations().stream()
                .anyMatch(candidate -> "skill:attack"
                        .equals(candidate.getId())));

        StrategyResult result = engine().evaluate(restricted,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.MAX,
                false, false, false, new PreferenceProfile());
        assertEquals(1, result.getRecommendations().size());
        Recommendation lead = result.getRecommendations().get(0);
        assertEquals("quest:cook-s-assistant", lead.getId());
        assertEquals(Safety.Access.F2P_SAFE,
                lead.getSafetyEvidence().getAccess());
        StrategyContext context = new StrategyContext(restricted,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.MAX,
                false, false, false, new PreferenceProfile());
        assertTrue(new ActionabilityPolicy().canLeadQueue(lead));
        assertTrue(new CandidateSafetyPolicy().isAllowed(lead, context));
        assertSpecific("F2P-skiller lead", lead);

        for (Recommendation candidate : result.getRecommendations())
        {
            Safety safety = candidate.getSafetyEvidence();
            assertEquals(candidate.getId(), Safety.Access.F2P_SAFE,
                    safety.getAccess());
            assertFalse(candidate.getId(), safety.getBuildEffect()
                    == Safety.BuildEffect.POTENTIALLY_IRREVERSIBLE);
            assertTrue(candidate.getId(), safety.getAffectedSkill() == null
                    || AccountBuildPolicy.allowsSkill(restricted.account(),
                            safety.getAffectedSkill()));
            assertTrue(candidate.getId(), candidate.plan() == null
                    || candidate.plan().method() == null
                    || AccountBuildPolicy.allowsMethod(restricted.account(),
                            candidate.plan().method()));
            String visible = (Presentation.compactText(candidate, null) + "\n"
                    + TestFixtures.detailedText(candidate, null))
                    .toLowerCase(Locale.ROOT);
            for (Skill skill : Skill.values())
                if (!AccountBuildPolicy.allowsSkill(
                        restricted.account(), skill))
                    assertFalse(candidate.getId() + " mentions " + skill,
                            visible.contains(skill.getName()
                                    .toLowerCase(Locale.ROOT)));
        }
    }

    @Test
    public void rangeTankSuggestionRemainsAdvisoryInRealQueue()
    {
        GameData data = rangeTankSuggestionData();
        RestrictedBuildSuggestion suggestion =
                AccountBuildPolicy.detect(data.account());
        assertEquals(BuildType.RANGE_TANK, suggestion.getType());
        assertEquals(Confidence.CHECK_NEEDED, suggestion.getConfidence());
        assertEquals(BuildType.STANDARD,
                AccountBuildPolicy.effectiveBuild(data.account()));
        assertEquals(99, AccountBuildPolicy.maximumRecommendedLevel(
                data.account(), Skill.DEFENCE));
        GearProgressionEntry melee = new GearProgressionCatalog().all().stream()
                .filter(entry -> entry.getStyle() == CombatStyle.MELEE_SLASH)
                .findFirst().orElse(null);
        assertNotNull(melee);
        assertTrue(AccountBuildPolicy.allowsGearEntry(data.account(), melee));

        StrategyResult result = engine().evaluate(data,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.MAX,
                false, false, false, new PreferenceProfile());
        assertEquals(3, result.getRecommendations().size());
        Recommendation lead = result.getRecommendations().get(0);
        assertEquals("skill:attack", lead.getId());
        assertTrue(result.getRecommendations().stream()
                .anyMatch(candidate -> "skill:defence"
                        .equals(candidate.getId())));
        assertTrue(result.getRecommendations().stream()
                .anyMatch(candidate -> "skill:strength"
                        .equals(candidate.getId())));
        StrategyContext context = new StrategyContext(data,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.MAX,
                false, false, false, new PreferenceProfile());
        assertTrue(new ActionabilityPolicy().canLeadQueue(lead));
        assertTrue(new CandidateSafetyPolicy().isAllowed(lead, context));
        assertSpecific("Range-tank advisory lead", lead);

        for (Recommendation candidate : result.getRecommendations())
        {
            Safety safety = candidate.getSafetyEvidence();
            assertTrue(candidate.getId(),
                    new CandidateSafetyPolicy().isAllowed(candidate, context));
            assertFalse(candidate.getId(), safety.getBuildEffect()
                    == Safety.BuildEffect.POTENTIALLY_IRREVERSIBLE);
            assertTrue(candidate.getId(), safety.getAffectedSkill() == null
                    || AccountBuildPolicy.allowsSkill(data.account(),
                            safety.getAffectedSkill()));
            assertTrue(candidate.getId(), candidate.plan() == null
                    || candidate.plan().method() == null
                    || AccountBuildPolicy.allowsMethod(data.account(),
                            candidate.plan().method()));
            String visible = (candidate.getTitle() + "\n"
                    + Presentation.compactText(candidate, null) + "\n"
                    + TestFixtures.detailedText(candidate, null))
                    .toLowerCase(Locale.ROOT);
            assertFalse(candidate.getId(), visible.contains("range tank"));
        }
    }

    @Test
    public void constructionResourcesControlConfidenceAndVisibleEvidence()
    {
        GameData empty = constructionResourceData(false);
        StrategyResult emptyResult = engine().evaluate(empty,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.MAX,
                false, false, false, new PreferenceProfile());
        Recommendation needsSupplies = emptyResult.getRecommendations().get(0);
        assertEquals("skill:construction", needsSupplies.getId());
        assertEquals("construction_crude_chairs",
                needsSupplies.plan().method().getId());
        assertEquals(Confidence.CHECK_NEEDED, needsSupplies.getConfidence());
        assertEquals(33, needsSupplies.getCurrentExecutionTargetLevel());
        StrategyContext emptyContext = new StrategyContext(empty,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.MAX,
                false, false, false, new PreferenceProfile());
        assertTrue(new ActionabilityPolicy().canLeadQueue(needsSupplies));
        assertTrue(new CandidateSafetyPolicy()
                .isAllowed(needsSupplies, emptyContext));
        assertSpecific("Construction preparation lead", needsSupplies);

        Map<String, RequirementState> emptyChecks = new HashMap<>();
        for (EvidenceCheck check
                : needsSupplies.plan().getRequirementChecks())
            emptyChecks.put(check.getLabel(), check.getState());
        assertEquals(RequirementState.VERIFIED,
                emptyChecks.get("Player-owned house"));
        assertEquals(RequirementState.VERIFIED,
                emptyChecks.get("POH Parlour"));
        for (String label : Arrays.asList(
                "Planks", "Nails", "Hammer", "Saw"))
            assertEquals(label, RequirementState.CHECK_NEEDED,
                    emptyChecks.get(label));

        String emptySupplies = needsSupplies.getGuidance().getSupplies();
        assertTrue(emptySupplies.contains("two planks"));
        assertTrue(emptySupplies.contains("at least two steel nails"));
        assertTrue(emptySupplies.contains("extra steel nails"));
        assertTrue(emptySupplies.contains("hammer and saw"));
        assertFalse(emptySupplies.contains("Observed:"));
        assertTrue(needsSupplies.getGuidance().getNote()
                .contains("does not fabricate an exact nail total"));

        GameData prepared = constructionResourceData(true);
        StrategyResult preparedResult = engine().evaluate(prepared,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.MAX,
                false, false, false, new PreferenceProfile());
        Recommendation ready = preparedResult.getRecommendations().get(0);
        assertEquals("skill:construction", ready.getId());
        assertEquals("construction_crude_chairs",
                ready.plan().method().getId());
        assertEquals(Confidence.VERIFIED, ready.getConfidence());
        assertEquals(33, ready.getCurrentExecutionTargetLevel());
        for (EvidenceCheck check : ready.plan().getRequirementChecks())
            assertEquals(check.getLabel(), RequirementState.VERIFIED,
                    check.getState());
        assertTrue(ready.getGuidance().getSupplies()
                .contains("Observed: 2x Plank, 10x Steel nails, 1x Hammer, 1x Saw"));
        StrategyContext preparedContext = new StrategyContext(prepared,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.MAX,
                false, false, false, new PreferenceProfile());
        assertTrue(new ActionabilityPolicy().canLeadQueue(ready));
        assertTrue(new CandidateSafetyPolicy()
                .isAllowed(ready, preparedContext));
        assertSpecific("Prepared Construction lead", ready);
    }

    @Test
    public void constructionResourceProvenanceRespectsBankAndUimBoundaries()
    {
        GameData banked = constructionResourceData(0,
                new ItemsState(Collections.emptyList(), true),
                new ItemsState(constructionSupplies(), 1L));
        Recommendation retrieve = engine().evaluate(banked,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.MAX,
                false, false, false, new PreferenceProfile())
                .getRecommendations().get(0);
        assertEquals("skill:construction", retrieve.getId());
        assertEquals(Confidence.VERIFIED, retrieve.getConfidence());
        assertTrue(retrieve.getGuidance().getSupplies()
                .contains("Withdraw observed bank stock: 2x Plank, 10x Steel nails, 1x Hammer, 1x Saw"));
        assertFalse(retrieve.getGuidance().getSupplies().contains("Observed:"));

        GameData unknownBank = constructionResourceData(0,
                new ItemsState(Collections.emptyList(), true),
                ItemsState.unknown());
        Recommendation unknown = engine().evaluate(unknownBank,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.MAX,
                false, false, false, new PreferenceProfile())
                .getRecommendations().get(0);
        assertEquals("skill:construction", unknown.getId());
        assertEquals(Confidence.CHECK_NEEDED, unknown.getConfidence());
        assertFalse(unknown.getGuidance().getSupplies()
                .contains("observed bank stock"));
        assertFalse(unknown.getGuidance().getSupplies().contains("Observed:"));

        GameData uimBank = constructionResourceData(2,
                new ItemsState(Collections.emptyList(), true),
                new ItemsState(constructionSupplies(), 1L));
        Recommendation uim = engine().evaluate(uimBank,
                StrategyMode.BALANCED, SessionIntent.PICK_FOR_ME,
                QuestTolerance.NORMAL, GoalType.MAX,
                false, false, false, new PreferenceProfile())
                .getRecommendations().get(0);
        assertEquals("skill:construction", uim.getId());
        assertEquals(Confidence.CHECK_NEEDED, uim.getConfidence());
        for (EvidenceCheck check : uim.plan().getRequirementChecks())
            if (Arrays.asList("Planks", "Nails", "Hammer", "Saw")
                    .contains(check.getLabel()))
                assertEquals(check.getLabel(), RequirementState.CHECK_NEEDED,
                        check.getState());
        assertFalse(uim.getGuidance().getSupplies()
                .contains("observed bank stock"));
        assertFalse(uim.getGuidance().getSupplies().contains("Observed:"));
    }

    @Test
    public void constructionMixedAndGroupStorageProvenanceStaysExplicit()
    {
        GameData split = constructionResourceData(0,
                new ItemsState(Arrays.asList(
                        new ItemState(ItemID.WOODPLANK, "Plank", 1),
                        new ItemState(ItemID.NAILS, "Steel nails", 5),
                        new ItemState(ItemID.HAMMER, "Hammer", 1)), true),
                new ItemsState(Arrays.asList(
                        new ItemState(ItemID.WOODPLANK, "Plank", 1),
                        new ItemState(ItemID.NAILS, "Steel nails", 5),
                        new ItemState(ItemID.POH_SAW, "Saw", 1)), 1L));
        Recommendation mixed = constructionLead(split, false);
        assertEquals(Confidence.VERIFIED, mixed.getConfidence());
        assertTrue(mixed.getGuidance().getSupplies().contains(
                "Observed: 1x Plank, 5x Steel nails, 1x Hammer."));
        assertTrue(mixed.getGuidance().getSupplies().contains(
                "Withdraw observed bank stock: 1x Plank, 5x Steel nails, 1x Saw."));

        ItemsState freshGroup = new ItemsState(true, constructionSupplies());
        GameData gim = constructionResourceData(4,
                new ItemsState(Collections.emptyList(), true),
                new ItemsState(Collections.emptyList(), 1L), freshGroup);
        Recommendation shared = constructionLead(gim, true);
        assertEquals(Confidence.VERIFIED, shared.getConfidence());
        assertTrue(shared.getGuidance().getSupplies().contains(
                "Withdraw freshly observed Group Storage stock: 2x Plank, 10x Steel nails, 1x Hammer, 1x Saw."));
        assertFalse(shared.getGuidance().getSupplies().contains("Observed:"));

        Recommendation disabled = constructionLead(gim, false);
        assertEquals(Confidence.CHECK_NEEDED, disabled.getConfidence());
        assertFalse(disabled.getGuidance().getSupplies().contains("Group Storage"));
        assertFalse(disabled.getGuidance().getSupplies().contains("Observed:"));

        ItemsState staleGroup = new ItemsState(true, constructionSupplies(),
                System.currentTimeMillis() - ItemsState.FRESH_FOR_MILLIS - 1L);
        GameData stale = constructionResourceData(4,
                new ItemsState(Collections.emptyList(), true),
                new ItemsState(Collections.emptyList(), 1L), staleGroup);
        Recommendation staleLead = constructionLead(stale, true);
        assertEquals(Confidence.CHECK_NEEDED, staleLead.getConfidence());
        assertFalse(staleLead.getGuidance().getSupplies()
                .contains("Group Storage"));
        assertFalse(staleLead.getGuidance().getSupplies().contains("Observed:"));
    }

    private static GameData withHitpoints(GameData base,
            String name, int hitpoints)
    {
        Map<Skill, Integer> replacements = new EnumMap<>(Skill.class);
        replacements.put(Skill.HITPOINTS, hitpoints);
        return withLevels(base, name, replacements);
    }

    private static GameData combatOnlyData(boolean restricted)
    {
        GameData base = data(new Scenario("Combat-only diagnostic",
                Membership.P2P, 0), 50);
        Map<Skill, Integer> replacements = new EnumMap<>(Skill.class);
        for (Skill skill : Skill.values())
            if (!Arrays.asList(Skill.ATTACK, Skill.STRENGTH, Skill.DEFENCE,
                    Skill.HITPOINTS, Skill.RANGED, Skill.PRAYER, Skill.MAGIC,
                    Skill.SLAYER).contains(skill))
                replacements.put(skill, 1);
        if (!restricted) replacements.put(Skill.COOKING, 2);
        return withCompletedPressuresAndWeapon(withLevels(base,
                restricted ? "Verified Combat-only" : "Matched Main",
                replacements));
    }

    private static GameData f2pSkillerData(boolean restricted)
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
        int total = 0;
        long totalXp = 0L;
        for (Skill skill : Skill.values())
        {
            boolean combat = Arrays.asList(Skill.ATTACK, Skill.STRENGTH,
                    Skill.DEFENCE, Skill.RANGED, Skill.PRAYER, Skill.MAGIC,
                    Skill.SLAYER).contains(skill);
            int level = skill == Skill.HITPOINTS ? 10 : combat ? 1 : 30;
            if (!restricted && skill == Skill.ATTACK) level = 2;
            levels.put(skill, level);
            int valueXp = level <= 1 ? 0 : Experience.getXpForLevel(level);
            xp.put(skill, valueXp);
            total += level;
            totalXp += valueXp;
        }
        AccountSnapshot account = new AccountSnapshot(
                restricted ? "Verified F2P skiller" : "Matched F2P Main",
                restricted ? 51_001L : 51_002L, 0, "Main",
                Membership.F2P, 0, total, totalXp, levels, xp);
        GameData base = data(new Scenario("F2P skiller diagnostic",
                Membership.F2P, 0), 5);
        return GameData.builder(account)
                .inventory(base.inventory())
                .equipment(base.equipment())
                .bank(base.bank())
                .quests(base.quests())
                .build();
    }

    private static GameData rangeTankSuggestionData()
    {
        Map<Skill, Integer> replacements = new EnumMap<>(Skill.class);
        replacements.put(Skill.RANGED, 80);
        return withCompletedPressuresAndWeapon(withLevels(
                graveyardQuestData(false), "Range-tank suggestion",
                replacements));
    }

    private static GameData constructionResourceData(boolean prepared)
    {
        return constructionResourceData(0,
                new ItemsState(prepared ? constructionSupplies()
                        : Collections.emptyList(), true),
                new ItemsState(Collections.emptyList(), 1L));
    }

    private static GameData constructionResourceData(int typeCode,
            ItemsState inventory, ItemsState bank)
    {
        return constructionResourceData(typeCode, inventory, bank, null);
    }

    private static GameData constructionResourceData(int typeCode,
            ItemsState inventory, ItemsState bank, ItemsState groupStorage)
    {
        GameData base = withLevels(data(new Scenario("Construction resources",
                Membership.P2P, typeCode), 99), "Construction resources",
                Collections.singletonMap(Skill.CONSTRUCTION, 1));
        Map<String, Capability> furniture = new HashMap<>();
        furniture.put("room:parlour", Capability.VERIFIED);
        return GameData.builder(base.account())
                .inventory(inventory)
                .equipment(new ItemsState(Collections.emptyList()))
                .bank(bank)
                .groupStorage(groupStorage)
                .quests(base.quests())
                .slayer(base.slayer())
                .poh(new PohSnapshot(Capability.VERIFIED, furniture))
                .build();
    }

    private static Recommendation constructionLead(GameData data,
            boolean useGroupStorage)
    {
        return engine().evaluate(data, StrategyMode.BALANCED,
                SessionIntent.PICK_FOR_ME, QuestTolerance.NORMAL, GoalType.MAX,
                useGroupStorage, false, false, new PreferenceProfile())
                .getRecommendations().get(0);
    }

    private static List<ItemState> constructionSupplies()
    {
        return Arrays.asList(
                new ItemState(ItemID.WOODPLANK, "Plank", 2),
                new ItemState(ItemID.NAILS, "Steel nails", 10),
                new ItemState(ItemID.HAMMER, "Hammer", 1),
                new ItemState(ItemID.POH_SAW, "Saw", 1));
    }

    private static GameData withLevels(GameData base,
            String name, Map<Skill, Integer> replacements)
    {
        Map<Skill, Integer> levels = new EnumMap<>(
                base.account().getSkillLevels());
        Map<Skill, Integer> xp = new EnumMap<>(
                base.account().getSkillExperience());
        for (Map.Entry<Skill, Integer> entry : replacements.entrySet())
        {
            levels.put(entry.getKey(), entry.getValue());
            xp.put(entry.getKey(), entry.getValue() <= 1 ? 0
                    : Experience.getXpForLevel(entry.getValue()));
        }
        int total = levels.values().stream().mapToInt(Integer::intValue).sum();
        long totalXp = xp.values().stream().mapToLong(Integer::longValue).sum();
        AccountSnapshot account = new AccountSnapshot(name,
                base.account().getAccountHash() + replacements.hashCode(),
                base.account().getAccountTypeCode(),
                base.account().getAccountTypeName(),
                base.account().getMembershipStatus(),
                base.account().getMembershipCredit(), total, totalXp,
                levels, xp);
        return GameData.builder(account)
                .inventory(base.inventory())
                .equipment(base.equipment())
                .bank(base.bank())
                .quests(base.quests())
                .slayer(base.slayer())
                .poh(base.poh())
                .build();
    }

    private static GameData withCompletedPressuresAndWeapon(GameData base)
    {
        List<ItemState> items = new ArrayList<>(base.inventory().getItems());
        items.add(new ItemState(30_001, "Angler hat", 1));
        items.add(new ItemState(30_002, "Angler top", 1));
        items.add(new ItemState(30_003, "Angler waders", 1));
        items.add(new ItemState(30_004, "Angler boots", 1));
        Map<String, Capability> furniture = new HashMap<>();
        for (InfrastructureMilestone definition
                : new InfrastructureMilestoneCatalog().all())
            if (definition.getEvidenceKind()
                    == InfrastructureEvidenceKind.POH_FURNITURE)
                furniture.put(definition.getEvidenceKey(), Capability.VERIFIED);
        return GameData.builder(base.account())
                .inventory(new ItemsState(items, true))
                .equipment(new ItemsState(Collections.singletonList(
                        new ItemState(ItemID.BRONZE_SCIMITAR,
                                "Bronze scimitar", 1))))
                .bank(base.bank())
                .quests(base.quests())
                .poh(new PohSnapshot(Capability.VERIFIED, furniture))
                .build();
    }

    private static StrategyEngine engine()
    {
        TrainingMethodSelector selector = TestFixtures.trainingMethodSelector(
                new TrainingMethodCatalog(),
                new RequirementEvidenceEngine(new FarmingAccessEvaluator(new FarmingAccessCatalog()), new AgilityAccessEvaluator(new AgilityCourseCatalog()), new SkillSupplyCatalog()),
                new TrainingMethodPolicy(), new MethodStrategyKnowledgeCatalog(),
                new UimInventoryResolutionService());
        StrategyCandidateRegistry registry = new StrategyCandidateRegistry(
                Arrays.asList(
                        new ClueCandidateProvider(),
                        new PvmCandidateProvider(),
                        TestFixtures.questCandidateProvider(new QuestPriorityCatalog()),
                        new DiaryCandidateProvider(),
                        new CombatAchievementCandidateProvider(),
                        new InfrastructureCandidateProvider(
                                new InfrastructureMilestoneCatalog(),
                                new InfrastructureUnlockValueService(),
                                new UimRecurringPressureService(
                                        new ActivityStrategyKnowledgeCatalog(),
                                        new MethodStrategyKnowledgeCatalog(),
                                        new TrainingMethodCatalog())),
                        new ProgressionUpgradeCandidateProvider(),
                        new ResourceDetourCandidateProvider(),
                        TestFixtures.slayerCandidateProvider(),
                        new GearCandidateProvider(new GearProgressionCatalog()),
                        new MoneyMakingCandidateProvider(new MoneyMakingCatalog()),
                        new MinigameCandidateProvider(new MinigameCatalog()),
                        new CollectionLogCandidateProvider()));
        return TestFixtures.strategyEngine(TestFixtures.recommendationEngine(selector), null,
                null, registry, new ActionabilityPolicy(),
                TestFixtures.recommendationIntelligenceService(),
                new CandidateSafetyPolicy(),
                TestFixtures.goalDependencyProvenanceService());
    }

    private static GameData returningQuestData(Scenario scenario)
    {
        GameData base = data(scenario, 99);
        Map<String, QuestStatus> quests = Collections.singletonMap(
                "The Birds and the Wasps", QuestStatus.NOT_STARTED);
        GameData.Builder builder = GameData.builder(base.account())
                .inventory(new ItemsState(preparedItems(), true))
                .equipment(new ItemsState(Collections.emptyList()))
                .quests(new QuestSnapshot(quests))
                .slayer(TestFixtures.slayerSnapshot(null, 0, null, 0,
                        Confidence.VERIFIED))
                .poh(observedEmptyPoh());
        if (scenario.type != 2)
            builder.bank(new ItemsState(Collections.emptyList(), 1L));
        return builder.build();
    }

    private static GameData graveyardQuestData(boolean oneDefence)
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
        for (Skill skill : Skill.values())
            levels.put(skill, 99);
        levels.put(Skill.ATTACK, 60);
        levels.put(Skill.STRENGTH, 70);
        levels.put(Skill.DEFENCE, oneDefence ? 1 : 70);
        levels.put(Skill.RANGED, 70);
        levels.put(Skill.PRAYER, 43);
        levels.put(Skill.MAGIC, 70);
        levels.put(Skill.HITPOINTS, 70);
        int total = levels.values().stream().mapToInt(Integer::intValue).sum();
        long totalXp = 0L;
        for (Map.Entry<Skill, Integer> entry : levels.entrySet())
        {
            int value = entry.getValue() <= 1 ? 0
                    : Experience.getXpForLevel(entry.getValue());
            xp.put(entry.getKey(), value);
            totalXp += value;
        }
        AccountSnapshot account = new AccountSnapshot(
                oneDefence ? "Graveyard pure" : "Graveyard main",
                oneDefence ? 60_002L : 60_001L, 0, "Main", Membership.P2P,
                1, total, totalXp, levels, xp);

        Map<String, QuestStatus> quests = new HashMap<>();
        quests.put("The Fremennik Exiles", QuestStatus.COMPLETE);
        quests.put("Olaf's Quest", QuestStatus.COMPLETE);
        quests.put("Pandemonium", QuestStatus.COMPLETE);
        quests.put("The Graveyard", QuestStatus.NOT_STARTED);
        List<ItemState> items = Arrays.asList(
                new ItemState(20_001, "Spade", 1),
                new ItemState(ItemID.KNIFE, "Knife", 1),
                new ItemState(20_002, "Arctic pine logs", 7),
                new ItemState(20_003, "Soul rune", 21),
                new ItemState(ItemID.HAMMER, "Hammer", 1));
        return GameData.builder(account)
                .inventory(new ItemsState(items, true))
                .equipment(new ItemsState(Collections.emptyList()))
                .bank(new ItemsState(Collections.emptyList(), 1L))
                .quests(new QuestSnapshot(quests))
                .slayer(TestFixtures.slayerSnapshot(null, 0, null, 0,
                        Confidence.VERIFIED))
                .poh(observedEmptyPoh())
                .build();
    }

    private static GameData freshSkillerData()
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
        int total = 0;
        long totalXp = 0L;
        for (Skill skill : Skill.values())
        {
            boolean combat = skill == Skill.ATTACK || skill == Skill.STRENGTH
                    || skill == Skill.DEFENCE || skill == Skill.RANGED
                    || skill == Skill.PRAYER || skill == Skill.MAGIC
                    || skill == Skill.SLAYER;
            int level = skill == Skill.HITPOINTS ? 10 : combat ? 1 : 30;
            levels.put(skill, level);
            int valueXp = level <= 1 ? 0 : Experience.getXpForLevel(level);
            xp.put(skill, valueXp);
            total += level;
            totalXp += valueXp;
        }
        AccountSnapshot account = new AccountSnapshot(
                "Fresh level-3 skiller", 50_999L, 0, "Main",
                Membership.P2P, 1, total, totalXp, levels, xp);
        GameData base = data(new Scenario(
                "Fresh level-3 skiller", Membership.P2P, 0), 5);
        return GameData.builder(account)
                .inventory(base.inventory())
                .equipment(base.equipment())
                .bank(base.bank())
                .quests(base.quests())
                .slayer(base.slayer())
                .poh(base.poh())
                .build();
    }

    private static GameData data(Scenario scenario, int level)
    {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
        int total = 0;
        long totalXp = 0L;
        for (Skill skill : Skill.values())
        {
            int value = skill == Skill.HITPOINTS ? Math.max(10, level) : level;
            levels.put(skill, value);
            int valueXp = value <= 1 ? 0 : Experience.getXpForLevel(value);
            xp.put(skill, valueXp);
            total += value;
            totalXp += valueXp;
        }
        AccountSnapshot account = new AccountSnapshot(scenario.name,
                50_000L + scenario.type, scenario.type,
                AccountMode.fromTypeCode(scenario.type).name(),
                scenario.membership,
                scenario.membership == Membership.P2P ? 1 : 0,
                total, totalXp, levels, xp);

        Map<String, QuestStatus> questStates = new HashMap<>();
        questStates.put("Cook's Assistant", QuestStatus.NOT_STARTED);
        questStates.put("The Restless Ghost", QuestStatus.NOT_STARTED);
        if (scenario.membership == Membership.P2P)
        {
            questStates.put("Waterfall Quest", QuestStatus.NOT_STARTED);
            questStates.put("Tree Gnome Village", QuestStatus.NOT_STARTED);
            questStates.put("Monkey Madness I", QuestStatus.NOT_STARTED);
        }

        GameData.Builder builder = GameData.builder(account)
                .inventory(new ItemsState(preparedItems()))
                .equipment(new ItemsState(Collections.emptyList()))
                .quests(new QuestSnapshot(questStates));
        if (scenario.type != 2)
            builder.bank(new ItemsState(Collections.emptyList(), 1L));
        if (scenario.membership == Membership.P2P)
        {
            builder.slayer(TestFixtures.slayerSnapshot(null, 0, null, 0,
                    Confidence.VERIFIED));
            builder.poh(observedEmptyPoh());
        }
        if (AccountMode.fromTypeCode(scenario.type).isGroupIronman())
            builder.groupStorage(new ItemsState(true,
                    Collections.emptyList()));
        return builder.build();
    }

    private static PohSnapshot observedEmptyPoh()
    {
        Map<String, Capability> furniture = new HashMap<>();
        for (InfrastructureMilestone definition
                : new InfrastructureMilestoneCatalog().all())
            if (definition.getEvidenceKind()
                    == InfrastructureEvidenceKind.POH_FURNITURE)
                furniture.put(definition.getEvidenceKey(),
                        Capability.BLOCKED);
        return new PohSnapshot(Capability.VERIFIED, furniture);
    }

    private static List<ItemState> preparedItems()
    {
        List<ItemState> items = new ArrayList<>();
        items.add(new ItemState(ItemID.BRONZE_PICKAXE,
                "Bronze pickaxe", 1));
        items.add(new ItemState(ItemID.BRONZE_AXE,
                "Bronze axe", 1));
        items.add(new ItemState(ItemID.TINDERBOX,
                "Tinderbox", 1));
        items.add(new ItemState(ItemID.NET,
                "Small fishing net", 1));
        items.add(new ItemState(ItemID.FLY_FISHING_ROD,
                "Fly fishing rod", 1));
        items.add(new ItemState(ItemID.FEATHER, "Feather", 5_000));
        items.add(new ItemState(ItemID.HAMMER, "Hammer", 1));
        items.add(new ItemState(ItemID.KNIFE, "Knife", 1));
        return items;
    }

    private static final class Scenario
    {
        private final String name;
        private final Membership membership;
        private final int type;

        private Scenario(String name, Membership membership, int type)
        {
            this.name = name;
            this.membership = membership;
            this.type = type;
        }
    }
}
