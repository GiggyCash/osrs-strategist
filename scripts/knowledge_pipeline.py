#!/usr/bin/env python3
"""Acquire, validate, and project reviewed OSRS Wiki knowledge families."""

import argparse
import copy
import datetime as dt
import decimal
import hashlib
import json
import pathlib
import re
import sys
import urllib.parse
import urllib.request

ROOT = pathlib.Path(__file__).resolve().parents[1]
MANIFEST = ROOT / "knowledge/manifests/smithing-platebodies.json"
SNAPSHOT = ROOT / "knowledge/raw/smithing-platebodies.json"
BOW_MANIFEST = ROOT / "knowledge/manifests/fletching-normal-bows.json"
BOW_SNAPSHOT = ROOT / "knowledge/raw/fletching-normal-bows.json"
COOKING_MANIFEST = ROOT / "knowledge/manifests/cooking-f2p-fish.json"
COOKING_SNAPSHOT = ROOT / "knowledge/raw/cooking-f2p-fish.json"
ACTION_CATALOG = ROOT / "src/main/resources/content/catalogs/reviewed-action-recipes.json"
METHOD_CATALOG = ROOT / "src/main/resources/content/catalogs/method-intelligence.json"
RETRIEVAL_METHOD = "MediaWiki Action API latest revision candidate, locally pinned after review"
SOURCE_CONFIDENCE = "DIRECT_SOURCE_REVIEWED"


class KnowledgeError(ValueError):
    pass


def read_json(path):
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as error:
        raise KnowledgeError("cannot read %s: %s" % (path, error)) from error


