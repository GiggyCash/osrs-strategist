# Method intelligence coverage audit

Measured: 2026-11-17 against the current local development worktree.
This is a measured implementation inventory, not whole-product completion.

## Evidence layers

| Layer | Current coverage | What it proves |
|---|---:|---|
| Reviewed action ingredients | 237 records: Cooking 30, Fletching 57, Smithing 36, Crafting 72, Herblore 23, Hunter 9, Magic 5, Construction 5 | Reviewed input identity, quantities, membership and calculator batch units where supplied. |
| Execution profiles | 71 profiles; 12 have reviewed recipes, including one intentionally empty list | Method-specific action filtering and progress/input calculations. Eleven profiles have nonempty reviewed recipes. |
| Legacy profile input rules | 41 FIXED, 3 ACTION_ITEM, 2 SAPLING_FOR_TREE rules | Remaining rule-based inputs; this count does not certify their mechanics. |
| Full method contracts | 11 records covering 13 method IDs | Explicit readiness evaluation for those IDs; two records intentionally remain unresolved. |
| Full recipe flow | 36 recipes: Cooking 10, Fletching 14, Smithing 6, Firemaking 5, Prayer 1 | Working/efficient batch targets, reusable tools, retained outputs and capacity models for these recipes. |

Counts come from `reviewed-action-recipes.json`, `method-execution-profiles.json`
and `method-intelligence.json` under `src/main/resources/content/catalogs`.
They are different units of coverage and must not be added together.

The six Smithing full-flow recipes are exactly the six ordinary F2P platebody
records in the reviewed `smithing-platebodies` knowledge snapshot. All twelve
normal-through-magic shortbow and longbow flows are in the reviewed
`fletching-normal-bows` snapshot. Nine ordinary F2P fish flows are in the
`cooking-f2p-fish` snapshot with an explicit stochastic-output boundary. The
`knowledge-snapshots` freshness family records the combined count and latest
review date. These source-backed statements do not extend to the other 9
full-flow recipes, the remaining 30 Smithing ingredient records, the remaining
45 Fletching ingredient records, or the remaining 21 Cooking ingredient
records.

## Full contract boundaries

The modeled method IDs are cooking_f2p_fish, cooking_f2p_fish_baseline,
cooking_wines, cooking_hosidius, cooking_f2p_uim_carried_fish,
fletching_arrow_shafts, fletching_bows, smithing_f2p_platebodies,
smithing_f2p_platebody_baseline, firemaking_f2p_logs and
prayer_f2p_bones. cooking_karambwan_1t and
cooking_gnome_restaurant have explicit unresolved contracts; neither is counted
as supported execution.

`MethodReadinessService.evaluate` returns null for an absent contract.
`RecommendationGuidanceService` then uses existing specialized, adaptive,
variable or universal guidance. Those paths retain their own safety checks, but
an ingredient recipe does not automatically gain a full capacity, setup or
preparation contract. Broad skill coverage is therefore still incomplete.

## Foundation boundary update

Bow cutting and the existing F2P platebody routes now exercise the same full
candidate pipeline. Candidate-specific preparation, capacity, guidance and
optional economics remain attached through strategy/session ranking. Reviewed
banking behavior can override the older generated family classification, which
allows carried-log UIM bow cutting while conventional Smithing bank loops remain
closed to UIM. Smithing adds no skill-specific Java policy.

Production economics remain deliberately unrated. The next content expansion
needs reviewed, normalized economic facts for a complete comparable cohort; live
prices and GE infrastructure are outside this boundary. Gem full contracts remain
disabled until that evidence exists. Other Smithing routes, including smelting,
Blast Furnace and boosted or catalysed variants, require separate setup facts.

### Ordinary fish provenance boundary

The nine supported F2P fish flows now have pinned raw-material and cooked-output
pages plus exact recipe projection. The adapter selects Cooking recipes by raw
material and cooked output, requires a Cooking range and no tool, and rejects
membership, identity, level, quantity, facility, or runtime drift. Because fish
can burn, every record is explicitly stochastic: runtime keeps
`outputItemId = 0`, guidance keeps its non-guaranteed-output warning, and the
source-backed claim does not include burn rates or exact successful counts.

### Firemaking provenance preflight

The five Firemaking full flows are explicit consumed-input contracts with one
log input, a reusable Tinderbox, and no retained output. They have no reviewed
action-ingredient rows. The current Wiki revisions for Tinderbox and the five
log pages contain no `Recipe` template, so the existing output-recipe pipeline
cannot source them without inventing a template shape. They remain functional
runtime contracts but are outside the source-backed knowledge claim. A future
slice needs a separately reviewed consumed-action source and projection; it must
not reinterpret ashes as a deterministic retained output.

