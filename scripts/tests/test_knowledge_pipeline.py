#!/usr/bin/env python3

import copy
import collections
import io
import json
import pathlib
import sys
import unittest
import urllib.parse
from unittest import mock

SCRIPTS = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(SCRIPTS))
import knowledge_pipeline as pipeline


class KnowledgePipelineTest(unittest.TestCase):
    def setUp(self):
        self.snapshot = pipeline.read_json(pipeline.SNAPSHOT)
        self.bow_snapshot = pipeline.read_json(pipeline.BOW_SNAPSHOT)
        self.cooking_snapshot = pipeline.read_json(pipeline.COOKING_SNAPSHOT)

    @staticmethod
    def bow_api_pages():
        def page(title, item_id, members, recipe=""):
            wikitext = """{{Infobox Item
|name = %s
|id = %d
|members = %s
|stackable = No
}}
%s""" % (title, item_id, "Yes" if members else "No", recipe)
            return {
                "title": title,
                "revisions": [{
                    "revid": 15000000 + item_id,
                    "timestamp": "2026-11-24T20:55:48Z",
                    "slots": {"main": {"content": wikitext}},
                }],
            }

        def recipe(title, level, xp, material="Logs"):
            return """{{Recipe
|skill1 = Fletching
|skill1lvl = %d
|skill1exp = %s
|members = Yes
|ticks = 3
|tools = Knife
|mat1 = %s
|output1 = %s
}}""" % (level, xp, material, title)

        return [
            page("Knife", 946, False),
            page("Logs", 1511, False),
            page("Longbow (u)", 48, True, recipe("Longbow (u)", 10, 10)),
            page("Magic logs", 1513, True),
            page("Magic longbow (u)", 70, True,
                 recipe("Magic longbow (u)", 85, "91.5", "Magic logs")),
            page("Magic shortbow (u)", 72, True,
                 recipe("Magic shortbow (u)", 80, "83.3", "Magic logs")),
            page("Maple logs", 1517, False),
            page("Maple longbow (u)", 62, True,
                 recipe("Maple longbow (u)", 55, "58.3", "Maple logs")),
            page("Maple shortbow (u)", 64, True,
                 recipe("Maple shortbow (u)", 50, 50, "Maple logs")),
            page("Oak logs", 1521, False),
            page("Oak longbow (u)", 56, True,
                 recipe("Oak longbow (u)", 25, 25, "Oak logs")),
            page("Oak shortbow (u)", 54, True,
                 recipe("Oak shortbow (u)", 20, "16.5", "Oak logs")),
            page("Shortbow (u)", 50, True, recipe("Shortbow (u)", 5, 5)),
            page("Willow logs", 1519, False),
            page("Willow longbow (u)", 58, True,
                 recipe("Willow longbow (u)", 40, "41.5", "Willow logs")),
            page("Willow shortbow (u)", 60, True,
                 recipe("Willow shortbow (u)", 35, "33.3", "Willow logs")),
            page("Yew logs", 1515, False),
            page("Yew longbow (u)", 66, True,
                 recipe("Yew longbow (u)", 70, 75, "Yew logs")),
            page("Yew shortbow (u)", 68, True,
                 recipe("Yew shortbow (u)", 65, "67.5", "Yew logs")),
        ]

    def test_reviewed_snapshot_projects_exactly_into_runtime_catalogs(self):
        actions = pipeline.read_json(pipeline.ACTION_CATALOG)
        methods = pipeline.read_json(pipeline.METHOD_CATALOG)
        projected = pipeline.assert_projection(self.snapshot, actions, methods)
        self.assertEqual(6, len(projected))
        self.assertEqual(48, projected[2]["methodRecipe"]["level"])
        self.assertEqual([5], projected[2]["actionRecipe"]["units"])

    def test_normal_bow_snapshot_projects_exactly_into_runtime_catalogs(self):
        actions = pipeline.read_json(pipeline.ACTION_CATALOG)
        methods = pipeline.read_json(pipeline.METHOD_CATALOG)
        projected = pipeline.assert_projection(self.bow_snapshot, actions, methods)
        self.assertEqual(12, len(projected))
        self.assertEqual(["shortbow_cutting", "longbow_cutting",
                          "oak_shortbow_cutting", "oak_longbow_cutting",
                          "willow_shortbow_cutting", "willow_longbow_cutting",
                          "maple_shortbow_cutting", "maple_longbow_cutting",
                          "yew_shortbow_cutting", "yew_longbow_cutting",
                          "magic_shortbow_cutting", "magic_longbow_cutting"],
                         [row["recipeId"] for row in projected])
        self.assertEqual([5, 10, 20, 25, 35, 40, 50, 55, 65, 70, 80, 85],
                         [row["methodRecipe"]["level"] for row in projected])
        self.assertTrue(all(row["actionRecipe"]["membersOnly"]
                            for row in projected))
        self.assertTrue(all(row["actionRecipe"]["units"] == [1]
                            for row in projected))

    def test_normal_bow_wikitext_parser_defaults_and_shape_boundary(self):
        wikitext = """{{Infobox Item
|name = Shortbow (u)
|id = 50
|members = Yes
|stackable = No
}}
{{Recipe
|skill1 = Fletching
|skill1lvl = 5
|skill1exp = 5
|members = Yes
|ticks = 3
|tools = Knife
|mat1 = Logs
|output1 = Shortbow (u)
}}"""
        revision = {
            "revid": 15414427,
            "timestamp": "2026-11-24T20:55:48Z",
            "slots": {"main": {"content": wikitext}},
        }

        fact = pipeline.page_fact("Shortbow (u)", revision,
                                  {"Shortbow (u)"})
        self.assertEqual("", fact["recipe"]["facility"])
        self.assertEqual(1, fact["recipe"]["materialQuantity"])
        self.assertEqual(1, fact["recipe"]["outputQuantity"])

        for field, value in (("skill2", "Crafting"),
                             ("mat2", "Bow string"),
                             ("output2", "Longbow (u)")):
            candidate = copy.deepcopy(revision)
            candidate["slots"]["main"]["content"] = wikitext.replace(
                "|output1 = Shortbow (u)",
                "|%s = %s\n|output1 = Shortbow (u)" % (field, value))
            with self.subTest(field=field), self.assertRaisesRegex(
                    pipeline.KnowledgeError, "unsupported recipe fields"):
                pipeline.page_fact("Shortbow (u)", candidate,
                                   {"Shortbow (u)"})

    def test_normal_bow_acquisition_requires_exact_api_envelope(self):
        manifest = pipeline.read_json(pipeline.BOW_MANIFEST)
        payload = {"query": {"pages": self.bow_api_pages()}}
        observed = {}

        def urlopen(request, timeout):
            observed["url"] = request.full_url
            observed["userAgent"] = request.get_header("User-agent")
            observed["timeout"] = timeout
            return io.BytesIO(json.dumps(payload).encode("utf-8"))

        with mock.patch.object(pipeline.urllib.request, "urlopen",
                               side_effect=urlopen):
            snapshot = pipeline.acquire(manifest)

        query = urllib.parse.parse_qs(
            urllib.parse.urlparse(observed["url"]).query)
        self.assertEqual(
            {"Knife", "Logs", "Longbow (u)", "Magic logs",
             "Magic longbow (u)", "Magic shortbow (u)", "Maple logs",
             "Maple longbow (u)", "Maple shortbow (u)", "Oak logs",
             "Oak longbow (u)", "Oak shortbow (u)", "Shortbow (u)",
             "Willow logs", "Willow longbow (u)", "Willow shortbow (u)",
             "Yew logs", "Yew longbow (u)", "Yew shortbow (u)"},
            set(query["titles"][0].split("|")))
        self.assertEqual("GielinorCompass-knowledge-review/1.0",
                         observed["userAgent"])
        self.assertEqual(30, observed["timeout"])
        self.assertEqual("fletching-normal-bows", snapshot["domain"])
        self.assertEqual(12, len(snapshot["records"]))

        snapshot_before = pipeline.BOW_SNAPSHOT.read_bytes()
        cases = []
        missing = self.bow_api_pages()
        missing[0] = {"title": "Knife", "missing": True}
        cases.append(("missing", missing, "missing or revision is ambiguous"))
        ambiguous = self.bow_api_pages()
        ambiguous[0]["revisions"].append(
            copy.deepcopy(ambiguous[0]["revisions"][0]))
        cases.append(("ambiguous", ambiguous,
                      "missing or revision is ambiguous"))
        renamed = self.bow_api_pages()
        renamed[0]["title"] = "Renamed knife"
        cases.append(("renamed", renamed, "exact requested pages"))
        extra = self.bow_api_pages()
        extra.append({
            "title": "Extra",
            "revisions": [{
                "revid": 1,
                "timestamp": "2026-11-24T20:55:48Z",
                "slots": {"main": {"content": """{{Infobox Item
|name = Extra
|id = 1
|members = No
|stackable = No
}}"""}},
            }],
        })
        cases.append(("extra", extra, "exact requested pages"))

        for name, pages, message in cases:
            response = io.BytesIO(json.dumps(
                {"query": {"pages": pages}}).encode("utf-8"))
            with self.subTest(case=name), mock.patch.object(
                    pipeline.urllib.request, "urlopen",
                    return_value=response), self.assertRaisesRegex(
                    pipeline.KnowledgeError, message):
                pipeline.acquire(manifest)
            self.assertEqual(snapshot_before,
                             pipeline.BOW_SNAPSHOT.read_bytes())

    def test_cooking_recipe_selection_uses_exact_material_and_output(self):
        revision = {
            "revid": 15257976,
            "timestamp": "2026-07-08T22:47:50Z",
            "slots": {"main": {"content": """{{Infobox Item
|name = Herring
|id = 347
|members = No
|stackable = No
}}
{{Recipe
|members = Yes
|ticks = 2
|mat1 = Red herring
|output1 = Herring
|output2 = Sticky red goop
}}
{{Recipe
|skill1 = Cooking
|skill1lvl = 5
|skill1exp = 50
|members = No
|ticks = 4
|facilities = Cooking range
|mat1 = Raw herring
|output1 = Herring
}}"""}},
        }
        fact = pipeline.page_fact(
            "Herring", revision, {"Herring"}, "Raw herring")
        self.assertEqual("Cooking", fact["recipe"]["skill"])
        self.assertEqual("Raw herring", fact["recipe"]["material"])
        self.assertEqual("", fact["recipe"]["tool"])

        duplicate = copy.deepcopy(revision)
        duplicate["slots"]["main"]["content"] += revision["slots"]["main"]["content"].split(
            "{{Recipe", 2)[2].join(("{{Recipe", ""))
        with self.assertRaisesRegex(pipeline.KnowledgeError,
                                    "requires one Cooking recipe"):
            pipeline.page_fact(
                "Herring", duplicate, {"Herring"}, "Raw herring")

    def test_normal_bow_membership_or_material_drift_is_rejected(self):
        candidate = copy.deepcopy(self.bow_snapshot)
        shortbow = next(page for page in candidate["pages"]
                        if page["title"] == "Shortbow (u)")
        shortbow["recipe"]["members"] = False
        with self.assertRaisesRegex(pipeline.KnowledgeError,
                                    "contradictory.*Fletching"):
            pipeline.validate_snapshot(candidate)

        for title, members in (("Logs", True), ("Magic logs", False)):
            candidate = copy.deepcopy(self.bow_snapshot)
            page = next(row for row in candidate["pages"]
                        if row["title"] == title)
            page["item"]["members"] = members
            with self.subTest(material=title), self.assertRaisesRegex(
                    pipeline.KnowledgeError, "contradictory.*Fletching"):
                pipeline.validate_snapshot(candidate)

        candidate = copy.deepcopy(self.bow_snapshot)
        candidate["materialPageMembership"].pop("Magic logs")
        with self.assertRaisesRegex(pipeline.KnowledgeError,
                                    "membership contract"):
            pipeline.validate_snapshot(candidate)

        candidate = copy.deepcopy(self.bow_snapshot)
        shortbow = next(page for page in candidate["pages"]
                        if page["title"] == "Shortbow (u)")
        shortbow["recipe"]["materialQuantity"] = 2
        actions = pipeline.read_json(pipeline.ACTION_CATALOG)
        methods = pipeline.read_json(pipeline.METHOD_CATALOG)
        with self.assertRaisesRegex(pipeline.KnowledgeError,
                                    "contradicts shortbow_cutting.units"):
            pipeline.assert_projection(candidate, actions, methods)

    def test_normal_bow_sync_does_not_change_unrelated_catalog_records(self):
        actions = pipeline.read_json(pipeline.ACTION_CATALOG)
        methods = pipeline.read_json(pipeline.METHOD_CATALOG)
        action_targets = {("FLETCHING", "shortbow (u)"),
                          ("FLETCHING", "longbow (u)"),
                          ("FLETCHING", "oak shortbow (u)"),
                          ("FLETCHING", "oak longbow (u)"),
                          ("FLETCHING", "willow shortbow (u)"),
                          ("FLETCHING", "willow longbow (u)"),
                          ("FLETCHING", "maple shortbow (u)"),
                          ("FLETCHING", "maple longbow (u)"),
                          ("FLETCHING", "yew shortbow (u)"),
                          ("FLETCHING", "yew longbow (u)"),
                          ("FLETCHING", "magic shortbow (u)"),
                          ("FLETCHING", "magic longbow (u)")}
        method_targets = {"shortbow_cutting", "longbow_cutting",
                          "oak_shortbow_cutting", "oak_longbow_cutting",
                          "willow_shortbow_cutting", "willow_longbow_cutting",
                          "maple_shortbow_cutting", "maple_longbow_cutting",
                          "yew_shortbow_cutting", "yew_longbow_cutting",
                          "magic_shortbow_cutting", "magic_longbow_cutting"}
        unrelated_actions = [copy.deepcopy(row) for row in actions
                             if (row.get("skill"), row.get("match"))
                             not in action_targets]
        unrelated_methods = [copy.deepcopy(row) for row in methods[0]["recipes"]
                             if row.get("id") not in method_targets]

        shortbow = next(row for row in actions
                        if (row.get("skill"), row.get("match"))
                        == ("FLETCHING", "shortbow (u)"))
        shortbow["sourceRevision"] = 1
        pipeline.sync(self.bow_snapshot, actions, methods)

        self.assertEqual(unrelated_actions,
                         [row for row in actions
                          if (row.get("skill"), row.get("match"))
                          not in action_targets])
        self.assertEqual(unrelated_methods,
                         [row for row in methods[0]["recipes"]
                          if row.get("id") not in method_targets])

    def test_missing_page_is_rejected(self):
        self.snapshot["pages"] = self.snapshot["pages"][1:]
        with self.assertRaisesRegex(pipeline.KnowledgeError, "source pages"):
            pipeline.validate_snapshot(self.snapshot)

    def test_duplicate_identity_is_rejected(self):
        self.snapshot["records"].append(copy.deepcopy(self.snapshot["records"][0]))
        with self.assertRaisesRegex(pipeline.KnowledgeError, "duplicate identities"):
            pipeline.validate_snapshot(self.snapshot)

    def test_malformed_provenance_is_rejected(self):
        self.snapshot["pages"][0]["wikitextSha256"] = "not-a-hash"
        with self.assertRaisesRegex(pipeline.KnowledgeError, "page provenance"):
            pipeline.validate_snapshot(self.snapshot)

    def test_retrieval_method_and_source_confidence_are_required(self):
        self.assertEqual(pipeline.RETRIEVAL_METHOD,
                         self.snapshot.get("retrievalMethod"))
        self.assertEqual(pipeline.SOURCE_CONFIDENCE,
                         self.snapshot.get("sourceConfidence"))
        for field in ("retrievalMethod", "sourceConfidence"):
            candidate = copy.deepcopy(self.snapshot)
            candidate.pop(field)
            with self.assertRaisesRegex(pipeline.KnowledgeError,
                                        "provenance metadata"):
                pipeline.validate_snapshot(candidate)

    def test_manifest_drift_is_rejected(self):
        manifest = pipeline.read_json(pipeline.MANIFEST)
        manifest["records"][0]["match"] = "invented platebody"
        with self.assertRaisesRegex(pipeline.KnowledgeError, "diverges from manifest"):
            pipeline.assert_manifest_snapshot(manifest, self.snapshot)

    def test_contradictory_source_facts_are_rejected(self):
        output = next(page for page in self.snapshot["pages"]
                      if page["title"] == "Steel platebody")
        output["recipe"]["material"] = "Iron bar"
        with self.assertRaisesRegex(pipeline.KnowledgeError, "contradictory"):
            pipeline.validate_snapshot(self.snapshot)

    def test_unsupported_recipe_shape_is_rejected(self):
        output = next(page for page in self.snapshot["pages"]
                      if page["title"] == "Steel platebody")
        output["recipe"]["facility"] = "Future forge"
        with self.assertRaisesRegex(pipeline.KnowledgeError, "unsupported"):
            pipeline.validate_snapshot(self.snapshot)

    def test_catalog_drift_is_rejected(self):
        actions = pipeline.read_json(pipeline.ACTION_CATALOG)
        methods = pipeline.read_json(pipeline.METHOD_CATALOG)
        steel = next(row for row in methods[0]["recipes"]
                     if row["id"] == "steel_platebody_smithing")
        steel["level"] = 47
        with self.assertRaisesRegex(pipeline.KnowledgeError, "contradicts.*level"):
            pipeline.assert_projection(self.snapshot, actions, methods)

    def test_freshness_and_documented_coverage_match_authoritative_catalogs(self):
        catalogs = pipeline.ROOT / "src/main/resources/content/catalogs"
        actions = pipeline.read_json(catalogs / "reviewed-action-recipes.json")
        profiles = pipeline.read_json(catalogs / "method-execution-profiles.json")
        methods = pipeline.read_json(catalogs / "method-intelligence.json")[0]
        freshness = pipeline.read_json(
            pipeline.ROOT / "src/main/resources/content/content-freshness.json")
        coverage = (pipeline.ROOT / "docs/METHOD_INTELLIGENCE_COVERAGE.md").read_text(
            encoding="utf-8")

        entry = next(row for row in freshness["families"]
                     if row["id"] == "knowledge-snapshots")
        snapshots = (self.snapshot, self.bow_snapshot, self.cooking_snapshot)
        self.assertEqual(max(row["reviewedDate"] for row in snapshots),
                         entry["snapshotDate"])
        self.assertEqual(sum(len(row["records"]) for row in snapshots),
                         entry["recordCount"])
        self.assertEqual("STRUCTURED", entry["status"])
        self.assertEqual("scripts/knowledge_pipeline.py/4",
                         entry["generatorVersion"])

        action_counts = collections.Counter(row["skill"] for row in actions)
        action_summary = ", ".join(
            "%s %d" % (label, action_counts[key])
            for key, label in (("COOKING", "Cooking"),
                               ("FLETCHING", "Fletching"),
                               ("SMITHING", "Smithing"),
                               ("CRAFTING", "Crafting"),
                               ("HERBLORE", "Herblore"),
                               ("HUNTER", "Hunter"),
                               ("MAGIC", "Magic"),
                               ("CONSTRUCTION", "Construction")))
        self.assertIn("| Reviewed action ingredients | %d records: %s |"
                      % (len(actions), action_summary), coverage)

        with_recipes = sum("reviewedRecipes" in row for row in profiles)
        nonempty = sum(bool(row.get("reviewedRecipes")) for row in profiles)
        self.assertIn("| Execution profiles | %d profiles; %d have reviewed recipes, including one intentionally empty list |"
                      % (len(profiles), with_recipes), coverage)
        self.assertEqual(with_recipes - 1, nonempty)
        input_modes = collections.Counter(
            item["mode"] for row in profiles for item in row.get("inputs", []))
        self.assertIn("| Legacy profile input rules | %d FIXED, %d ACTION_ITEM, %d SAPLING_FOR_TREE rules |"
                      % (input_modes["FIXED"], input_modes["ACTION_ITEM"],
                         input_modes["SAPLING_FOR_TREE"]), coverage)

        method_ids = sum(len(row["ids"]) for row in methods["methods"])
        self.assertIn("| Full method contracts | %d records covering %d method IDs |"
                      % (len(methods["methods"]), method_ids), coverage)
        flow_counts = collections.Counter(row["skill"] for row in methods["recipes"])
        flow_summary = ", ".join(
            "%s %d" % (label, flow_counts[key])
            for key, label in (("COOKING", "Cooking"),
                               ("FLETCHING", "Fletching"),
                               ("SMITHING", "Smithing"),
                               ("FIREMAKING", "Firemaking"),
                               ("PRAYER", "Prayer")))
        self.assertIn("| Full recipe flow | %d recipes: %s |"
                      % (len(methods["recipes"]), flow_summary), coverage)
        self.assertEqual(
            {row["recipeId"] for row in self.snapshot["records"]},
            {row["id"] for row in methods["recipes"]
             if row["skill"] == "SMITHING"})
        self.assertTrue(
            {row["recipeId"] for row in self.bow_snapshot["records"]}
            < {row["id"] for row in methods["recipes"]
               if row["skill"] == "FLETCHING"})
        self.assertEqual(
            {row["recipeId"] for row in self.cooking_snapshot["records"]},
            {row["id"] for row in methods["recipes"]
             if row["skill"] == "COOKING" and row["id"] != "wine"})
        normalized_coverage = " ".join(coverage.split())
        self.assertIn(
            "These source-backed statements do not extend to the other %d full-flow recipes, the remaining %d Smithing ingredient records, the remaining %d Fletching ingredient records, or the remaining %d Cooking ingredient records."
            % (len(methods["recipes"])
               - sum(len(row["records"]) for row in snapshots),
               action_counts["SMITHING"] - len(self.snapshot["records"]),
               action_counts["FLETCHING"] - len(self.bow_snapshot["records"]),
               action_counts["COOKING"] - len(self.cooking_snapshot["records"])),
            normalized_coverage)
        unresolved = {method_id for row in methods["methods"]
                      if not row["recipes"] for method_id in row["ids"]}
        self.assertEqual({"cooking_karambwan_1t",
                          "cooking_gnome_restaurant"}, unresolved)
        self.assertIn(
            "cooking_karambwan_1t and cooking_gnome_restaurant have explicit unresolved contracts; neither is counted as supported execution.",
            normalized_coverage)

    def test_cooking_fish_snapshot_preserves_stochastic_output_boundary(self):
        actions = pipeline.read_json(pipeline.ACTION_CATALOG)
        methods = pipeline.read_json(pipeline.METHOD_CATALOG)
        projected = pipeline.assert_projection(
            self.cooking_snapshot, actions, methods)

        self.assertEqual(9, len(projected))
        self.assertTrue(all(
            row["methodRecipe"]["outputItemId"] == 0
            and row["methodRecipe"]["outputsPerAction"] == 1
            and "tools" not in row["methodRecipe"]
            for row in projected))
        targets = {(row["actionRecipe"]["skill"],
                    row["actionRecipe"]["match"])
                   for row in projected}
        runtime = [row for row in actions
                   if (row["skill"], row["match"]) in targets]
        self.assertEqual(9, len(runtime))
        self.assertTrue(all("not guaranteed" in row["setup"]
                            and "/Raw_" not in row["source"]
                            for row in runtime))

        candidate = copy.deepcopy(self.cooking_snapshot)
        candidate["records"][0]["stochasticOutput"] = False
        with self.assertRaisesRegex(pipeline.KnowledgeError,
                                    "stochastic output"):
            pipeline.validate_snapshot(candidate)

        next(row for row in methods[0]["recipes"]
             if row["id"] == "shrimp")["tools"] = [{"itemId": 946}]
        with self.assertRaisesRegex(pipeline.KnowledgeError,
                                    "contradicts shrimp.tools"):
            pipeline.assert_projection(self.cooking_snapshot, actions, methods)

    def test_firemaking_zero_output_flows_remain_outside_recipe_pipeline(self):
        actions = pipeline.read_json(pipeline.ACTION_CATALOG)
        methods = pipeline.read_json(pipeline.METHOD_CATALOG)[0]["recipes"]
        firemaking = [row for row in methods if row["skill"] == "FIREMAKING"]

        self.assertEqual(
            {"normal_logs_firemaking", "oak_logs_firemaking",
             "willow_logs_firemaking", "maple_logs_firemaking",
             "yew_logs_firemaking"},
            {row["id"] for row in firemaking})
        self.assertTrue(all(row["outputsPerAction"] == 0
                            and row["outputItemId"] == 0
                            and len(row["inputs"]) == 1
                            and row["tools"] == [{
                                "itemId": 590, "name": "Tinderbox",
                                "quantity": 1, "stackable": False,
                                "equippedAllowed": False,
                            }] for row in firemaking))
        self.assertFalse(any(row["skill"] == "FIREMAKING"
                             for row in actions))
        self.assertTrue({row["recipeId"] for row in self.bow_snapshot["records"]}
                        .isdisjoint({row["id"] for row in firemaking}))

    def test_prayer_zero_output_flow_remains_outside_recipe_pipeline(self):
        actions = pipeline.read_json(pipeline.ACTION_CATALOG)
        bundle = pipeline.read_json(pipeline.METHOD_CATALOG)[0]
        prayer = [row for row in bundle["recipes"] if row["skill"] == "PRAYER"]
        contract = next(row for row in bundle["methods"]
                        if "prayer_f2p_bones" in row["ids"])

        self.assertEqual(["normal_bones_burial"],
                         [row["id"] for row in prayer])
        self.assertEqual([{
            "itemId": 526, "name": "Bones", "quantity": 1,
            "stackable": False, "equippedAllowed": False,
        }], prayer[0]["inputs"])
        self.assertEqual([], prayer[0]["tools"])
        self.assertEqual(0, prayer[0]["outputsPerAction"])
        self.assertEqual(0, prayer[0]["outputItemId"])
        self.assertEqual("https://oldschool.runescape.wiki/w/Bones",
                         contract["source"])
        self.assertEqual(15327876, contract["sourceRevision"])
        self.assertEqual("2026-12-06", contract["reviewed"])
        self.assertFalse(any(row["skill"] == "PRAYER" for row in actions))

    def test_arrow_shaft_multi_recipe_flows_remain_outside_snapshot_pipeline(self):
        actions = pipeline.read_json(pipeline.ACTION_CATALOG)
        methods = pipeline.read_json(pipeline.METHOD_CATALOG)[0]["recipes"]
        shafts = [row for row in methods
                  if row["id"] in {"regular_arrow_shafts",
                                   "oak_arrow_shafts"}]
        shaft_actions = [row for row in actions
                         if row["match"] in {"arrow shaft",
                                             "arrow shafts from oak logs"}]

        self.assertEqual(["regular_arrow_shafts", "oak_arrow_shafts"],
                         [row["id"] for row in shafts])
        self.assertEqual([15, 30], [row["outputsPerAction"] for row in shafts])
        self.assertTrue(all(row["outputItemId"] == 52
                            and row["outputStackable"]
                            and row["tools"] == [{
                                "itemId": 946, "name": "Knife",
                                "quantity": 1, "stackable": False,
                                "equippedAllowed": False,
                            }] for row in shafts))
        self.assertEqual(2, len(shaft_actions))
        self.assertEqual({("Logs", 1511), ("Oak logs", 1521)},
                         {(row["inputs"][0], row["itemIds"][0])
                          for row in shaft_actions})
        self.assertTrue(all(
            row["source"] == "https://oldschool.runescape.wiki/w/Arrow_shaft"
            and row["sourceRevision"] == 15332152
            for row in shaft_actions))
        projected = ({row["recipeId"] for row in self.snapshot["records"]}
                     | {row["recipeId"] for row in self.bow_snapshot["records"]})
        self.assertTrue({row["id"] for row in shafts}.isdisjoint(projected))

    def test_wine_probabilistic_multi_material_flow_remains_outside_snapshot_pipeline(self):
        actions = pipeline.read_json(pipeline.ACTION_CATALOG)
        bundle = pipeline.read_json(pipeline.METHOD_CATALOG)[0]
        wine = next(row for row in bundle["recipes"] if row["id"] == "wine")
        contract = next(row for row in bundle["methods"]
                        if "cooking_wines" in row["ids"])
        action = next(row for row in actions
                      if row["skill"] == "COOKING"
                      and row["match"] == "jug of wine")

        self.assertEqual(["Grapes", "Jug of water"], action["inputs"])
        self.assertEqual([1987, 1937], action["itemIds"])
        self.assertEqual([1, 1], action["units"])
        self.assertIn("not guaranteed", action["setup"])
        self.assertEqual(15424911, action["sourceRevision"])
        self.assertEqual("2026-12-06", action["reviewed"])
        self.assertEqual(1, wine["outputsPerAction"])
        self.assertEqual(0, wine["outputItemId"])
        self.assertIn("bad wine", wine["outputDescription"])
        self.assertEqual([], wine.get("tools", []))
        self.assertEqual(15424911, contract["sourceRevision"])
        self.assertEqual("2026-12-06", contract["reviewed"])
        projected = ({row["recipeId"] for row in self.snapshot["records"]}
                     | {row["recipeId"] for row in self.bow_snapshot["records"]})
        self.assertNotIn("wine", projected)


if __name__ == "__main__":
    unittest.main()