def write_json(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def template(wikitext, name):
    start = wikitext.lower().find("{{" + name.lower())
    if start < 0:
        raise KnowledgeError("missing %s template" % name)
    depth = 0
    cursor = start
    while cursor < len(wikitext) - 1:
        token = wikitext[cursor:cursor + 2]
        if token == "{{":
            depth += 1
            cursor += 2
            continue
        if token == "}}":
            depth -= 1
            cursor += 2
            if depth == 0:
                return wikitext[start:cursor]
            continue
        cursor += 1
    raise KnowledgeError("unterminated %s template" % name)


def templates(wikitext, name):
    result = []
    cursor = 0
    marker = "{{" + name.lower()
    while True:
        start = wikitext.lower().find(marker, cursor)
        if start < 0:
            return result
        block = template(wikitext[start:], name)
        result.append(block)
        cursor = start + len(block)


def parameters(block):
    result = {}
    for match in re.finditer(r"(?m)^\|\s*([^=\n]+?)\s*=\s*(.*?)\s*$", block):
        key, value = match.group(1).strip().lower(), match.group(2).strip()
        if key in result:
            raise KnowledgeError("duplicate template parameter: " + key)
        result[key] = value
    return result


def required(values, key, page):
    value = values.get(key)
    if value is None or not value.strip():
        raise KnowledgeError("%s is missing %s" % (page, key))
    return value.strip()


def yes_no(value, label):
    normalized = value.strip().lower()
    if normalized not in ("yes", "no"):
        raise KnowledgeError("%s must be Yes or No" % label)
    return normalized == "yes"


def positive_int(value, label):
    try:
        parsed = int(value)
    except (TypeError, ValueError) as error:
        raise KnowledgeError("%s must be an integer" % label) from error
    if parsed <= 0:
        raise KnowledgeError("%s must be positive" % label)
    return parsed


def positive_decimal(value, label):
    try:
        parsed = decimal.Decimal(value)
    except (decimal.InvalidOperation, TypeError, ValueError) as error:
        raise KnowledgeError("%s must be numeric" % label) from error
    if not parsed.is_finite() or parsed <= 0:
        raise KnowledgeError("%s must be positive and finite" % label)
    return parsed


def page_fact(title, revision, recipe_pages=(), recipe_material=None):
    wikitext = revision["slots"]["main"]["content"]
    item = parameters(template(wikitext, "Infobox Item"))
    fact = {
        "title": title,
        "url": "https://oldschool.runescape.wiki/w/" + title.replace(" ", "_"),
        "revision": positive_int(revision["revid"], title + " revision"),
        "timestamp": revision["timestamp"],
        "wikitextSha256": hashlib.sha256(wikitext.encode("utf-8")).hexdigest(),
        "item": {
            "name": required(item, "name", title),
            "id": positive_int(required(item, "id", title), title + " item id"),
            "members": yes_no(required(item, "members", title), title + " members"),
            "stackable": yes_no(required(item, "stackable", title), title + " stackable"),
        },
    }
    if title in recipe_pages:
        if recipe_material is None:
            recipe = parameters(template(wikitext, "Recipe"))
        else:
            candidates = [parameters(block) for block in templates(wikitext, "Recipe")]
            matches = [candidate for candidate in candidates
                       if candidate.get("skill1") == "Cooking"
                       and candidate.get("mat1") == recipe_material
                       and candidate.get("output1") == title]
            if len(matches) != 1:
                raise KnowledgeError("%s requires one Cooking recipe for %s"
                                     % (title, recipe_material))
            recipe = matches[0]
        unsupported = [key for key in ("skill2", "mat2", "output2") if recipe.get(key)]
        if unsupported:
            raise KnowledgeError("%s has unsupported recipe fields: %s" % (title, unsupported))
        fact["recipe"] = {
            "skill": required(recipe, "skill1", title),
            "level": positive_int(required(recipe, "skill1lvl", title), title + " level"),
            "xp": required(recipe, "skill1exp", title),
            "members": yes_no(required(recipe, "members", title), title + " recipe members"),
            "ticks": positive_int(required(recipe, "ticks", title), title + " ticks"),
            "tool": recipe.get("tools", "").strip(),
            "facility": recipe.get("facilities", "").strip(),
            "material": required(recipe, "mat1", title),
            "materialQuantity": positive_int(recipe.get("mat1quantity", "1"), title + " material quantity"),
            "output": required(recipe, "output1", title),
            "outputQuantity": positive_int(recipe.get("output1quantity", "1"), title + " output quantity"),
        }
    return fact


def acquire(manifest):
    validate_manifest(manifest)
    titles = set()
    if manifest.get("toolPage"):
        titles.add(manifest["toolPage"])
    recipe_pages = {record["outputPage"] for record in manifest["records"]}
    recipe_materials = {record["outputPage"]: record["materialPage"]
                        for record in manifest["records"]}
    for record in manifest["records"]:
        titles.update((record["outputPage"], record["materialPage"]))
    params = urllib.parse.urlencode({
        "action": "query", "format": "json", "formatversion": 2,
        "prop": "revisions", "rvprop": "ids|timestamp|content", "rvslots": "main",
        "titles": "|".join(sorted(titles)),
    })
    request = urllib.request.Request(manifest["wikiApi"] + "?" + params,
            headers={"User-Agent": "GielinorCompass-knowledge-review/1.0"})
    with urllib.request.urlopen(request, timeout=30) as response:
        payload = json.load(response)
    pages = {}
    for page in payload.get("query", {}).get("pages", []):
        revisions = page.get("revisions", [])
        if page.get("missing") or len(revisions) != 1:
            raise KnowledgeError("Wiki page is missing or revision is ambiguous: " + page.get("title", "?"))
        pages[page["title"]] = page_fact(
            page["title"], revisions[0], recipe_pages,
            recipe_materials.get(page["title"])
            if manifest["domain"] == "cooking-f2p-fish" else None)
    if set(pages) != titles:
        raise KnowledgeError("Wiki response did not contain the exact requested pages")
    snapshot = {
        "schemaVersion": 1,
        "domain": manifest["domain"],
        "reviewedDate": manifest["reviewedDate"],
        "license": manifest["license"],
        "acquiredFrom": manifest["wikiApi"],
        "retrievalMethod": manifest["retrievalMethod"],
        "sourceConfidence": manifest["sourceConfidence"],
        "runtimeNetworking": False,
        "records": copy.deepcopy(manifest["records"]),
        "materialPageMembership": copy.deepcopy(manifest["materialPageMembership"]),
        "toolPage": manifest["toolPage"],
        "pages": [pages[title] for title in sorted(pages)],
    }
    validate_snapshot(snapshot)
    return snapshot


def validate_manifest(value):
    if value.get("schemaVersion") != 1 or value.get("runtimeNetworking") is not False:
        raise KnowledgeError("manifest requires schemaVersion 1 and runtimeNetworking false")
    if value.get("wikiApi") != "https://oldschool.runescape.wiki/api.php":
        raise KnowledgeError("manifest must use the OSRS Wiki Action API")
    validate_identity(value)


def validate_identity(value):
    if value.get("domain") not in ("smithing-platebodies", "fletching-normal-bows",
                                    "cooking-f2p-fish"):
        raise KnowledgeError("unsupported knowledge domain")
    try:
        reviewed = dt.date.fromisoformat(value["reviewedDate"])
    except (KeyError, TypeError, ValueError) as error:
        raise KnowledgeError("invalid reviewedDate") from error
    if reviewed > dt.date.today() or value.get("license") != "OSRS Wiki text: CC BY-NC-SA 3.0":
        raise KnowledgeError("invalid review date or source license")
    if value.get("retrievalMethod") != RETRIEVAL_METHOD \
            or value.get("sourceConfidence") != SOURCE_CONFIDENCE:
        raise KnowledgeError("invalid provenance metadata")
    records = value.get("records")
    if not isinstance(records, list) or not records:
        raise KnowledgeError("knowledge records are missing")
    ids = [record.get("recipeId") for record in records]
    matches = [record.get("match") for record in records]
    outputs = [record.get("outputPage") for record in records]
    if None in ids + matches + outputs or len(ids) != len(set(ids)) or len(matches) != len(set(matches)) \
            or len(outputs) != len(set(outputs)):
        raise KnowledgeError("knowledge records have missing or duplicate identities")
    material_pages = {record.get("materialPage") for record in records}
    memberships = value.get("materialPageMembership")
    if not isinstance(memberships, dict) or set(memberships) != material_pages \
            or any(not isinstance(flag, bool) for flag in memberships.values()):
        raise KnowledgeError("material page membership contract is incomplete")
    if value["domain"] == "cooking-f2p-fish" \
            and any(record.get("stochasticOutput") is not True for record in records):
        raise KnowledgeError("Cooking fish records require stochastic output")
    if value["domain"] != "cooking-f2p-fish" \
            and any("stochasticOutput" in record for record in records):
        raise KnowledgeError("stochastic output is unsupported for this domain")


def validate_snapshot(value):
    if value.get("schemaVersion") != 1 or value.get("runtimeNetworking") is not False:
        raise KnowledgeError("snapshot requires schemaVersion 1 and runtimeNetworking false")
    if value.get("acquiredFrom") != "https://oldschool.runescape.wiki/api.php":
        raise KnowledgeError("snapshot must identify the OSRS Wiki Action API")
    validate_identity(value)
    pages_list = value.get("pages")
    if not isinstance(pages_list, list):
        raise KnowledgeError("snapshot pages are missing")
    pages = {page.get("title"): page for page in pages_list if isinstance(page, dict)}
    if len(pages) != len(pages_list) or None in pages:
        raise KnowledgeError("snapshot has duplicate or malformed pages")
    expected_pages = set()
    if value.get("toolPage"):
        expected_pages.add(value["toolPage"])
    for record in value["records"]:
        expected_pages.update((record.get("outputPage"), record.get("materialPage")))
    if set(pages) != expected_pages:
        raise KnowledgeError("snapshot must contain exactly the reviewed source pages")
    domain = value["domain"]
    expected = {
        "smithing-platebodies": ("Smithing", "Hammer", "Anvil", False),
        "fletching-normal-bows": ("Fletching", "Knife", "", True),
        "cooking-f2p-fish": ("Cooking", "", "Cooking range", False),
    }[domain]
    expected_skill, expected_tool, expected_facility, output_members = expected
    if expected_tool:
        tool = pages.get(value.get("toolPage"))
        if tool is None:
            raise KnowledgeError("tool source page is missing")
        validate_page(tool)
        tool_item = tool["item"]
        if tool_item["name"] != expected_tool or tool_item["stackable"] or tool_item["members"]:
            raise KnowledgeError("unsupported tool facts")
    elif value.get("toolPage") is not None:
        raise KnowledgeError("tool-free domain must not declare a tool page")
    output_ids = set()
    for record in value["records"]:
        output, material = pages.get(record.get("outputPage")), pages.get(record.get("materialPage"))
        if output is None or material is None:
            raise KnowledgeError("record source page is missing")
        validate_page(output, recipe=True)
        validate_page(material)
        recipe, output_item, material_item = output["recipe"], output["item"], material["item"]
        positive_int(recipe.get("level"), record["recipeId"] + " level")
        positive_int(recipe.get("ticks"), record["recipeId"] + " ticks")
        positive_int(recipe.get("materialQuantity"), record["recipeId"] + " material quantity")
        positive_int(recipe.get("outputQuantity"), record["recipeId"] + " output quantity")
        positive_decimal(recipe.get("xp"), record["recipeId"] + " xp")
        if recipe["skill"] != expected_skill or recipe["facility"] != expected_facility \
                or recipe["tool"] != expected_tool or recipe["output"] != output_item["name"] \
                or recipe["material"] != material_item["name"] or recipe["members"] != output_item["members"] \
                or recipe["outputQuantity"] != 1 or output_item["stackable"] or material_item["stackable"] \
                or output_item["members"] != output_members \
                or material_item["members"] != value["materialPageMembership"][record["materialPage"]] \
                or record["match"] != output_item["name"].lower():
            raise KnowledgeError("contradictory or unsupported %s facts for %s"
                                 % (expected_skill, record["recipeId"]))
        if output_item["id"] in output_ids:
            raise KnowledgeError("duplicate output item id")
        output_ids.add(output_item["id"])
    return value


def assert_manifest_snapshot(manifest, snapshot):
    validate_manifest(manifest)
    for key in ("domain", "reviewedDate", "license", "retrievalMethod",
                "sourceConfidence", "runtimeNetworking", "toolPage", "records",
                "materialPageMembership"):
        if snapshot.get(key) != manifest.get(key):
            raise KnowledgeError("reviewed snapshot diverges from manifest: " + key)
    if snapshot.get("acquiredFrom") != manifest.get("wikiApi"):
        raise KnowledgeError("reviewed snapshot diverges from manifest: wikiApi")


def validate_page(page, recipe=False):
    if not isinstance(page.get("revision"), int) or page["revision"] <= 0 \
            or not re.fullmatch(r"[0-9a-f]{64}", page.get("wikitextSha256", "")) \
            or page.get("url") != "https://oldschool.runescape.wiki/w/" + page["title"].replace(" ", "_"):
        raise KnowledgeError("invalid page provenance: " + page.get("title", "?"))
    try:
        dt.datetime.fromisoformat(page["timestamp"].replace("Z", "+00:00"))
    except (KeyError, TypeError, ValueError) as error:
        raise KnowledgeError("invalid page timestamp") from error
    item = page.get("item", {})
    if item.get("name") != page["title"] or not isinstance(item.get("id"), int) or item["id"] <= 0 \
            or not isinstance(item.get("members"), bool) or not isinstance(item.get("stackable"), bool):
        raise KnowledgeError("invalid item facts: " + page["title"])
    if recipe and not isinstance(page.get("recipe"), dict):
        raise KnowledgeError("recipe facts are missing: " + page["title"])


def normalized(snapshot):
    validate_snapshot(snapshot)
    pages = {page["title"]: page for page in snapshot["pages"]}
    skill = {"smithing-platebodies": "SMITHING",
             "fletching-normal-bows": "FLETCHING",
             "cooking-f2p-fish": "COOKING"}[snapshot["domain"]]
    tool = pages[snapshot["toolPage"]]["item"] if snapshot.get("toolPage") else None
    result = []
    for record in snapshot["records"]:
        output, material = pages[record["outputPage"]], pages[record["materialPage"]]
        recipe = output["recipe"]
        method_recipe = {
            "id": record["recipeId"], "skill": skill, "level": recipe["level"],
            "outputsPerAction": recipe["outputQuantity"],
            "outputStackable": output["item"]["stackable"],
            "outputItemId": 0 if record.get("stochasticOutput") else output["item"]["id"],
            "inputRecipe": record["match"],
        }
        if tool:
            method_recipe["tools"] = [{
                "itemId": tool["id"], "name": tool["name"], "quantity": 1,
                "stackable": tool["stackable"], "equippedAllowed": False,
            }]
        result.append({
            "recipeId": record["recipeId"],
            "actionRecipe": {
                "skill": skill, "match": record["match"],
                "inputs": [material["item"]["name"]], "units": [recipe["materialQuantity"]],
                "itemIds": [material["item"]["id"]], "stackable": [material["item"]["stackable"]],
                "membersOnly": recipe["members"], "source": output["url"],
                "sourceRevision": output["revision"], "reviewed": snapshot["reviewedDate"],
            },
            "methodRecipe": method_recipe,
        })
    return result


def assert_projection(snapshot, actions, methods):
    expected = normalized(snapshot)
    action_by_key = {(row.get("skill"), row.get("match")): row for row in actions}
    method_bundle = methods[0] if isinstance(methods, list) and len(methods) == 1 else None
    if not isinstance(method_bundle, dict):
        raise KnowledgeError("method catalog must contain one bundle")
    method_by_id = {row.get("id"): row for row in method_bundle.get("recipes", [])}
    for projection in expected:
        action_expected, method_expected = projection["actionRecipe"], projection["methodRecipe"]
        action = action_by_key.get((action_expected["skill"], action_expected["match"]))
        method = method_by_id.get(projection["recipeId"])
        if action is None or method is None:
            raise KnowledgeError("catalog target is missing: " + projection["recipeId"])
        for key, value in action_expected.items():
            if action.get(key) != value:
                raise KnowledgeError("action catalog contradicts %s.%s" % (projection["recipeId"], key))
        for key, value in method_expected.items():
            if method.get(key) != value:
                raise KnowledgeError("method catalog contradicts %s.%s" % (projection["recipeId"], key))
        if snapshot["domain"] == "cooking-f2p-fish" and method.get("tools", []) != []:
            raise KnowledgeError("method catalog contradicts %s.tools" % projection["recipeId"])
    return expected


def sync(snapshot, actions, methods):
    expected = normalized(snapshot)
    action_by_key = {(row.get("skill"), row.get("match")): row for row in actions}
    method_by_id = {row.get("id"): row for row in methods[0].get("recipes", [])}
    for projection in expected:
        action = action_by_key.get((projection["actionRecipe"]["skill"],
                                    projection["actionRecipe"]["match"]))
        method = method_by_id.get(projection["recipeId"])
        if action is None or method is None:
            raise KnowledgeError("sync will not invent an unsupported Compass target: " + projection["recipeId"])
        action.update(projection["actionRecipe"])
        method.update(projection["methodRecipe"])
    assert_projection(snapshot, actions, methods)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--domain", choices=("smithing-platebodies",
                                             "fletching-normal-bows",
                                             "cooking-f2p-fish"),
                        default="smithing-platebodies")
    sub = parser.add_subparsers(dest="command", required=True)
    fetch = sub.add_parser("fetch", help="fetch a review candidate from the OSRS Wiki")
    fetch.add_argument("--output", type=pathlib.Path, required=True)
    sub.add_parser("validate", help="validate the checked-in reviewed raw snapshot")
    sub.add_parser("check", help="validate and compare the reviewed snapshot with runtime catalogs")
    sub.add_parser("sync", help="copy reviewed factual fields into existing runtime catalogs")
    args = parser.parse_args()
    manifest_path, snapshot_path = {
        "smithing-platebodies": (MANIFEST, SNAPSHOT),
        "fletching-normal-bows": (BOW_MANIFEST, BOW_SNAPSHOT),
        "cooking-f2p-fish": (COOKING_MANIFEST, COOKING_SNAPSHOT),
    }[args.domain]
    manifest = read_json(manifest_path)
    if args.command == "fetch":
        write_json(args.output, acquire(manifest))
        print("Fetched reviewed candidate to %s" % args.output)
        return
    snapshot = read_json(snapshot_path)
    assert_manifest_snapshot(manifest, snapshot)
    if args.command == "validate":
        validate_snapshot(snapshot)
        print("Knowledge snapshot valid (%d reviewed recipes)." % len(snapshot["records"]))
        return
    actions, methods = read_json(ACTION_CATALOG), read_json(METHOD_CATALOG)
    if args.command == "sync":
        sync(snapshot, actions, methods)
        write_json(ACTION_CATALOG, actions)
        write_json(METHOD_CATALOG, methods)
        print("Synchronized %d reviewed recipes." % len(snapshot["records"]))
        return
    assert_projection(snapshot, actions, methods)
    print("Knowledge projection matches runtime catalogs (%d reviewed recipes)." % len(snapshot["records"]))


if __name__ == "__main__":
    try:
        main()
    except (KnowledgeError, OSError, KeyError, TypeError) as error:
        print("knowledge pipeline error: " + str(error), file=sys.stderr)
        raise SystemExit(1)