### Prayer provenance preflight

The one Prayer full flow likewise consumes one normal Bones item, uses no tool,
and retains no inventory output. The pinned current Bones page directly states
the ordinary bury action and base XP, but has no `Recipe` template. Its existing
method provenance was re-reviewed without changing the revision or executable
contract. It remains outside the manifest/snapshot projection claim: altar,
offering, bone-preservation, remains, and bonus-XP behavior are not inferred.

### Arrow-shaft provenance preflight

The two remaining Fletching full flows produce 15 or 30 stackable Arrow shafts
from normal or oak logs. They share one output item and one Wiki output page,
which contains multiple recipes selected by material. The existing reviewed
snapshot adapter deliberately requires one recipe per output page, output
quantity one, and a unique non-stackable output per record. A regression keeps
these two already-functional runtime contracts outside the snapshot claim until
a material-selected multi-recipe adapter and pinned candidate are reviewed; the
checks are not weakened merely to increase coverage.

### Wine provenance preflight

The one wine full flow consumes Grapes and a Jug of water, then waits for
batch-based fermentation. Its current output page contains both the two-material
Cooking recipe and a separate fountain recipe. Below the guaranteed-success
level, an attempt can produce bad wine, so the runtime contract deliberately
uses no deterministic output item and its reviewed action warns that success is
not guaranteed. The source revision is refreshed, but wine remains outside the
single-material deterministic-output snapshot claim.

## Whole-product and release limits

This audit does not establish completion for quests, Slayer, Farming, PvM,
minigames, gear, recurring activities, UI, performance or privacy. Their existing
implementations need domain-specific acceptance evidence; passing recipe tests
cannot stand in for that audit. The three historical quest coverage failures
were resolved as baseline drift and remain documented in
`QUEST_BASELINE_REVIEW_2026-11-09.md`.

The isolated release restoration remains a separate approval-boundary task.
It must not be inferred released from development branch pushes. The older
product implementation map describes historical checkpoints rather than the
completion status of this broader mission.

## Bow-cutting migration update

At the bow-migration checkpoint, the existing route gained one method record/ID
and twelve flow recipes. That checkpoint had eight method records, nine IDs and
24 flow recipes (ten Cooking, fourteen Fletching), with two unresolved records.
No new training method or production Java was added by that migration. Current
tree totals are recorded in the table above.

Tests exercise retained output capacity, knife space, Main purchase affordability,
Iron purchase exclusion, UIM bank exclusion, membership fail-closed behavior and
recipe changes with carried log types. This is evidence for this route only;
the broader domain gaps above remain open.

### Bow transition verification

Additional snapshot tests cover levels 4/5/9/10, a full inventory of retained
unstrung bows, moving the knife into a UIM conventional bank, and unknown
inventory observation. These transitions invalidate readiness or change the
selected recipe as appropriate. Production event routing was inspected:
OsrsStrategistPlugin.onItemContainerChanged marks inventory, equipment, bank and
Group Storage changes for account refresh; onStatChanged marks level changes.
Existing plugin tests cover strategic-container filtering and refresh coalescing.
This establishes snapshot and event-routing coverage, not an in-client playtest.

### Gem migration preflight

[Gem flow research](GEM_METHOD_MIGRATION_REVIEW.md) verifies the six existing
recipe outputs/tools/levels and identifies an unresolved recipe-value ranking
issue. Affordability plus a higher level is insufficient to choose expensive
training inputs. No gem full contract is enabled by that research.

### Jewelry ingredient migration

The existing universal jewelry name inference is replaced by 44 reviewed casting
recipes: rings, necklaces, bracelets and unstrung amulets represented in current
RuneLite CraftingAction. Reviewed ingredients now total 169 (Crafting 61); full
method/flow contracts and execution profiles are unchanged. Each added row has
its current Wiki page revision, exact consumed item IDs, membership and reusable
mould setup. Wiki recipe levels/XP were compared with current RuneLite source;
this migration does not override those calculator values.

The former matcher recognized `red topaz` inside output names, so `Topaz ring`
incorrectly became a gold-bar-only recipe. Reviewed topaz casting consumes silver
and cut red topaz. Exact names also distinguish casting an unstrung amulet from
stringing/enchanting, and prevent invented jewelry names inheriting ingredients.
The canonical Dragon necklace page is followed from the Dragonstone necklace
redirect. No diagnostic-name alias or enchanted recipe is inferred.

Tests cover all 44 ingredient/membership combinations, reusable mould separation,
the topaz regression, and unsupported names. This proves consumed ingredients,
not affordability, efficient training value, full preparation or output capacity.
The pending gem-value policy remains a separate decision.
