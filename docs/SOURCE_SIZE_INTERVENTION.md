# Source-size intervention

Audit date: 2026-09-30. Baseline: `d9f3e326f1b20bfa4a02180e5b74c549df68a75c`.
Coordination: issue #9, standing engineering policy and architecture question
[#5917062157](https://github.com/GiggyCash/osrs-strategist/issues/9#issuecomment-5917062157).

## Current review-policy evidence — 2026-11-26

RuneLite's public [Plugin Hub Review](https://github.com/runelite/runelite/wiki/Plugin-Hub-Review)
page says that human and automated review is for security and game-rule
compliance. The public
[Plugin Hub README](https://github.com/runelite/plugin-hub/blob/master/README.md)
says a plugin will not be merged when reviewers cannot establish compliance,
and RuneLite's
[rejected-features guidance](https://github.com/runelite/runelite/wiki/Rejected-or-Rolled-Back-Features)
uses the rule of thumb that reviewers must be able to review every executed
source line. None of those authoritative public sources states a numeric token
cap, tokenizer, comment policy, or exact review payload. Visible review-bot
comments link the detailed reviewer record to non-public Discord channels.
Therefore an official 200,000-token cap and exact official count are **not
verified**.

Another Plugin Hub developer publicly reports a 200,000-token automated-review
cap and publishes their counter at
[`AKAddons/runelite-goal-planner` commit `8e1e489`](https://github.com/AKAddons/runelite-goal-planner/blob/8e1e489d25455da54a1d32e1fbf43e100e6c6b09/scripts/check_tokens.py).
That counter includes `src/main/java/**/*.java`, excludes tests/resources,
removes comments with three regular expressions, prefers `tiktoken`'s
`o200k_base`, and otherwise sums each file's rounded stripped-character count
divided by 3.6. This is useful corroborating operational evidence, not RuneLite
policy. Its regex also removes `//` inside Java string literals, so it is not a
lexically exact comment remover.

`audit-source-size.py` now reports both boundaries without conflating them. The
owner-designated isolated tokenizer is
`~/.local/share/gielinor-audit-venv/bin/python scripts/audit-source-size.py`.
On the current 2026-12-24 release-candidate worktree:

- internal readability-preserving measure: 71 files, 1,041,398 characters,
  260,350 `ceil(characters / 4)` estimated tokens, comments and whitespace
  included;
- reproduced third-party input: 968,017 regex-comment-stripped characters,
  268,892 per-file `char / 3.6` estimated tokens;
- exact `o200k_base` count: **199,453 tokens**. This exact tokenizer result is
  the owner's primary engineering measurement; the character estimates are
  secondary diagnostics.

The owner has set an internal ceiling of 200,000 exact tokens and a preferred
target of 180,000. The current input is therefore 547 below the ceiling and
19,453 above the preferred target; it is 8,739 below the owner's 208,192 baseline
from 2026-11-26. These are internal engineering requirements, not verified
official RuneLite limits or proof of rejection. Continue size-neutral or
reducing work, remove only demonstrated duplication, and obtain an authoritative
maintainer/bot result before making a release claim. Do not hide executable
behavior in data, minify source, strip useful explanation, or weaken safety to
manipulate a count.

## Measurement and boundary

Run `~/.local/share/gielinor-audit-venv/bin/python scripts/audit-source-size.py
--base <previous-checkpoint>`.
The script measures all `src/main/java` sources, including comments and whitespace,
with estimated tokens = ceil(Unicode characters / 4). This is a repeatable size
proxy, not an actual model tokenizer or a Plugin Hub acceptance rule. Do not
reduce the measurement by stripping comments, minifying code, or excluding
production classes. Tests and resources are outside the Java measurement.

## Method-value and final-ranking ownership audit — 2026-12-17

P2.208 found no duplicate scoring pipeline to remove. Method-value enrichment
owns route-evidenced location guidance and one typed travel value; producers
own activity-specific preference and observed account/resource/risk evidence;
final intelligence consumes those values once and adds proven goal, quest-
reward, session, mode, and UIM setup effects. Strategy-mode premiums are
deliberate modifiers of the common typed-value baseline, not repeated
attachment. The final queue separately owns semantic feedback, legality and
actionability tiers, finite-score rejection, deterministic ID ties, and
alternative diversity. Plan continuity runs after ranking and does not change
the queue.

No behavior-identical seam reaches the 100-token retention gate, so production
and tests remain unchanged. Twelve focused suites pass 70/70, Python passes
25/25, and the fresh owner-tokenizer measurement remains **198,838
`o200k_base` tokens** (1,038,314 raw characters, 965,244 stripped characters,
27,938 lines, 71 files). P4.18's fresh Java 11 compilation and complete
1,221/1,221 corpus remain the applicable unchanged-source gate.

## Strategic-plan and continuity ownership audit — 2026-12-17

P2.209 keeps plan construction, immutable account/goal identity, completion,
continuity, plugin lifecycle, milestone recording, and NOW/NEXT rendering as
separate responsibilities. The only measurable local reductions are 25 exact
tokens from inlining `StrategicPlan.copyAt`, 23 from injecting instead of
locally constructing `StrategicPlanService`, and a 12-token zero-replacement
upper bound for the continuity class shell. These unrelated seams do not
individually meet the 100-token gate and were not bundled to manufacture a
change.

Production remains **198,838 `o200k_base` tokens**. Test-only regressions now
prove different account hashes/names invalidate plan context, disappearance of
an executable recommendation discards the old plan, and the real profile-change
path clears character-owned plan state. The focused boundary passes 18/18; all
232 test sources compile freshly under Java 11 and the complete 216-class corpus
passes 1,222/1,222. Python passes 25/25.

## Completed plan-step plugin milestone boundary — 2026-12-17

P4.19 adds plugin-level tests without changing production. A completed,
account-matching plan step advances through real continuity, attempts exactly
one stable `PLAN_STEP` milestone, and sets checkpoint-pending only when session
analytics accepts the milestone. Re-evaluating the advanced plan does not emit
the completed step again; an incomplete control emits nothing.

The focused boundary passes 47/47, all 232 test sources compile freshly under
Java 11, the complete 216-class corpus passes 1,224/1,224, and Python passes
25/25. Production remains **198,838 `o200k_base` tokens** with no logic moved or
hidden to affect review size.

## Accepted plan-step checkpoint persistence boundary — 2026-12-18

P4.20 adds plugin-level tests without changing production. A pending accepted
plan-step milestone checkpoints exactly once when the loaded and active profile
keys still match; the saved history contains the milestone, the pending flag
clears, and the checkpoint timestamp advances without moving on a second
attempt. A changed or null active profile cannot request a snapshot or receive
the prior character's write, and the pending state is not silently consumed.

The focused boundary passes 57/57, all 232 test sources compile freshly under
Java 11, the already-compiled complete 216-class corpus passes 1,226/1,226 on
an authoritative rerun, and Python passes 25/25. Production remains **198,838
`o200k_base` tokens** (1,038,314 raw characters, 965,244 stripped characters,
27,938 lines, 71 files), with no logic moved or hidden to affect review size.

## Profile-change terminal archive boundary — 2026-12-18

P4.21 adds plugin-level tests without changing production. A matching active
profile receives exactly one terminal archive containing the accepted plan-step
milestone across repeated profile-change events; the old key, checkpoint state,
volatile analytics, and in-memory history are then cleared. A changed or null
active profile receives neither a snapshot nor a write, preventing attribution
of the prior character's session to the new namespace.

The focused boundary passes 59/59, all 232 test sources compile freshly under
Java 11, the complete 216-class corpus passes 1,228/1,228, and Python passes
25/25. Production remains **198,838 `o200k_base` tokens** (1,038,314 raw
characters, 965,244 stripped characters, 27,938 lines, 71 files), with no logic
moved or hidden to affect review size.

## Shutdown archive payload and volatile-reset boundary — 2026-12-18

P4.22 reproduced a stale-state defect without expanding production. A
changed/null active profile correctly prevented the terminal archive from
writing, but the archive's early return left `progressCheckpointPending` set
across shutdown. The existing flag and timestamp resets now belong to the
shared character-state teardown instead of only the profile-change caller.
Matching shutdown still synchronously exposes the final milestone payload to
the store before clearing the mutable history, and repeated shutdown cannot
archive twice; changed/null profiles still receive no snapshot or write.

The initial focused run failed 60/61 and the corrected boundary passes 61/61.
All 71 production and 232 test sources compile freshly under Java 11; the
complete 216-class corpus passes 1,230/1,230 and Python passes 25/25. Moving the
two assignments is exact-size neutral: production remains **198,838
`o200k_base` tokens** (1,038,314 raw characters, 965,244 stripped characters,
27,938 lines, 71 files), with no logic hidden to affect review size.

## Progress analytics/history/persistence ownership reconciliation — 2026-12-19

P2.210 reconciles P2.55 with the newer account-profile and plugin lifecycle
boundaries instead of treating them as a second planner or repeating the old
audit. Volatile XP observations, active-time/rate state, and session milestone
acceptance remain in `ProgressAnalyticsService`; durable merge, checkpoint,
archive, saturation, and bounded retention remain in `ProgressHistory`;
untrusted versioned JSON remains in `ProgressHistoryCodec`; synchronous
RuneLite profile-key persistence remains in `AccountProfileStore`; and the
plugin retains checkpoint timing, terminal lifecycle, and account-isolation
orchestration proven by P4.20–P4.22.

An in-memory prototype that always replaced history during teardown and
removed the mutable clear API saved only **40 exact production tokens**, below
the current 100-token retention gate, and was rejected. P2.55's historical
zero-replacement upper bounds—577 tokens for bucket/normalization overlap and
674 for the full snapshot/history/milestone UI family—also remain below that
milestone's 750-token gate and are not new measurements.

All 71 production and 232 test sources compile freshly under Java 11, and the
focused ownership boundary passes 66/66 in headless mode. Production is
unchanged, so P4.22's 1,230/1,230 complete corpus remains the applicable full
gate. The required audit reproduces 1,038,314 raw characters, 965,244 stripped
characters, 27,938 lines, and 71 files. After the execution-environment reset,
however, the isolated Python environment can import `tiktoken` but cannot load
the missing cached `o200k_base` vocabulary under restricted networking; it
therefore reports `tokens_o200k_base: null`. **198,838 exact tokens** remains
the last verified unchanged-source baseline, not a fresh result.

## Deterministic tokenizer availability diagnostics — 2026-12-19

P2.211 hardens only the development audit path. The optional exact counter now
distinguishes a missing `tiktoken` package from an installed tokenizer whose
`o200k_base` encoding data cannot load, and reports structured status, reason,
and error-type fields while retaining the existing human-readable field. In
either unavailable state, exact token values remain null; the per-file
character fallback is still labeled as a secondary estimate rather than being
substituted for the owner's exact metric.

Three injected offline tests cover package absence, encoding/cache failure,
and successful exact counting without downloading or vendoring tokenizer data.
The focused audit suite passes 5/5 and the complete Python suite passes 28/28.
The owner-designated isolated command now loads the encoding successfully and
freshly confirms **198,838 `o200k_base` tokens**, 1,038,314 raw characters,
965,244 stripped characters, 27,938 lines, and 71 production Java files. No
Java production, test, resource, or review input changed.

## Test-only TrainingMethod constructor removal — 2026-12-19

P2.212 performed a signature-aware census of public/package methods with no
lexical production caller and at least one test caller. After excluding
RuneLite callbacks, Guice/config construction, Gson/reflection shapes,
interfaces/overrides, and P2.190–P2.211's already measured families, the only
coherent candidate above the 100-token gate was `TrainingMethod`'s 17-argument
constructor. It was called only by the package-local `TestFixtures`; runtime
catalogs deserialize the complete model.

The public defaulting constructor is removed, Lombok's complete 19-field
constructor is package-visible for the fixture, and the fixture states the two
existing false policy defaults while retaining the defensive copy and
unmodifiable requirements list. The focused training/catalog/readiness/
guidance boundary passes 49/49 before and after fresh compilation. All 71
production and 232 test sources compile freshly under Java 11, the complete
216-class corpus passes 1,230/1,230, and Python passes 28/28.

Exact production input falls 153 tokens to **198,685 `o200k_base` tokens**.
Raw Java is 1,037,344 characters, stripped input is 964,274 characters, and
production is 27,911 lines across 71 files. Catalog fields, scoring,
membership/account-mode policy, guidance, and player-facing behavior are
unchanged; no logic moved into resources.

## Returning 1 Defence pure real-provider golden — 2026-12-19

P3.7 strengthens the existing matched The Graveyard fixture without changing
production. Under Quest Cape, the unrestricted Main retains the reviewed quest
as DO NEXT. The otherwise matched 1 Defence pure fails closed on that quest and
receives actionable POH costume-room preparation instead. Its complete final
queue contains no Defence skill effect, Defence training plan, or potentially
irreversible candidate, while safe Angler-outfit and Slayer alternatives
remain. Compact and detailed lead copy contains no protected Defence-XP or
excluded-quest claim.

All 232 test sources compile freshly under Java 11 against unchanged P2.212
production. The restricted-build/provider/ranking/quest/presentation boundary
passes 56/56, the complete 216-class corpus passes 1,230/1,230, and Python
passes 28/28. Production remains **198,685 `o200k_base` tokens**, 1,037,344 raw
characters, 964,274 stripped characters, and 27,911 lines across 71 files.

## Returning 10 HP real-provider golden — 2026-12-20

P3.8 adds one matched Quest Cape golden without changing production. The
unrestricted P2P Main keeps The Graveyard as DO NEXT. Changing only Hitpoints
to 10 produces a verified `TEN_HITPOINTS` account; the real final queue removes
that quest, selects actionable POH costume-room preparation, and retains a safe
Angler-outfit alternative. No retained candidate is potentially irreversible,
directly affects Hitpoints, names a build-prohibited skill, or carries a method
rejected by the existing 10 HP method policy. Compact and detailed lead copy
contains no protected-Hitpoints-XP or excluded-quest claim.

All 71 production and 232 test sources compile freshly under Java 11 against
RuneLite 1.13.10. The focused restricted-build/provider/ranking/quest/
presentation boundary passes 64/64, the complete 216-class corpus passes
1,231/1,231, and Python passes 28/28. Exact production input is unchanged at
**198,685 `o200k_base` tokens**, with 1,037,344 raw characters, 964,274 stripped
characters, and 27,911 lines across 71 files. The failed Gradle lock attempt
and an invalid RuneLite 1.13.1 cache-classpath run are excluded from product
evidence; the reported complete gate uses the corrected 1.13.10 classpath.

## Returning Defence-pure golden and visible safety — 2026-12-20

P3.9 adds a matched Quest Cape Defence-pure golden and fixes the one copy defect
it reproduced. The unrestricted Main keeps The Graveyard as DO NEXT. The
Defence pure removes that quest, Slayer, Dragon defender, every prohibited
skill/method, and potentially irreversible work; it receives actionable POH
costume-room preparation and retains Fighter torso as a legal alternative.
Although the raw torso guidance already required a Defence-training legal
Attacker style, the compact and details cards showed only its preceding no-GP
sentence. Reordering those two existing BRING sentences makes the build-safe
style visible without changing candidate eligibility, score, or safety proof.

The new assertion fails 1/8 against unchanged production and passes after the
correction. All 71 production and 232 test sources compile freshly under Java
11 against RuneLite 1.13.10; the focused boundary passes 80/80, the complete
216-class corpus passes 1,232/1,232, and Python passes 28/28. Exact production
input increases by four tokens to **198,689 `o200k_base` tokens**. Raw and
stripped Java each increase by six characters to 1,037,350 and 964,280;
production remains 27,911 lines across 71 files. This necessary correctness
delta leaves 1,311 tokens below the internal ceiling.

## Returning Prayer-skiller real-provider golden — 2026-12-20

P3.10 adds a matched Quest Cape Prayer-skiller golden without changing
production. The unrestricted Main keeps The Graveyard as DO NEXT. The Prayer
skiller removes that quest, every build-prohibited skill or method, and
potentially irreversible work; it receives actionable POH costume-room
preparation and retains Angler outfit as a safe non-combat alternative. Compact
and detailed lead copy contains no protected-combat-XP or excluded-quest claim.
A diagnostic first derived identical two-candidate safe queues under Automatic,
Quest Cape, and Max rather than assuming the expected winner.

All 71 production and 232 test sources compile freshly under Java 11 against
RuneLite 1.13.10. The focused restricted-build/provider/ranking/quest/
presentation boundary passes 81/81, the complete 216-class corpus passes
1,233/1,233, and Python passes 28/28. Exact production input is unchanged at
**198,689 `o200k_base` tokens**, with 1,037,350 raw characters, 964,280 stripped
characters, and 27,911 lines across 71 files.

## Returning Obsidian-mauler real-provider golden — 2026-12-20

P3.11 adds a matched Quest Cape Obsidian-mauler golden without changing
production. The unrestricted Main keeps The Graveyard as DO NEXT. The mauler
removes that quest, every protected Attack/Defence effect or disallowed method,
and potentially irreversible work; it receives actionable POH costume-room
preparation and retains Angler outfit plus the reversible get-a-Slayer-task
step. That task card tells the player only to obtain an assignment and contains
no Attack or Defence training direction.

The diagnostic also corrected an overbroad provisional milestone statement:
the typed Obsidian-mauler contract protects Attack and Defence, while the
matched account already has level 70 Ranged and Magic and Slayer remains legal.
All 71 production and 232 test sources compile freshly under Java 11 against
RuneLite 1.13.10. The focused boundary passes 82/82, the complete 216-class
corpus passes 1,234/1,234, and Python passes 28/28. Exact production input is
unchanged at **198,689 `o200k_base` tokens**, with 1,037,350 raw characters,
964,280 stripped characters, and 27,911 lines across 71 files.

## Capped low-Defence-pure real-provider golden — 2026-12-20

P3.12 adds a matched Quest Cape golden at the typed level-13 low-Defence cap
without changing production. The unrestricted Main keeps The Graveyard as DO
NEXT. At 13 Defence the pure is verified `LOW_DEFENCE_PURE`, Defence progression
is disallowed, and the final queue removes that quest, every disallowed skill or
method, and potentially irreversible work. Actionable POH costume-room
preparation leads; Angler outfit and the reversible Slayer-assignment step
remain. Every retained card is checked for Defence-training, Defence-XP, and
excluded-quest language.

All 71 production and 232 test sources compile freshly under Java 11 against
RuneLite 1.13.10. The focused boundary passes 83/83, the complete 216-class
corpus passes 1,235/1,235, and Python passes 28/28. Exact production input is
unchanged at **198,689 `o200k_base` tokens**, with 1,037,350 raw characters,
964,280 stripped characters, and 27,911 lines across 71 files. The adjacent
level-12 target-clamping boundary remains the next measurement.

## Restricted Defence target clamping — 2026-12-20

P3.13 reproduces and corrects a final-queue cap overshoot. With competing
POH/Angler pressures completed and a bronze scimitar observed, a level-12
low-Defence pure received Defence target 13 under Automatic, but target 40 /
execution stage 36 under Quest Cape and target 99 / stage 36 under Max. The
retained assertion fails 1/12 against unchanged production.

The common recommendation seam now clamps breakpoints before action selection,
guidance, title, evidence and ranking. The build policy centralizes the existing
13/20/40/42/45 Defence caps, while final candidate safety independently rejects
any structured or execution target beyond the verified cap. Legal 12→13
progression remains and the at-cap queue still fails closed. Direct tests cover
all five typed cap values and a manually constructed final-gate overshoot.

All 71 production and 232 test sources compile freshly under Java 11 against
RuneLite 1.13.10. The focused boundary passes 87/87, the complete 216-class
corpus passes 1,238/1,238, and Python passes 28/28. Exact production input rises
by 284 necessary correctness tokens to **198,973 `o200k_base` tokens**. Raw Java
is 1,039,004 characters, stripped input 965,857 characters, and production
27,949 lines across 71 files. The worktree remains 1,027 below the internal
ceiling; no logic moved into resources and no safety behavior was weakened.

## Remaining Defence-cap real-provider matrix — 2026-12-20

P3.14 validates P3.13's shared correction through the remaining real Max-goal
queues without changing production. Initiate, Rune, Void, and Zerker accounts
one level below their cap expose exact structured/execution targets 20, 40, 42,
and 45 with matching visible titles and no target-99 copy. Their matched at-cap
counterparts retain the same build identity, reject Defence progression, and
contain no Defence candidate, safety effect, or training method. A temporary
diagnostic derived all eight queues before the compact matrix was retained.

All 71 production and 232 test sources compile freshly under Java 11 against
RuneLite 1.13.10. The focused boundary passes 88/88, the complete 216-class
corpus passes 1,239/1,239, and Python passes 28/28. Production remains
**198,973 `o200k_base` tokens**, 1,039,004 raw characters, 965,857 stripped
characters, and 27,949 lines across 71 files: 1,027 below the internal ceiling.
The next slice returns to recorded, justified consolidation candidates rather
than extending production breadth.

## Prioritized deferred source-headroom audit — 2026-12-20

P2.213 reuses rather than repeats P2.190–P2.212's signature, caller, ownership,
and prototype evidence. The still-live coherent candidates rank at 90 exact
tokens for the complete inherited catalog accessor/size prototype, 81 for the
shared guidance location/colon parser, 61 for the three private one-expression
forwarders, 40 for progress teardown/history replacement, 28 for the broadest
Slayer reward context projection, 25 for `StrategicPlan.copyAt`, 23 for plan-
service injection, and 12 for the continuity shell upper bound. Other recorded
normalized-lookup, evidence-check, fallback, and recommendation-construction
prototypes increase source. Current searches confirm that the measured catalog,
guidance, progress, and plan seams remain live; the intervening restricted-
Defence correction does not enlarge them.

No candidate reaches the 100-token retention gate, and combining unrelated
catalog, guidance, persistence, and plan responsibilities would manufacture a
threshold while weakening reviewability. Production and tests therefore remain
unchanged. The owner tokenizer freshly reproduces **198,973 `o200k_base`
tokens**, 1,039,004 raw characters, 965,857 stripped characters, and 27,949
lines across 71 files. Python passes 28/28 and `git diff --check` passes. P3.14's
fresh Java 11 compilation, focused 88/88 boundary, and complete 1,239/1,239
corpus remain the applicable unchanged-source gate rather than being claimed as
a new run.

## Largest-file field-reachability audit — 2026-12-20

P2.214 performs a Ctags-backed field census over only the two largest current
production files, `PlanningEngines.java` and `StrategyServices.java`. Every one
of their 103 file-scoped/private fields has at least one production read or
write; no declaration-only field exists. Twenty-nine fields have exactly one
local use. Only two declaration spans exceed a 100-token zero-replacement upper
bound: `BIRDHOUSE_SEEDS` at 145 exact tokens and
`SIMPLE_RUNECRAFT_ACTIONS` at 102. Both are live fail-closed identity owners,
not removable state. P2.75 already proved that moving the birdhouse identities
to the current supply catalog cannot preserve unnoted carried-item evidence
while clearing the gate, and P2.74 proved that the reviewed recipe schema cannot
represent the simple Runecraft rule's membership-dependent essence identity.
The other one-use declarations are injected dependencies, immutable DTO or
bounded runtime state, and independent service/catalog owners no larger than 19
exact declaration tokens each.

No behavior-identical field family reaches the retention gate, so production
and tests remain unchanged. The two live identity boundaries pass 38/38 focused
tests, the owner tokenizer freshly reports **198,973 `o200k_base` tokens**,
Python passes 28/28, and `git diff --check` passes. P3.14's fresh Java 11
compilation and complete 1,239/1,239 corpus remain the applicable unchanged-
source gate.

## Largest-file private nested-type reachability audit — 2026-12-20

P2.215 inventories the private nested classes in `PlanningEngines.java` and
`StrategyServices.java`. All eight are production-live: `Purchase`,
`Observation`, `Preparation`, `Ownership`, dependency `State`, `MutableSkill`,
`RateInterval`, and `MutableBucket`. Their exact declaration sizes are 57, 18,
99, 43, 85, 106, 33, and 117 tokens. No declaration-only or test-only type
exists. The two declarations above the 100-token gate own required mutable
analytics behavior: `MutableSkill` retains XP/level observations, timestamps,
and bounded rate intervals; `MutableBucket` performs saturating accumulation and
immutable snapshot conversion. Removing either requires equivalent state and
methods. The six smaller types encode unrelated purchase, item, quest,
dependency, and rate contracts and were not bundled.

No behavior-identical nested-type family clears the gate, so production and
tests remain unchanged. Six focused planner/dependency/progress suites pass
84/84, the owner tokenizer freshly reports **198,973 `o200k_base` tokens**,
Python passes 28/28, and `git diff --check` passes. P3.14's fresh Java 11
compilation and complete 1,239/1,239 corpus remain the applicable unchanged-
source gate.

## Construction mixed-container and Group Storage provenance — 2026-12-20

P4.25 adds a real-provider split carried/bank Main fixture plus fresh,
disabled, and stale GIM Group Storage fixtures. The split Main path already
rendered correct separate carried and bank quantities. The fresh opted-in GIM
path reproduced a defect: Group Storage satisfied typed evidence but appeared
only as generic `Observed:` stock, omitting retrieval. A mode-safe
`ItemIndex` query now exposes only opted-in, freshly observed Group Storage,
and the existing source-aware renderer emits an explicit `Withdraw freshly
observed Group Storage stock` sentence. Disabled and stale snapshots remain
`CHECK_NEEDED` and produce no ownership claim.

All 71 production and 232 test sources compile freshly under Java 11 against
RuneLite 1.13.10. The owning suite passes 19/19, the focused Group Storage/
provenance/guidance boundary passes 83/83, the complete 216-class corpus passes
**1,245/1,245**, and Python passes 28/28. Exact production input rises from
**199,137 to 199,242 `o200k_base` tokens** (**+105**). Raw Java rises from
1,039,845 to 1,040,380 characters, stripped input from 966,610 to 967,081, and
lines from 27,966 to 27,978 across 71 files. This necessary correctness delta
leaves 758 tokens below the ceiling; it preserves Group Storage opt-in,
freshness, UIM exclusion, and unknown-container safety.

## Item source-query consolidation audit — 2026-12-20

P2.217 audits `ItemIndex`'s adjacent inventory, equipment, conventional-bank,
and Group Storage quantity queries and the three ownership-observation guards.
A complete off-tree prototype shared the named/matching source guards and
parameterized the observation boundary. It saved only **36 exact
`o200k_base` tokens** (79 raw and regex-stripped characters) while making the
distinct UIM, resource-container, and GIM policies less explicit, so it was
rejected below the 100-token retention gate. No second coherent source-query
seam clears that gate without combining different safety responsibilities.

Fresh before/after audits are identical at **199,242 exact `o200k_base`
tokens**, 1,040,380 raw characters, 967,081 stripped characters, and 27,978
lines across 71 files. The corrected fresh focused boundary passes 78/78 and
Python passes 28/28. An earlier direct-JUnit attempt omitted bundled resources
from its ad-hoc classpath and is excluded as a harness failure. P4.25's fresh
Java 11 compilation and complete 1,245/1,245 corpus remain applicable because
production and tests did not change.

## Item source-list partition consolidation — 2026-12-20

P2.218 replaces `ItemIndex`'s duplicate usable and UIM retrieval-only storage
collectors with one private partitioning collector. Usable-source order remains
inventory, equipment, conventional bank where mode-safe, opted-in fresh Group
Storage, then verified ordinary storage. The restricted partition is empty for
non-UIM and contains only verified UIM storage classified as retrieval-only by
the existing `UimStorageMechanics` policy. Public name,
item-ID, mechanical-class, and best-name queries retain their existing null,
saturation, noted-item, and source behavior.

The retained prototype removes **106 exact `o200k_base` tokens**, 490 stripped
characters, 404 raw characters after its explanatory comment, and nine lines.
Production is now **199,136 exact tokens**, 1,039,976 raw characters, 966,591
stripped characters, and 27,969 lines across 71 files. The identical pre/post
item/storage/evidence boundary passes 35/35; all 71 production and 232 test
sources compile freshly under Java 11 against RuneLite 1.13.10; the complete
216-class corpus passes 1,245/1,245; and Python passes 28/28. No policy moved
into resources or account-mode/evidence boundary was weakened.

## Item scan-loop consolidation audit — 2026-12-20

P2.219 audits the remaining normalized-name, primitive-ID, and typed
mechanical-class/exclusion quantity scans in `ItemIndex`. The strongest
allocation-neutral prototype uses one discriminator-based loop and existing
arrays/matchers directly. It saves only **51 exact `o200k_base` tokens** and
228 characters while replacing three explicit contracts with four nullable
arguments and hot-loop branching. Captured predicates and streams would add
per-source allocation or iteration overhead, so they were not eligible.

The prototype is rejected below the 100-token retention gate. Production stays
at **199,136 exact tokens**, 1,039,976 raw characters, 966,591 stripped
characters, and 27,969 lines across 71 files. The fresh item-scan/evidence
boundary passes 48/48 and Python passes 28/28. P2.218's fresh Java 11
compilation and complete 1,245/1,245 corpus remain applicable because
production and tests did not change.

## ItemsState query allocation audit — 2026-12-20

P2.220 audits `ItemsState`'s single-ID, multi-ID, normalized-name,
name-predicate, containment, and saturating-sum paths. A collection-free
captured-array name matcher removes the per-call `HashSet` but grows production
by **6 exact `o200k_base` tokens** / 51 characters and lowercases every
requested name for every item, worsening the multi-name path. Single-/multi-ID
unification would allocate a varargs array or duplicate saturation logic. Both
are rejected.

Production remains **199,136 exact tokens**, 1,039,976 raw characters, 966,591
stripped characters, and 27,969 lines across 71 files. After discarding one
invalid JUnit invocation that named two nonexistent classes, the corrected
fresh `ItemsState`/consumer boundary passes 39/39 and Python passes 28/28.
P2.218's fresh Java 11 compilation and complete 1,245/1,245 corpus remain
applicable because production and tests did not change.

## Storage quantity saturation and null safety — 2026-12-20

P2.221 adds a fail-first verified-storage regression containing null, negative,
maximum, and additional positive matching stacks. Unchanged production failed
1/5 with a null-entry `NullPointerException`. `StorageSnapshot.quantityOf` now
ignores null/nonpositive entries, accumulates positive matching quantities in
`long`, and clamps at `Integer.MAX_VALUE`; verified-capability and observed-
contents gates are unchanged.

The necessary correction adds **32 exact `o200k_base` tokens**, 162 raw and
stripped characters, and four lines. Production is now **199,168 exact
tokens**, 1,040,138 raw characters, 966,753 stripped characters, and 27,973
lines across 71 files. All 71 production and 232 test sources compile freshly
under Java 11 against RuneLite 1.13.10; the focused storage/UIM/evidence
boundary passes 74/74; the complete 216-class corpus passes 1,246/1,246; and
Python passes 28/28. No storage capability or usability boundary broadened.

## Death-storage presence allocation removal — 2026-12-20

P2.222 proves repository-wide that `StorageSnapshot.getDeathStorageItems()`
has one production caller and that caller only checks emptiness. The allocating
four-list aggregate is replaced with a boolean query over observed generic,
Hespori, Zulrah, and Volcanic Mine retrieval contents. A direct test includes
all four without capability entries and excludes deathpile and Rune Pouch
contents, preserving observed-content rather than capability semantics.

Production falls **20 exact `o200k_base` tokens**, 360 raw characters, 120
stripped characters, and eight lines. It is now **199,148 exact tokens**,
1,039,778 raw characters, 966,633 stripped characters, and 27,965 lines across
71 files. The focused boundary passes 36/36; a fresh Java 11 compile of 71
production and 232 test sources passes the complete 216-class, 1,247/1,247
corpus; and Python passes 28/28. The result removes an allocation without
broadening storage availability or item usability.

## Nested snapshot defensive-copy audit — 2026-12-20

P2.223 adds direct constructor-level coverage for the nested-map and
nested-list copy policies used by `DiarySnapshot` and `StorageSnapshot`.
Source outer and inner mutations cannot alter either snapshot; both returned
levels are unmodifiable; null inner collections become immutable empty
collections; and null outer collections become empty. Existing production
passes unchanged.

A generic `Function`-based copier measures 169 exact snippet tokens plus a
six-token import versus 172 for the two explicit helpers. It would therefore
grow the measured seam by about three tokens and add callback indirection, so
it is rejected. Production remains **199,148 exact tokens**, 1,039,778 raw
characters, 966,633 stripped characters, and 27,965 lines across 71 files.
Fresh compilation covers 71 production and 233 test sources; the focused
snapshot/storage/diary boundary passes 23/23 and Python passes 28/28.

## StrategyServices one-caller responsibility census — 2026-12-20

P2.224 combines Ctags end ranges, repository-wide invocation counts, and exact
tokenization to identify 27 uniquely named private methods with exactly one
direct caller in the 17,024-token `StrategyServices.java`. The largest bodies
are `questValue` (391 tokens), `blockedFamilies` (348), `skillPath` (325),
`sessionValue` (292), `strategyModeValue` (290), `currentStep` (285), and
`questRewardValue` (273).

They are substantive quest/restricted-build valuation, UIM pressure, recursive
path, typed ranking, and persisted plan-step policies rather than forwarding
wrappers. Inlining retains their bodies, saves only signature/call syntax below
the 150-token gate, and removes useful safety boundaries. Production therefore
remains **199,148 exact tokens**, 1,039,778 raw characters, 966,633 stripped
characters, and 27,965 lines across 71 files. The focused affected boundary
passes 38/38 and Python passes 28/28.

## PlanningEngines one-caller responsibility census — 2026-12-20

P2.225 applies the bounded Ctags/token/call census to the current 23,200-token
`PlanningEngines.java` and finds 30 uniquely named private one-caller methods.
Inspection stops at the two largest coherent clusters: skill-specific evidence
(`magic` 503 tokens, `fishing` 443, `hunter` 232, `agility` 86) and quest-item
preparation/evidence (`itemPreparation` 499, `dependencyResolution` 70,
`hasImportedItemEvidence` 50).

Both clusters contain substantive fail-closed policy rather than forwarding:
spellbook/rune/equipment, quest/transport/tool, Main/Iron/UIM acquisition,
dependency confidence, imported evidence, and multi-input guidance. Inlining
retains these bodies, saves far less than the 200-token gate, and obscures
evidence ownership. Production remains **199,148 exact tokens**, 1,039,778 raw
characters, 966,633 stripped characters, and 27,965 lines across 71 files. The
focused affected boundary passes 75/75 and Python passes 28/28.

## CandidateProviders one-caller responsibility census — 2026-12-20

P2.226 completes the final top-three one-caller census on the current
16,572-token `CandidateProviders.java`. It finds 33 uniquely named private
one-caller methods and inspects only the two largest coherent clusters:
progression-upgrade rules (`buildCandidate` 536 tokens; `bowfa` 522;
`anglerOutfit` 393; `abyssalWhip` 386; `barrowsGloves` 357; `fighterTorso`
318) and Construction plank detours (`plankDetours` 593;
`constructionRelevant` 106).

These methods own distinct access, build, item/UIM retrieval, economy,
Hardcore, goal-value, skill, session, and risk rules. Inlining or table-driving
retains nearly all policy, weakens reviewability, and cannot demonstrate the
200-token gate. Production remains **199,148 exact tokens**, 1,039,778 raw
characters, 966,633 stripped characters, and 27,965 lines across 71 files. The
focused affected boundary passes 44/44 and Python passes 28/28. This repeated
largest-file census series is closed rather than extended to smaller files.

## UIM recurring-pressure account-cache bound — 2026-12-20

P7.2 reproduces an unbounded singleton account-history map in
`UimRecurringPressureService`: after two layouts for the oldest stable account
and visits to 17 other stable identities, unchanged production still returns
two layouts for the oldest account. The fail-first suite fails 1/4 exactly on
that retained history.

Production now uses a 16-account access-ordered `LinkedHashMap` while retaining
the existing eight-layout-per-account cap. Adding a seventeenth account evicts
the least-recent history; eviction forgets advisory evidence and cannot merge
identities or manufacture pressure. The correction adds **58 exact
`o200k_base` tokens**, 225 raw/stripped characters, and four lines. Production
is **199,206 exact tokens**, 1,040,003 raw characters, 966,858 stripped
characters, and 27,969 lines across 71 files. Fresh 71/233-source compilation,
the focused 29/29 boundary, complete 1,250/1,250 corpus, and Python 28/28 pass.

## Non-UIM recurring-pressure hot-path gate — 2026-12-21

P7.3 traces the infrastructure provider into the UIM recurring-pressure
singleton. With an observed POH, every P2P account entered the synchronized
observer. Its internal mode guard prevented non-UIM catalog scans, but only
after the call began and an empty family list and assessment path were reached.
A package-local counting regression across Main, Ironman, Hardcore Ironman,
and Group Ironman fails **1/6** against the unchanged provider because it
observes four calls instead of zero.

The provider now invokes recurring-pressure observation only for effective UIM
contexts; its existing null-safe scoring path preserves the exact non-UIM
result. The retained gate adds **13 exact `o200k_base` tokens**, 69 raw/stripped
characters, and one line. Production is **199,219 exact tokens**, 1,040,072 raw
characters, 966,927 stripped characters, and 27,970 lines across 71 files:
781 below the internal ceiling. Fresh 71/233-source compilation, the focused
49/49 boundary, complete 1,251/1,251 corpus, and Python 28/28 pass. This proves
call elimination at the source boundary; live-client latency and allocation
profiling remain separately owner-gated.

## UIM pressure catalog ownership consolidation — 2026-12-21

P7.4 finds that the injected recurring-pressure singleton privately constructs
second instances of three catalogs already marked as Guice `@Singleton`s:
activity strategy, method strategy (which itself owns an execution-profile
catalog), and training methods. A fail-first constructor contract fails **1/4**
with `NoSuchMethodException` because unchanged production exposes no injected
catalog ownership.

The service now receives the graph-owned activity, method, and training
catalogs through one public `@Inject` constructor. Guice identity assertions
prove its retained activity and method fields are the injector's exact
singleton objects; the derived immutable skilling list references objects from
the injected training catalog. Removing the infrastructure provider's manual
service-construction helper offsets nearly all constructor growth. The retained
change adds **7 exact `o200k_base` tokens**, 20 raw/stripped characters, and one
line. Production is **199,226 exact tokens**, 1,040,092 raw characters, 966,947
stripped characters, and 27,971 lines across 71 files: 774 below the internal
ceiling. Fresh 71/233-source compilation, the focused 68/68 boundary, complete
1,251/1,251 corpus, and Python 28/28 pass. This proves production ownership and
identity, not a live startup-time or heap delta.

## Variable observed-item renderer consolidation — 2026-12-20

P2.216 remeasures `GuidanceServices.java` after P4.24 and prototypes only its
coherent variable-method observation/rendering seams. Keeping a compatibility
wrapper while merging the ordinary and source-aware loops saves 73 exact
tokens, below the 100-token retention gate. Moving the four template renders
into `Profile` grows production by 14 tokens. Both prototypes are rejected.
The retained version calls one private source-mode-aware loop directly from all
four sites, preserving ordinary aggregation and Construction's bank-separated
retrieval sentence while removing the duplicate loop and formatter.

Exact production falls from **199,239 to 199,137 `o200k_base` tokens**
(**−102**). Raw Java falls from 1,040,312 to 1,039,845 characters, stripped
input from 967,077 to 966,610, and lines from 27,979 to 27,966 across 71 files.
All 71 production and 232 test sources compile freshly under Java 11 against
RuneLite 1.13.10; the focused provenance/guidance boundary passes 72/72, the
complete 216-class corpus passes **1,244/1,244**, and Python passes 28/28. No
logic moved into resources, player text changed, or evidence/account policy was
weakened.

## Construction bank-source and UIM retrieval boundary — 2026-12-20

P4.24 reproduces one missing player action in the early Construction route:
verified Main bank-only supplies satisfied typed requirements, but variable
guidance rendered the aggregated phrase `Observed:` instead of telling the
player to retrieve them. The retained shared renderer path is catalog-opted and
source-aware. It reports conventional-bank quantities as `Withdraw observed
bank stock`, preserves P4.23's carried wording, makes no stock claim for an
unknown bank, and cannot read a conventional-bank payload as usable UIM
evidence. The UIM fixture keeps all four resource checks `CHECK_NEEDED`.

The owning pre-fix regression failed 1/18 at the missing Main retrieval action.
After correction it passes 18/18; the focused provenance/evidence/guidance/
actionability boundary passes 72/72, all 71 production and 232 test sources
compile freshly under Java 11 against RuneLite 1.13.10, the complete 216-class
corpus passes **1,244/1,244**, and Python passes 28/28. Exact production input
rises from **198,973 to 199,239 `o200k_base` tokens** (**+266**). Raw Java rises
from 1,039,004 to 1,040,312 characters, stripped input from 965,857 to 967,077,
and lines from 27,949 to 27,979 across 71 files. This necessary correctness
delta leaves 761 tokens below the internal ceiling; no executable logic is
hidden in resources and no account-mode or evidence safety is weakened.

## Early Construction resource/actionability boundary — 2026-12-20

P4.23 adds a test-only real-provider/final-queue regression without changing
production. With POH/parlour access verified and resources observed empty,
`construction_crude_chairs` remains a useful actionable `CHECK_NEEDED` lead:
all four missing resource checks stay non-verified, while guidance gives the
known two-plank, at-least-two-nail, extra-nails, hammer, saw, chair-space, and
level-33 preparation/execution details without claiming observed ownership or
fabricating deterministic nail consumption. The matched carried fixture makes
all checks and the recommendation `VERIFIED`, reports the exact observed stock,
and retains the same staged target. This is the repository's documented
ordinary-preparation exception, not a blocked-action leak.

All 71 production and 232 test sources compile freshly under Java 11 against
RuneLite 1.13.10. The focused boundary passes 67/67, the complete 216-class
corpus passes **1,243/1,243**, and Python passes 28/28. Production remains
**198,973 `o200k_base` tokens**, 1,039,004 raw characters, 965,857 stripped
characters, and 27,949 lines across 71 files. This test/documentation-only
slice adds no Plugin Hub production review input.

## CHECK_NEEDED Combat-only enforcement boundary — 2026-12-20

P3.18 strengthens the existing Combat-only real-provider regression without
changing production. The matched control's mostly level-1 noncombat stats plus
level-2 Cooking produce `COMBAT_ONLY` / `CHECK_NEEDED`, so effective build stays
`STANDARD`; its real Max queue retains an actionable, safe, specific Firemaking
card and makes no visible Combat-only claim. The all-level-1 counterpart is
verified `COMBAT_ONLY` and retains only Attack, Defence, and Strength. This pins
both confidence outcomes without duplicating fixture code.

All 71 production and 232 test sources compile freshly under Java 11 against
RuneLite 1.13.10. The focused boundary passes 67/67, the complete 216-class
corpus passes **1,242/1,242**, and Python passes 28/28. Production remains
**198,973 `o200k_base` tokens**, 1,039,004 raw characters, 965,857 stripped
characters, and 27,949 lines across 71 files. This test/documentation-only
slice adds no Plugin Hub production review input.

## CHECK_NEEDED Range-tank enforcement boundary — 2026-12-20

P3.17 adds a test-only policy and real-provider regression without changing
production. A stat profile matching the existing Range-tank heuristic produces
a `RANGE_TANK` / `CHECK_NEEDED` suggestion but remains effective `STANDARD`.
Its real Max queue contains Attack, Defence, and Strength, led by actionable
Attack. The retained assertions also prove Defence remains uncapped, a melee
gear entry remains allowed, final safety holds, and visible copy does not claim
the unconfirmed build identity.

All 71 production and 232 test sources compile freshly under Java 11 against
RuneLite 1.13.10. The focused boundary passes 67/67, the complete 216-class
corpus passes **1,242/1,242**, and Python passes 28/28. Production remains
**198,973 `o200k_base` tokens**, 1,039,004 raw characters, 965,857 stripped
characters, and 27,949 lines across 71 files. This test/documentation-only
slice adds no Plugin Hub production review input.

## F2P-skiller real-provider golden — 2026-12-20

P3.16 adds a test-only matched final-queue regression without changing
production. A level-3 F2P account with combat-progression skills at 1,
Hitpoints at 10, and noncombat skills at 30 is verified `F2P_SKILLER`;
changing only Attack to 2 yields the effective `STANDARD` control. A temporary
diagnostic derived the queues first: the Main exposes Attack, Defence, and
Strength, while the skiller exposes one actionable F2P-safe Cook's Assistant
preparation card. The retained assertions cover final safety, actionability,
access, irreversible effects, affected skills, methods, and prohibited combat-
skill references in compact/details copy.

All 71 production and 232 test sources compile freshly under Java 11 against
RuneLite 1.13.10. The focused boundary passes 66/66, the complete 216-class
corpus passes **1,241/1,241**, and Python passes 28/28. Production remains
**198,973 `o200k_base` tokens**, 1,039,004 raw characters, 965,857 stripped
characters, and 27,949 lines across 71 files. This test/documentation-only
slice adds no Plugin Hub production review input.

## Combat-only real-provider golden — 2026-12-20

P3.15 adds a test-only matched final-queue regression without changing
production. A P2P account with level-50 combat skills and every noncombat skill
at 1 is verified `COMBAT_ONLY`; changing only Cooking to 2 yields the effective
`STANDARD` control. A temporary diagnostic derived the queues first: the Main
retains Attack, Defence, and Firemaking, while Combat-only retains only Attack,
Defence, and Strength. Attack leads and passes actionability plus final safety.
Every restricted candidate affects an allowed combat skill, carries no
disallowed method or potentially irreversible effect, and compact/details copy
names no prohibited noncombat skill.

All 71 production and 232 test sources compile freshly under Java 11 against
RuneLite 1.13.10. The focused boundary passes 65/65, the complete 216-class
corpus passes **1,240/1,240**, and Python passes 28/28. Production remains
**198,973 `o200k_base` tokens**, 1,039,004 raw characters, 965,857 stripped
characters, and 27,949 lines across 71 files. The stale-class compile attempts
and an initial zero-class launcher caused by shell expansion are excluded from
product evidence.

## F2P giants final-queue evidence — 2026-12-14

P4.4 traced all three level-70 F2P giants variants through selection, combat
guidance, actionability, and the final queue. The coverage diagnostic's empty
action/location fields are caused by an intentionally observed-empty equipment
surface, not missing route knowledge. With no observed weapon, the raw method
is retained only for diagnostics and cannot enter either player queue tier;
with one observed bronze scimitar, the identical method produces concrete
guidance, passes actionability, and becomes the matching Attack, Strength, or
Defence final recommendation.

No product or test source changed. The focused five-suite boundary passes
27/27, the fresh exact input remains **199,817 `o200k_base` tokens**, and the
P0.7 1,204/1,204 complete-corpus result remains the current unchanged-production
baseline. No logic was relocated or weakened to affect review size.

## F2P Magic final-queue evidence — 2026-12-14

P4.5 traced Wind Strike and Curse from descriptive guidance through live
spellbook, rune, and equipment evidence. Observed-empty profiles retain useful
internal route text, but an unknown standard spellbook remains a hard
requirement and prevents either candidate from entering the player queue. With
the standard spellbook observed, exact minimum runes present, and the six-piece
Curse splashing setup equipped, every check verifies and the same methods become
the final Magic recommendation.

No product or test source changed. The focused six-suite boundary passes 47/47,
the fresh exact input remains **199,817 `o200k_base` tokens**, and the P0.7
1,204/1,204 complete-corpus result remains the current unchanged-production
baseline. No logic was relocated or weakened to affect review size.

## High Alchemy fail-closed target boundary — 2026-12-14

P4.6 confirmed that the reviewed High Alchemy recipe models nature/fire runes
and equipped fire-source substitution without pretending to identify an item
that is safe or economically sensible to consume. The production catalog has
no typed safe-target/value provider, so `Safe alch item list` remains a hard
unknown in observed-empty, rune-supplied, staff-supplied, and arbitrary-item
states. High Alchemy cannot enter the player queue; another executable Magic
preparation may lead when its own evidence permits it.

No product or test source changed. The focused eight-suite boundary passes
83/83, the fresh exact input remains **199,817 `o200k_base` tokens**, and the
P0.7 1,204/1,204 complete-corpus result remains the current unchanged-production
baseline. No speculative item list, volatile price rule, or hidden data logic
was introduced to manufacture coverage.

## F2P Ranged loadout evidence boundary — 2026-12-14

P4.7 traced `ranged_f2p_bows` through observed weapon/ammunition matching,
combat guidance, actionability, and the final queue. Observed-empty, bow-only,
ammunition-only, and bow-plus-mismatched-bolts states produce no executable
guidance and cannot lead. An observed Shortbow plus Bronze arrows produces
concrete supplies guidance and becomes the final Ranged recommendation. The
ordinary bow family therefore neither leaks incomplete loadouts nor discards
the minimum compatible observed setup.

No product or test source changed. The focused five-suite boundary passes
29/29, the fresh exact input remains **199,817 `o200k_base` tokens**, and the
P0.7 1,204/1,204 complete-corpus result remains the current unchanged-production
baseline. No logic was relocated or weakened to affect review size.

## Charged Ranged identity boundary — 2026-12-14

P4.8 traced four charge-bearing weapon states through observation, combat
guidance, actionability, and the final queue. The explicitly charged Bow of
faerdhinen `(c)` identity produces concrete self-ammunition guidance and can
lead. The uncharged Bowfa, Venator bow even with arrows, and Toxic blowpipe do
not expose their usable internal charge state and therefore fail closed before
the player queue.

No product or test source changed. The focused five-suite boundary passes
23/23, the fresh exact input remains **199,817 `o200k_base` tokens**, and the
P0.7 1,204/1,204 complete-corpus result remains the current unchanged-production
baseline. No guessed charge rule or hidden executable logic was introduced.

## Ordinary Prayer bone ownership boundary — 2026-12-14

P4.9 traced the reviewed normal-bone burial route across known-empty Main,
carried Main, observed-bank Main, bank-only UIM, and carried UIM states. Only
usable observed stock produces concrete burial guidance and reaches the final
Prayer recommendation. UIM conventional-bank stock remains excluded, while
carried UIM bones remain executable without bank wording.

No product or test source changed. The focused six-suite boundary passes
26/26, the fresh exact input remains **199,817 `o200k_base` tokens**, and the
P0.7 1,204/1,204 complete-corpus result remains the current unchanged-production
baseline. The observed-bank route conservatively uses its one-action working
batch despite four observed bones; P4.10 will audit that shared batch-size seam
before any production change.

## Exact observed-stock reviewed batches — 2026-12-15

P4.10 replaces the one-action fallback for fully observed bank-supplied recipes
with an exact stock- and capacity-bounded batch. The shared selector counts only
the resource containers that preparation is permitted to use, requires the
complete enabled container boundary, caps at the reviewed recipe maximum, and
reduces the batch until the complete live inventory can hold it. Four observed
bank bones become one four-action batch; 25 protected inventory slots clamp ten
bank bones to three. Fully observed bank plus Group Storage still merges once,
while unknown bank, stale enabled Group Storage, UIM bank, and unknown mode fail
closed. Reusable tools remain single-counted.

The retained regression failed first 1/7 (`expected 4 but was 1`). The expanded
reviewed-recipe/storage boundary passes 67/67, and the final fresh Java 11
`clean test` passes **1,205/1,205** across 214 classes; Python passes 25/25.
Exact production input grows from 199,817 to **199,963 `o200k_base` tokens**
(+146), raw Java to 1,043,739 characters, stripped input to 970,669 characters,
and lines to 28,106. This correctness/quality growth remains 37 below the owner
ceiling but makes a size-reducing next milestone mandatory before discretionary
expansion. The packaged JAR was not remeasured because the post-test environment
could no longer write Gradle's wrapper lock/native state; no stale artifact is
reported as current evidence.

## Shared saturating ownership traversal — 2026-12-15

P2.186 consolidates the six `ItemIndex` usable/restricted quantity queries
behind one private saturating source traversal. Integer IDs, names, and item
classes retain separate matching rules; `usableItems()` and `restrictedItems()`
continue to own account mode, observed storage, Group Storage opt-in, verified
storage, and UIM retrieval boundaries. Removing duplicated public guards is
behavior-preserving because those source selectors already return an empty
source set for null data, non-UIM restricted queries, or absent storage.

The pre-edit recipe/storage boundary passed 67/67. The retained Java 11 overlay
passes the expanded item/resource/recipe boundary 94/94, the complete direct
214-class corpus **1,205/1,205**, and Python 25/25. Exact input falls from
199,963 to **199,804 `o200k_base` tokens** (-159); raw Java falls to 1,043,059
characters, stripped input to 969,989, and lines to 28,089. No logic moved to
resources and no matching, observation, account-mode, or saturation rule was
weakened. Gradle/JAR evidence was not refreshed because the external Gradle
user-home is read-only; no old artifact is presented as current.

## Current-code ItemIndex predicate-scanner gate — 2026-12-16

P2.187 remeasured the earlier P2.52 generic predicate-scanner idea after
P2.186 had already centralized saturating source traversal. A complete compiling
prototype preserved usable versus UIM-restricted collectors, exact ID and
normalized-name matching, typed-class exclusions, noted-item rejection,
non-negative quantities, saturation, and the direct equipment/inventory scans.
It measured **199,685 exact tokens**, only 119 below the retained 199,804 input,
and introduced predicate callbacks into ownership evidence. It therefore failed
the required 304-token retention gate and was fully reversed.

The restored source reproduces exactly **199,804 `o200k_base` tokens**,
1,043,059 raw characters, 969,989 stripped characters, and 28,089 lines. The
same item/resource/UIM/Group Storage/reviewed-recipe boundary passes 94/94 after
fresh Java 11 overlay compilation, and Python passes 25/25. The unchanged P2.186
complete-corpus result remains 1,205/1,205. No candidate code, callback scanner,
resource relocation, or weakened evidence rule is retained.

## Reviewed-versus-legacy selector boundary — 2026-12-16

P2.188 remeasures `TrainingMethodSelector` after reviewed recipe and exact-batch
work. Every reviewed method produces `MethodReadiness` and bypasses the legacy
`RequirementEvidenceEngine`; an unreviewed Firemaking route still calls that
fallback exactly once. The reviewed lookup/banking-profile seam is 80 exact
tokens, empty-recipe substitution 28, and legacy evidence branch 58. Their
166-token zero-replacement upper bound is below the 304-token gate and includes
required behavior that cannot actually be deleted together.

The 375-token per-recipe scoring loop and 148-token final ranking serve both
reviewed and legacy candidates and preserve recipe identity, actionability,
economics, strategy/session fit, and comparison explanations. They are not a
second readiness engine. No production/test edit is retained. The corrected
unique selector/readiness/account-safety boundary passes 92/92, Python passes
25/25, and exact production input remains **199,804 `o200k_base` tokens**.

## Current production clone census — 2026-12-16

P2.189 scans all 71 production files and 161,576 comment-stripped Java lexical
tokens with exact 50/30/20-token windows, then runs an intentionally
over-reporting identifier/literal-normalized 80/60/40-token pass. Overlapping
occurrences are rejected and reported savings are conservative zero-replacement
upper bounds, not proof of interchangeable behavior.

The largest exact executable-shaped family is the candidate-provider
signature/local-result/initial-context prefix at 330 tokens across eleven
providers. Required interface signatures and divergent clue, account,
membership, collection-log, diary, PvM, quest, and resource guards account for
nearly all of that span; a shared null-data predicate cannot reach the 304-token
net gate. Normalization is dominated by authoritative diary varbit matrices.
After excluding those and player-text getter artifacts, typed synchronized
`ObservedStateStore` accessors reach only a 304-token zero-replacement bound,
before any typed slot/map and caller cost. No coherent clone qualifies.

No production/test source changes. The provider/state/assembler/account-mode/
quest/PvM/ranking/final-safety boundary passes 154/154, Python passes 25/25,
and exact input remains **199,804 `o200k_base` tokens**. No identities, typed
state, provider evidence gates, or executable policy were generalized to alter
the review measurement.

## Current production reachability census — 2026-12-16

P2.190 inventories current top-level types, explicit constructors, and
non-private methods, then treats zero lexical production references only as
candidates. RuneLite callbacks and lifecycle/config providers, Guice/Lombok
construction, interface/override contracts, reflection/serialization shapes,
static owners, and documented package contracts were retained. No top-level
type was unreferenced.

The largest genuine zero-call family was the sidebar milestone banner. Its
fields, builder, timer, layout slot, and `showMilestoneCompletion` entry point
had no caller; the live plugin already routes detected completions through
`milestoneRewardOverlay.show(completion)`. Removing only that duplicate UI
family reduces exact input by 347 tokens to **199,457 `o200k_base` tokens**.
Raw Java is 1,041,273 characters, stripped input is 968,203 characters, and
production is 28,041 lines across 71 files. The focused milestone/overlay/UI
boundary passes 41/41, the fresh complete corpus passes 1,205/1,205, and Python
passes 25/25. The internal ceiling margin is now 543 tokens; the preferred
180,000 target remains unmet.

P8.2 adds one fresh-account real-provider golden matrix entirely under test
source. Exact production input therefore remains **199,457 `o200k_base`
tokens**, with the same 1,041,273 raw characters, 968,203 stripped characters,
28,041 lines, and 543-token ceiling margin. The focused ranking/safety boundary
passes 46/46, the fresh complete corpus passes 1,206/1,206, and Python passes
25/25. No runtime behavior or review input was added merely to increase scenario
coverage.

P3.6 then audits the fresh level-5 Main/Iron Tree Gnome Village card without a
production or test edit. Its compact and detailed presentations already retain
the reviewed six-log action and the separate legal-setup check for the
safespottable Khazard warlord, while correctly avoiding a fabricated combat-
level requirement. The focused quest/presentation/safety boundary passes
193/193 and Python passes 25/25. Exact production input remains **199,457
`o200k_base` tokens**; no caveat was duplicated merely to change the review
measurement.

P4.7 reproduces and corrects an ordinary F2P bow compatibility leak. A standard
Shortbow plus Steel arrows previously produced guidance and entered the final
queue even though the reviewed weapon tier supports arrows only through iron.
The shared guidance now constrains Shortbow, Oak shortbow, and Willow shortbow
to their reviewed iron, steel, and mithril maxima respectively. The retained
component/final-queue test failed 2/12 before the correction and passes 12/12
after it; the fresh complete corpus passes 1,207/1,207 and Python passes 25/25.
Necessary correctness growth raises exact input by 126 tokens to **199,583
`o200k_base` tokens**. Raw Java is 1,041,803 characters, stripped input is
968,733 characters, and production is 28,052 lines across 71 files. No policy
was moved to resources or hidden from review.

P4.8 reproduces the equivalent ordinary-crossbow leak through a P2P final
queue. Rune crossbow plus Dragon bolts previously passed guidance and
actionability even though the reviewed weapon table caps Rune crossbow at
runite bolts. The existing shared branch now removes only that incompatible
top tier; Dragon and Dragon hunter crossbows retain Dragon-bolt support, and
Dorgeshuun/Bone crossbow remains Bone-bolt-only. The retained boundary failed
2/13 before the correction and passes 13/13 after it; the fresh complete corpus
passes 1,208/1,208 and Python passes 25/25. Necessary correctness growth raises
exact input by 47 tokens to **199,630 `o200k_base` tokens**. Raw Java is
1,042,022 characters, stripped input is 968,952 characters, and production is
28,055 lines across 71 files.

P4.9 reproduces the remaining Magic-shortbow tier leak. Normal and imbued Magic
shortbows previously accepted Dragon arrows; the reviewed table caps both at
Amethyst arrows, which the live catalog already represents. Shared guidance now
selects Amethyst through Bronze for those identities and rejects Dragon arrows.
The retained boundary failed 2/14 before the correction and passes 14/14 after
it; the fresh complete corpus passes 1,209/1,209 and Python passes 25/25.
Necessary correctness growth raises exact input by 45 tokens to **199,675
`o200k_base` tokens**. Raw Java is 1,042,237 characters, stripped input is
969,167 characters, and production is 28,058 lines across 71 files. Bone
shortbow remains explicitly outside this claim pending its rat-only target audit.

P4.11 closes that target boundary rather than treating it as another ammo list.
Bone shortbow plus Amethyst arrows previously produced crab guidance and entered
the final queue, although the weapon cannot attack non-rat monsters. Because the
current path has no rat-target method, Bone shortbow now fails closed before
guidance. The retained boundary failed 2/16 before correction and passes 16/16
after it; the fresh complete corpus passes 1,211/1,211 and Python passes 25/25.
Necessary correctness growth raises exact input by 11 tokens to **199,686
`o200k_base` tokens**. Raw Java is 1,042,287 characters, stripped input is
969,217 characters, and production is 28,059 lines across 71 files.

P2.191 finds no declaration-only method in `GuidanceServices.java`, then
consolidates one exact responsibility family. Three identical first-observed
item selectors now use the existing file-local deterministic utility. The first
prototype saved only 84 exact tokens, so the retained form also removes three
copies of the same ranged-ammunition null/render sentence while leaving the
dedicated compatibility branches explicit. The affected boundary passes 42/42,
the fresh complete corpus passes 1,211/1,211, and Python passes 25/25. Exact
input falls 122 tokens to **199,564 `o200k_base` tokens**; raw and stripped Java
fall 495 characters to 1,041,792 and 968,722, and source falls 16 lines to
28,043 across 71 files. No tier policy moved to resources or opaque indices.

P2.192 measures the remaining guidance parsing similarity without retaining a
change. The two location parsers can share caller-visible fallback behavior,
and `routeAction` overlaps the colon-action parser, but the adaptive and
universal execution methods own different variable-output, selected-action,
Runecraft, and fallback contracts. A shared parsing prototype passed 35/35 but
reduced exact input by only 81 tokens, below the 100-token gate. It was removed;
retained production remains **199,564 `o200k_base` tokens**, 1,041,792 raw
characters, 968,722 stripped characters, and 28,043 lines across 71 files.

P2.193 audits `Presentation.java` and `Overlays.java` from live plugin roots.
Overlay lifecycle, rendering, state, wrapping, and accessibility seams remain
reachable. The public `detailedText` → `detailedHtml` family, however, had no
production caller; the live Details overlay consumes typed `detailsSections`
directly. Exact compatibility formatting moved to `TestFixtures`, and all test
sources were recompiled to prevent stale bytecode from masking the removal.
The focused boundary passes 56/56, the fresh complete corpus passes
1,211/1,211, and Python passes 25/25. Exact input falls 134 tokens to **199,430
`o200k_base` tokens**; raw and stripped Java fall 702 characters to 1,041,090
and 968,020, and production falls 19 lines to 28,024 across 71 files. No live
player-facing renderer or policy moved into resources.

P2.194 extends reachability analysis package-wide and excludes framework,
injection, serialization, persistence, accessibility, and documented contract
seams. The `ItemRule.allOf` / `anyOf` / `composite` family has no production
caller and only four test call sites. Exact composite construction moved to
`TestFixtures`; individual runtime item rules and all evaluator semantics remain
unchanged. Fresh Java 11 compilation succeeds for all production and test
sources, the focused four-suite boundary passes 37/37, the complete corpus passes
1,211/1,211, and Python passes 25/25. Exact input falls 114 tokens to **199,316
`o200k_base` tokens**; raw and stripped Java fall 521 characters to 1,040,569
and 967,499, and production falls 20 lines to 28,004 across 71 files. No logic
was hidden in resources or minified.

P2.195 performs signature-aware screening after name-level counts obscured
overloads and common method names. The string-shortfall overload was flagged
for deeper tracing; P2.196 subsequently confirms its live planner caller and
retains it. The material P2.195 family is the zero-production-caller `DependencyRequirement` factory
set and normalizer: only resource and gear construction were used by one test
suite, while quest and skill factories were wholly unreachable. Exact test
construction moved to `TestFixtures`; the package-private DTO remains
reflection-deserializable. Fresh all-source Java 11 compilation succeeds, the
resolver/catalog/deserialization boundary passes 35/35, the complete corpus
passes 1,211/1,211, and Python passes 25/25. Exact input falls 224 tokens to
**199,092 `o200k_base` tokens**; raw and stripped Java fall 1,033 characters to
1,039,536 and 966,466, and production falls 32 lines to 27,972 across 71 files.
No runtime planning or safety policy moved into test support or resources.

P2.196 rejects the proposed resource-planning overload seam after authoritative
caller tracing. `AccountResourcePlanner` uses the string-shortfall overload at
runtime to canonicalize an item name through the dependency catalog before
recursive expansion, so its measured 80-token removal is invalid. The remaining
default-P2P source-suggestion overload is test-only but saves only 40 exact
tokens, below the 100-token gate. No production or test source changed. The
focused acquisition/source boundary passes 29/29 and Python passes 25/25; the
fresh P2.195 all-source compile and 1,211/1,211 complete corpus remain the
applicable unchanged-source gate. Exact input remains **199,092
`o200k_base` tokens**, with the current raw, stripped, and line counts above.

P4.12 adds a test-only account-resource safety regression after tracing the UIM
just-in-time boolean into the source catalog's wilderness parameter. A
permissive direct query proves the optional Wilderness Dragon-bones route is
present, while final Main, Iron, UIM, and Hardcore supply guidance all select
the preceding general safe route and do not render the risk-acceptance route.
No current player-facing leak reproduces, so production remains unchanged. The
focused boundary passes 42/42, the complete corpus including the new regression
passes 1,212/1,212, and Python passes 25/25. Exact review input remains
**199,092 `o200k_base` tokens** with the current secondary metrics above.

P2.197 audits the three live resource-route consumers. A shared
`StrategyContext` catalog overload prototype saved only 78 exact tokens and was
rejected. The retained simpler boundary removes one redundant inherited `all()`
override, the test-only implicit-P2P suggestions overload, and a one-use quest
route wrapper; tests now state P2P membership explicitly. Multi-input
deduplication and dependency fallback/multi-route text remain with their
distinct owners. Fresh all-source Java 11 compilation succeeds, the focused
boundary passes 67/67, the complete corpus passes 1,212/1,212, and Python passes
25/25. Exact input falls 110 tokens to **198,982 `o200k_base` tokens**; raw and
stripped Java fall 524 characters to 1,039,012 and 965,942, and production falls
15 lines to 27,957 across 71 files.

P2.198 corrects the initial catalog-hierarchy assumption and retains no change.
Only two `CatalogStore` subclasses directly duplicate inherited `all()`;
Ability, Gear, and PvM activity instead extend `IndexedCatalog`, which has no
generic accessor. A complete prototype added immutable `all()` and `size()` to
`IndexedCatalog`, removed three identical indexed list accessors, three size
accessors, and the two direct `CatalogStore` overrides, while excluding the
Infrastructure defensive copy and Slayer strategy collection view. It saved
only 90 exact tokens, below the 100-token gate, and was fully rejected. The
focused catalog boundary passes 37/37 and Python passes 25/25; P2.197's fresh
1,212/1,212 complete corpus remains applicable because code is unchanged.
Exact review input remains **198,982 `o200k_base` tokens**.

P2.199 inventories every `IndexedCatalog` lookup wrapper and retains no change.
Identity, slug, word, locale-root lowercase, projection, validation/fallback,
and semantic matching are not interchangeable contracts. The single stateless
prototype added a normalizer-taking base lookup and routed the five slug/word
call sites through it; exact input grew by 36 tokens and stripped input grew by
153 characters. Storing the constructor normalizer would add per-instance
state, while `Names.lower` would change the PvM evidence trim behavior. The
prototype was fully rejected. The focused catalog/consumer boundary passes
44/44 and Python passes 25/25; P2.197's fresh 1,212/1,212 complete corpus remains
applicable because production and tests are unchanged. Exact review input
remains **198,982 `o200k_base` tokens**.

P2.200 performs a signature-aware census of private methods in the two largest
production files and retains no change. Only three methods are both literal
one-expression implementations and single-caller: birdhouse-seed quantity,
UIM identity, and the nested dependency-ownership quantity predicate. Their
complete inlining prototype saves only 61 exact tokens / 272 characters and
makes two safety/readiness expressions less readable. Other one-caller methods
own null/default policy, recursive selection, identity, opportunity-cost, or
named safety decisions rather than mere delegation. The focused affected
boundary passes 55/55 and Python passes 25/25; P2.197's fresh 1,212/1,212 corpus
remains applicable because production and tests are unchanged. Exact review
input remains **198,982 `o200k_base` tokens**.

P4.13 fixes an account-safety defect exposed by a fail-first test-local source
catalog. Before the fix, UIM just-in-time planning passed its unrelated boolean
as `allowWilderness=true`; a Wilderness-only probe route therefore reached
player guidance and failed 1/14 tests. `AccountResourcePlanner` has no typed
Wilderness preference, so its private source-route helper no longer accepts a
boolean and always fails closed to non-Wilderness routes. Other acquisition
planners retain the explicitly typed `StrategyContext.allowsWilderness()` path.
Fresh all-source Java 11 compilation succeeds, the focused boundary passes
65/65, the complete corpus passes 1,213/1,213, and Python passes 25/25. Exact
input falls 14 tokens to **198,968 `o200k_base` tokens**; raw and stripped Java
each fall 57 characters to 1,038,955 and 965,885, with 27,956 lines across 71
files.

P2.201 inventories `EvidenceCheck` construction and retains no source change.
`GuidanceServices` and `CandidateProviders` construct no checks; the target is
22 direct `PlanningEngines` calls plus five package-wide calls. Fifteen sites
use constant verified/check-needed/blocked states. The only prototype adds
three static state factories and routes all fifteen eligible calls through
them. It removes 159 stripped characters but **adds nine exact tokens**, so it
is rejected under the owner's primary tokenizer rather than optimized against
a secondary character proxy. Conditional and local factories retain distinct
access, item-observation, quest, farming, combat, and unknown-state semantics.
The focused evidence/actionability boundary passes 61/61 and Python passes
25/25; P4.13's fresh 1,213/1,213 corpus remains applicable because production
and tests are unchanged. Exact review input remains **198,968 `o200k_base`
tokens**.

P4.14 adds test-only coverage at the two remaining typed Wilderness acquisition
boundaries and retains no production change. A test-local catalog proves
`QuestRequirementResolver` passes `StrategyContext.allowsWilderness()` rather
than an account-mode or preparation boolean: false hides its only probe route
and true exposes it. The real reviewed Dragon-bones catalog then proves
`ResourceDependencyResolver` omits the optional Green-dragon Wilderness route
for an Iron account when the preference is false, may render it when true, and
still omits it for Hardcore when true. An initial 44/45 run used UIM-specific
text for an Iron assertion and is discarded as a test-assumption mismatch; the
corrected focused boundary passes 45/45. All 231 test sources compile freshly
under Java 11, the complete corpus passes 1,215/1,215, and Python passes 25/25.
Exact review input remains **198,968 `o200k_base` tokens** with 1,038,955 raw
characters, 965,885 stripped characters, and 27,956 lines across 71 files.

P2.202 keeps recommendation quality and actionability as separate gates while
removing structural checks repeated after `RecommendationQualityPolicy` has
already accepted the recommendation. Its presentability contract proves
nonnull nonblank guidance/action for every recommendation and additionally
proves a named method and nonblank location for training plans. Lead and
alternative admission continue to own confidence, typed preparation, reviewed
readiness, and hard-unresolved checks; quality continues to own generic copy,
title, supplies, location, and Rune-route coherence. The identical focused
boundary passes 54/54 before and after. Fresh Java 11 compilation covers all 71
production and 231 test sources, the complete corpus passes 1,215/1,215, and
Python passes 25/25. Exact input falls 130 tokens to **198,838 `o200k_base`
tokens**; raw and stripped Java each fall 641 characters to 1,038,314 and
965,244, with 27,938 lines across 71 files.

P2.203 measures the complete 878-token `FallbackRecommendationFactory` and
retains no source change. The shared `fallback` constructor already owns the
common immutable recommendation, guidance, verified confidence, negative score,
and harmless safety shape. The surrounding branches own distinct missing-state,
UIM bank, restricted-build skill, observed pickaxe, max-level, melee-choice,
and attack-style decisions. The only coherent construction prototype routes the
five branches sharing one generic supplies string through another helper; it
**adds 19 exact tokens and 102 stripped characters**. The duplicated
current/next-level fragments total only 50 tokens before any replacement. The
focused fallback/safety boundary passes 46/46 and Python passes 25/25;
P2.202's fresh 1,215/1,215 corpus remains applicable because production and
tests are unchanged. Exact review input remains **198,838 `o200k_base`
tokens**.

P2.204 measures all 20 repeated `StrategyContext` projections in
`SlayerRewardAdvisor` and retains no source change. Typed account-mode, intent,
and goal locals save 17 exact tokens; adding derived Iron-like and UIM flags
saves 24; also sharing the non-quick Iron extension condition reaches only
**28 exact tokens / 133 characters**. The 13 reward candidates retain distinct
skill, mode, goal, intent, score, and reviewed-reason policy, while the existing
`add` helper already centralizes live BLOCKED evidence, reward cost, the
30-point skip reserve, and result construction. The focused Slayer/safety
boundary passes 53/53 and Python passes 25/25; P2.202's fresh 1,215/1,215
corpus remains applicable because production and tests are unchanged. Exact
review input remains **198,838 `o200k_base` tokens**.

P4.15 adds three advisor-level regression tests and no production change. The
tests derive the exact reward-cost-plus-30-point-reserve threshold from typed
production values, pin Main/Iron/UIM eligibility, prove deterministic Iron
score ordering, and reject both VERIFIED and UNKNOWN ownership as purchase
claims. All 232 test sources compile under Java 11, the focused boundary passes
56/56, the complete 216-class corpus passes 1,218/1,218, and Python passes
25/25. Exact review input remains **198,838 `o200k_base` tokens** with 1,038,314
raw characters, 965,244 stripped characters, and 27,938 lines across 71 files.

P4.16 adds one test-only end-to-end UIM Task Storage boundary and no production
change. With only live BLOCKED Task Storage evidence, the real strategist and
provider emit exact `slayer:unlock:task-storage` purchase guidance, retain the
typed 500-point cost and 30-point skip reserve, pass actionability and candidate
safety, and survive the final queue without conventional-bank, Grand Exchange,
or buy-from-market wording. The identical Main `PICK_FOR_ME` snapshot returns
to the Slayer-master path instead of leaking the UIM-only condition. All 232
test sources compile under Java 11, the focused boundary passes 56/56, the
complete 216-class corpus passes 1,219/1,219, and Python passes 25/25. Exact
review input remains **198,838 `o200k_base` tokens** with 1,038,314 raw
characters, 965,244 stripped characters, and 27,938 lines across 71 files.

P4.17 adds one test-only Main quick-session Task Storage boundary and no
production change. The test derives the exact 530-point threshold from the
typed 500-point reward cost plus the 30-point skip reserve. At 530 points the
real provider, actionability policy, candidate-safety policy, and final queue
retain the VERIFIED purchase; at 529 the same quick-session state returns to
the Slayer-master path. A funded `PICK_FOR_ME` control also returns to that path,
proving the quick-session condition does not leak. All 232 test sources compile
under Java 11, the focused boundary passes 57/57, the complete 216-class corpus
passes 1,220/1,220, and Python passes 25/25. Exact review input remains
**198,838 `o200k_base` tokens** with 1,038,314 raw characters, 965,244 stripped
characters, and 27,938 lines across 71 files.

P2.205 inventories all 16 `Recommendation` construction sites in
`CandidateProviders.java` and retains no source change. Eleven sites use the
minimal seven-argument identity/title/reason/score/confidence/guidance/safety
constructor; five additionally carry distinct provider-owned strategic value.
A typed static factory would add **61 exact tokens / 308 characters** after its
import and eleven calls. An add-to-list helper for the nine applicable result
sites would add **57 exact tokens / 192 characters**. Both prototypes are
rejected because they increase review input while obscuring explicit provider
contracts. The unchanged focused provider/final-safety boundary passes 94/94
and Python passes 25/25; P4.17's fresh 1,220/1,220 corpus remains applicable.
Exact review input remains **198,838 `o200k_base` tokens**.

P2.206 traces the complete 788-token `Recommendation` value object and retains
no source change. All three public constructors are live in production: eleven
seven-argument provider calls, five strategic-value provider calls, and four
training-plan calls. All three immutable copy methods are also live: production
has two provenance, seven strategic-value, and one guidance call. Their three
12-argument constructions are the private canonical reconstruction path, which
also centralizes confidence, level, safety, and strategic-value normalization.
No zero-production compatibility surface exists, so no removal or test-local
replacement can satisfy the 100-token gate. The unchanged focused immutable
value boundary passes 41/41 and Python passes 25/25; P4.17's fresh
1,220/1,220 corpus remains applicable. Exact review input remains **198,838
`o200k_base` tokens**.

P4.18 adds one test-only downstream Slayer reward-ownership regression and no
production change. Fully VERIFIED and entirely UNKNOWN reward maps both return
to the Slayer-master candidate through strategist, provider, actionability,
safety, and final-queue boundaries; neither can produce an unlock identity or
purchase claim. The focused boundary passes 58/58, all 232 test sources compile
under Java 11, and Python passes 25/25. A complete rerun executed 1,221 tests
but failed 42 Swing/UI tests because inherited `DISPLAY=:0` had no reachable
X11 server, causing shared AWT/GraphicsEnvironment initialization failures.
That run is not a product pass; P4.17's 1,220/1,220 remains the last complete
green corpus until a deterministic headless/UI rerun succeeds. Exact review
input remains **198,838 `o200k_base` tokens**.

P4.18 validation recovery uses a deterministic test launcher only: inherited
`DISPLAY=:0` is removed and Java headless mode is explicit. The affected UI
boundary passes 43/43, and the complete 216-class corpus then passes
1,221/1,221 in 70.352 seconds against the freshly compiled 232 test sources.
Python passes 25/25. No product or test source changed during recovery, no UI
assertion was weakened, and exact review input remains **198,838 `o200k_base`
tokens**.

P2.207 reconciles the current 3,534-token
`GoalDependencyProvenanceService` with its earlier P2.45 traversal audit and
retains no source change. The service and its traversal method sizes are
unchanged; P2.45 already measured the only coherent callback traversal at 134
tokens larger than the explicit recursive policies. The remaining attachment,
resolution, required-level, quest/reward-value, and direct-activity branches
have different outputs and already share `requiredQuestNames`, `questPath`, and
`QuestGraphs` primitives where semantics match. The focused current
provenance/value boundary passes 71/71 and Python passes 25/25; P4.18's fresh
1,221/1,221 corpus remains applicable. Exact review input remains **198,838
`o200k_base` tokens**.

## Account-mode code/label ownership consolidation — 2026-11-29

An audit of the live account reader found one remaining duplicated raw RuneLite
type-code switch: `AccountMode` decoded safety identity while `AccountReader`
separately decoded the player-facing label. The first prototype report was
invalid because its temporary comment-removal expression was over-escaped; the
authoritative whole-repository audits were unaffected. Revalidation with the
repository audit script's own stripping function showed label-only ownership
saves 52 exact tokens, while combined code/label ownership clears the 75-token
retention gate.

`AccountMode` now owns the explicit known-type table and exact display labels,
including the existing bundled-text IDs. Its allocation-free O(1) lookup does
not depend on enum ordinal order, and unknown codes still resolve to `UNKNOWN`
/ `Unknown`.
`AccountReader` consumes that typed result and no longer owns a second integer
switch. Exact production input falls 76 tokens, from 199,732 to **199,656
`o200k_base` tokens**. Raw Java falls 419 characters and 27 lines to 1,042,399
characters / 28,079 lines; stripped input falls 419 characters to 969,233.
Fresh Java 11 compilation covers all 71 production and 227 test sources, the
focused live-reader/account-mode/membership/lifecycle/final-safety/storage
boundary passes 40/40, and the final fresh headless corpus passes 1,151/1,151
across 211 classes. The separate P2.119 planning-wrapper prototype was also corrected:
it would save 30 exact tokens, still below its 75-token gate, and remains
unretained.

## Candidate-provider single-use forwarding gate — 2026-11-29

Universal Ctags found 36 private declarations in `CandidateProviders.java`
with one same-name source call. Balanced-span and call-site review found no pure
forwarding seam: each candidate owns provider construction, scoring, safety,
membership/build policy, a reviewed identity list, player guidance, relevance,
or the stateful upgrade-scan orchestration. No test reflects on the private
names.

The closest simple prototype inlines the one-use Moons preparation renderer and
removes `moonsGuidance`. Measured with the repository audit script's actual
stripping function, it saves only 32 exact tokens, 83 stripped characters, and
4 lines (`CandidateProviders.java` 16,572 to 16,540 tokens). It is rejected
below the 75-token gate because the method is also the named owner of distinct
observed-versus-unobserved Moons setup guidance. Production remains **199,656
`o200k_base` tokens**. The unchanged provider/final-queue boundary passes 79/79;
P2.120's fresh all-source compilation and 1,151/1,151 full corpus remain the
current code-change gate.

## Normal-log bow provenance coverage — 2026-12-06

P2.122 adds development-time manifests, snapshots, validators, tests, and four
catalog provenance-field corrections for two already-supported normal-log bow
cutting flows. It changes no production Java and introduces no new runtime
eligibility, ranking, economics, banking, UIM, or acquisition behavior.

The owner command reproduced the unchanged 71-file production input at
1,042,399 raw characters / 260,600 char/4, 28,079 lines, and 969,233
regex-comment-stripped characters / 269,232 char/3.6. The installed `tiktoken`
package could not reload its absent ephemeral `o200k_base` encoding cache
because DNS was unavailable, so this invocation returned a null exact field.
Because no production Java byte changed, the last successful exact measurement
remains **199,656 tokens**; it is 344 below the internal ceiling and 19,656
above the preferred target. This is an inherited unchanged-input count, not a
fabricated fresh tokenization. Restore the tokenizer cache before the next
production edit so the mandatory exact before/after gate can run.

The subsequent P2.123 offline parser fixture changes tests and ledgers only.
The owner-designated command successfully reloaded `o200k_base` and confirms
the unchanged production input is exactly **199,656 tokens**, with the same
raw and stripped inputs above. No source-size reduction or growth is claimed.

P2.124 adds only an offline mocked acquisition-envelope regression. It changes
no production source or runtime resource. The owner-designated command again
reports exactly **199,656 tokens** with identical raw, stripped, and line-count
inputs. No reduction or growth is claimed.

P2.125 extends the reviewed bow snapshot and updates only catalog review dates
for four already-supported actions. It changes no production Java. The owner
tokenizer remains exactly **199,656 tokens**, with identical raw, stripped, and
line-count inputs. No reduction or growth is claimed.

P2.126 adds pinned willow bow provenance and updates only two existing action
review dates. Production Java remains unchanged at exactly **199,656 tokens**
with identical raw, stripped, and line-count inputs. No reduction or growth is
claimed.

P2.127 adds pinned maple bow provenance and updates only two existing action
review dates. Production Java remains unchanged at exactly **199,656 tokens**
with identical raw, stripped, and line-count inputs. No reduction or growth is
claimed.

P2.128 adds pinned yew bow provenance and updates only two existing action
review dates. Production Java remains unchanged at exactly **199,656 tokens**
with identical raw, stripped, and line-count inputs. No reduction or growth is
claimed.

P2.129 completes the twelve-flow bow-cutting provenance family and adds an
explicit development-time material membership contract required by members-only
Magic logs. It updates no production Java. Exact production input remains
**199,656 tokens** with identical raw, stripped, and line-count inputs. No
reduction or growth is claimed.

P2.130 adds only a development regression and documentation for the incompatible
Firemaking zero-output source shape. Production Java remains exactly **199,656
tokens** with identical raw, stripped, and line-count inputs. No reduction or
growth is claimed.

P2.131 refreshes one existing Prayer method review date and adds only
development regression/documentation coverage for its zero-output source shape.
Production Java remains exactly **199,656 tokens** with identical raw, stripped,
and line-count inputs. No reduction or growth is claimed.

P2.132 adds only a development regression and documentation for the two
arrow-shaft flows' shared-output, multi-recipe source shape. A fresh owner-command
measurement keeps production Java exactly **199,656 tokens** with identical raw,
stripped, and line-count inputs. No reduction or growth is claimed.

P2.133 refreshes only existing wine provenance fields and adds a development
regression/documentation boundary for its two-material, stochastic fermentation
shape. A fresh owner-command measurement keeps production Java exactly
**199,656 tokens** with identical raw, stripped, and line-count inputs. No
reduction or growth is claimed.

P2.134 adds the development-only `cooking-f2p-fish` reviewed manifest, snapshot,
adapter and tests, then corrects nine catalog provenance fields to the cooked
pages that own the recipe templates. Stochastic projection deliberately keeps
runtime output identity unknown. A fresh owner-command measurement keeps
production Java exactly **199,656 tokens** with identical raw, stripped, and
line-count inputs. No reduction or growth is claimed.

## UIM storage-risk ownership consolidation — 2026-12-06

P2.135 removes `UimCapabilityService`'s duplicate switch over death storage,
exact item-retrieval services, deathpiles, and looting bags. The validated
`UimStorageMechanics` profile catalog already owns all six restricted storage
risks, so evaluated decisions now read the matched profile directly and keep
the former `LOW` default for non-profiled storage kinds. The test-only warning
predicate was removed and its tests now assert actual decision risks.

The owner-designated exact input falls from 199,656 to **199,520
`o200k_base` tokens** (**−136**). Raw production Java falls 622 characters and
20 lines to 1,041,777 characters / 28,059 lines; regex-comment-stripped input
falls 622 characters to 968,611. `StrategyServices.java` falls from 17,160 to
17,024 exact tokens. The identical focused UIM boundary passes 31/31 before and
after, and all 71 production plus 227 test sources compile under Java 11. A
complete direct run against the only retained local RuneLite runtime, 1.13.6,
passes 1,147 tests and fails only four known current-catalog identity checks
because that enum has 216 quests versus the 220-entry 1.13.8 catalog; it is not
counted as a current full-suite pass or a product regression.

## RuneLite 1.13.9 semantic quest repair — 2026-12-06

P0.8 adds one reviewed `The Graveyard` quest resource record and direct semantic
tests after RuneLite 1.13.9 expanded the enum from 220 to 221 identities. No
production Java changed. The owner-designated measurement remains exactly
**199,520 `o200k_base` tokens**, 1,041,777 raw characters, 28,059 lines, and
968,611 regex-comment-stripped characters. The corrected current-dependency
corpus passes 1,153/1,153; the resource addition is correctness/provenance data,
not executable-logic relocation or a source-review workaround. With identical
freshly compiled classes, the comparable diagnostic JAR grows 391 bytes from
1,176,515 to 1,176,906; neither is an official Gradle/release artifact.

## Post-P2.99 production-method delta reachability gate — 2026-12-06

P2.137 reconciles the seven post-P2.99 production checkpoints with a current
Universal Ctags census of the five files they touched. Those files contain 474
current method declarations. Every changed responsibility belongs to a scope
explicitly excluded from this delta gate because it was already measured:
provider/Mortimer identity, injected constructors, recurring-opportunity
planning, account-mode code/label ownership, or UIM storage risk. The remaining
eligible delta is zero methods, so no prototype or production edit was made.

The unchanged affected boundary passes 71/71 and the development Python suite
passes 25/25. A fresh owner-command measurement remains exactly **199,520
`o200k_base` tokens**, 1,041,777 raw characters, 28,059 lines, and 968,611
regex-comment-stripped characters. This is a measured rejection of this narrow
delta, not a claim that the whole codebase has no future consolidation seams.

## The Graveyard final-queue actionability — 2026-12-06

P2.138 reproduces a correctness defect after the 1.13.9 semantic repair: the
quest provider emitted concrete `CHECK_NEEDED` guidance to confirm one runic
altar route, but the centralized actionability gate recognized only
Equip/Obtain/Verify-ownership quest preparation wording and silently removed
the candidate. The gate now accepts only the quantified `Confirm access to one
...` form. A negative regression keeps vague `Confirm access.` guidance hidden,
so unknown access did not become actionable.

This necessary correction increases exact production input from 199,520 to
**199,531 `o200k_base` tokens** (**+11**), raw and stripped Java by 67
characters, and physical source by one line. The current totals are 1,041,844
raw characters, 968,678 stripped characters, and 28,060 lines. Fresh Java 11
compilation covers all 71 production and 227 test sources; the focused boundary
passes 144/144 and the complete RuneLite 1.13.9 corpus passes 1,155/1,155. A
comparable diagnostic JAR grows 35 bytes to 1,176,941. Current exact input
remains 469 below the internal ceiling; the increase is retained because it
repairs a directly reproduced final-queue omission without broadening arbitrary
unknown-access text.

## Typed structured quest-check actionability — 2026-12-06

P2.139 replaces the P2.138 Graveyard-specific phrase with a typed evaluator
boundary for all five reviewed structured quest checks. An
`ItemRequirementResult` selects a checked-in explicit alternative for `ANY_OF`
and remains explicit for `ALL_OF` only when every unresolved required branch is
an explicit check. The resolver then emits the stable `Verify quest setup:`
action recognized by the final actionability gate. Unobserved required items,
raw access text, missing prerequisites, and mixed unresolved `ALL_OF` composites
do not receive that state.

The necessary typed contract increases exact production input from 199,531 to
**199,719 `o200k_base` tokens** (**+188**). Raw and stripped Java each increase
1,066 characters and source increases 20 lines, to 1,042,910 raw characters,
969,744 stripped characters, and 28,080 lines. The focused boundary passes
165/165 after fresh compilation of 71 production and 227 test sources, and the
complete RuneLite 1.13.9 corpus passes 1,157/1,157. The comparable diagnostic
JAR grows 496 bytes to 1,177,437. Only 281 exact tokens of internal-ceiling
headroom remain, so P2.140 is reduction-only absent a necessary correctness,
compatibility, or security repair.

## Explicit-check composite-state consolidation gate — 2026-12-07

P2.140 measured the newly added `ItemRequirementResult` explicit-check state
and the adjacent `ItemRequirementEvaluator` `ANY_OF`/`ALL_OF` construction as
one bounded seam. The sole temporary prototype reused the existing composite
loops instead of the separate stream scans. With the audit script's actual
comment stripping and `o200k_base` tokenizer, `PlanningEngines.java` measured
23,183 tokens both before and after; stripped input increased from 116,841 to
116,868 characters. The prototype therefore saved zero exact tokens, failed
the 75-token retention gate, and was rejected without a worktree production
edit.

Fresh retained input remains **199,719 `o200k_base` tokens**, 969,744 stripped
characters, 1,042,910 raw characters, and 28,080 lines. The unchanged six-suite
quest/item/actionability/final-safety boundary reran and passed 165/165. The
P2.139 fresh compilation and 1,157/1,157 complete corpus remain the applicable
code checkpoint because no code, test, or resource input changed. P2.141 moves
to the previously unaudited `StateModels.java` construction/default/copy seam;
small stateful rewrites of the explicit-check logic are not a viable source-size
strategy.

## Unreachable snapshot-factory removal — 2026-12-07

P2.141 inventories all 22 explicit constructors and eleven `unknown`/`empty`
factories in `StateModels.java`. The constructors retain distinct delegation,
normalization, clamping, defensive-copy, derived-index, or package-contract
responsibilities, while `SnapshotCollections` already owns the shared immutable
copy rules. Four factories on package-private snapshot types had no reference
anywhere in production or tests: Minigame, POH, Sailing, and Transport
`unknown()` conveniences. Removing only those unreachable methods leaves every
constructed snapshot and every referenced default path unchanged.

`StateModels.java` falls from 4,589 to **4,478 `o200k_base` tokens**. Whole
production input falls from 199,719 to **199,608 tokens** (**−111**), 969,114
stripped characters, 1,042,280 raw characters, and 28,049 lines. Fresh Java 11
compilation covers all 71 production and 227 test sources; the identical focused
boundary passes 65/65 before and after, and the complete current RuneLite 1.13.9
corpus passes 1,157/1,157 across 211 classes. The comparable diagnostic JAR
falls 326 bytes to 1,177,111. P2.142 moves to `PreferenceProfile.java`; it must
keep durable preference, temporary cooldown, and timed-score semantics separate.

## Preference feedback-switch consolidation gate — 2026-12-07

P2.142 traces every `PreferenceProfile` method through persistence, account
switching, semantic alias suppression, ranking, and milestone nudges. Durable
weights, cooldowns, and timed score adjustments intentionally retain separate
validation and expiry behavior. The sole temporary prototype replaced the three
cooldown insertions in `apply` with a duration-selection switch and one shared
write while leaving Dislike's bounded durable weight separate. It reduced the
file from 1,350 to 1,307 exact tokens, only 43 tokens, and was rejected below
the 100-token retention gate.

Retained production input remains **199,608 `o200k_base` tokens**, 969,114
stripped characters, 1,042,280 raw characters, and 28,049 lines. The unchanged
focused preference/persistence/ranking boundary passes 40/40. P2.141's fresh
Java 11 compilation and 1,157/1,157 complete corpus remain applicable because
no code, test, or resource input changed. P2.143 moves to the previously
unaudited account progress milestone detector.

## Progress-milestone detector consolidation gate — 2026-12-07

P2.143 traces all live methods in the 1,367-token account progress milestone
detector. It baselines first observation, resets on unavailable/account-switched
state, and emits ordered quest, transport, storage, POH, diary, and Slayer
reward transitions with stable milestone identity. It does not currently own a
collection-log transition branch; this audit does not imply one.

The six repeated null guards total only 72 gross exact tokens. Even replacing
all repeated goal/time/result declaration and call syntax has a 108-token
zero-cost upper bound before a context type, fields, constructor, and accesses.
That design cannot meet the 100-token net gate without a per-refresh allocation
or mutable transient detector state, so no prototype or production edit was
retained. Exact input remains **199,608 `o200k_base` tokens**. The unchanged
milestone/history/profile/lifecycle boundary passes 41/41; P2.141's fresh Java
11 compilation and 1,157/1,157 complete corpus remain applicable. P2.144 moves
to the previously unaudited recommendation deduplicator.

## Recommendation canonical-activity representation gate — 2026-12-07

P2.144 traces the 1,280-token recommendation deduplicator through semantic
feedback identity, confidence/execution-route separation, deterministic winner
selection, reason and strategic-value merge, canonical activity identity, and
final queue consumers. The winning candidate intentionally retains its plan,
guidance, provenance, confidence, and safety; guidance is not synthesized across
duplicates. All seventeen canonical method IDs remain live in current catalogs.

The sole temporary prototype represented those identities with Java
`Map.ofEntries` instead of the String switch. It increased exact input from
1,280 to 1,303 tokens (+23), despite two fewer lines, and would add static map
state. It was rejected. Retained production input remains **199,608
`o200k_base` tokens**. The unchanged deduplication/feedback/tournament/
account-mode/final-safety boundary passes 51/51; P2.141's fresh Java 11
compilation and 1,157/1,157 complete corpus remain applicable. P2.145 moves to
the previously unaudited requirement-actionability boundary.

## Requirement hard-gate scan consolidation gate — 2026-12-07

P2.145 traces the 988-token requirement-actionability boundary through method
selection, presentation, provider output, UIM/restricted-build safety, and the
final queue. Its 555-token preparation classifier is explicit fail-closed
policy: typed preparation and resource evidence use distinct risk exclusions,
and generic labels reject access/unlock/location/task/risk gates before known
resource/setup terms are considered.

The sole temporary prototype delegated the actionable-preparation hard scan to
the existing hard-unresolved method and then checked only whether preparation
text remained. It reduced the file from 988 to 919 exact tokens (−69), below
the 100-token gate, while scanning checks twice on actionable paths. It was
rejected. Retained production remains **199,608 `o200k_base` tokens**. The
unchanged requirement/method/Sailing/UIM/final-safety/provider boundary passes
45/45; P2.141's fresh compilation and 1,157/1,157 complete corpus remain
applicable. P2.146 moves to the previously unaudited Farming patch decoder.

## Exhaustive Farming herb-varbit equivalence gate — 2026-12-07

P2.146 adds a test-only oracle for every herb-patch value from 0 through 255,
using the decoder's existing explicit reviewed ranges. A first bounded-cycle
prototype projected a 106-token reduction but failed immediately at value 71:
explicit empty-state value 67 shifts the later seven-value cycle. A corrected
split-cycle prototype matches all 256 values but reduces the 945-token file by
only 54 tokens, below the 100-token gate, and is less directly reviewable.

Production is restored exactly and remains **199,608 `o200k_base` tokens**,
969,114 stripped characters, 1,042,280 raw characters, and 28,049 lines. Fresh
Java 11 compilation covers all 71 production and 227 test sources; the expanded
focused boundary passes 25/25 and the complete current RuneLite 1.13.9 corpus
passes 1,158/1,158 across 211 classes. Only the exhaustive regression is
retained. P2.147 moves to the previously unaudited sidebar-accessibility seam.

## Sidebar-accessibility consolidation gate — 2026-12-07

P2.147 traces the 798-token sidebar accessibility utility through plugin
startup/config refresh, recursive component traversal, idempotent base-font
storage, label/text/button scaling, button dimensions, fixed-width text-area
reflow, and root revalidation/repaint. It does not own titled-border
reconstruction. Every method and client-property key is live.

The only plausible combined helper family, `base` plus `withHeight`, totals 110
exact tokens before any replacement implementation or call-site cost; the six
text-area size assignments are also sub-gate once a helper is included. No
prototype or production edit was retained. Exact input remains **199,608
`o200k_base` tokens**. The unchanged accessibility/presentation/overlay/
lifecycle boundary passes 34/34; P2.146's fresh Java 11 compilation and
1,158/1,158 complete corpus remain applicable. P2.148 moves to the previously
unaudited RuneLite configuration schema.

## RuneLite configuration-schema retention gate — 2026-12-07

P2.148 traces the 771-token RuneLite configuration interface and centralized
key routing through proxy creation, injection, strategy-profile rebuilding,
overlays, sidebar scaling, first-use state, per-character feedback reset, and
all planning consumers. All twelve config items, the advanced section, group
identity, keys, defaults, descriptions, and consumers are live.

The default method bodies total only 170 exact tokens and are required behavior
read by RuneLite's proxy. Replacing them with abstract declarations would alter
defaults, while annotation sharing would alter the external discovery schema.
No valid production prototype was retained. Exact input remains **199,608
`o200k_base` tokens**. The unchanged config/Plugin Hub/lifecycle/sidebar
boundary passes 26/26; P2.146's fresh Java 11 compilation and 1,158/1,158 full
corpus remain applicable. P2.149 moves to the previously unaudited training
fatigue tracker.

## Training-fatigue state consolidation gate — 2026-12-07

P2.149 traces the 765-token training-fatigue tracker through stat events,
lifecycle/account clears, temporary preference adjustments, strategy modes,
scoring, and final ranking. Its temporal scalars retain distinct baseline,
last-XP, session-start, last-gain, and cumulative-XP semantics. All methods and
thresholds are live.

The `clear`/`begin` assignment overlap has only a 36-token upper bound. Two
diagnostic signal fields have no current consumer, but their complete payload
family is also below the 100-token gate. Replacing the typed signal or scalars
would add nullability, allocation, or state-leak risk, so no prototype was
retained. Exact input remains **199,608 `o200k_base` tokens**. The unchanged
fatigue/preference/ranking/account-mode/lifecycle boundary passes 43/43;
P2.146's fresh Java 11 compilation and 1,158/1,158 full corpus remain
applicable. P2.150 moves to the untrusted profile JSON codec.

## Fail-closed profile JSON conversion — 2026-12-07

P2.150 traces the existing profile codec through preference/cooldown loading,
temporary score-adjustment expiry, observation memory, Farming persistence,
account switching, and plugin lifecycle. Top-level malformed JSON already
failed closed, but per-entry numeric conversion used Gson's lossy `getAsLong`,
and Farming enum conversion did not first require a string primitive. A mixed
corrupt/valid regression fails against the pre-change classes because an
out-of-range long is admitted.

The retained repair centralizes finite-double and exact-integral-long decoding,
requires a string Farming state, and skips only corrupt entries while preserving
valid siblings. This is a correctness exception rather than a discretionary
size intervention. `ProfileJsonCodec.java` grows 131 exact tokens, 659
characters, and 29 lines. Whole production input rises from 199,608 to
**199,739 `o200k_base` tokens**, with 969,773 stripped characters, 1,042,939
raw characters, and 28,078 lines. It remains 261 below the internal ceiling and
19,739 above the preferred target. Fresh Java 11 compilation covers all 71
production and 227 test sources; the focused persistence/lifecycle boundary
passes 29/29, the complete RuneLite 1.13.9 corpus passes 1,159/1,159 across 211
classes, and Python passes 25/25. The comparable diagnostic JAR is 1,177,374
bytes. P2.151 moves to the previously unaudited progress-chart rendering seam
to seek a behavior-preserving reduction and restore source headroom.

## Progress-chart rendering and ownership gate — 2026-12-07

P2.151 traces the 752-raw-token progress chart through session snapshots,
analytics buckets, bounded history/persistence, the progress sidebar, and
accessibility scaling. A retained test-only regression pins defensive list
copying, zero-XP empty rendering, the 288-bucket bound, minimum 80×112 geometry,
the existing horizontal clipping path, and saturated XP values. No production
or resource behavior changes.

The complete `totalXp` helper is only 47 gross exact tokens and the live
constructor is 59. Inlining either cannot yield the required 100-token net
reduction, while the 516-token paint method is one cohesive geometry/rendering
responsibility rather than duplicated policy. Production remains **199,739
`o200k_base` tokens**, with 969,773 stripped characters, 1,042,939 raw
characters, and 28,078 lines. The pre-edit focused boundary passes 59/59, the
expanded boundary passes 60/60, the complete current RuneLite corpus passes
1,160/1,160 across 211 classes, and Python passes 25/25. P2.152 moves to the
previously unaudited asynchronous skill-icon loader.

## Asynchronous skill-icon ordering and cache gate — 2026-12-07

P2.152 traces the skill-icon loader through its sole production caller, the
plugin's EDT update boundary, RuneLite sprite callbacks, synchronized weak label
keys, and its concurrent scaled-icon cache. Runtime requests only size 26 and
only for the finite RuneLite skill enum. Two retained tests prove reverse-order
callback completion cannot overwrite the newest skill and that a completed
sprite is reused across labels with one `SpriteManager` request.

The one genuine implementation overlap is `clear` duplicating `applyIcon`'s
request-current check and EDT scheduling. Routing clear through nullable
`applyIcon` measures only **−60 exact tokens**, below the 100-token gate;
extracting the synchronized check separately measures +6. No production edit
is retained. Production remains **199,739 `o200k_base` tokens**, with 969,773
stripped characters, 1,042,939 raw characters, and 28,078 lines. The pre-edit
boundary passes 9/9, the expanded focused boundary passes 27/27, the complete
current RuneLite corpus passes 1,162/1,162 across 211 classes, and Python passes
25/25. P2.153 moves to the previously unaudited milestone tracker.

## Fail-closed persisted milestone validation — 2026-12-07

P2.153 traces milestone creation, Gson persistence, account switching,
completion side effects, checkpoint replacement, collection-log objective
protection, panel skill identity, and plugin lifecycle. Direct Gson loading left
per-field semantics to the tracker. A corrected pre-fix regression proves an
equal start/target persisted record falsely completed at account level 10.

The retained repair requires a parseable skill, matching canonical skill
activity ID, nonblank title, positive start, and increasing target before
completion or checkpoint equivalence. Invalid state now fails closed and
compares unequal to a valid candidate so it can be replaced. This correctness
exception grows `MilestoneTracker.java` by 85 exact tokens, 403 characters, and
7 lines. Whole production input rises from 199,739 to **199,824
`o200k_base` tokens**, with 970,176 stripped characters, 1,043,342 raw
characters, and 28,085 lines. It remains 176 below the internal ceiling and
19,824 above the preferred target. Fresh Java 11 compilation covers all 71
production and 227 test sources; the focused boundary passes 35/35, the full
RuneLite 1.13.9 corpus passes 1,163/1,163 across 211 classes, and Python passes
25/25. The comparable diagnostic JAR is 1,177,675 bytes. P2.154 moves to the
domain-enum vocabulary reachability boundary to recover source headroom without
breaking serialized or catalog identities.

## Domain-enum vocabulary compatibility gate — 2026-12-07

P2.154 inventories all nineteen shared package-private enum types across Java,
tests, JSON resources, typed Gson fields, `valueOf`, switches, and persisted
names. No enum type is unreachable. The union of constants with no direct
lexical hit spans four different vocabulary contracts and would save only 57
exact tokens even if all were removed, below the temporary 75-token headroom
gate. `ProgressMilestoneType` is additionally a versioned persisted-name
boundary, so a retained test now round-trips every accepted milestone type,
including types not currently emitted by runtime detectors.

No production or resource edit is retained. Production remains **199,824
`o200k_base` tokens**, with 970,176 stripped characters, 1,043,342 raw
characters, and 28,085 lines. The focused enum/catalog/strategy/progress boundary
passes 90/90, the complete current RuneLite corpus passes 1,164/1,164 across
211 classes, and Python passes 25/25. P2.155 moves to the reviewed method-
acquisition contract loader, preserving explicit provenance and fail-closed
source/access/risk validation.

## Reviewed acquisition-contract safety gate — 2026-12-09

P2.155 traces the 583-token acquisition catalog through its two bundled
contracts, exact-input merging, observed ownership/storage rules, Main purchase
fallback, Iron/UIM self-source behavior, membership, and final actionability.
Retained tests now cover every identity/provenance field, duplicates, malformed
review dates, explicit unknown-membership access to a reviewed F2P source, and
exact shortfall quantity. Malformed dates already fail closed through
`DateTimeParseException`; no production wrapping was added solely to normalize
diagnostics.

The file's typed source/access vocabulary is 18 tokens, external schema fields
58, loader 32, construction and validation 235, exact player guidance 160, and
shared text predicate 22. No complete duplicated/removable family reaches the
75-token gate without discarding reviewed safety evidence or guidance. No
production or resource edit is retained. Production remains **199,824
`o200k_base` tokens**, with 970,176 stripped characters, 1,043,342 raw
characters, and 28,085 lines. The corrected focused boundary passes 38/38, the
complete current RuneLite corpus passes 1,166/1,166 across 211 classes, and
Python passes 25/25. P2.156 moves to the larger method-intelligence catalog
validation and ownership boundary.

## Method-intelligence validation and ownership gate — 2026-12-09

P2.156 traces the 1,781-token method-intelligence catalog through shared recipe
projection, recipe/output/batch validation, input and reusable-tool identity,
output recycling, method aliases and recipe references, skill/membership
consistency, access/diary gates, Wiki provenance, review dates, account-mode
economics, selection, readiness, and final actionability. Retained test-only
coverage now pins duplicate inputs, invalid input quantities, null tools, and
the existing defensive ownership of reviewed economics evidence/maps and the
method-key view.

The two explicit ingredient validation loops total 152 tokens. A concrete
in-memory helper prototype, even after collapsing their distinct diagnostics,
measures 1,764 versus 1,781 file tokens: only **17 tokens saved**. It is rejected
below the 75-token gate. Deep-copying every mutable Gson DTO would instead grow
source and change the package-private test seam without a production mutation
or reproduced fault. No production or resource edit is retained. Production
remains **199,824 `o200k_base` tokens**, with 970,176 stripped characters,
1,043,342 raw characters, and 28,085 lines. The corrected focused boundary
passes 64/64, the complete current RuneLite corpus passes 1,167/1,167 across
211 classes, and Python passes 25/25. P2.157 moves to the 941-token evaluated
`MethodReadiness` contract.

## Evaluated-readiness constructor consolidation — 2026-12-09

P2.157 traces every `MethodReadiness` field and derived result through reviewed
contract evaluation, selection, preparation/economics ordering, evidence
checks, final actionability, progress breakpoints, Details, and Method Guidance.
The eleven-field object had a 146-token assignment-only package-private
constructor. Reordering only final field declarations and using the repository's
existing Lombok required-arguments generator preserves the exact constructor
parameter order while removing that manual assignment family.

The file falls from 941 to 809 exact tokens. Whole production input falls 132
tokens, 682 raw/stripped characters, and 16 lines to **199,692
`o200k_base` tokens**, 969,494 stripped characters, 1,042,660 raw characters,
and 28,069 lines. Fresh Java 11 compilation succeeds for all 71 production and
227 test sources; `javap` confirms the original package-private bytecode
signature. The identical focused boundary passes 76/76 before and after, the
complete current RuneLite corpus passes 1,167/1,167 across 211 classes, and
Python passes 25/25. The comparable diagnostic JAR is 1,177,644 bytes. P2.158
moves to the 907-token `Recommendation` immutable value boundary.

## Test-only Recommendation convenience removal — 2026-12-09

P2.158 inventories every `Recommendation` construction and immutable-copy path.
The nine-argument planned-action constructor had 49 test callers and no runtime
caller; `withSafetyEvidence` had three test callers and no runtime caller. No
resource, script, serialization, or reflective construction path references
either shape. Their combined production cost is 119 exact tokens. Both
conveniences now live in `TestFixtures`, preserving unknown-safety defaults and
the complete goal-provenance/strategic-value state for synthetic safety copies.

`Recommendation.java` falls from 907 to 788 exact tokens. Whole production
input falls 119 tokens, 625 raw/stripped characters, and 15 lines to **199,573
`o200k_base` tokens**, 968,869 stripped characters, 1,042,035 raw characters,
and 28,054 lines. Fresh Java 11 compilation succeeds for all 71 production and
227 test sources. The identical focused boundary passes 60/60 before and after;
the complete current RuneLite corpus passes 1,167/1,167 across 211 classes, and
Python passes 25/25. Direct bytecode inspection retains all three runtime public
constructors and every production copy/accessor contract. The comparable
diagnostic JAR is 1,177,577 bytes. P2.159 moves to the 657-token goal-
recommendation context boundary.

## Membership-goal Details visibility repair — 2026-12-09

P2.159 traces goal-context normalization, membership gating, recommendation
confidence, typed provenance, relationship/status construction, compact/sidebar
and Details rendering, Moons, and final-queue behavior. The context already
constructed explicit unknown-membership and F2P-fallback status, but both
presentation surfaces required provenance and silently discarded it. A
fail-first regression reproduced both missing messages.

The first correction was deliberately rejected after the full corpus showed it
also put unproven goal status into compact DO NEXT. The retained correction
keeps compact status provenance-only while allowing non-Automatic typed status
in Recommendation Details. Automatic and empty unrelated fallback remain
silent. The unused relationship predicate was removed. Whole production input
falls 11 tokens, 66 raw/stripped characters, and 2 lines to **199,562
`o200k_base` tokens**, 968,803 stripped characters, 1,041,969 raw characters,
and 28,052 lines. Fresh Java 11 compilation succeeds for all 71 production and
227 test sources. The expanded focused boundary passes 67/67, the complete
current RuneLite corpus passes 1,167/1,167 across 211 classes, and Python passes
25/25. The comparable diagnostic JAR is 1,177,587 bytes. P2.160 moves to the
654-token `SlayerSnapshot` observation boundary.

## Slayer snapshot observation-boundary evidence — 2026-12-09

P2.160 traces every `SlayerSnapshot` input and derived state through the live
reader, persisted fallback, strategist, candidate provider, task guidance, tick
cache, account-value, and final-actionability consumers. Test-only coverage now
proves nonnegative normalization, null/default fail-closed behavior, defensive
offer ownership, explicit assignment-state precedence, strict known free-slot
calculation, and Mortimer tri-state evidence.

The only production-only removal candidate is the 64-token `unknown()` factory,
which is below the 75-token retention gate; every other candidate field or
helper has a live production consumer. Production therefore remains **199,562
`o200k_base` tokens**, 968,803 stripped characters, 1,041,969 raw characters,
and 28,052 lines. The focused boundary passes 57/57 before and 61/61 after the
test addition, the freshly executed complete current RuneLite corpus passes
1,171/1,171 across 212 classes, and Python passes 25/25. P2.161 moves to the
bundled-catalog loader boundary.

## Bundled catalog loader failure-contract evidence — 2026-12-09

P2.161 traces the 304-token array loader through all fourteen production call
sites and startup/injection. Existing coverage already rejects missing files,
JSON `null`, null records, and malformed syntax. New test-only fixtures prove a
non-array shape fails with its parse cause, UTF-8 text is preserved, and an
intentional empty array remains supported for the deliberately empty legacy
action-recipe boundary. Semantic record validation remains correctly owned by
the individual catalogs.

The loader has one required-resource/parse/ownership responsibility and no
coherent duplicated family reaches the 75-token retention gate. Production
therefore remains **199,562 `o200k_base` tokens**, 968,803 stripped characters,
1,041,969 raw characters, and 28,052 lines. The loader/catalog/injection boundary
passes 64/64 before and 66/66 after the test addition, the freshly executed
complete current RuneLite corpus passes 1,173/1,173 across 212 classes, and
Python passes 25/25. P2.162 moves to the shared `CatalogStore` ownership and key
validation boundary.

## Shared indexed-catalog blank-key rejection — 2026-12-09

P2.162 audits the plain and indexed shared stores across every derived catalog.
A fail-first regression confirms immutable views, stable order, predicate
lookup/filtering, null lookup, null normalized-key rejection, duplicate raw-key
rejection, and normalization-collision rejection, while reproducing silent
acceptance of a blank normalized key. The retained one-line fail-closed guard
rejects null, blank, and duplicate normalized identifiers before insertion.

This necessary correctness repair adds 7 exact tokens and 23 raw/stripped
characters with no line growth. Production is **199,569 `o200k_base` tokens**,
968,826 stripped characters, 1,041,992 raw characters, and 28,052 lines. Fresh
Java 11-compatible compilation succeeds for 71 production and 229 test sources;
the focused boundary passes 53/53, the corrected fresh complete corpus passes
1,176/1,176 across 213 classes, and Python passes 25/25. The comparable
diagnostic JAR is 1,177,629 bytes. P2.163 moves to the compact `MethodProfile`
execution-contract boundary.

## Fail-closed method execution-profile contracts — 2026-12-12

P2.163 reproduces blank/null action terms matching every RuneLite action and
mutable Gson-owned profile lists. The retained repair validates required IDs,
units, action terms, finite positive multipliers, progress modes, inputs, and
reviewed/inline exclusivity before startup, then owns immutable Java 11 copies
of all three profile lists. Adaptive guidance now reuses the selector's safe
matcher, removing its separate 95-token implementation.

The exact post-production audit completed before the isolated encoding cache was
cleaned and measured **199,633 `o200k_base` tokens**, 969,194 stripped
characters, 1,042,360 raw characters, and 28,061 lines: a justified 64-token
increase from P2.162 and 367 below the ceiling. The prescribed 2026-12-12 rerun
reproduces the raw/stripped counts but cannot reload `o200k_base` without DNS,
so its null token field is not replaced by a proxy claim. Fresh Java
11-compatible compilation succeeds for 71 production and 230 test sources; the
focused boundary passes 90/90. The only available full runtime is stale RuneLite
1.13.6: 1,175/1,179 tests pass, with only the four known 216-enum-versus-221-
catalog quest assertions failing. Python passes 25/25. The diagnostic JAR is
1,178,071 bytes. P2.164 moves to normalized cycle-safe quest graph traversal.

## Fail-closed normalized quest graph traversal — 2026-12-12

P2.164 audits the shared quest path/closure traversal across normalized aliases,
missing definitions, direct and started prerequisites, seeded result ownership,
cycles, path ordering, and planning/actionability consumers. A fail-first
regression reproduces a null-catalog crash and invalid null/blank node inputs.
The retained boundary checks fail closed before lookup or result mutation while
preserving direct-before-started ordering and exact returned quest spelling.

This necessary correctness repair adds 54 exact tokens, 218 raw/stripped
characters, and five lines. Production is **199,687 `o200k_base` tokens**,
969,412 stripped characters, 1,042,578 raw characters, and 28,066 lines: 313
below the internal ceiling and 19,687 above the preferred target. Fresh Java
11-compatible compilation against current RuneLite 1.13.10 succeeds for 71
production and 230 test sources; the expanded focused boundary passes 194/194,
the corrected complete corpus passes 1,180/1,180 across 214 classes, and Python
passes 25/25. The comparable production diagnostic JAR is 1,178,149 bytes.
P2.165 moves to the compact player-goal identity and persistence boundary and
must prefer test-only or net-neutral/reducing work because only 313 tokens of
ceiling headroom remain.

## Public player-goal identity and persistence evidence — 2026-12-12

P2.165 traces RuneLite configuration, the public enum, internal planning type,
account-profile JSON, sanitization, panel/progress labels, goal context, graph,
and Moons provider. Strengthened test-only contracts prove all nine public goals
have unique stable planning mappings and identical player labels, Automatic is
the explicit default, Moons remains exposed, and its stored profile restores as
`MOONS_GRIND_READY`. Existing real RuneLite proxy coverage already round-trips
every stored public enum name, while internal-only profiles fail closed.

No production defect or coherent 75-token consolidation is reproduced.
Production remains **199,687 `o200k_base` tokens**, 969,412 stripped characters,
1,042,578 raw characters, and 28,066 lines. The focused boundary passes 66/66,
all 230 test sources compile freshly against the unchanged current RuneLite
1.13.10 production output, the complete corpus passes 1,180/1,180 across 214
classes, and Python passes 25/25. The comparable production diagnostic JAR
remains 1,178,149 bytes. P2.166 moves to centralized config-event routing.

## Cosmetic sidebar configuration no longer reranks — 2026-12-12

P2.166 audits all twelve declared config keys and the sole event handler. A
fail-first lifecycle assertion reproduces that changing only sidebar text size
applies the font tree and then schedules a second full live account read and
recommendation rerank. The accessibility helper already recursively scales,
reflows, revalidates, and repaints the current tree, so the redundant
`updateAccountPanel()` call is removed. An annotation-backed test census pins
every declared key's planning, overlay, and first-use classification and proves
unknown/null keys fail closed.

Production falls nine exact tokens and 66 raw/stripped characters over three
lines to **199,678 `o200k_base` tokens**, 969,346 stripped characters,
1,042,512 raw characters, and 28,063 lines: 322 below the internal ceiling and
19,678 above the preferred target. Fresh Java 11-compatible compilation against
current RuneLite 1.13.10 succeeds for 71 production and 230 test sources; the
expanded focused boundary passes 20/20, the complete corpus passes 1,181/1,181
across 214 classes, and Python passes 25/25. The comparable production
diagnostic JAR falls five bytes to 1,178,144 bytes. P2.167 moves to the sidebar
accessibility scaling/reflow boundary itself.

## Progress-chart text follows sidebar accessibility settings — 2026-12-13

P2.167 audits the recursive scaler against the actual static Compass Swing tree
and all custom-painted components. A fail-first nested-chart regression proves
that Large/Extra Large scales ordinary labels, text, and buttons but leaves the
progress chart's two painted player-facing labels at the standard font. The
chart is the sole custom sidebar component that draws strings, so it joins the
existing font branch without broadening scaling to layout-only panels.

This necessary accessibility correction adds eight exact tokens, 63 raw/
stripped characters, and one line. Production is **199,686 `o200k_base`
tokens**, 969,409 stripped characters, 1,042,575 raw characters, and 28,064
lines: 314 below the internal ceiling and 19,686 above the preferred target.
Fresh Java 11-compatible compilation against current RuneLite 1.13.10 succeeds
for 71 production and 230 test sources; the expanded focused boundary passes
21/21, the complete corpus passes 1,182/1,182 across 214 classes, and Python
passes 25/25. The comparable production diagnostic JAR is 1,178,168 bytes.
P2.168 moves to the bounded progress-chart data/painting contract.

## Malformed progress-chart input fails closed — 2026-12-13

P2.168 traces chart data through live snapshots, bounded character-local
history, persistence, and painting. Normal producers cap histories at 288,
defensively own collections, clamp negative/null XP, and saturate totals. A
fail-first UI regression nevertheless proves a list containing a null bucket is
retained and crashes the later paint traversal. The chart now rejects that
entire malformed list as empty, then recovers on a valid update; null still
clears the chart.

The necessary guard adds five exact tokens and 25 raw/stripped characters with
no line growth. Production is **199,691 `o200k_base` tokens**, 969,434 stripped
characters, 1,042,600 raw characters, and 28,064 lines: 309 below the internal
ceiling and 19,691 above the preferred target. Fresh Java 11-compatible
compilation against current RuneLite 1.13.10 succeeds for 71 production and 230
test sources; the expanded focused boundary passes 30/30, the complete corpus
passes 1,183/1,183 across 214 classes, and Python passes 25/25. The comparable
production diagnostic JAR is 1,178,198 bytes. P2.169 moves to progress-view
logout/account-transition state clearing.

## Character progress clears on empty/account transition — 2026-12-13

P2.169 traces the progress UI through live refresh, queued XP updates,
login/logout, and profile synchronization. A new test-only populated-to-empty
transition fills every character-specific section with a real analytics
snapshot, target, chart, milestone, plan, and prior session, then applies the
same snapshot/plan/history null sequence used by the plugin's data-null path.
Every prior value clears and reviewed empty-state copy returns. Two initial
failures were corrected fixture expectations, not production defects.

No production defect or coherent 75-token consolidation is reproduced.
Production remains **199,691 `o200k_base` tokens**, 969,434 stripped characters,
1,042,600 raw characters, and 28,064 lines. The expanded focused boundary
passes 31/31, all 230 test sources compile freshly against current RuneLite
1.13.10 production, the complete corpus passes 1,184/1,184 across 214 classes,
and Python passes 25/25. The comparable production diagnostic JAR remains
1,178,198 bytes. P2.170 moves to queued progress UI work across profile changes.

## Profile-switch queued progress isolation — 2026-12-13

P2.170 deterministically blocks the EDT, queues a character-A progress repaint,
and changes RuneScape profiles before that repaint can run. Unchanged production
still calls the analytics snapshot from the stale callback, and the already
rendered A account identity remains visible until a later game-tick refresh.
Progress callbacks now require the captured character-local `ProgressHistory`
instance to remain current. Profile changes also render the shared fail-closed
waiting state under the existing generation guard, immediately clearing all
character-specific sidebar sections; the null-account path reuses that owner.

The necessary privacy/lifecycle correction adds 97 exact tokens, 502 raw and
stripped characters, and 13 lines. Production is **199,788 `o200k_base`
tokens**, 969,936 stripped characters, 1,043,102 raw characters, and 28,077
lines: 212 below the internal ceiling and 19,788 above the preferred target.
Fresh Java 11-compatible compilation against current RuneLite 1.13.10 succeeds
for 71 production and 230 test sources; the expanded focused boundary passes
16/16, the complete corpus passes 1,185/1,185 across 214 classes, and Python
passes 25/25. The comparable production diagnostic JAR is 1,178,587 bytes.
P2.171 moves to the remaining queued full-strategy/account UI callbacks.

## Queued full-result profile isolation — 2026-12-13

P2.171 inventories the remaining profile-sensitive Swing render paths and adds
blocked-EDT tests for immediate strategy results and populated account results.
Both existing generation guards reject character-A identity, recommendation,
and progress rendering after profile replacement, then allow character B to
refresh normally. The first account test encountered only a Mockito stubbing
error that invoked the live-read fixture off-thread; non-invoking stubbing
corrected it without a production change.

Production remains **199,788 `o200k_base` tokens**, 969,936 stripped
characters, 1,043,102 raw characters, and 28,077 lines. All 230 test sources
compile freshly against current RuneLite 1.13.10 production, the expanded
focused boundary passes 18/18, the complete corpus passes 1,187/1,187 across
214 classes, and Python passes 25/25. The comparable production diagnostic JAR
remains 1,178,587 bytes. P2.172 moves to overlay ownership across profile
replacement, especially the milestone-reward overlay.

## Profile-switch overlay ownership — 2026-12-13

P2.172 reproduces asymmetric overlay teardown: shutdown clears all three
character-owned overlays, while RuneScape profile replacement cleared Method
Guidance and Recommendation Details but left a prior milestone reward active
for the remainder of its 6.5-second display window. The profile transition now
clears that overlay too. Reward timing and ordinary gameplay behavior are
unchanged.

The necessary lifecycle correction adds six exact tokens, 40 raw/stripped
characters, and one line. Production is **199,794 `o200k_base` tokens**,
969,976 stripped characters, 1,043,142 raw characters, and 28,078 lines: 206
below the internal ceiling and 19,794 above the preferred target. Fresh Java
11-compatible compilation succeeds for 71 production and 230 test sources;
the focused boundary passes 16/16, the complete corpus passes 1,188/1,188
across 214 classes, and Python passes 25/25. The comparable diagnostic JAR is
1,178,594 bytes. P2.173 moves to overlay clearing on logout/data-null refresh.

## Logout/data-null overlay ownership — 2026-12-14

P2.173 reproduces the adjacent logout defect: the waiting-state data-null
refresh cleared Method Guidance and Recommendation Details but left the active
milestone reward visible. Shutdown, profile replacement, and data-null refresh
now call one `clearCharacterOverlays()` owner, preventing those lifecycle paths
from drifting while preserving ordinary reward timing.

The consolidation reduces raw and regex-stripped production Java by 57
characters from P2.172, to 1,043,085 and 969,919 respectively; fallback
char/3.6 falls 16 tokens to 269,421, while named-helper layout adds two physical
lines to 28,080. P2.172's **199,794 `o200k_base` tokens** remains the last exact
measurement: the environment transition cleared the downloaded tokenizer rank
cache, so the owner command reports exact tokens unavailable and no replacement
number is inferred. Fresh Java 11 compilation succeeds for 71 production and
230 test sources against the retained RuneLite 1.13.6 cache; the focused
boundary passes 17/17. The stale full corpus runs 1,189 tests with 1,185 passes
and only the four known 216-versus-221 quest-identity failures. Python passes
25/25. The stale-runtime diagnostic JAR is 1,178,607 bytes and is not compared
to the current-RuneLite artifact. P2.174 must restore the exact/current inputs
before a new release-quality measurement claim.

## Current verification restoration and logout-to-login ownership — 2026-12-14

P2.174 restores the official RuneLite 1.13.10 direct harness and the owner
tokenizer cache. The owner command measures **199,792 `o200k_base` tokens**,
confirming P2.173 reduced exact input by two from 199,794. Current production is
1,043,085 raw characters, 969,919 stripped characters, and 28,080 lines: 208
below the internal ceiling and 19,792 above the preferred target.

The extended test-only lifecycle sequence proves that after logout clears all
character-A overlays, the next logged-in tick performs one account read,
renders character B, builds only B's Method Guidance, and does not resurrect a
reward/details overlay. Fresh Java 11 compilation succeeds for 71 production
and 230 test sources; the focused boundary passes 17/17, the complete current
RuneLite 1.13.10 corpus passes 1,189/1,189 across 214 classes, and Python passes
25/25. The comparable diagnostic JAR is 1,178,607 bytes. Production is
unchanged in P2.174. P2.175 moves to a measured shutdown/profile teardown
duplication audit with a 50-token retention gate.

## Shared character-state teardown — 2026-12-14

P2.175 replaces duplicated shutdown/profile-replacement character invalidation
with one `clearCharacterState` owner. UI-generation invalidation remains first
in both callers. Matching progress is archived inside the shared owner before
its profile key or history is cleared; shutdown retains UI unregister/removal
and clears its history object, while profile replacement retains fresh-history
allocation, checkpoint reset, profile resynchronization, waiting-state render,
and deferred full refresh.

The owner tokenizer falls from 199,792 to **199,663 `o200k_base` tokens**
(-129), with raw and stripped Java each down 705 characters to 1,042,380 and
969,214, and physical source down 14 lines to 28,066. This clears the slice's
50-token retention gate and leaves production 337 below the internal ceiling.
The comparable diagnostic JAR is 1,178,560 bytes, 47 bytes smaller. Fresh Java
11 compilation succeeds for 71 production and 230 test sources; the focused
lifecycle/persistence boundary passes 30/30, the complete current RuneLite
1.13.10 corpus passes 1,189/1,189, and Python passes 25/25. No executable logic
moved to resources and no gameplay, safety, or account-mode policy changed.

## Active-profile persistence-wrapper consolidation gate — 2026-12-14

P2.176 measures the four plugin wrappers that save preferences, strategy,
recommendation history, and the tracked milestone. Strategy persistence alone
has an explicit null-active-profile guard; adding that policy to the other
three during consolidation would change behavior rather than remove duplicate
responsibility. A single `persistProfile(Runnable)` prototype therefore kept
all four wrappers and only centralized their identical `loadedProfileKey`
synchronization after the existing reentrancy-safe `persist` call.

The prototype measured 199,652 exact tokens versus the 199,663 baseline: an
11-token reduction while adding five physical lines. It failed the 50-token
retention gate and was removed with an inverse patch. The retained source
returns exactly to **199,663 `o200k_base` tokens**, 1,042,380 raw characters,
969,214 stripped characters, and 28,066 lines. Fresh current-source Java 11
compilation succeeds for all 71 production sources and the focused fixtures;
the profile-store/corrupt-document/feedback/milestone/config/lifecycle boundary
passes 28/28 before and after the rejected prototype, and Python passes 25/25.
No production, test, resource, or JAR input remains changed in this slice.

## Null-active-profile write isolation — 2026-12-14

P2.177 adds a direct recording configuration boundary for every character
document. Against unchanged production, the inactive-profile case fails 1/6:
preferences, strategy, milestone, and recommendation history issue six writes
while no RuneScape profile is active; progress and preference removal already
fail closed. `AccountProfileStore.set` now checks the active key before its
underlying configuration write, giving all present and future set-based
documents one storage-layer privacy policy. The active-profile case still
records all seven expected writes and three preference removals.

The necessary guard grows exact production input from 199,663 to **199,675
`o200k_base` tokens** (+12), raw and stripped Java by 48 characters to
1,042,428 and 969,262, and physical source by one line to 28,067. Production
remains 325 below the internal ceiling. The comparable diagnostic JAR grows
nine bytes to 1,178,569. Fresh Java 11 compilation succeeds for 71 production
and 230 test sources; the focused boundary passes 30/30, the complete current
RuneLite 1.13.10 corpus passes 1,191/1,191, and Python passes 25/25. The small
growth is retained because it closes a reproduced character-data isolation
fault rather than expanding discretionary functionality.

## Initiating-profile write ownership — 2026-12-14

P2.178 verifies the official RuneLite 1.13.10 implementation rather than
assuming the profile helper is atomic across Compass calls. RuneLite's
`setRSProfileConfiguration` snapshots its current key per call and delegates to
the public explicit-profile setter. A deterministic key-switch regression
therefore reproduces a real supported-path seam: a three-document preference
save begun under profile A writes all three documents to profile B.

`AccountProfileStore` now captures one key per logical save/clear and its
adapter passes that key to RuneLite's explicit-profile set/unset overloads.
Single-document strategy, milestone, recommendation, and raw progress writes
and the three-document preference save/clear share the ownership invariant.
An initial prototype accidentally object-serialized the already encoded
progress JSON and failed 1/40; the retained implementation preserves the raw
progress codec and passes the focused boundary 40/40.

The necessary correction grows exact input from 199,675 to **199,818
`o200k_base` tokens** (+143), raw and stripped Java by 670 characters to
1,043,098 and 969,932, and physical source by 16 lines to 28,083. Production
remains 182 below the internal ceiling. The comparable diagnostic JAR grows
134 bytes to 1,178,703. Fresh Java 11 compilation succeeds for 71 production
and 230 test sources; the complete current RuneLite 1.13.10 corpus passes
1,192/1,192 and Python passes 25/25. Growth is retained for reproduced
cross-character data isolation, not discretionary scope.

## Direct observation-memory write ownership — 2026-12-14

P2.179 extends the initiating-profile invariant to the two direct mutable
observation stores. Unchanged `AccountAccessMemoryStore` and
`FarmingRunStateStore` accepted observations without an active profile and
mutated their in-memory views. They also synchronized one profile and then
called RuneLite's current-profile setter, allowing a later key to own the
write. Four deterministic regressions reproduce those faults.

Both stores now reject a null synchronized key and pass one captured key to
RuneLite's supported explicit-profile setter. Duplicate access observations
and unchanged farming states still avoid writes; changed farming state still
replaces the prior value. Exact production input grows from 199,818 to
**199,847 `o200k_base` tokens** (+29), raw Java by 204 characters to 1,043,302,
stripped Java by 145 characters to 970,077, and physical source by ten lines to
28,093. Production remains 153 below the internal ceiling. The comparable
diagnostic JAR grows 51 bytes to 1,178,754. Fresh Java 11 compilation succeeds
for 71 production and 230 test sources; the focused ownership/lifecycle
boundary passes 23/23, the complete current RuneLite 1.13.10 corpus passes
1,196/1,196, and Python passes 25/25. The small growth is retained because it
closes reproduced logged-out and cross-character data-isolation faults.

## Direct observation-memory read ownership — 2026-12-14

P2.180 verifies RuneLite 1.13.10's getter bytecode and closes the matching read
side of the direct observation stores. `getRSProfileConfiguration` snapshots
RuneLite's current key per call; therefore a store that captures A and then
uses that helper after a switch can load B while recording A as the loaded
owner. Two deterministic regressions reproduce that exact access/farming mix.

Both stores now pass their already captured key to RuneLite's supported
three-argument explicit-profile getter. Exact production input grows from
199,847 to **199,849 `o200k_base` tokens** (+2), raw and stripped Java by 22
characters to 1,043,324 and 970,099, and physical source by one line to 28,094.
Production remains 151 below the internal ceiling. The comparable diagnostic
JAR grows two bytes to 1,178,756. Fresh Java 11 compilation succeeds for 71
production and 230 test sources; the focused ownership/lifecycle boundary
passes 25/25, the complete current RuneLite 1.13.10 corpus passes 1,198/1,198,
and Python passes 25/25. The two-token growth completes end-to-end read/write
ownership for the direct observation stores without moving logic to resources.

## Account-profile document read ownership — 2026-12-14

P2.181 applies the same initiating-profile invariant to all seven
`AccountProfileStore` documents. A switching configuration exercised
preferences, cooldowns, timed adjustments, strategy, milestone,
recommendations, and progress before one assertion; unchanged production
captured A and issued all seven reads against B. The boundary failed 1/8 with
seven incorrect owners.

`ProfileConfiguration.get` now receives an explicit owner and the RuneLite
adapter uses the supported three-argument getter. Preference loading captures
once across its three documents; each single-document load uses one shared
capture-and-delegate helper. The first correct form measured 199,930 tokens;
consolidating its repeated single-document guards removed 63 tokens. The
retained form grows exact input from 199,849 to **199,867 `o200k_base` tokens**
(+18), raw and stripped Java by 135 characters to 1,043,459 and 970,234, and
physical source by five lines to 28,099. Production remains 133 below the
internal ceiling. The comparable diagnostic JAR falls 17 bytes to 1,178,739.
Fresh Java 11 compilation succeeds for 71 production and 230 test sources; the
focused profile/persistence/config/lifecycle boundary passes 41/41, the
complete current RuneLite 1.13.10 corpus passes 1,199/1,199, and Python passes
25/25. No mutable current-profile configuration helper remains in production.

## Shared direct observation-store profile cache — 2026-12-14

P2.182 inventories both direct observation stores and confirms their external
contract is limited to typed snapshots, `remember`, and overridable account-
change clearing; no caller depends on either internal map or loaded-key field.
One package-local generic `ProfileMapStore` now owns only the duplicated
profile key, typed map, explicit configuration namespace, synchronization,
persistence, and clearing protocol. Access and farming retain separate input
validation, duplicate/change rules, timestamped values, snapshots, and codecs.

The prototype meets its predeclared 50-token retention gate exactly. Exact
production input falls from 199,867 to **199,817 `o200k_base` tokens** (-50),
raw Java falls to 1,042,911 characters, stripped Java falls 393 characters
to 969,841, and source falls nine lines to 28,090. Production is 183 below the internal ceiling. The
comparable diagnostic JAR grows 346 bytes to 1,179,085 because the named owner
adds one class file; that artifact cost is disclosed rather than conflated with
reviewable-source size. Fresh Java 11 compilation succeeds for 71 production
and 230 test sources; the expanded ownership/lifecycle boundary passes 28/28,
the complete RuneLite 1.13.10 corpus passes 1,199/1,199, and Python passes
25/25. No logic moved to resources and no player behavior changed.

## Domain-type compatibility-surface census — 2026-12-14

P2.183 enumerates all 156 declared methods and the explicit constructors in
`DomainTypes.java`, then checks exact production and test references rather
than treating raw symbol counts as proof of dead code. No declaration-only
method exists. Every method with at most one external reference has a live
production caller. The sole method without a production-name caller,
`Guidance.getBankingBehavior()`, is a tested null-normalizing domain contract;
constructors retain delegation, normalization, defensive ownership, injected
composition, serialization, or fixture roles. Injected constructors,
enum/public contracts, serialization shapes, and framework-facing surfaces
were conservatively excluded from removal.

No coherent zero-caller family reaches the predeclared 50-token gate, so no
production or test source changes. The owner tokenizer freshly reproduces
**199,817 `o200k_base` tokens**, 1,042,911 raw characters, 969,841 stripped
characters, and 28,090 lines across 71 files. The relevant storage/model/
guidance/final-safety boundary passes 29/29 and Python passes 25/25. P2.182's
fresh all-source compilation and 1,199/1,199 corpus remain the current
code-change gate because this census changed no code. No API was deleted and
no executable logic moved to data solely to manipulate review size.

## Live-reader single-use method census — 2026-12-14

P2.184 establishes a 38-test account/item/quest/Sailing/Slayer/farming/cache
boundary, then enumerates all 65 methods across the 12 classes in
`LiveReaders.java`, including 40 private declarations. Apparent single-use
methods own substantive clue interpretation, diary parsing, overflow-safe
economy arithmetic, item observation, POH classification, quest conversion,
Sailing evidence, or Slayer uncertainty/decoding rather than transparent
forwarding.

The only transparent single-use candidate is the bounds-checked Slayer block-
varbit accessor. A concrete inline prototype preserves its null semantics and
reduces exact whole-repository input from 199,817 to **199,793 tokens** (-24),
below the predeclared 50-token retention gate. It was fully reversed. The
retained source reproduces **199,817 `o200k_base` tokens**, 1,042,911 raw
characters, 969,841 stripped characters, and 28,090 lines across 71 files.
The same live-reader boundary passes 38/38 after restoration and Python passes
25/25. P2.182's fresh all-source compilation and 1,199/1,199 corpus remain the
current code-change gate because no production or test input changed. No
reader responsibility was collapsed behind callbacks or resource flags.

## Catalog private construction/lookup census — 2026-12-14

P2.185 establishes a 62-test bundled-loader, schema/duplicate, content-
coverage, runtime-projection, quest, PvM, resource, skill-supply, Slayer, and
RuneLite-action boundary, then enumerates all 129 methods across 35 classes in
`Catalogs.java`, including 22 private declarations. Every private method has a
production caller. The larger single-caller helpers own account-mode method
profiles, typed inventory footprints, fail-closed F2P routing, Slayer quest-
start semantics, explicit enum seeding, or catalog validation/freezing.

The sole transparent construction wrapper is
`MethodStrategyKnowledgeCatalog.addExact`. A concrete inline prototype
preserves insertion order and duplicate accumulation but reduces exact whole-
repository input from 199,817 to **199,798 tokens** (-19), below the 50-token
retention gate. It was fully reversed. Retained source reproduces **199,817
`o200k_base` tokens**, 1,042,911 raw characters, 969,841 stripped characters,
and 28,090 lines across 71 files. The same catalog boundary passes 62/62 after
restoration and Python passes 25/25. P2.182's fresh all-source compilation and
1,199/1,199 corpus remain the code-change gate because no production, test, or
resource input changed. No executable safety policy moved into resources.

After three consecutive targeted compatibility/forwarder censuses produced
only sub-gate transparent candidates, the next milestone returns to higher-
priority cross-domain correctness rather than repeating low-yield inlining
searches. The exact ceiling remains enforced for any subsequent production
change.

## Returning-Main unknown-bank golden scenario — 2026-12-14

P3.2 adds a test-only end-to-end regression through the reviewed recipe
selector and global queue. Observed empty inventory/equipment plus an unopened
bank leaves raw-salmon ownership `CHECK_NEEDED`; the conventional-bank salmon
method is absent or non-actionable and cannot enter the final queue. Another
actionable lead remains, without false bank-stock or carried-ownership text.
Existing production passes unchanged.

The modified test compiles freshly and passes 4/4; the expanded resource,
observation, actionability, real-provider, final-safety, and primary-contract
boundary passes 48/48. Python passes 25/25. Production remains **199,817
`o200k_base` tokens**, 1,042,911 raw characters, 969,841 stripped characters,
and 28,090 lines across 71 files. This evidence adds no runtime source or
resource and does not treat the owner ceiling as an official Plugin Hub rule.

## Returning-Ironman unknown-bank golden scenario — 2026-12-14

P3.3 extends the same real reviewed-recipe selector and final queue to a
returning Ironman. With observed empty carried state and an unopened bank, raw
salmon remains `CHECK_NEEDED`; the conventional-bank recipe is absent or non-
actionable and cannot enter the final queue. Another actionable lead remains,
and compact text contains no stock, carried, Grand Exchange, or buy claim.
Existing production passes unchanged.

The modified test compiles freshly and passes 5/5; the expanded reviewed-
recipe, acquisition, account-mode, observation, real-provider, final-safety,
and primary-contract boundary passes 48/48. Python passes 25/25. Production
remains **199,817 `o200k_base` tokens**, 1,042,911 raw characters, 969,841
stripped characters, and 28,090 lines across 71 files. No account-mode policy
or executable logic moved to resources.

## Enabled-but-unobserved Group Storage golden scenario — 2026-12-14

P3.4 adds a test-only Group Ironman opt-in contrast through the reviewed
selector and global queue. With identical observed bank stock, disabling Group
Storage yields an actionable reviewed bow-cutting plan with explicit bank
retrieval and a verified safe acquisition step. Enabling still-unobserved Group
Storage makes the usable ownership surface incomplete; that plan becomes
absent or non-actionable and cannot enter the final queue. The disabled route
contains no Grand Exchange wording. Existing production passes unchanged.

The first focused run failed 1/6 because the test helper still hard-coded the
salmon recipe; making the fixture accept an explicit recipe filter exposed the
already-present verified bow candidates without changing runtime code. The
retained test passes 6/6 and the expanded reviewed-recipe/bow/acquisition/GIM/
storage/final-safety boundary passes 54/54. Python passes 25/25. Production
remains **199,817 `o200k_base` tokens**, 1,042,911 raw characters, 969,841
stripped characters, and 28,090 lines across 71 files.

## Returning-HCIM unknown-bank golden scenario — 2026-12-14

P3.5 adds a test-only Hardcore Ironman scenario through the reviewed selector
and global queue. Unknown bank evidence keeps the bank-loop recipe out of the
queue; another lead remains actionable and independently passes the shared
`CandidateSafetyPolicy` for the matching HCIM context. Compact text contains no
false stock, carried, Grand Exchange, or buy claim. Existing production passes
unchanged.

The modified test compiles freshly and passes 7/7; the expanded candidate-
safety, account-mode red-team, beta-safety, acquisition, observation, real-
provider, and final-queue boundary passes 60/60. Python passes 25/25.
Production remains **199,817 `o200k_base` tokens**, 1,042,911 raw characters,
969,841 stripped characters, and 28,090 lines across 71 files. The next slice
moves from profile repetition to mixed-resource quantity correctness.

## Exact mixed bank and Group Storage reviewed batch — 2026-12-14

P4.3 adds a test-only four-item reviewed batch split two from observed bank and
two from fresh Group Storage. The selector emits two retrieval steps totaling
exactly four, final guidance names both origins without GE wording, and the
reviewed recommendation cannot enter the queue when shared storage is stale or
the bank is unknown. Existing production passes unchanged.

The modified test compiles freshly and passes 8/8; the expanded aggregation,
acquisition, GIM/storage, preparation-presentation, item/dependency, and final-
queue boundary passes 75/75. Python passes 25/25. Production remains **199,817
`o200k_base` tokens**, 1,042,911 raw characters, 969,841 stripped characters,
and 28,090 lines across 71 files. A fresh complete corpus is the next gate
because five test-only golden scenarios have accumulated since P2.182.

## Fresh complete post-golden baseline — 2026-12-14

P0.7 freshly compiles all 71 production and 230 test sources against RuneLite
1.13.10, then executes the complete 214-class headless corpus. All **1,204/
1,204** tests pass with zero failures or errors; no JUnit `@Ignore` annotation
exists in the test tree. Python passes 25/25. This current run replaces the
saved P2.182 baseline for subsequent code-change decisions.

Production remains **199,817 `o200k_base` tokens**, 1,042,911 raw characters,
969,841 stripped characters, and 28,090 lines across 71 files. The five new
golden tests and their fixture refinement therefore add no Plugin Hub review
input. Coverage diagnostics from the fresh run identify verified combat-method
rows with empty action/location as the next evidence-driven quality question;
that investigation must distinguish safely hidden diagnostics from a real
player-facing guidance gap before changing production.

## Guidance responsibility census — 2026-11-28

An exact Universal Ctags span census under the owner-designated comment and
`o200k_base` boundary measures `GuidanceServices.java` at 15,848 tokens. Its
top-level responsibilities are adaptive guidance 4,022, universal guidance
3,613, combat guidance 2,515, variable guidance 2,257, sailing guidance 1,264,
recommendation guidance 1,171, method checklist guidance 760, and shared number
formatting 138. P2.39 already rejected the adaptive/universal shared-context
seam after concrete prototypes increased input by 97 and 31 tokens.

The largest independent remaining seam was the 962-token variable resolver.
It selects values for 11 reviewed profile kinds; individual branches measure
only 13–142 tokens and apply distinct access, observed-item, quest, account,
tool, alloy, construction-contract, farming-tier, and rendering rules. No
coherent duplicated responsibility reaches the 300-token retention gate.
Moving those branches into JSON would hide executable evidence policy, while a
shared flag/callback engine would relocate rather than remove it. Production
therefore remains unchanged at 199,998 exact tokens. A focused variable,
wiring, fallback, construction, and Guice boundary passes 26/26; P2.91 remains
the latest full code-change gate at 1,135/1,135.

### Combat-guidance consolidation gate

The next independent responsibility, `CombatGuidanceService`, measures 2,515
tokens. Its largest boundaries are observation/rendering 668, route selection
542, ranged supplies 253, general supplies 222, crab selection 178, and weapon
selection 159. Twelve repeated-looking `CombatRoute` constructor sites encode
different membership, build, method, level, quest, session, XP, and player-text
outcomes rather than duplicated policy.

Exact in-memory factories for those sites save only 82 tokens, or 94 with a
default-4.0 overload. Removing two unused private helper parameters saves 14;
caching the lowercased weapon grows input by four. Combining unrelated seams
still misses the 300-token gate, while converting branches to a table would
hide executable safety policy. Production remains unchanged at 199,998 tokens.
The focused combat/build/membership/account-pair/Guice boundary passes 32/32.
Missing direct coverage for F2P level bands, quest-aware crab fallbacks,
delegation identities, and ranged ammunition is the next size-neutral task.

### Combat-guidance route and ammunition regression boundary

Five test methods now pin fifteen outcomes that were previously inferred from
implementation: three F2P level routes; Sand, Ammonite, and Gemstone Crab
selection from quest/session evidence; Slayer delegation plus NMZ and F2P
giants identity; three matching ranged-ammunition paths; and charged, uncharged,
unobservable-charge, or missing-ammunition closure. Production remains
unchanged at 199,998 exact tokens.

All 226 test sources compile under Java 11 against the unchanged current
production classes. The focused combat/build/membership/account-pair/Guice
boundary passes 37/37, and the complete fresh headless corpus passes
1,140/1,140 across 210 test classes. This coverage supports later review but
does not justify the rejected 82–94-token route-factory abstraction.

### Recommendation-guidance test-constructor removal

The three-argument `RecommendationGuidanceService` constructor had seven
repository construction sites, all in tests, while Guice uses Lombok's complete
injected four-argument constructor. Its default readiness/catalog/preparation
graph now lives in `TestFixtures`, and the 84-token production convenience
constructor is removed. No runtime constructor or fallback order changed.

The same guidance/readiness/fallback/UIM/Guice boundary passes 62/62 before and
after. All 71 production and 226 test sources compile under Java 11, and the
complete fresh headless corpus passes 1,140/1,140. Exact production input falls
from 199,998 to **199,914 `o200k_base` tokens**. Raw/stripped input falls by 476
characters and eight lines to 1,043,883 / 970,800 / 28,154; secondary proxies
are 260,971 char/4 and 269,667 char/3.6.

### Remaining guidance/readiness constructor gate

The current explicit-constructor census is limited to guidance, readiness,
preparation, PvM readiness, overlays, and presentation. Ten complete explicit
bodies measure 5–53 tokens. Only the 23-token one-argument
`MethodPreparationService` constructor is test-only. Complete preparation and
readiness constructors, overlays, and Lombok-generated service/PvM constructors
are Guice boundaries; nested route/trial/choice/section constructors are live;
utility constructors prevent instantiation; and implicit loadout/profile
constructors remain Gson-compatible.

No coherent removable family reaches the 75-token gate, so production remains
199,914 exact tokens. The focused guidance/readiness/preparation/PvM/Moons/
overlay/presentation/Guice boundary passes 105/105. P2.95's all-source compile
and 1,140/1,140 full corpus remain the latest code-change evidence.

### Sailing unknown-quest actionability boundary

A new integration regression traces Pandemonium status through the real
training selector, requirement evidence, recommendation engine, actionability
policy, and final player queue. UNKNOWN, NOT_STARTED, and IN_PROGRESS produce a
typed unresolved quest check; COMPLETE verifies it. An UNKNOWN Sailing
candidate cannot lead and is absent from the final queue. The direct service
test that displays useful prerequisite guidance now uses explicit NOT_STARTED
evidence instead of an empty/UNKNOWN snapshot.

Production remains unchanged at 199,914 exact tokens. All 226 test sources
compile under Java 11, the focused boundary passes 31/31, and the complete
fresh headless corpus passes 1,141/1,141. No production fix was justified:
the existing typed evidence and final actionability boundaries already fail
closed.

### Sailing route-construction consolidation gate

`SailingGuidanceService` remains 1,264 exact tokens. The only complete
behavior-identical mechanical seam is removal of unused context from its three
private Barracuda, salvage, and courier helpers. Removing those parameters and
their call arguments saves 37 exact tokens. A readable shared salvage/courier
builder was also measured, but its seven inputs reduce the combined saving to
30 tokens; it does not centralize evidence or policy and makes the two reviewed
route identities less direct.

Neither prototype meets the 50-token retention gate, so no production or test
source changed. The headless Sailing/evidence/actionability/reader/membership/
construction/Guice boundary passes 54/54. Production remains **199,914
`o200k_base` tokens**, with 1,043,883 raw and 970,800 stripped characters across
71 files and 28,154 lines. P2.97's 1,141/1,141 full run remains the latest full
code checkpoint.

### Private-helper unused-parameter census

The JDK compiler AST found 21 parameters unused inside 14 private production
helpers. Complete declaration-and-call removal was measured per owning type.
The projected exact reductions are 37 tokens for Sailing guidance, 28 combat
guidance, 25 Slayer strategy, 15 training selection, 13 item requirements,
four separate eight-token owners, seven presentation tokens, and five
recommendation-intelligence tokens. Every owner is below the 75-token gate;
even all three unrelated guidance owners in one source file total only 73.

No signatures were changed or unrelated owners aggregated. The focused
cross-owner safety and composition boundary passes 135/135. Production remains
**199,914 `o200k_base` tokens**, 1,043,883 raw / 970,800 stripped characters,
and 28,154 lines across 71 files. P2.97's 1,141/1,141 run remains the latest
full checkpoint because this census changed no Java source.

### Slayer decision-construction consolidation gate

`SlayerStrategist.java` contributes 7,432 exact tokens across 37 methods. Its
15 decision-result expressions total 730 tokens and its 17 guidance expressions
total 619, but those sites own different assignment states, decisions, scores,
confidence, reward/offer/alternative payloads, risk handling, and player text.
The largest methods are task evaluation (812), task guidance (597), master
scoring (474), task value (419), and offer value (397).

Two real prototypes replaced the nine assigned-result sites that share null
reward/offer tails. A general assigned-result default and separate verified/
preparation defaults each save exactly 92 net tokens. Including all three
unused private Slayer parameters measured in P2.99 reaches only 117 tokens.
That remains below the 250-token gate, and more aggressive sharing would need
flags, callbacks, or data-driven executable policy. No source changed. The
focused Slayer/live-state/PvM/account-safety/provider/Guice boundary passes
86/86; production remains **199,914 `o200k_base` tokens** and P2.97's
1,141/1,141 run remains the latest full checkpoint.

### Unknown Slayer assignment actionability boundary

A final-queue integration regression now proves that absent live assignment
evidence is not converted into a guessed task or a no-task claim. The real
strategist/provider path emits one `verify:slayer-assignment` recommendation at
`CHECK_NEEDED`, with a concrete Turael/Aya observation step and an explicit
warning not to prepare task-specific gear. The shared actionability policy
permits that explicit safe verification to lead, and the final queue retains
the same identity.

No production Java changed, so exact review input remains **199,914
`o200k_base` tokens**. All 226 test sources compile under Java 11, the focused
boundary passes 87/87, and the complete freshly compiled headless corpus passes
1,142/1,142 across 210 classes.

### Incomplete Mortimer choice verification repair

Partial Mortimer choice evidence previously produced concrete safe guidance but
was tagged with the ordinary `slayer:choose-task` identity. Because the result
was CHECK_NEEDED, the shared actionability policy correctly refused that ID and
the verification action disappeared from the queue. A fail-first integration
test reproduced the mismatch.

Only the incomplete-choice path now uses `verify:slayer-choice`; complete
reviewed choices retain `slayer:choose-task`, ranked offer identity, and title.
The change adds 18 exact production tokens, moving review input from 199,914 to
**199,932 `o200k_base` tokens**. All 71 production and 226 test sources compile
under Java 11, the focused boundary passes 88/88, and the full headless corpus
passes 1,143/1,143. Raw/stripped input is 1,043,967 / 970,884 characters across
28,155 lines. This limited growth restores a safe executable verification and
does not expand feature scope.

### Slayer injected-construction consolidation

The no-argument `SlayerStrategist` and `SlayerCandidateProvider` constructors
had only repository test callers. Guice uses and reflection tests pin the
complete four-dependency strategist and one-dependency provider constructors.
The strategist now uses the existing Lombok injected required-arguments pattern;
test-owned default catalogs and services moved to `TestFixtures`.

Exact production input falls 151 tokens from 199,932 to **199,781
`o200k_base` tokens**, matching the in-memory prototype. Raw and stripped Java
fall 781 characters and 24 lines to 1,043,186 / 970,103 characters and 28,131
lines. All 71 production and 226 test sources compile under Java 11, the
identical focused boundary passes 88/88 before and after, and the complete
headless corpus passes 1,143/1,143.

### Unreviewed Slayer task final-queue boundary

A synthetic future assignment with an observed name/count but no reviewed
mechanics or strategy now has an end-to-end regression. The strategist returns
PREP_FIRST/CHECK_NEEDED with no task profile, alternative, reward, or offer;
guidance requires live-interface verification and explicitly forbids assuming
protection, weapon, or supplies. The provider's existing
`prepare:slayer-task` identity can lead only as that concrete preparation
check, and the final queue preserves it.

No production Java changed. Review input remains **199,781 `o200k_base`
tokens**. All 226 test sources compile under Java 11, the focused boundary
passes 89/89, and the full freshly compiled headless corpus passes 1,144/1,144
across 210 classes.

### Safe recurring-opportunity preparation

A timer-ready recurring opportunity with verified hard prerequisites and only
ordinary carried setup remaining previously produced concrete CHECK_NEEDED
guidance under an ordinary `opportunity:*` identity. The centralized policy
correctly hid that identity, so the player received an inventory fallback
instead of the safe preparation action.

Herb and birdhouse opportunities now receive a `prepare:opportunity:*`
identity only after P2P membership and their hard access, quest, and level
gates are verified. Unknown access or Bone Voyage evidence remains suppressed,
and promoted preparation IDs normalize back to the original opportunity solely
for sidebar deduplication. Exact production input grows 217 tokens from 199,781
to **199,998 `o200k_base` tokens**. All 71 production and 226 test sources
compile under Java 11, the focused boundary passes 53/53, and the complete
fresh headless corpus passes 1,145/1,145 across 210 classes. The two-token
ceiling margin requires another bounded reduction before discretionary growth.

### Recurring-opportunity promotion consolidation

The three opportunity types eligible for global promotion previously selected
their action and location through separate switches, and the herb route was
traversed once for location rendering and again for ordinary-setup safety.
Promotion deduplication also allocated a normalized-ID set solely to remove the
matching small sidebar entry.

One explicit switch now owns each supported action/location pair and reuses the
verified herb route. Exact original and `prepare:` recommendation identities
remove their matching opportunity directly. Unsupported types remain
sidebar-only, and all safety classification stays in the existing shared gate.
Exact input falls 165 tokens from 199,998 to **199,833 `o200k_base` tokens**;
raw and stripped Java each fall 870 characters and 28 lines. The identical
focused boundary passes 53/53 before and after, all Java sources compile under
Java 11, and the complete fresh corpus passes 1,145/1,145 across 210 classes.

### Prepared-timer registration consolidation gate

The eight explicit recurring-timer registrations repeat the same helper call,
but each call is also the direct reviewed binding of timer ID, opportunity type,
player title, and source order. A typed immutable definition table plus loop was
measured at 360 exact tokens versus 387 for the current calls and helper: only
27 tokens saved. Removing the always-empty preparation parameter saves less.

Parallel arrays, ordinal coupling, and `Object...` alternatives were rejected
because they weaken type safety or obscure binding drift. No Java source
changed. Production remains **199,833 `o200k_base` tokens**; the expanded
opportunity/membership/promotion boundary passes 55/55, and P2.106's fresh
1,145/1,145 corpus remains the latest full code checkpoint.

### Complete prepared-timer registration contract

A test-only matrix now pins all eight prepared timer IDs, types, titles, source
order, readiness, confidence, empty preparation, and unverified setup. The same
observed-ready map produces no entries for F2P or unknown membership. Existing
production already satisfies the contract, so review input remains **199,833
`o200k_base` tokens**. All 226 test sources compile, the focused boundary passes
56/56, and the complete fresh corpus passes 1,146/1,146 across 210 classes.

### Prepared-timer final safety matrix

The eight prepared timers now run through the real `StrategyEngine` sidebar
safety boundary in a test-only matrix. Standard P2P retains all eight; a
verified skiller excludes the two potentially irreversible entries; a verified
combat-only account also excludes the two Farming-XP entries; F2P and unknown
membership retain none. Existing production already satisfies the contract.
Review input remains **199,833 `o200k_base` tokens**. All test sources compile,
the focused boundary passes 64/64, and the complete fresh corpus passes
1,147/1,147 across 210 classes.

### Recurring-opportunity safety ownership consolidation

`StrategyEngine` previously reconstructed safety from each opportunity type
even though `Opportunity` already stores typed safety evidence. Prepared timers
now receive shared immutable Farming-XP, harmless, or potentially irreversible
evidence when created; herb, birdhouse, and clue construction already supplied
their own evidence. Filtering and promoted recommendations consume that stored
contract directly, removing the downstream switch and repeated allocations.

The first full-file version saved 71 tokens and was not accepted below the
75-token gate. Concise domain constant names produce a retained **101-token**
reduction, from 199,833 to **199,732 `o200k_base` tokens**. Raw and stripped
Java each fall 618 characters and 21 lines. All Java sources compile, the
identical focused safety boundary passes 64/64, and the complete fresh corpus
passes 1,147/1,147 across 210 classes.

### Clue-step setup consolidation gate

Clue opportunities and global candidates share item, spade, light, and enemy
evidence, but intentionally render Wilderness and STASH information differently:
the sidebar carries an observable preparation list while candidate guidance
separates supplies from execution notes. A typed shared base-setup helper saves
only 28 exact tokens. Combining readiness and safety helpers still misses the
75-token gate and would move recommendation policy into a state DTO.

No Java source changed. Production remains **199,732 `o200k_base` tokens**;
the clue membership/provider/opportunity/final-safety boundary passes 44/44,
and P2.110's fresh 1,147/1,147 corpus remains the latest full checkpoint.

### Clue opportunity/candidate consistency contract

A test-only all-features clue step now proves both renderers retain shared item,
spade, light, and enemy evidence while preserving their distinct contracts:
candidate supplies/location plus Wilderness/STASH notes, and sidebar-observable
Wilderness/STASH preparation entries. Both remain CHECK_NEEDED and potentially
irreversible. Existing production already passes, so review input remains
**199,732 `o200k_base` tokens**. All test sources compile, the focused clue
boundary passes 45/45, and the complete fresh corpus passes 1,148/1,148.

### Hardcore/UIM Wilderness-clue safety contract

A test-only final-queue regression now distinguishes the same dangerous hard
Wilderness clue for Hardcore Ironman and UIM. Hardcore cannot receive the
potentially irreversible candidate even when Wilderness is enabled. A standard
UIM with Wilderness disabled retains only the explicit inventory-hold action,
with no conventional-bank or owned/available-supply claim. The fixture had
incorrectly encoded UIM as type code 4 (Group Ironman); it now resolves the
authoritative code through `AccountMode.fromTypeCode` and uses standard stats
so restricted-build policy does not mask account-mode behavior.

No production source changed. Exact input remains **199,732 `o200k_base`
tokens**. All test sources compile, the focused clue/account-safety boundary
passes 51/51, and the complete fresh corpus passes 1,149/1,149 across 210
classes.

### Account-mode fixture type-code integrity

All 117 test-side `AccountSnapshot` construction sites were audited against
`AccountMode.fromTypeCode`, emphasizing UIM, Hardcore, group, and unknown-mode
fixtures. No further literal named-mode mismatch remains after the clue fixture
repair. Two infrastructure fixtures used `mode.ordinal()` as the RuneLite type
code; they now resolve the code through the authoritative mapping, eliminating
the only test-side enum-order coupling found without changing production.

Exact production input remains **199,732 `o200k_base` tokens**. All 226 test
sources compile, the focused account-mode/resource/safety boundary passes
44/44, and the complete fresh corpus remains 1,149/1,149 across 210 classes.

### Production account-mode decoding audit

Every production read of the account type code was traced. All safety,
recommendation, resource, Slayer, storage, and guidance decisions decode via
`AccountMode.fromTypeCode` or `AccountMode.from`; there is no raw integer policy
comparison or enum-ordinal decoding. The assembler's raw comparison only
invalidates caches when the observed type changes, while the recurring-pressure
service uses the code only in an identity key. The remaining integer switch in
`AccountReader` formats the account label and does not decide policy.

No Java source changed. Exact production input remains **199,732
`o200k_base` tokens**. The focused affected boundary passes 105/105;
P2.114's fresh 1,149/1,149 corpus remains the latest full checkpoint.

### Live account-mode reader contract

A test-only mocked-client matrix now drives `AccountReader` through RuneLite
type codes 0–6 plus unknown code 99 with all other observations fixed. It pins
the raw code, exact player-facing label, `AccountMode.from` result, P2P credit
classification, and stable identity for every row. Unknown remains visibly and
semantically unknown. Existing production passes unchanged.

Exact production input remains **199,732 `o200k_base` tokens**. All 227 test
sources compile, the focused live-reader/lifecycle/safety boundary passes
23/23, and the complete fresh corpus passes 1,150/1,150 across 211 classes.

### Account-mode label ownership consolidation gate

Two typed prototypes were measured: enum-owned labels with the current decoder,
and enum-owned code plus label with bounded lookup. Both remove the reader's
display switch and preserve bundled text, exact labels, unknown handling, and
Java 11 behavior. Both measure **7,263 exact tokens** and 33,723 stripped
characters for `DomainTypes.java`, identical to the current file. Reduced line
count is not a review-size reduction, so neither design is retained.

Production remains **199,732 `o200k_base` tokens**. The unchanged 23-test live
reader/lifecycle/safety boundary passes; P2.116's fresh 1,150/1,150 corpus
remains the latest full checkpoint.

### Live membership evidence contract

The mocked live-reader boundary now varies only membership evidence. Positive
account credit proves P2P without a members world; a members world proves P2P
with zero credit; zero credit with an empty or unavailable world set yields
observed F2P. Higher-layer unknown membership remains a separate missing-account
state and its fail-closed tests remain intact.

No production source changed. Exact input remains **199,732 `o200k_base`
tokens**. All 227 test sources compile, the focused membership/lifecycle/safety
boundary passes 28/28, and the complete fresh corpus passes 1,151/1,151 across
211 classes.

### PlanningEngines single-use forwarding audit

Thirty-two private methods have one production call, but none is a pure
forwarder: large methods own substantive domain behavior and small methods name
normalization, overflow, evidence, or fail-closed rules. The longest removable
signature is only 45 tokens. An exact prototype inlining the strongest simple
guard wrapper, `dependencyResolution`, changes `PlanningEngines.java` from
9,238 to 9,238 exact tokens and changes stripped characters by zero while
removing five physical lines. It is rejected.

Production remains **199,732 `o200k_base` tokens**. The unchanged affected
quest/resource/opportunity/recommendation boundary passes 61/61; P2.118's fresh
1,151/1,151 corpus remains the latest full checkpoint.

## Remaining fixed item-requirement census — 2026-11-27

All 22 `item(...)` calls still embedded in `RequirementEvidenceEngine` were
parsed with balanced call boundaries and measured exactly. They total 616
tokens: 43 for special Runecraft routes, 202 Magic, 28 Sailing, 135 Fishing,
43 Hunter, and 165 Construction. The common helper adds 45 tokens, but no
single family can remove it while the other families remain.

Even an unsafe optimistic union of every unrelated family misses the edit gate:
the shortest measured direct resource lookup costs nine tokens per call, so 22
replacements consume 198 tokens and leave at most 463 removable tokens from the
616 calls plus 45-token helper. That bound excludes the additional Java needed
for catalog access, validation, wiring, and dynamic Magic/Construction branch
semantics. No production/test source changed. Production remains **203,258
`o200k_base` tokens**, 1,058,718 raw characters / 264,680 char/4, and 985,711
stripped characters / 273,809 char/3.6. All 14 Python audit tests pass.

## Goal-dependency traversal consolidation gate — 2026-11-27

The seven methods owning or wrapping the four apparent quest traversals total
1,362 exact tokens. Two raw graph operations are already centralized:
`questPath` delegates cycle-safe prerequisite discovery to `QuestGraphs.path`,
and `requiredQuestNames` delegates cycle-safe set discovery to
`QuestGraphs.collect`. Their remaining 337 tokens implement goal/status and
player-facing path policy rather than another traversal engine.

The two remaining recursive bodies total 546 tokens but intentionally have
opposite aggregation semantics. Reward reachability is an all-prerequisites
proof with completed-node skipping, unknown/cycle rejection, and bounded skill
gaps. Skill provenance searches incomplete known branches and chooses the
strongest unmet requirement while preserving its player-facing path. A typed
callback prototype preserving both contracts measured 680 tokens: 229 for the
generic traversal/interface, 219 for the reward policy, and 234 for the skill
policy. It therefore increases production input by 134 tokens before trying to
parameterize active-versus-seen cycles, started prerequisites, target matching,
or first-path-versus-all-node aggregation. No production/test source changed.
The focused provenance/Foundation/Moons boundary passes 45/45; exact production
input remains **203,258 `o200k_base` tokens** and all 14 Python audit tests pass.

## Progression-upgrade declarative boundary — 2026-11-27

`ProgressionUpgradeCandidateProvider` measures 3,704 exact tokens, but its
largest individual rule is Bowfa at 551 tokens. The remaining rule bodies range
from 218 to 393 tokens; the three-record quest-reward family plus its shared
evaluator is 364. Their eligibility, account-mode acquisition, observed/UIM
ownership, restricted-build, verified economy, goal weighting, confidence, and
Hardcore/death-storage decisions are distinct executable policy.

The repeated declarative fragments are too small for an independent migration:
the three quest-reward calls total 107 tokens, their record assembly is 136,
and all twelve ownership-alias calls total 252. The broadest deliberately
optimistic prototype moved all recommendation-copy variants behind a validated
catalog and dynamic renderer. Its model/catalog/emitter scaffold measured 293
tokens and thirteen policy call sites 312, replacing 1,074 tokens of current
`add(...)` calls plus helper for a best-case 470-token removal. This excludes
real provenance, template-domain validation, injection wiring, and preservation
of the existing player-text catalog, so it is an upper-bound prototype rather
than a viable edit. No production/test source changed. The focused upgrade,
account-mode, safety, ranking, and UIM boundary passes 37/37; exact production
input remains **203,258 `o200k_base` tokens** and all 14 Python audit tests pass.

## Slayer strategist/catalog responsibility audit — 2026-11-27

`SlayerStrategist` measures 7,573 exact body tokens, but the three existing
resources already own 10 master records, 147 task-mechanics records, and 147
task-strategy records. Recursive comparison of every JSON string with Java
literals found only the `mortimer` master ID in common. Task identities,
locations, protection items, Iron objectives, strategic weights, alternatives,
and reviewed risk are not duplicated in the decision service.

The 1,085-token catalog-guidance stage is executable live policy for observed
ownership, UIM retrieval, Iron sourcing, group storage, actual task location,
equipped weapon/style, carried healing, and actionable text. The 1,039-token
scoring stage applies mode, intent, account type, goals, risk, points, streaks,
and preferences to catalog properties. Neither is a second catalog. Remaining
embedded identities form two independent sub-gate families: food ranking and
self-source thresholds total 354 tokens; weapon recognition and style total
499. Each is below the 750-token gate even before replacement, so they were not
combined merely to manufacture a larger migration. No production/test source
changed. The full focused Slayer/catalog/account-safety/injection boundary
passes 60/60; exact production input remains **203,258 `o200k_base` tokens**
and all 14 Python audit tests pass.

## Training-method selector stage audit — 2026-11-27

`TrainingMethodSelector` measures 3,328 file tokens. Its 1,099-token ranked
pipeline separates a 59-token legal filter, 266-token reviewed-readiness and
strategy setup, 413-token per-recipe evidence/ranking stage, and 155-token final
feasibility/order/output stage. The supporting catalog merge/deduplication,
readiness scoring, account/UIM strategy fit, confidence, comparison, and
explanation responsibilities each measure 38–408 tokens.

Reviewed Method Intelligence already bypasses legacy requirement evidence;
unreviewed methods still require that fallback. `MethodReadinessService`
produces recipe feasibility and typed checks, while the selector separately
owns strategy/session ranking, legacy confidence, hard-requirement tiers,
economics, deterministic ordering, and comparison explanations. Moving those
responsibilities into readiness would recreate the selector around nullable
legacy candidates rather than remove an equivalent stage. No coherent duplicate
reaches the 750-token gate, so no production/test source changed. A fresh unique
selector/readiness/account-mode/actionability/tournament boundary passes 84/84;
an earlier accidental duplicate suite execution is explicitly excluded. Exact
production input remains **203,258 `o200k_base` tokens** and all 14 Python audit
tests pass.

## Sidebar Swing-construction consolidation gate — 2026-11-27

`OsrsStrategistPanel` measures 6,653 file tokens. Its existing factories already
centralize buttons, card borders/layout, wrapping text areas, fixed-width wrap
measurement, labels, muted labels, and eyebrows. The largest remaining builder,
the 747-token recommendation card, uniquely owns icon, progress, details/risk,
feedback controls, and listeners. Other section builders are only 118–209
tokens and have distinct visibility and lifecycle contracts.

The only behaviorally identical remaining family is construction and two-item
updates for Alternatives and Opportunities. Those spans total 447 tokens. A
concrete shared pair-card/pair-update prototype measures 238 tokens, a 209-token
best-case saving before restoring different empty-state clearing, repaint, and
trailing-gap behavior. It cannot meet the 750-token gate even at zero
replacement cost, so no UI abstraction was retained. A malformed first test
command named a nonexistent class and stopped at argument parsing; it is not
product evidence. The corrected unique UI/presentation/accessibility/DO NEXT
boundary passes 52/52. No production/test source changed; exact production
input remains **203,258 `o200k_base` tokens** and all 14 Python audit tests pass.

## Compact/detailed presentation consolidation gate — 2026-11-27

`Presentation` measures 3,184 file tokens. Compact HTML composition is 405
tokens and optimizes the sidebar for goal/risk, method identity, immediate
preparation/action, concise supplies/location, and at most two hard gates.
Detailed section composition is 754 tokens and preserves comparisons, next
unlock, every setup step, the full post-setup action, needed/where/current/next
sections, and its four-section contract. It is only four tokens above the edit
gate before charging any replacement.

Their different ordering, truncation, early return, and completeness rules make
a mode-flag renderer a relocation of two policies, not a consolidation. Shared
goal, risk, unresolved-check, needed-state, sentence compaction, method header,
escaping, break, and plain-text logic is already extracted; remaining helpers
are 24–219 tokens. No semantically identical 750-token family exists. No
production/test source changed. Every direct presentation consumer plus sidebar,
release-control, and accessibility coverage passes 115/115; exact production
input remains **203,258 `o200k_base` tokens** and all 14 Python audit tests pass.

## Post-catalog PvM readiness evaluator audit — 2026-11-27

`PvmReadinessAnalyzer` measures 3,317 file tokens. Its 1,020-token main loop is
an encounter state machine spanning prior blocked evidence, exact versus generic
profiles, skill and quest floors, styles, supplies, access items, equipment
slots, UIM warnings, and confidence—not repeated group evaluation.

The scan helpers have distinct positive-evidence contracts. Food uses an exact
cooked whitelist; restoration counts carried potions; ammunition merges carried
items with the ammo slot; runes can use an observed carried rune pouch; exact
weapon groups can include inventory but reject noted/components/broken/style
false positives; generic weapons require weapon-slot provenance; armour requires
an exact slot and allowed terms. Generic weapon recognition is 339 tokens and
food quantity/recognition 263, only 602 even if incorrectly combined and removed
for free. Exact weapon-option evaluation is 379 tokens and slot evaluation 145,
with incompatible inputs and aggregation. No coherent equivalent family reaches
750. No production/test source changed. The complete focused PvM/Moons/account-
safety/injection boundary passes 75/75; exact production input remains
**203,258 `o200k_base` tokens** and all 14 Python audit tests pass.

## ItemIndex scan/source consolidation gate — 2026-11-27

`ItemIndex` measures 2,969 file tokens. Usable and restricted source collection
is already centralized, preserving inventory/equipment, non-UIM bank, opted-in
observed Group Storage, verified safe storage, and verified retrieval-only UIM
storage as separate evidence surfaces.

The six usable/restricted ID/name/class entry points total 503 tokens and their
three exact-ID, normalized-name, and typed-class matchers total 366. An
optimistic predicate scanner preserving noted/null/quantity/overflow rules,
source scope, exact matching, class exclusions, and all public wrappers measures
504 tokens versus the current 869: only 365 removed before callback overhead
and review cost across 39 production consumers. The usable/restricted source
collectors total only 324 and differ precisely at the UIM immediate-versus-
retrieval boundary. No coherent family reaches 750. No production/test source
changed. The item/resource/Group Storage/UIM/account-mode boundary passes
117/117; exact production input remains **203,258 `o200k_base` tokens** and all
14 Python audit tests pass.

## Observed-state slot/assembler merge consolidation gate — 2026-11-28

`ObservedStateStore` measures 884 exact tokens and its 16 typed fields,
synchronized accessors, and atomic clear body account for 738. The six direct
live-or-remembered assembler ternaries add 139. Rune-pouch, combat-achievement,
clue, PvM, Farming, Group Storage, and POH paths have distinct merge, mode, or
update semantics and are not generic preference operations.

An optimistic type-parameterized slot prototype covering all 16 values,
synchronized get/set/clear, complete clearing, and generic live preference costs
375 tokens. Against the entire 877-token mechanical family it can remove at
most 502 tokens before any of 21 production consumers are rewritten. Exposing
slots or adding wrapper accessors would reduce that saving and weaken
encapsulation or clarity. The 750-token gate fails, so no production/test source
changed. The observed-state/assembler/storage/account-mode/PvM/lifecycle/
injection boundary passes 50/50. Exact production input remains **203,284
`o200k_base` tokens** and all 14 Python audit tests pass.

## Restricted-build safety ownership consolidation gate — 2026-11-28

`AccountBuildPolicy` is the existing central detector and legal-progression
policy and measures 2,099 exact comment-stripped tokens. The apparent build
surfaces outside it are 219 tokens in final candidate handling, 347 in quest
reward safety, and 381 in training-method/account-mode admission. Their 947
combined tokens are not duplicate enforcement: final candidates must fail
closed on membership, unknown/Hardcore irreversible risk, UIM banking,
execution, and storage; quests use reviewed fixed/reward-XP allowlists; methods
add membership, Wilderness, Hardcore, UIM, and irreversible mode gates.

The equivalent core is already delegated to `AccountBuildPolicy`: candidate
skill XP calls `allowsSkill`, methods call `allowsMethod`, and quests call
`effectiveBuild`. Those three call sites total only 44 tokens. A facade would
retain the distinct evidence types and bodies while merely renaming the calls,
so it has no plausible reduction and cannot reach the 750-token gate. No
production/test source changed. The focused build/quest/method/final-safety/
Moons/injection boundary passes 90/90; exact production input remains **203,284
`o200k_base` tokens** and all 14 Python audit tests pass.

## Plugin lifecycle/reset/refresh consolidation gate — 2026-11-28

`OsrsStrategistPlugin` measures 6,195 exact comment-stripped tokens. Startup,
shutdown, and profile-change methods total 762, but startup constructs and
registers UI state rather than clearing it. The only plausible shared reset
pair—shutdown and profile change—totals 485 tokens before any helper or call
sites and differs on progress archival, overlay/navigation teardown, fresh
profile loading, and deferred login refresh.

Immediate reranking and full client-thread refresh total 889 tokens, but only
147 tokens of evaluation/state-update copies and at most 210 tokens of broad
render candidates overlap. Full refresh uniquely owns live assembly, logged-out
state, profile/progress synchronization, milestone completion and persistence,
and account/goal/strategy rendering; immediate reranking reuses observed state
and may originate on EDT. Even deleting all 357 candidate tokens for free misses
the 750 gate. Pending/interval consumers total 275, the three guidance update
paths 302, and overlay registration/removal 100. No production/test source
changed. The focused lifecycle/queue/config/overlay/construction/injection/
compliance/UI boundary passes 44/44; exact production input remains **203,284
`o200k_base` tokens** and all 14 Python audit tests pass.

## Production-wide exact clone census — 2026-11-28

A rolling lexical census scanned all 71 comment-stripped production files and
163,392 Java lexical tokens. Exact 10-, 20-, and 50-token windows were extended
to maximal matches, overlapping occurrences were rejected, and each family's
conservative removable upper bound was the sum of its occurrence-level
`o200k_base` counts minus the largest retained occurrence.

No exact family reaches the 750-token gate. The global maximum is 585 tokens
for 46 occurrences of the Lombok/Guice declaration pair `@Singleton` plus
`@RequiredArgsConstructor(onConstructor_ = @Inject)`; it is declaration
metadata, not executable duplication, and cannot move behind a helper. The
largest executable-shaped result is the candidate-provider signature/list/null-
guard prefix at a 405-token upper bound across ten providers. Its interface
signatures remain necessary and provider account-evidence rules diverge, so its
actual removable body is smaller. Overlapping context/account guards are 384,
empty-list construction 296, account-mode derivation 230, Hardcore checks 240,
`hasText` 134, strategy-context/value signatures 126, and imports 140. Switch
labels and value-object boilerplate are below the same 585-token global bound.
No production/test source changed. The focused provider/final-queue/account-
mode/injection boundary passes 117/117; exact production input remains **203,284
`o200k_base` tokens** and all 14 Python audit tests pass.

## Method-bounded normalized clone census — 2026-11-28

A body-only census analyzed 1,552 concrete methods and 144,594 method lexical
tokens. Method-local identifiers were normalized consistently by first use and
literals by kind, while types, invoked method names, known fields, member
accesses, operators, control flow, and method boundaries remained significant.
Interface declarations without bodies were excluded rather than attached to a
following class.

At a 30-token window, the largest conservative removal is only 378 tokens for
the candidate-provider signature/list/context prefix. A 15-token pass reports
an apparent 827-token maximum, but it is 51 overlapping sequences of
`get(NUM)` calls from unrelated player-text constructions. Normalization erased
the IDs and argument positions that distinguish actions, supplies, locations,
reasons, and safety notes; combining them would introduce a template/data layer,
not remove an equivalent algorithm. Other literal-list shapes are the same
artifact. Excluding them, context/account guards are at most 384, the provider
prefix 378, null-safe account-mode derivation 230, and route/result construction
below 315. No equivalent normalized algorithm reaches 750, so no production/
test source changed. The focused final-queue/provider/guidance/product/injection
boundary passes 32/32; exact production input remains **203,284
`o200k_base` tokens** and all 14 Python audit tests pass.

## Null-safe account-mode derivation consolidation — 2026-11-28

Fourteen behaviorally identical nullable conversions from `GameData` or
`AccountSnapshot` repeated the same `UNKNOWN` fallback plus `fromTypeCode`
mapping. `AccountMode.from(AccountSnapshot)` and `AccountMode.from(GameData)`
now own that derivation. Direct conversions in contexts that already require a
non-null account remain unchanged, so their failure contracts were not silently
broadened.

Exact production input falls 240 tokens, from 203,284 to **203,044
`o200k_base` tokens**. Raw Java falls 1,306 characters and 16 lines to
1,057,628 characters / 28,476 lines; regex-comment-stripped input falls 1,306
characters to 984,545. Fresh Java 11 compilation covers all 71 production and
226 test sources, the focused account-mode/safety boundary passes 52/52, the
fresh direct headless corpus passes 1,130/1,130, and all 14 Python audit tests
pass. The result is 3,044 above the internal ceiling and 5,148 below the
208,192 baseline.

## Hardcore account-mode classification consolidation — 2026-11-28

Twelve positive checks and one exact negative complement repeated the same
`HARDCORE_IRONMAN`/`HARDCORE_GROUP_IRONMAN` classification. The enum now owns
that property through `isHardcore()`. Unknown-mode handling and the distinct
Wilderness, build, irreversible-effect, method, resource, and provider policies
remain local; the change moves no risk rule or threshold.

Exact production input falls 236 tokens, from 203,044 to **202,808
`o200k_base` tokens**. Raw Java falls 1,019 characters and 8 lines to 1,056,609
characters / 28,468 lines; regex-comment-stripped input falls 1,019 characters
to 983,526. Fresh Java 11 compilation covers all 71 production and 226 test
sources, the focused Hardcore/account-mode/final-safety boundary passes 81/81,
the fresh direct headless corpus passes 1,131/1,131, and all 14 Python audit
tests pass. The result remains 2,808 above the internal ceiling.

## Ultimate Ironman classification consolidation — 2026-11-28

The production census found 81 qualified `ULTIMATE_IRONMAN` references: 78
identity comparisons and three legitimate uses as data. The enum now owns exact
classification through descriptive `isUltimateIronman()`. All comparisons were
replaced; two explicit policy arguments and one supported-mode removal remain
constants. Receivers were already non-null enum values or `fromTypeCode`
results, and the distinct storage/method/provider policies remain local.

Exact production input falls 351 tokens, from 202,808 to **202,457
`o200k_base` tokens**. Raw Java falls 1,055 characters and 5 lines to 1,055,554
characters / 28,463 lines; regex-comment-stripped input falls 1,055 characters
to 982,471. Fresh Java 11 compilation covers all 71 production and 226 test
sources, the focused UIM/storage/safety boundary passes 148/148, the fresh
direct headless corpus passes 1,132/1,132, and all 14 Python audit tests pass.
The result remains 2,457 above the internal ceiling.

## Membership-classification consolidation gate — 2026-11-28

The census found 56 comparison occurrences on 55 lines: 39 against `P2P`, 11
against `F2P`, and 6 against `UNKNOWN`. Twenty-five additional constants are
values/defaults rather than comparisons. A descriptive three-predicate enum
prototype replaced every comparison but added 30 exact tokens. The only
reducing subset, `hasMembersAccess()` over P2P comparisons, removed just 30
tokens and missed the 100-token materiality floor. Short acronym variants were
not clearer and did not improve the exact tokenizer outcome.

No production/test source changed. The focused unknown/F2P/P2P access,
candidate, quest, method, resource, and guidance boundary passes 104/104; all
14 Python audit tests pass. Exact input remains **202,457 `o200k_base`
tokens**, preserving explicit `UNKNOWN != P2P` fail-closed decisions.

## Proven account-mode conversion consolidation — 2026-11-28

Twenty-one direct account-type-code conversions remained after the nullable
derivation work. Seventeen had a dominating account guard, an earlier verified
access decision, or a prior dereference and now use the existing typed
`AccountMode.from(GameData)`/`from(AccountSnapshot)` boundary. Three Slayer
guidance calls and one universal resource-coverage call lack local proof and
remain direct rather than masking an invariant failure as `UNKNOWN`.

Exact production input falls 105 tokens, from 202,457 to **202,352
`o200k_base` tokens**. Raw Java falls 568 characters and 7 lines to 1,054,986
characters / 28,456 lines; regex-comment-stripped input falls 568 characters
to 981,903. All 71 production and 226 test sources compile under Java 11, the
identical focused boundary passes 87/87 before and after, the fresh direct
headless corpus passes 1,132/1,132, and all 14 Python audit tests pass. The
result remains 2,352 above the internal ceiling.

## Single-use private-wrapper consolidation gate — 2026-11-28

A balanced Universal Ctags census found 590 private non-constructor methods.
Of these, 281 unique-name methods have one lexical source call and 53 contain at
most two statements. Those 53 total 3,317 complete-method tokens, but most own
named safety, parsing, routing, arithmetic, UI, catalog, or player-guidance
behavior rather than forwarding.

The strict alias-like set is only seven methods / 274 complete tokens: two clue
identity predicates, one presentation append helper, one catalog insertion
helper, two PvM carried-quantity aliases, and one sidebar goal-context delegate.
They span five unrelated responsibilities; the largest coherent alias family
is 59 complete tokens. Real inlining must retain the bodies/call expressions,
so even the 274-token zero-cost union cannot yield a 250-token coherent net
removal. No production/test source changed. The focused owner boundary passes
66/66, all 14 Python audit tests pass, and exact input remains **202,352
`o200k_base` tokens**.

## Validated UIM storage-mechanics catalog migration — 2026-11-28

The production-wide static-table census found only two Java fields above 500
tokens, and both are RuneLite `VarbitID` binding maps that must remain visible
to compilation and review. The largest complete pure-data responsibility was
the six-record UIM storage-mechanics table. It now uses the existing bundled
`IndexedCatalog` pipeline; its executable classification, dangerous-storage,
generic-death-storage, and live evidence gates remain in Java.

Initialization rejects missing or duplicate identities, an incorrect record
count, incomplete eligible rules, absent risk/source/display data, and generic
death-storage eligibility. Existing page-level Wiki provenance is recorded as
`PARTIAL` because it is reviewed but not revision-pinned. The new catalog is
5,937 bytes and its freshness manifest record is 292 bytes; this resource
growth is disclosed separately and contains declarative facts, not executable
policy.

Exact production input falls 501 tokens, from 202,352 to **201,851
`o200k_base` tokens**. Raw Java falls 2,150 characters and 62 lines to 1,052,836
characters / 28,394 lines; regex-comment-stripped input falls 2,150 characters
to 979,753. All 71 production and 226 test sources compile under Java 11, the
focused boundary passes 39/39 before and after, the fresh direct headless corpus
passes 1,132/1,132, all 14 Python audit tests pass, and the freshness validator
accepts 16 families. The result remains 1,851 above the internal ceiling.

## Catalog-derived identity-set consolidation gate — 2026-11-28

The remaining PvM curated-readiness set is 281 exact tokens and contains 35
identities. It exactly matches the existing reviewed support scope represented
by `pvm:lunar_chests` plus the final 34 preparation records from Brutus through
The Whisperer. An optimistic activity-record flag plus lookup/count replacement
costs 97 tokens, so its maximum projected Java reduction is 184 before required
cross-catalog validation.

The unrelated conventional-bank-loop fallback is 237 exact tokens and contains
32 method identities used only when reviewed banking evidence is absent. An
optimistic typed metadata replacement costs 46 tokens, projecting 191 tokens
before constructor and catalog validation. Combining the two unrelated domains
would project only 375 tokens and obscure their separate safety ownership. No
production, test, or resource source changed. The focused current-tree boundary
passes 74/74, all 14 Python audit tests pass, and exact production input remains
**201,851 `o200k_base` tokens**.

## PvM curated-readiness support marker consolidation — 2026-11-28

The 35-identity Java set duplicated declarative support scope already owned by
the activity catalog. Each owning activity record now carries a boolean marker;
case-insensitive lookup, the exact count, generic false results, and the existing
RuneLite identity-drift behavior are unchanged. Construction additionally
rejects any marked activity without an existing preparation profile, while the
shared activity loader retains null/duplicate-key rejection.

Exact production input falls 161 tokens, from 201,851 to **201,690
`o200k_base` tokens**. Raw and regex-comment-stripped Java each fall 350
characters to 1,052,486 and 979,403; production remains 28,394 lines. The 35
explicit markers add 1,295 resource bytes and contain support-scope metadata,
not readiness thresholds or executable policy. All 71 production and 226 test
sources compile under Java 11, the identical focused boundary passes 60/60
before and after, the fresh direct headless corpus passes 1,132/1,132, all 14
Python audit tests pass, and freshness/JSON/diff validation is green. The result
remains 1,690 above the internal ceiling.

## Conventional-bank fallback ownership consolidation — 2026-11-28

All 32 fallback identities resolve to method records across the legacy,
expanded, and F2P-baseline catalogs. Four identities have two owners; all 36
records now carry the same method-owned marker and a regression rejects future
duplicate disagreement. The Java identity set is removed. Explicit reviewed
banking evidence still overrides the fallback, so reviewed local processing is
not reclassified as a conventional loop, while unknown accounts and UIM remain
excluded when the effective mode is conventional banking.

Exact production input falls 233 tokens, from 201,690 to **201,457
`o200k_base` tokens**. Raw and regex-comment-stripped Java each fall 971
characters and 20 lines to 1,051,515 raw / 978,432 stripped / 28,374 lines.
The 36 explicit markers add 1,294 resource bytes. All 71 production and 226
test sources compile under Java 11, the focused boundary passes 55/55 before
and 56/56 after, the fresh headless corpus passes 1,133/1,133, all 14 Python
audit tests pass, and freshness/JSON/diff validation is green. The result
remains 1,457 above the internal ceiling.

## Members-only method identity reconciliation — 2026-11-28

The 15-identity defensive Java set was not initially redundant: seven legacy
records on otherwise F2P skills incorrectly said `membersOnly: false`. Those
seven flags are corrected from the already-established defensive identities;
all 15 migrated identities now resolve to true owning records and their five
expanded-catalog duplicates agree. The set is removed, leaving the immutable
method flag as the single method-level owner after the independent skill gate.

Exact production input falls 124 tokens, from 201,457 to **201,333
`o200k_base` tokens**. Raw and regex-comment-stripped Java each fall 510
characters and 19 lines to 1,051,005 raw / 977,922 stripped / 28,355 lines;
the seven JSON boolean corrections shrink resources by seven bytes. All 71
production and 226 test sources compile under Java 11, the focused boundary
passes 47/47 before and 48/48 after, the fresh headless corpus passes
1,134/1,134, all 14 Python audit tests pass, and freshness/JSON/diff validation
is green. The result remains 1,333 above the internal ceiling.

## Simple Runecraft recipe consolidation gate — 2026-11-28

The six-action `SIMPLE_RUNECRAFT_ACTIONS` rule cannot move into the current
reviewed recipe contract without changing semantics. Reviewed recipes match
skill plus display name and have one fixed ingredient list; the Runecraft rule
matches exact RuneLite action IDs, also checks each action's membership, and
selects Rune essence for unknown/F2P versus Pure essence for P2P. Adding both
action-ID and membership-dependent ingredient variants for this one small rule
would expand the shared schema without a demonstrated 100-token saving.

Production and resources therefore remain unchanged at **201,333 exact
`o200k_base` tokens**, 1,051,005 raw characters / 28,355 lines, and 977,922
regex-comment-stripped characters. A test-only regression now rejects an
unreviewed action with the reviewed `Air rune` display name and rejects an exact
action marked members-only for unknown/F2P membership. The focused boundary
passes 65/65, all 71 production and 226 test sources compile under Java 11, the
fresh headless corpus passes 1,134/1,134, and all 14 Python audit tests pass.
The result remains 1,333 above the internal ceiling; no reduction is claimed.

## Birdhouse seed catalog-ownership gate — 2026-11-28

The 21-name birdhouse allowlist was prototyped as a reviewed skill-supply record
using the corresponding RuneLite 1.13.8 item IDs and the existing 40-seed
threshold. A direct substitution is unsafe: `ItemsState.quantityOf(int...)`
counts noted items for ownership planning, while the current executable setup
check uses `quantityWhere` and excludes noted stacks. The preservation-safe
prototype therefore added a dedicated unnoted-ID quantity operation.

That complete prototype measured **201,261 exact `o200k_base` tokens**, a
reduction of only 72 from 201,333. It failed the 100-token retention gate before
compilation and was fully reversed. Retained production remains **201,333
tokens**, 1,051,005 raw characters / 28,355 lines, and 977,922 stripped
characters. The unchanged focused boundary passes 24/24 before and after the
reversal, the skill-supply catalog is back to its original 14 records, and all
14 Python audit tests pass. No reduction or prototype test claim is made.

## Intrinsic-Wilderness Slayer ownership consolidation — 2026-11-28

All ten identities in the defensive intrinsic-Wilderness set have one reviewed
task-profile owner and one strategy owner. Their strategies are non-direct and
HIGH risk; the separate direct/HIGH encounter rule covers seven boss tasks and
is not conflated with task geography. The intrinsic datum now lives on the ten
owning profiles, while alias resolution, unknown-task rejection, and the
direct/HIGH alternative remain unchanged. The single-use set builder is removed
with the set.

Exact production input falls 108 tokens, from 201,333 to **201,225
`o200k_base` tokens**. Raw and regex-comment-stripped Java each fall 393
characters and nine lines to 1,050,612 raw / 977,529 stripped / 28,346 lines;
the resource gains ten explicit boolean markers. The focused boundary passes
43/43 before and after, all 71 production and 226 test sources compile under
Java 11, the fresh headless corpus passes 1,134/1,134, all 14 Python audit tests
pass, and freshness/JSON/diff validation is green. The result remains 1,225
above the internal ceiling.

## Config-routing identity consolidation — 2026-11-28

The planning and persisted strategy-profile config sets contained the same
seven constants, and the plugin checked the profile set only after the planning
set had already admitted the key. The duplicate set and predicate are removed;
every planning key now structurally rebuilds and persists the profile after the
single gate. Cosmetic overlays, sidebar text size, first-use state, reset, and
unknown keys still return before that boundary.

Exact production input falls 84 tokens, from 201,225 to **201,141
`o200k_base` tokens**. Raw and regex-comment-stripped Java each fall 390
characters and seven lines to 1,050,222 raw / 977,139 stripped / 28,339 lines.
The focused boundary passes 31/31 before and after, all 71 production and 226
test sources compile under Java 11, the fresh headless corpus passes
1,134/1,134, and all 14 Python audit tests pass. The result remains 1,141 above
the internal ceiling.

## Universal-route stop-word ownership consolidation — 2026-11-28

The 28-word universal action route-matching stop set now lives in the existing
reviewed policy-list resource and loads through the existing normalized-set
contract. The Java literal is removed. Exact-token membership, route stemming,
generic fallback behavior, action scoring, membership gates, and player-facing
guidance are unchanged; only the declarative word ownership moved.

Exact production input falls 79 tokens, from 201,141 to **201,062
`o200k_base` tokens**. Raw and regex-comment-stripped Java each fall 206
characters and two lines to 1,050,016 raw / 976,933 stripped / 28,337 lines.
The focused boundary passes 50/50 before and 51/51 after, all 71 production and
226 test sources compile under Java 11, the fresh headless corpus passes
1,135/1,135, all 14 Python audit tests pass, and freshness/JSON/diff validation
is green. The result remains 1,062 above the internal ceiling.

## POH observation-key ownership boundary — 2026-11-28

The live POH reader tracks 16 durable capability keys, correcting the proposed
17-key count. The infrastructure milestone catalog references only nine of
those keys and the transport catalog only three. Seven reader capabilities —
armour stand, mounted glory, occult/spellbook altars, ornate jewellery box,
ornate pool, and combined spiritual fairy tree — have no complete owner in
either catalog. Deriving the blocked-default snapshot from either resource
would therefore erase observable absence evidence or require a second partial
ownership path.

No production migration was retained. A public-behavior regression now pins
the exact 16-key snapshot, blocked defaults, and unknown-object handling. The
focused POH/infrastructure/progression/lifecycle/injection boundary passes
32/32 and the complete direct headless corpus passes 1,135/1,135. Exact
production input remains **201,062 `o200k_base` tokens** with unchanged raw,
stripped, line, and proxy counts; all 14 Python audit tests, freshness, and
diff validation pass. Keeping the reader set preserves the single complete
owner rather than moving an incomplete list into an adjacent catalog.

## Planning-engine large-seam consolidation gate — 2026-11-28

A fresh balanced top-level census measured the 12 `PlanningEngines.java`
types from 481 to 4,383 exact tokens. The largest families were already covered
by documented semantic gates. The largest remaining independently testable
method was `QuestRequirementResolver.resolve` at 1,268 tokens inside its
2,220-token type.

That method is not one removable responsibility: complete and started quest
prerequisites, skills, fixed and typed/imported items, quest points, combat
level, access checks, and ordered result rendering are individually only
81–232 tokens. Existing quest graph/provenance services answer different
questions (path, reward forecast, and strategic value) and do not produce
readiness/preparation evidence. Moving these blocks behind another model would
retain the same executable policy or create a second quest evaluator, rather
than remove 1,100 review tokens. No prototype or source edit was retained.

The fresh quest/readiness/injection boundary passes 191/191. Exact production
input remains **201,062 `o200k_base` tokens** with unchanged raw, stripped,
line, and proxy counts. The prior 1,135/1,135 full current-code run remains the
latest full corpus because no production/test source changed; all 14 Python
audit tests, freshness, and diff validation remain green.

## Test-only planning compatibility-surface removal — 2026-11-28

Four package-local production conveniences had no runtime, injection, or
reflection caller: an AccountSnapshot opportunity wrapper, a bounded
three-argument dependency-resolver constructor, and two shorter strategy
evaluation wrappers. The public injected resolver constructor, complete bounded
constructor, full strategy contract, and GameData opportunity path remain.
Tests now supply the previously implicit defaults explicitly.

The affected boundary passes 82/82 before and after. All 71 production and 226
test sources compile under Java 11, and the complete fresh headless corpus
passes 1,135/1,135. Exact production input falls 226 tokens, from 201,062 to
**200,836 `o200k_base` tokens**. Raw and stripped Java each fall 1,297
characters and 38 lines to 1,048,719 raw / 975,636 stripped / 28,299 lines;
secondary proxies are 262,180 char/4 and 271,011 char/3.6. All 14 Python audit
tests, freshness, and diff validation pass. The result is 836 above the
internal ceiling.

## Panel compatibility-surface removal — 2026-11-28

The package-wide overload census found one coherent UI family above the
materiality gate. `OsrsStrategistPanel` retained its complete seven-argument
constructor and full account, progress-history, and strategy/session update
contracts; two shorter constructors and four defaulting update wrappers had no
RuneLite callback, injection, reflection, or runtime extension responsibility.
Production and tests now pass those already-known values explicitly, including
the live membership display name and logged-out `Unknown access` state.

All 71 production and 226 test sources compile under Java 11. The focused
branding/sidebar/progress/overlay/lifecycle/accessibility boundary passes 44/44,
and the complete fresh headless corpus passes 1,135/1,135. Exact production
input falls 274 tokens, from 200,836 to **200,562 `o200k_base` tokens**. Raw
Java falls 1,366 characters and 42 lines to 1,047,353 raw / 974,270 stripped /
28,257 lines; secondary proxies are 261,839 char/4 and 270,632 char/3.6. All 14
Python audit tests, freshness, and diff validation pass. The result is 562 above
the internal ceiling.

## Presentation compatibility-surface gate — 2026-11-28

Runtime uses the complete compact presentation call with goal context. Four
one-argument HTML/text wrappers are test-only and consistently default that
context to null, but removing all four would save only 16 production lines /
538 characters / 99 exact `o200k_base` tokens. This fails the checkpoint's
150-token materiality gate, so the cohesive convenience surface remains rather
than spreading null context arguments across player-facing presentation tests.

The current freshly compiled presentation, preparation, publication-stress,
provenance, dangerous-storage, strategy-candidate, F2P, and sidebar boundary
passes 38/38. No production/test/resource edit survived, so the P2.82 fresh
1,135/1,135 run remains the latest complete current-code corpus. Exact input
remains **200,562 `o200k_base` tokens**; all 14 Python audit tests, freshness,
and diff validation pass. No reduction is claimed.

## Adaptive selector compatibility-surface removal — 2026-11-28

`AdaptiveActionSelector` retained its complete injected three-dependency
constructor and membership-aware stage resolver. Its public default constructor,
two-argument test constructor, and membership-defaulting resolver had no runtime,
injection, or reflection caller. Tests now share only the complete default
dependency construction and state unknown membership explicitly where that
fail-closed behavior is under test.

The exact selector/profile/stage/recipe/F2P/injection boundary passes 52/52
before and after. All 71 production and 226 test sources compile under Java 11,
and the complete fresh headless corpus passes 1,135/1,135. Exact input falls 107
tokens, from 200,562 to **200,455 `o200k_base` tokens**. Raw Java falls 594
characters and 18 lines to 1,046,759 raw / 973,676 stripped / 28,239 lines;
secondary proxies are 261,690 char/4 and 270,467 char/3.6. The result is 455
above the internal ceiling.

## Progress-summary compatibility-surface removal — 2026-11-28

The package-local six-argument `ProgressSessionSummary` constructor only
defaulted milestone history to an empty list and had three test callers.
Production continues to capture live sessions through the snapshot constructor
and decode persisted sessions through the complete seven-argument constructor.
Tests now state their empty milestone history explicitly.

The exact history/codec/view boundary passes 13/13 before and after. All 71
production and 226 test sources compile under Java 11, and the complete fresh
headless corpus passes 1,135/1,135. Exact input falls 84 tokens, from 200,455 to
**200,371 `o200k_base` tokens**. Raw Java falls 404 characters and 13 lines to
1,046,355 raw / 973,272 stripped / 28,226 lines; secondary proxies are 261,589
char/4 and 270,355 char/3.6. The result is 371 above the internal ceiling.

## Strategy-context compatibility-surface removal — 2026-11-28

All three runtime `StrategyContext` constructions already used the complete
nine-argument contract. The shorter constructor only defaulted Wilderness
methods off for 25 test callers. It is removed, and those tests now state the
false policy explicitly rather than relying on an invisible eligibility
default.

The context/provider/Moons/quest/Slayer/UIM/safety boundary passes 225/225
before and after. All 71 production and 226 test sources compile under Java 11,
and the complete fresh headless corpus passes 1,135/1,135. Exact input falls 86
tokens, from 200,371 to **200,285 `o200k_base` tokens**. Raw Java falls 504
characters and 14 lines to 1,045,851 raw / 972,768 stripped / 28,212 lines;
secondary proxies are 261,463 char/4 and 270,215 char/3.6. The result is 285
above the internal ceiling.

## Storage-defaulting PvM readiness wrapper removal — 2026-11-28

The live strategy assembler already supplied account, quests, equipment,
inventory, storage, bank, and prior readiness to the complete analyzer method.
The six-argument wrapper only hid a null storage input from 17 tests. It is
removed, and those tests now make unknown storage explicit without changing
readiness policy.

The PvM/Moons/assembler/injection boundary passes 43/43 before and after. All
71 production and 226 test sources compile under Java 11, and the complete
fresh headless corpus passes 1,135/1,135. Exact input falls 59 tokens, from
200,285 to **200,226 `o200k_base` tokens**. Raw Java falls 332 characters and
11 lines to 1,045,519 raw / 972,436 stripped / 28,201 lines; secondary proxies
are 261,380 char/4 and 270,122 char/3.6. The result is 226 above the internal
ceiling.

## Recommendation-details overlay wrapper removal — 2026-11-28

The one-argument details-overlay display method had no caller and only forwarded
a null goal context. Runtime and lifecycle verification already use the complete
recommendation-plus-goal-context method, which remains the sole display
contract. No overlay state, rendering, ownership, or milestone behavior changed.

The overlay/lifecycle/presentation boundary passes 30/30 before and after. All
71 production and 226 test sources compile under Java 11, and the complete fresh
headless corpus passes 1,135/1,135. Exact input falls 23 tokens, from 200,226 to
**200,203 `o200k_base` tokens**. Raw Java falls 142 characters and five lines to
1,045,377 raw / 972,294 stripped / 28,196 lines; secondary proxies are 261,345
char/4 and 270,082 char/3.6. The result is 203 above the internal ceiling.

## Method-preparation evaluation wrapper removal — 2026-11-28

Production preparation already passes the reviewed recipe's exact set of
equipped-eligible reusable item IDs. The five-argument wrapper only replaced
that evidence with an empty set for 11 tests. It is removed, and the tests now
state their absent equipped evidence explicitly.

The method-intelligence/preparation/readiness/account-mode boundary passes
83/83 before and after. All 71 production and 226 test sources compile under
Java 11, and the complete fresh headless corpus passes 1,135/1,135. Exact input
falls 50 tokens, from 200,203 to **200,153 `o200k_base` tokens**. Raw Java falls
252 characters and six lines to 1,045,125 raw / 972,042 stripped / 28,190
lines; secondary proxies are 261,282 char/4 and 270,012 char/3.6. The result is
153 above the internal ceiling.

## One-argument presentation wrapper removal — 2026-11-28

The four compact/detailed HTML/text wrappers only defaulted goal context to null
for tests; production already called the complete goal-aware formatter. All 42
shorter test calls now pass null explicitly and still exercise `Presentation`
directly. No formatter behavior or presentation policy moved into test code.

The presentation/preparation/publication/provenance/storage/F2P/sidebar boundary
passes 38/38 before and after. All 71 production and 226 test sources compile
under Java 11, and the complete fresh headless corpus passes 1,135/1,135. Exact
input falls 100 tokens, from 200,153 to **200,053 `o200k_base` tokens**. Raw
Java falls 542 characters and 20 lines to 1,044,583 raw / 971,500 stripped /
28,170 lines; secondary proxies are 261,146 char/4 and 269,861 char/3.6. The
result is 53 above the internal ceiling.

## Method-capacity explicit-contract consolidation — 2026-11-28

Production already evaluated complete inventory and equipment state. The
three-argument capacity wrapper only supplied null equipment for 14 tests, and
the private shorter result constructor only supplied `CHECK_NEEDED` efficient
state at three early-return sites. Those defaults are now explicit at each call;
hard, working, and efficient capacity logic is unchanged.

The capacity/method-intelligence/UIM boundary passes 50/50 before and after. All
71 production and 226 test sources compile under Java 11, and the complete fresh
headless corpus passes 1,135/1,135. Exact input falls 55 tokens, from 200,053 to
**199,998 `o200k_base` tokens**. Raw Java falls 224 characters and eight lines to
1,044,359 raw / 971,276 stripped / 28,162 lines; secondary proxies are 261,090
char/4 and 269,799 char/3.6. This is two tokens below the internal ceiling, but
the 180,000 preferred target and a practical buffer remain active work.

## Live-reader tick-cache consolidation gate — 2026-11-28

The complete cached quest, Sailing, and Slayer readers measure 257, 628, and
3,232 exact tokens, but their quest enumeration, Sailing quest/varp assembly,
and Slayer assignment/reward parsing are unrelated. Only cached tick/value
fields, logged-out clearing, same-tick hits, and terminal stores are equivalent;
those spans total 268 tokens.

A typed in-memory `TickSnapshot<T>` preserving login clearing, tick equality,
object identity, typed storage, and explicit clear costs 101 tokens, with 96
more for three caller adaptations. Its optimistic saving is only 71 tokens
before Slayer's multiple result paths or integration overhead. The 750-token
gate fails, so no production/test source changed. The tick-cache, reader,
assembler, observed-state, downstream guidance, lifecycle, and injection
boundary passes 90/90. Exact production input remains **203,284
`o200k_base` tokens** and all 14 Python audit tests pass.

## Diary/clue reader lifecycle consolidation gate — 2026-11-28

`LiveClueStateReader` and `LiveDiaryStateReader` measure 2,411 and 2,501 exact
tokens, but neither owns a per-tick cache. The clue reader evaluates observed
item containers plus prior persisted clue evidence and optional RuneLite clue
step detail. The diary reader reads live completion varbits and retains only
rows positively observed from the open journal; account-switch clearing is
reader-local for diary rows and store-owned for remembered clues.

Their complete top-level `read` methods total only 589 tokens, below the
750-token gate even with a free replacement. Larger helpers implement unrelated
clue decoding and diary text-row recognition. A common reader/cache abstraction
would therefore introduce source/provenance flags without removing a coherent
responsibility. No production/test source changed. The focused reader,
assembler, account-switch, candidate, lifecycle, and injection boundary passes
64/64. Exact production input remains **203,284 `o200k_base` tokens** and all
14 Python audit tests pass.

## Corrupt character-profile JSON repair — 2026-11-28

Malformed saved strategy, active-milestone, and recommendation-history JSON
each escaped `AccountProfileStore` as a Gson runtime exception in the new
pre-edit regression (3/4 failures; the valid control passed). The central
generic loader now fails closed to `null`, preserving strategy defaults,
absent milestone semantics, cleared recommendation history, valid round trips,
and the specialized preference/progress codecs.

This necessary startup/profile-switch reliability repair adds 216 raw Java
characters / 9 lines and **26 exact tokens**, taking production from 203,258 to
**203,284 `o200k_base` tokens**. Stripped input grows 140 characters. All 71
production and 226 test sources compile under Java 11; the focused boundary
passes 28/28 and the fresh direct headless corpus passes 1,129/1,129. All 14
Python audit tests pass. The temporary classes/resources JAR grows 34 bytes to
1,179,185; it is not an official Gradle/release artifact. This limited growth
is permitted by the owner's correctness exception while source remains above
the ceiling.

## Progress analytics/history consolidation gate — 2026-11-27

`ProgressAnalyticsService`, `ProgressHistory`, `ProgressHistoryCodec`, and
`ProgressViewPanel` measure 2,653, 997, 2,020, and 2,175 exact tokens. They own
successive volatile-observation, bounded archive, untrusted persistence, and UI
formatting boundaries rather than duplicate timeline engines.

Even a deliberately unsafe zero-cost bound cannot reach the 750-token edit
gate. The entire live bucket writer, mutable bucket implementation, and whole
persisted normalization method total only 577 tokens. All live snapshot,
history-summary, and milestone UI composition totals only 674. Sharing would
still have to preserve idle-gap/rate state, rebasing, chronological deduplication,
same-time bucket merging, saturating arithmetic, retention order, codec failure,
and immutable view inputs. Common oldest-first list trimming is already shared.
No production/test source changed. The analytics/history/lifecycle/UI boundary
passes 30/30. Exact production input remains **203,258 `o200k_base` tokens**
and all 14 Python audit tests pass.

## Slayer/PvM combat-weapon evidence audit — 2026-11-27

The complete Slayer equipped-weapon recognition/style/name family is 503 exact
tokens. The comparable PvM named-option, generic equipped-weapon, and term
matching family is 567, for 1,070 potentially shareable tokens. PvM's separate
192-token evidence-output assembly remains encounter-profile policy rather than
classification.

A typed in-memory classifier preserving weapon-slot provenance, noted and
quantity checks, multi-family/hybrid recognition, preferred-style conjunction,
carried named options, component/broken rejection, the godsword stab exclusion,
and style display names costs 740 tokens plus 83 caller tokens. Its optimistic
whole-source reduction is therefore only **247 tokens**, before imports,
integration, documentation, or additional false-positive hardening. It misses
the 750-token gate, so no production/test source changed. The focused Slayer,
PvM, Moons, account-safety, DO NEXT, and injection boundary passes 98/98. Exact
production input remains **203,258 `o200k_base` tokens** and all 14 Python audit
tests pass.

## Dependency resolver versus item-rule evaluator audit — 2026-11-27

`ResourceDependencyResolver` measures 2,621 tokens and
`ItemRequirementEvaluator` 1,848. The evaluator walks a logical ALL/ANY item
tree with scope-aware immediate evidence and alternative selection. The
resolver walks a quantity DAG with shared-child aggregation, recipe batches,
cycle/depth/node limits, opportunity cost, GE stopping, and Iron acquisition
expansion. Their 497- and 819-token recursive bodies have incompatible state and
results.

The only overlapping decision seam is ownership: the item evaluator's scoped
observation is 238 tokens and resolver ownership is 270, 508 combined. Both
already delegate quantities and observed storage policy to `ItemIndex`; even
free deletion misses the 750 gate. Quest/skill/gear graph nodes are acquisition
actions, not Boolean item alternatives. No production/test source changed. The
corrected resource/item/quest/account-mode boundary passes 117/117; an earlier
two-class argument error is excluded. Exact production input remains
**203,258 `o200k_base` tokens** and all 14 Python audit tests pass.

## Farming/Runecraft skill-supply consolidation — 2026-11-27

The 708-token Farming and 394-token Runecraft supply catalogs both produced
`ResourceRequirement` identities for the same evidence engine. Their fixed
tools/seeds/essence, ordered herb/sapling thresholds, and six method-keyed altar
alternatives now occupy 14 reviewed records in `skill-supplies.json`. One
`SkillSupplyCatalog` performs duplicate/schema/domain validation and returns the
same immutable requirement objects. Method selection, observed levels, access,
membership, storage/account-mode handling, and actionability remain Java.

The complete values contract passed 2/2 before editing. After editing, all 71
production and 225 test sources compile under Java 11; focused boundaries pass
134/134. A complete direct run without headless mode produced 32 AWT failures
after unavailable X11 initialization; all were the same environment cascade.
The identical direct corpus with `-Djava.awt.headless=true` passes 1,125/1,125.
This is not represented as the unavailable Gradle gate. All 14 Python audit
tests pass.

Exact production input falls from 203,863 to **203,258 `o200k_base` tokens**
(−605). Raw Java falls from 1,061,092 to 1,058,718 characters and from 28,578
to 28,483 lines; secondary measures fall from 265,273 to 264,680 char/4 and
from 987,801 / 274,389 to 985,711 / 273,809 stripped characters / char/3.6.
The reviewed resource adds 2,833 bytes. The temporary classes/resources JAR is
1,179,151 bytes, 608 bytes above the comparable P2.42 diagnostic JAR; neither
is an official Gradle/release artifact.

## Reviewed PvM evidence catalog migration — 2026-11-27

The five fully verifiable PvM evidence profiles were the only coherent embedded
catalog family above the 600-token gate. Their declarative access items,
food/restoration floors, Moons weapon terms, armour slots/options, and provenance
now live in `pvm-evidence-profiles.json`; carried-state evaluation, weapon and
slot matching, confidence transitions, and candidate policy remain Java. The
shared indexed loader rejects duplicate IDs, while profile freezing validates
required identity/style/provenance, non-negative quantities, null-free immutable
collections, matching armour keys, and inventory-option completeness.

The pinned contract passed 7/7 before editing. All 71 production and 224 test
sources compile under Java 11 after editing; focused post-edit boundaries pass
64/64 and 9/9 (**73/73 total**), and all 14 Python audit tests pass. Exact
production input falls from 204,466 to **203,863 `o200k_base` tokens** (−603).
Raw Java falls from 1,063,612 to 1,061,092 characters and from 28,634 to 28,578
lines; secondary measures fall from 265,903 to 265,273 char/4 and from 990,321 /
275,090 to 987,801 / 274,389 stripped characters / char/3.6. The reviewed
resource adds 1,877 bytes. A temporary current-tree classes/resources JAR is
1,178,543 bytes; the existing 1,255,425-byte Gradle JAR is older, so this is not
represented as a comparable release-build delta.

## UIM single-consumer service-boundary audit — 2026-11-27

The UIM capability, inventory-resolution, setup-cost, and recurring-pressure
services were traced through every production consumer before considering a
merge. `UimCapabilityService` has one production consumer, but moving its
capability, compatibility, capacity, restricted-retrieval, and risk checks into
`UimInventoryResolutionService` removes only 53 exact tokens after retaining the
same method bodies. Moving the stateful layout-history and blocked-family logic
from `UimRecurringPressureService` into its sole provider removes only 64.
`UimInventoryResolutionService` itself has two independent production consumers,
and `UimSetupCostService` has multiple consumers; its occupied-slot helper is
already the shared implementation.

The independent upper bound is therefore 117 exact tokens, far below the
600-token edit gate. No UIM safety boundary was collapsed. A focused boundary
covering capability, immediate-use/retrieval/death-storage resolution, recurring
pressure, setup cost, account modes, ranking/final safety, unknown membership,
and injection passes 47/47. All 14 Python audit tests pass. Production remains
**204,466 `o200k_base` tokens**, 1,063,612 raw characters / 265,903 char/4,
and 990,321 stripped characters / 275,090 char/3.6.

## Test-only production-method census — 2026-11-27

A package-wide symbol census selected non-private explicit methods whose name
appears only in production declarations and at least once in tests. Shared-name
declarations were grouped before call-site comparison, and complete bodies were
measured after the reported comment-removal boundary. The conservative set is
28 declarations / 1,663 exact tokens.

Ten methods / 1,205 tokens are RuneLite/plugin entrypoints reached through
framework dispatch: startup, shutdown, config provision/change, and game-state,
tick, widget, varbit, item-container, and game-object callbacks. All remaining
candidates combined total only 458 tokens before test replacements and span
unrelated presentation wrappers, immutable builders/accessors, observed-state
test setters, diagnostics, and small policies. The largest non-framework body
is 51 tokens. A secondary zero-caller pass found the same callback boundary,
one UI entrypoint, and small setters—not a material safe family.

No production or test source changed because even the unsafe optimistic union
misses the 600-token gate. Production remains **204,466 `o200k_base` tokens**,
1,063,612 raw characters / 265,903 char/4, and 990,321 stripped characters /
275,090 char/3.6. All 14 Python audit tests pass.

## Adaptive/universal guidance responsibility audit — 2026-11-27

The adaptive and universal guidance builders share the already-extracted
`GuidanceNumbers` arithmetic, but their remaining pipelines are not equivalent.
Adaptive guidance uses reviewed profile multipliers, profile-term/resource
selection, variable-output ranges, profile input/setup resolution, and strategic
resource value. Universal guidance clamps the observed multiplier, token-matches
unprofiled routes, requires exact generic recipes for sensitive skills, renders
a single-action estimate, and owns generic runecraft/anvil handling. Their
action, location, supplies, notes, membership, and fail-closed behavior are
intentionally distinct.

An in-memory shared progress/modifier value object increases exact input by 97
tokens; a shared resource-planner dispatch increases it by 31. The focused
adaptive/universal/recipe/account-mode boundary passes 66/66, all 14 Python
audit tests pass, and no production/test source changed. The 600-token gate
fails, so production remains **204,466 `o200k_base` tokens**, 1,063,612 raw
characters / 265,903 char/4, and 990,321 stripped characters / 275,090
char/3.6.

## Reviewed-method legacy fallback removal — 2026-11-27

`MethodReadinessService` returns a nonempty reviewed result whenever a production
Method Intelligence ID exists, so selection never invokes
`RequirementEvidenceEngine` for those IDs. `RecommendationGuidanceService`
likewise returns reviewed readiness guidance before its adaptive, variable, or
universal fallbacks. A new regression enumerates all 13 reviewed IDs and pins
both interception boundaries; an unreviewed Firemaking method proves both
fallbacks remain live.

After the new boundary passed 3/3, removed only reviewed-ID legacy Cooking
evidence and downstream Smithing/Fletching/Firemaking/Cooking branches. All 71
production and 224 test sources compile under Java 11. Two distinct post-edit
boundaries pass 112/112 and 83/83 (**195/195 total**), and all 14 Python audit
tests pass. Exact production input falls from 204,958 to **204,466
`o200k_base` tokens** (−492), matching the projection. Raw source falls from
1,065,511 to 1,063,612 characters and 28,682 to 28,634 lines; secondary
measures fall from 266,378 to 265,903 char/4 and from 992,220 / 275,617 to
990,321 / 275,090 stripped characters / char/3.6.

## Largest-type responsibility ranking — 2026-11-27

Top-level types in the four largest production files were measured after the
reported comment-removal boundary with `o200k_base`; nested helpers were charged
to their owning type. The largest slice in each file is
`RequirementEvidenceEngine` (4,835 tokens),
`AdaptiveMilestoneGuidanceService` (4,194),
`ProgressionUpgradeCandidateProvider` (3,677), and
`GoalDependencyProvenanceService` (3,534). These slice counts prioritize review
and are not additive to the exact per-file count because headers/imports and
token boundaries are separate.

The largest type remains the live fallback evidence owner for methods without a
reviewed Method Intelligence contract. Its farming, agility, sailing,
runecraft, magic, fishing, hunter, construction, tool, quest, and generic paths
have distinct account-state semantics. Production tracing found only one
superseded family: reviewed Cooking IDs are intercepted by
`MethodReadinessService`, and reviewed IDs likewise return readiness guidance
before adaptive/universal guidance. An exact in-memory deletion measures 410
tokens for the legacy Cooking evidence and 82 for its downstream covered-ID
branches, 492 combined. That fails P2.37's 750-token gate, so no unrelated live
policy was merged to inflate the reduction.

No production or test source changed. Production remains **204,958
`o200k_base` tokens**, 1,065,511 raw characters / 266,378 char/4, and 992,220
stripped characters / 275,617 char/3.6. P2.38 will pin reviewed-ID interception
and representative fallback behavior before removing only this proven legacy
family.

## Domain/model value-object constructor audit — 2026-11-27

Every explicit constructor in `DomainTypes.java`, `PlanningModels.java`, and
`ContentModels.java` was classified statement-by-statement. The census covered
40, 21, and four declarations respectively. None is a complete pure-assignment
candidate: every constructor performs constructor delegation, validation,
normalization/defaulting, defensive copying or immutable wrapping, derived
value construction, or superclass initialization. Near-candidates retain
explicit semantics including membership/confidence defaults, non-negative
quantity clamps, and immutable collection/array ownership.

No production or test source changed because generated construction would
weaken an invariant and no family can satisfy the 750-token gate. A fresh exact
measurement remains **204,958 `o200k_base` tokens**, 1,065,511 raw characters /
266,378 char/4, and 992,220 stripped characters / 275,617 char/3.6. All 14
Python audit tests pass; no unchanged Java suite is represented as fresh evidence.

## Remaining injected-constructor census — 2026-11-27

Every explicit constructor-level `@Inject` annotation outside the completed
P2.34 composition files was reviewed. Only `MethodReadinessService` and
`MethodPreparationService` are pure assignment constructors whose package
visibility can be preserved mechanically. Exact in-memory Lombok conversions
save 15 and 14 tokens after their separate imports/annotations: 29 combined.
All larger constructors own real semantics—default normalization, RuneLite
configuration adaptation, action seeding, immutable provider order, or overlay
superclass/layout setup—and were retained.

No production or test source changed because no coherent family approaches the
500-token gate. Production remains **204,958 `o200k_base` tokens**, 1,065,511
raw characters / 266,378 char/4, and 992,220 stripped characters / 275,617
char/3.6. All 14 Python tests pass; no unchanged Java suite is represented as
fresh evidence.

## Generated required injection constructors — 2026-11-27

Thirteen public injected constructors became pure required-field assignment
after the null-default cleanup. They now use the same Lombok
`@RequiredArgsConstructor(onConstructor_ = @Inject)` pattern already present in
the repository. Exact parameter order, public visibility, and `@Inject`
metadata are pinned by reflection, and direct Guice provisioning covers the
full targeted planning/strategy/provider graph. `QuestRequirementResolver`'s
private imported-item catalog remains locally owned through a final field
initializer and is not part of its injected signature. Visibility-sensitive
and normalizing constructors were excluded.

All changed production and test sources compile under Java 11. The pre-edit
signature/injection boundary passed 4/4, while the full post-edit affected
runtime boundary passes 218/218 and all 14 Python tests pass. Exact review input
falls from 205,752 to **204,958** (−794). Raw source falls from 1,070,053 to
1,065,511 characters and 28,811 to 28,682 lines; secondary measures fall from
267,514 to 266,378 char/4 and from 996,762 / 276,879 to 992,220 / 275,617
stripped characters / char/3.6. Runtime bytecode retains the tested constructor
contracts; no logic was moved into data or hidden from review.

## Required Guice composition dependencies — 2026-11-27

Twenty-eight injected-constructor branches silently rebuilt dependencies when a
caller passed null. RuneLite's Guice graph supplies these collaborators, and a
whole-tree call-site audit found no production direct construction with null.
The constructors now assign their injected collaborators directly. Four
default constructors that consequently had no production caller were removed;
test-only default graphs are explicit in `TestFixtures` instead. A new Guice
regression provisions thirteen affected services, including the training,
recommendation, and final strategy engines, while binding the RuneLite-hosted
`ItemManager` as the client would.

The account-mode, unknown-membership, UIM, quest, Moons, ranking, lifecycle,
provider, and final-safety boundary passed 173/173 before editing. All changed
production and all test sources compile under Java 11; the expanded post-edit
runtime boundary passes 217/217, and all 14 Python tests pass. Exact review
input falls from 206,278 to **205,752** (−526). Raw production source falls from
1,072,920 to 1,070,053 characters and 28,863 to 28,811 lines; secondary
measures fall from 268,230 to 267,514 char/4 and from 999,629 / 277,677 to
996,762 / 276,879 stripped characters / char/3.6. Runtime unknown-account and
fail-closed behavior remain in the domain layer; only unsupported constructor
null tolerance was removed.

## Large-file compatibility-overload census — 2026-11-27

Every explicit overload family in `PlanningEngines.java`,
`StrategyServices.java`, and `CandidateProviders.java` was grouped by enclosing
class and traced through production and tests. An in-memory removal simulation
used the owner-designated reported-comment stripping and `o200k_base` tokenizer.
The complete safely removable convenience set totals only 300 exact tokens:
226 for an unused account-snapshot opportunity wrapper, a test-only bounded
resource-resolver constructor, and two shorter test-only strategy-evaluation
wrappers; plus 74 for three test-only provider constructors. Strategy service
defaults and real-time progress wrappers are live production composition or
RuneLite event paths, while its other overloads have distinct semantics.

Because the combined upper bound is below the 500-token gate, no production or
test source changed and no equivalent wiring was dispersed into fixtures.
Production remains **206,278 `o200k_base` tokens**, 1,072,920 raw characters /
268,230 char/4, and 999,629 stripped characters / 277,677 char/3.6. All 14
Python audit tests pass; no unchanged Java suite is represented as fresh.

## Test-only training-constructor migration — 2026-11-27

`TrainingMethod` and `TrainingMethodSelector` each exposed one convenience
constructor used only by tests alongside the complete production model and
injected runtime constructors. Their defaults now live in package-local
`TestFixtures`; the full seventeen-argument method constructor and six-argument
`@Inject` selector constructor remain. All 64 affected test classes use the
fixture boundary, including callers that supply the complete arguments.

The identical affected boundary passed 360/360 before and after the migration
(119 + 96 + 135 ordinary-batch tests and the 10-test coverage census), Java 11
compilation succeeded for every affected source, and all 14 Python tests pass.
Exact review input falls from 206,498 to **206,278** (−220). Raw source falls
from 1,074,286 to 1,072,920 characters and from 28,897 to 28,863 lines;
secondary measures fall from 268,572 to 268,230 char/4 and from 1,000,995 /
278,056 to 999,629 / 277,677 stripped characters / char/3.6. No runtime
construction, selection, policy, guidance, or player-facing behavior changed.

## Production reachability census — 2026-11-27

A read-only type graph found 333 top-level production types. Starting from the
RuneLite plugin and config roots, 332 are reachable through explicit type edges;
the remaining `GuidanceNumbers` helper is reached through a static import that
the class-name graph does not represent. No top-level type has zero production
references. Low-reference injected readers/providers, overlays, Gson models,
and callbacks all have concrete runtime paths. The private-method pass produced
only method-reference/callback false positives, not dead methods.

No production edit was made. Production remains **206,498 `o200k_base`
tokens**, 1,074,286 raw characters / 268,572 char/4, and 1,000,995 stripped
characters / 278,056 char/3.6. The next audit examines test-only convenience
constructors rather than deleting reachable runtime responsibilities.

## Production structural clone census — 2026-11-27

Two read-only clone passes covered all production Java after the reported
comment-removal step: exact normalized lines and lexical Java structure with
identifiers/literals normalized. No safely interchangeable executable clone
had a projected removable duplicate of 200 exact tokens. Measured upper bounds
for the strongest practical exact candidates were 82 tokens for duplicate HTML
escaping and 75 tokens for duplicate profile JSON-object parsing; repeated
provider entry guards were smaller. The lexical pass primarily surfaced diary
varbit identity tables and typed observed-state accessors, neither of which is a
valid target for reflection, generic maps, or weakened synchronization.

No production edit was made. Production remains **206,498 `o200k_base`
tokens**, 1,074,286 raw characters / 268,572 char/4, and 1,000,995 stripped
characters / 278,056 char/3.6. The next audit shifts from local clones to whole
unreachable responsibilities, where a material safe reduction is more likely.

## Live-reader tick-cache audit — 2026-11-27

Quest, Sailing, and Slayer readers each retain an immutable snapshot only for
the current game tick. A new direct regression proves same-tick reuse, next-tick
refresh, logout invalidation, relog isolation, and Slayer's explicit clear.
A generic tick-cache value object passed the same 61-test boundary but increased
exact production input by 40 tokens, so the production experiment was removed.
The explicit reader-local state remains smaller and easier to review.

Production Java therefore remains **206,498 `o200k_base` tokens**, 1,074,286
raw characters / 268,572 char/4, and 1,000,995 stripped characters / 278,056
char/3.6. The retained change is test-only; all 61 final Java tests and 14
Python tests pass. No source-size reduction is claimed for this checkpoint.

## Profile-memory lifecycle audit — 2026-11-27

Access-memory and farming-run stores independently implement active-profile
switching, cache clearing, JSON loading, and persistence. A direct regression
now proves that both stores isolate profiles, reload after explicit clearing,
suppress duplicate writes, and persist changed farming state. A generic shared
profile-map base passed the same 34-test boundary but reduced exact production
input by only eight tokens, so the production experiment was removed rather
than retaining an abstraction that failed the 100-token materiality gate.

Production Java therefore remains **206,498 `o200k_base` tokens**, 1,074,286
raw characters / 268,572 char/4, and 1,000,995 stripped characters / 278,056
char/3.6. The retained change is test-only; all 34 focused Java tests and 14
Python tests pass. No source-size reduction is claimed for this checkpoint.

## Shared item-requirement ownership observation — 2026-11-27

Named-item and name-observable item-class requirements independently implemented
the same five-scope quantity and observation switch. `ItemRequirementEvaluator`
now owns that policy once while each requirement kind still supplies its own
exact quantity functions. This preserves item alternatives, class exclusions,
Group Storage, bank, equipment, UIM immediate-use, and retrievable-storage rules.
A direct parity matrix covers all five scopes for both requirement kinds.

The thirteen-suite item/quest/account-mode/restricted-build/Moons/ranking/final-
safety boundary passed 214/214 before editing and the expanded boundary passes
215/215; all 14 Python tests pass. The slice removes 19 production lines and
686 raw/comment-stripped characters. Exact review input falls from 206,599 to
**206,498** (−101); secondary estimates fall from 268,743 to 268,572 char/4 and
from 278,246 to 278,056 char/3.6. No requirement or recommendation result changed.

## Shared guidance integer formatting and Sailing ceiling — 2026-11-27

Combat, Sailing, and variable-method guidance independently owned the same
default-locale integer formatter. They now reuse `GuidanceNumbers.integer(long)`,
with direct positive, zero, and negative coverage. Sailing's one positive-input
integer ceiling helper also reused the existing shared round-up contract; its
denominator is reviewed trial XP and is positive on every supported path.

The same fifteen-suite Combat, Sailing, variable-method, adaptive/universal,
account-mode, restricted-build/quest, UI-wrapping, and final-safety boundary
passed 76/76 before and after the edit in explicit Java headless mode; all 14
Python tests pass. The slice removes 16 production lines and 381 raw/comment-
stripped characters. Exact review input falls from 206,688 to **206,599** (−89);
secondary estimates fall from 268,839 to 268,743 char/4 and from 278,352 to
278,246 char/3.6. No guidance or planning result changed.

## Shared guidance arithmetic and decimal formatting — 2026-11-27

Adaptive and Universal skill guidance independently implemented the same
fractional round-up and locale-stable integral/one-decimal rendering. One
package-local `GuidanceNumbers` helper now owns both operations and fails closed
for non-positive denominators. Supported call paths already prove positive
effective XP before invoking it. Direct coverage pins zero numerator and
denominator, `5 / 2 → 3`, `1000.0 → 1,000`, and `1.5 → 1.5`.

The same eighteen-suite recipe, guidance, account-mode, resource, restricted-
build/quest, UI-wrapping, and final-safety boundary passed 87/87 before and after
the edit in explicit Java headless mode; the expanded helper boundary passes
88/88, and all 14 Python tests pass. The slice removes 8 production lines, 269
raw characters, and 345 regex-comment-stripped characters. Exact review input
falls from 206,776 to **206,688** (−88); secondary estimates fall from 268,906
to 268,839 char/4 and from 278,448 to 278,352 char/3.6. No guidance or planning
result changed.

## Shared candidate-provider identity formatting — 2026-11-27

Collection Log and Quest providers independently implemented the same ASCII
slug normalization, while Combat Achievement, Diary, and Gear providers each
owned the same enum label formatter. The two ID paths now reuse `Names.slug`
with their former null-to-`unknown` behavior explicit at the call sites, and
one `CandidateProvider.pretty(Enum<?>)` helper owns tier/style presentation.
A direct regression pins both a simple tier (`Easy`) and an underscore-bearing
combat style (`Melee slash`).

The same sixteen-suite provider, goal, account-mode, membership-isolation,
Moons, restricted-build/quest, ranking, and final-safety boundary passed 112/112
before and after the edit; the expanded label boundary passes 113/113, and all
14 Python tests pass. The slice removes 19 production lines and 564 raw/comment-
stripped characters. Exact review input falls from 206,929 to **206,776** (−153);
secondary estimates fall from 269,047 to 268,906 char/4 and from 278,604 to
278,448 char/3.6. No candidate identity, provider result, score, safety gate, or
player-facing text changed.

## Shared goal-path identity formatting — 2026-11-27

`GoalDependencyProvenanceService` and `StrategicPlanService` independently
implemented the same skill-name transformation and ASCII slug normalization.
Skill labels now use RuneLite's maintained `Skill.getName()`; every current
identity was enumerated against the removed formatter with no mismatch. Quest,
goal, dependency, and action step IDs now reuse `Names.slug`, while the prior
null action behavior remains explicitly `action:unknown`. The strategic-plan
regression pins both `Fishing 52 → 53` and apostrophe normalization for
`quest:heroes-quest`.

The same fifteen-suite provenance, plan, goal, Moons, account-mode,
restricted-build/quest, ranking, provider, and final-safety boundary passed
97/97 before and after the edit; all 14 Python tests pass. The slice removes 25
production lines and 761 raw/comment-stripped characters. Exact review input
falls from 207,117 to **206,929** (−188); secondary estimates fall from 269,237
to 269,047 char/4 and from 278,815 to 278,604 char/3.6. No goal path, completion
rule, candidate result, or player-facing label changed.

## Agility access evidence consolidation — 2026-11-27

`AgilityAccessEvaluator` repeated the same `EvidenceCheck` construction in
separate verified and unknown factories and routed one availability comparison
through a one-use forwarding method. One private state-parameterized factory now
owns the identical ID, label, and evidence construction, while the course loop
performs the same verified-state comparison directly. A direct regression pins
missing-account, low-level, unknown-quest, not-started-quest, completed-quest,
and observed-region outcomes.

The same eleven-suite agility, method, account-mode, resource, guidance,
restricted-build/quest, ranking, and final-safety boundary passed 53/53 before
and after the edit; the expanded direct-state boundary passes 54/54, and all 14
Python tests pass. The slice removes 13 production lines and 234 raw/comment-
stripped characters. Exact review input falls from 207,167 to **207,117** (−50);
secondary estimates fall from 269,296 to 269,237 char/4 and from 278,880 to
278,815 char/3.6. No access fact, state decision, player guidance, or ranking
behavior changed.

## Slayer strategic catalog shared indexing — 2026-11-27

`SlayerTaskStrategicCatalog` previously repeated bundled loading, null and
duplicate ID rejection, mutable-map assembly, and immutable-map exposure already
owned by `IndexedCatalog`. A direct regression pins the 147 strategy records,
every mechanics-to-strategy link, injected/default construction, exact alias
ownership, Wilderness classification, null/unknown behavior, and immutable
values. The exact Slayer/account-mode/restricted-build/final-selection boundary
passed 58/58 both before and after migration; a broader boundary passed 82/82,
and all 14 Python tests pass. The normal Gradle gate remains unavailable because
the sandbox denies its daemon socket, so no older report is treated as fresh.

The shared index removes 10 production lines and 513 raw/comment-stripped
characters. Exact review input falls from 207,277 to **207,167** (−110);
secondary estimates fall from 269,424 to 269,296 char/4 and from 279,022 to
278,880 char/3.6. Strategy facts, task policy, guidance, scoring, safety, and
player-visible behavior are unchanged.

## Slayer task exact-alias precedence — 2026-11-27

An all-alias regression exposed three real collisions in the linear substring
matcher: exact `Hobgoblins`, `Terror dogs`, and `Wolves` resolved to the earlier
Goblins, Dogs, and Werewolves profiles. `SlayerTaskProfileCatalog` now performs
a global exact-alias pass before its compatibility substring fallback and uses
`CatalogStore` for immutable list ownership. All 147 profiles / 230 aliases
round-trip to their owning profile, demon-family identities stay distinct, and
non-ambiguous prefixed fallback remains supported. This necessary correctness
repair adds 128 raw characters and **5 exact `o200k_base` tokens** while removing
14 regex-stripped characters; the conflicting proxies illustrate why the exact
tokenizer is primary. The pre-edit regression failed 1/1 while the existing
boundary passed 56/56; post-edit exact boundary passes 57/57 and the broader
final-safety boundary passes 81/81. All 14 Python tests pass. The normal Gradle
gate remains unavailable because the sandbox denies its daemon socket.

## Slayer Master catalog shared list ownership — 2026-11-27

`SlayerMasterCatalog` duplicated immutable bundled-list ownership already
provided by `CatalogStore`. It now uses that store while retaining normalized
ID/alias matching and all eligibility, quest, Wilderness, special-master,
combat/Slayer, and point-economy policy. A direct regression pins the ten-record
source order, immutable exposure, normalized ID, alias, null, and unknown
contracts. The slice removes 75 production characters / 8 exact `o200k_base`
tokens with no net line change. The exact pre/post Slayer boundary passes
57/57; the broader final-safety/global-decision boundary passes 80/80. All 14
Python tests pass. The normal Gradle gate remains unavailable because the
sandbox denies its daemon socket.

## Resource source catalog shared list ownership — 2026-11-27

`ResourceSourceCatalog` duplicated the immutable bundled-list loading already
owned by `CatalogStore`. It now extends that store while retaining its explicit
malformed-record validation and every matching/suggestion policy. A focused
regression pins source order, immutable exposure, and raw-fish versus
cooked-food separation. The slice removes two production lines / 95 characters
/ 18 exact `o200k_base` tokens. The exact pre/post resource-source/planning
boundary passes 62/62; the broader method, recipe, safety, acquisition, and
account-mode boundary passes 118/118. All 14 Python tests pass. The normal
Gradle gate remains unavailable because the sandbox denies its daemon socket.

## Imported quest-item evidence shared indexing — 2026-11-27

`ImportedQuestItemRequirementCatalog` duplicated the bundled load,
normalized-quest index, null/duplicate rejection, immutable freeze, and lookup
already owned by `IndexedCatalog`. It now uses that shared index while retaining
the explicit post-load freeze for all 203 imported result/expression records.
A direct regression pins normalized lookup, a representative six-part
King's Ransom expression, nested/unresolved immutability, null lookup, and an
intentionally expression-free result. The slice removes two production lines /
190 characters / 39 exact `o200k_base` tokens. The exact pre/post imported
evidence boundary passes 152/152; the broader quest/safety boundary passes
217/217. All 14 Python tests pass. The normal Gradle gate remains unavailable
because the sandbox denies its daemon socket.

## Quest knowledge catalog shared indexing — 2026-11-27

`QuestKnowledgeCatalog` duplicated the bundled load, source-ordered normalized
index, null/duplicate rejection, immutable freeze, and lookup already owned by
`IndexedCatalog`. It now uses that shared contract without changing any of the
220 authoritative quest records or their parsed prerequisite, skill, item,
access, reward, uncertainty, or unlock semantics. A direct regression pins
source order, `Names.words` apostrophe/punctuation lookup, null behavior,
identity preservation, start-location data, and immutable exposure. The slice
removes eight production lines / 490 characters / 100 exact `o200k_base`
tokens. The full authoritative pre/post quest boundary passes 155/155; the
broader acquisition/dependency/account-mode/safety boundary passes 216/216.
All 14 Python tests pass. The normal Gradle gate remains unavailable because
the sandbox denies its daemon socket.

## Quest priority catalog shared indexing — 2026-11-27

`QuestPriorityCatalog` duplicated the bundled load, normalized-name index,
duplicate rejection, immutable freeze, and null lookup already owned by
`IndexedCatalog`. It now uses that shared contract while preserving
`Names.words` lookup, all 42 reviewed score/reason records, and the immutable
snapshot consumed by quest ranking. A direct regression pins curly-apostrophe,
case, punctuation, null, score/reason, size, canonical-key, and mutation
behavior. The slice removes 205 production characters / 42 exact
`o200k_base` tokens with no net production-line change. The focused pre/post
quest-priority/provider/planning boundary passes 68/68; the broader quest,
safety, account-mode, Moons, and ranking boundary passes 212/212. All 14 Python
tests pass. The normal Gradle gate remains unavailable because the sandbox
denies its daemon socket.

## PvM activity catalog shared indexing — 2026-11-27

`PvmActivityCatalog` duplicated the bundled load, ordered exact-ID index,
duplicate/null-key rejection, immutable freeze, and null lookup already owned
by `IndexedCatalog`. It now uses that shared contract while retaining its
normalized name/ID matcher, curated-readiness set, and critical asymmetric
RuneLite compatibility rule: unreviewed new identities remain unavailable,
while a stale bundled identity still fails startup. The slice removes nine
production lines / 431 characters / 92 exact `o200k_base` tokens. The exact
PvM/readiness/goal boundary passes 44/44 before and after; the broader
construction/content/PvM/goal boundary passes 62/62. All 14 Python tests pass.
The normal Gradle gate remains unavailable because the sandbox denies its
daemon socket.

## Infrastructure catalog shared indexing — 2026-11-27

`InfrastructureMilestoneCatalog` duplicated the bundled load, ordered index,
duplicate check, immutable freeze, and null lookup already owned by
`IndexedCatalog`. It now uses that shared contract while retaining its fresh
immutable `all()` copy and provenance. The shared loader also fails closed on a
malformed null ID. The slice removes six production lines / 347 characters /
70 exact `o200k_base` tokens. The exact pre/post boundary passes 15/15 and the
broader catalog/content boundary passes 181/181. The normal Gradle gate remains
unavailable because the sandbox denies its daemon socket.

## Sailing trial observation inlining — 2026-11-27

The three explicit Sailing trial-completion varps previously passed through a
private positive-value adapter with no other caller. Their checks now remain at
snapshot assembly, preserving positive-only evidence and all cache/logged-out
semantics. Coverage now asserts all three trial identities. The slice removes
four production lines / 106 characters / 14 exact `o200k_base` tokens. The
Sailing boundary passes 2/2 before and after, and all nine live-reader suites
pass 31/31. Direct JUnit emitted a non-fatal read-only RuneLite log-file warning;
the normal Gradle gate remains unavailable because the sandbox denies its
daemon socket.

## Bounded history trimming reuse — 2026-11-27

`ProgressSessionSummary` and `RecommendationHistory` duplicated the existing
`ProgressHistory.trimOldest` oldest-first bounding loop. Both now call that
implementation with their original limits, preserving newest-entry order and
immutable summary snapshots. A new regression proves a 120-entry summary keeps
the newest 100 milestones. The slice removes four production lines / 62
characters / 14 exact `o200k_base` tokens. The focused pre/post boundary passes
21/21 and the corrected broader history/milestone boundary passes 30/30. The
normal Gradle gate remains unavailable because the sandbox denies its daemon
socket.

## Adaptive XP-range scan consolidation — 2026-11-27

Adaptive guidance previously scanned the same unlocked route outputs once for
variance, once for minimum XP, and once for maximum XP. One adjacent pass now
collects the same values with the same first-output comparison and 0.001 XP
tolerance. The slice removes 14 production lines / 244 characters / 46 exact
`o200k_base` tokens and two list traversals from applicable guidance builds.
The exact guidance boundary passes 38/38 before and after, and the broader
24-suite non-UI guidance/account-mode boundary passes 141/141. The normal
Gradle gate remains unavailable because the sandbox denies its daemon socket.

## Candidate-provider finalization consolidation — 2026-11-27

Six providers independently performed the identical descending-score sort,
top-N copy, and within-limit return sequence. `CandidateProvider.topByScore`
now owns that exact operation while each caller retains its original cap. No
candidate generation or safety gate moved. The slice removes five net lines /
457 characters / 134 exact `o200k_base` tokens. The exact provider boundary
passes 47/47 before and after, and the broader 22-suite provider/account-safety
boundary passes 173/173. The normal Gradle gate remains unavailable because the
sandbox denies its daemon socket.

## Skilling outfit predicate consolidation — 2026-11-27

`SkillingXpModifierService` had six private full-outfit predicates, each called
exactly once by the adjacent skill switch. Their four observed-piece checks now
live directly in the owning cases, preserving every accepted outfit alias and
the full-set-only 1.025 multiplier. A focused regression covers all six complete
sets and their one-piece-missing fail-closed variants. The slice removes 29
production lines / 485 characters / 138 exact `o200k_base` tokens. The adjacent
boundary passes 15/15 and the broader service/ranking/account-safety boundary
passes 135/135. The normal Gradle gate remains unavailable because the sandbox
denies its daemon socket.

## Universal recipe adapter removal — 2026-11-27

`UniversalActionRecipeResolver.recipe` was a private generic varargs adapter
with exactly one caller. That caller always supplied one essence name and a
unit multiplier of one, so `runecraft` now calls the existing typed
`UniversalActionRecipe.scaled` factory directly. This removes unchecked casts,
unreachable odd-argument handling, and temporary array construction while
preserving the exact action-identity, membership, setup, count, and input
semantics. The slice removes 12 lines / 458 characters / 119 exact
`o200k_base` tokens. The focused pre/post resolver boundary passes 40/40 and
the expanded combined non-UI boundary passes 151/151. The regular Gradle gate
remains unavailable because the sandbox denies its daemon socket.

## Returning-account Quest Cape correction — 2026-11-27

The real-provider returning-account golden reproduced an ordinary Ironman with
Quest Cape selected being diverted from the only incomplete reviewed quest to
an unrelated POH setup. Raising the existing Quest Cape direct-goal weight from
28 to 38 restores the reviewed quest for Main and Iron while preserving UIM's
stronger costume-room setup value and the quest as its actionable second card.
The changed literal has the same character length and both forms encode to 14
`o200k_base` tokens, so the correctness repair adds zero exact production
tokens. The scoped non-UI boundary passes 77/77 tests. A fresh full Gradle gate
could not start because the current sandbox denies the daemon's local socket;
the last complete full gate remains the preceding 1,097-test P2.5 checkpoint.

Baseline: 70 files, 28,615 lines, 1,053,152 characters, 263,288 estimated tokens.
This exceeds the project's internal 150,000 intervention threshold before new expansion.
The latest UI checkpoint added 64 production lines / 746 estimated tokens.

| File | Lines | Characters | Observed responsibility |
| --- | ---: | ---: | --- |
| PlanningEngines.java | 3,383 | 137,288 | Resources, access, requirements, ranking, legacy recipes |
| StrategyServices.java | 2,506 | 96,844 | Multiple strategy services; further semantic audit needed |
| CandidateProviders.java | 2,173 | 85,980 | Cross-system candidates and their final requirements |
| GuidanceServices.java | 2,146 | 78,157 | Adaptive, combat, method, universal and variable guidance |
| DomainTypes.java | 2,496 | 71,287 | Shared domain values; size alone is not evidence of duplication |

File splitting may improve ownership but does not reduce total source size.
The first intervention must remove a duplicated responsibility or replace
embedded knowledge with a validated existing data contract.

## Findings at the baseline that constrain consolidation

1. `UniversalActionRecipeResolver` in PlanningEngines has both a bundled
   `action-recipes.json` table and Java name-based ingredient inference for
   Cooking, Crafting, Fletching, Smithing and other skills. Substring matching
   is treated as an exact recipe in several paths. Moving these strings to JSON
   alone would preserve the inference problem. Migrate a reviewed recipe family
   to explicit identity, quantities and provenance, then delete its fallback.
   Do not call old inferred records verified merely because they were imported.
2. `MethodIntelligenceCatalog` already supplies reviewed ingredients, reusable
   tools, output flow and batch limits. `MethodReadinessService` evaluates that
   contract. Extend this path where it fits; do not create another per-skill
   readiness engine alongside the legacy resolver.
3. Ingredient merging currently has different contracts:
   - AccountResourcePlanner merges by normalized name, skips invalid rows and
     saturates sums. It supports legacy name-only ingredients and resource prose.
   - MethodPreparationService merges by positive item ID and rejects invalid
     identities, conflicting names and unrepresentable totals.
   - UniversalActionRecipeResolver.profileInputs merges by ID or name and adds
     quantities as `int`. Overflow can reach MethodInput's nonnegative clamp,
     turning a positive requirement into zero. Its callers in
     AdaptiveActionSelector and AdaptiveMilestoneGuidanceService currently
     assume a non-null result.
   A common merger must preserve explicit identity and failure semantics; simply
   routing strict preparation through the legacy merger would weaken safety.
4. The generic preparation/readiness classes are small and share affordability
   through AccountResourcePlanner.purchase. Do not rewrite this validated
   boundary to reduce the size of unrelated legacy files.
5. Player-facing copy already lives in `player-text.json`; further bulk string
   extraction from the same code is unlikely to solve the behavioral duplication.

## First intervention delivered

`MethodInput.mergeExact` now owns strict aggregation for typed preparation and
legacy execution-profile inputs. Preparation still requires positive IDs;
profiles may use names. Both reject invalid rows, same-ID name conflicts and
unrepresentable totals. Profile quantity multiplication rejects non-finite or
oversized values before integer conversion. Selection skips an unresolved
profile recipe; guidance returns no plan for it. The name-only resource prose
planner remains unchanged because its semantics differ.

Regression scenarios cover duplicate overflow, individual quantity overflow,
identity conflicts, legacy name support and adaptive selection across all seven
known account modes. This closes the demonstrated safety defect and removes a
duplicate strict merger; it does not claim to solve the total size overage.
Production impact: +5 lines / +97 estimated tokens, no new Java files. New total:
70 files / 28,620 lines / 263,385 estimated tokens. The validation and caller
failure handling account for the small net increase.

## Ordered follow-up work

The completed first step was to close the profile-input overflow path with an explicit unresolved result
and account-level selection tests. Further consolidation of the legacy resource
prose planner requires an explicit policy for invalid rows and saturation; do
not silently broaden exact preparation to use its permissive semantics. Preserve
first-seen ordering and merge consumption before subtracting stock.

Next, migrate one legacy processing family to the reviewed recipe contract.
Research only that family's current Wiki mechanics and RuneLite identities;
record source revisions and contextual assumptions in production data. Compare
old/new coverage explicitly: unsupported actions must become unresolved, not
invented recipes. Remove the replaced family inference and prove capacity,
preparation, account-mode safety and adaptive selection through existing tests
plus targeted scenarios. Report net Java and data growth separately.

Then reassess remaining large classes by responsibility. Candidate provider
membership/build checks are not redundant just because they resemble another
provider's checks; only consolidate after tracing their distinct evidence and
failure paths. Do not mass-move classes or widen readiness while waiting for
reviewer feedback.

## Checkpoint gates

For implementation changes: focused tests during iteration, full clean test/JAR
verification at a coherent checkpoint, catalog validation, privacy scan, manual
diff review and source-size comparison. Record the three existing quest failures
separately; they are not permission to introduce new failures. Architecture-only
reports can reuse the unchanged source checkpoint's test evidence if clearly
identified as such. Reverify actual current Plugin Hub constraints before any
release/submission; this report does not authorize publication.

## Second intervention: remove Cooking name inference

Cooking's raw-name fabrication and special-case wine inference were replaced by
30 exact-match reviewed ingredient rows (29 ordinary fish plus wine). One generic
validated dataset extends the existing resolver; no per-food Java branches were
added. Runtime validation and membership gating add a net 20 Java lines / 393
estimated tokens while normalized data adds 13,176 bytes. This is a safety and
knowledge-boundary improvement, not a claim of total source-size reduction.

The next consolidation should reconcile overlapping legacy action inputs and
method-intelligence recipes without losing their distinct readiness/output
contracts. Other skill fallbacks remain unreviewed; do not mass-import them as
trusted records. Coverage and intentional unresolved foods are documented in
METHOD_INTELLIGENCE.md.


## Third intervention: one source for shared ingredients

Extracted reviewed recipe loading/validation from the legacy resolver into
`ReviewedActionRecipeCatalog`, a shared knowledge component. Ten method recipes
now reference its ingredients instead of repeating item IDs, names, quantities
and stackability. Referenced membership is enforced at the method boundary;
method capacity, output, equipment and access contracts stay separate. Inline
Fletching recipes are unchanged.

The extraction removes 31 lines from PlanningEngines but adds a net 61 production
lines / 659 estimated tokens across the project (71 files, 28,701 lines, 264,437
estimated tokens). This is a consolidation of fact ownership, not a net source
reduction. The single new catalog is a reusable domain boundary, not a subsystem
per skill. No additional training method is enabled by this change. Future
reviewed ingredient families should reuse this boundary; do not repeat its
validator or create another recipe catalog.


## Fletching proof of the shared contract

The existing regular/oak arrow-shaft methods now reference reviewed ingredients.
A generic calculator-units-per-batch field preserves their different counting
semantics; the oak record remains method-only when calculator units are unknown.
Removed one hard-coded arrow-shaft inference branch and the now-unused integer
ceiling helper (six Java lines). Generic conversion adds four lines: net -2
production lines, +73 characters / +19 estimated tokens, no new Java files.
Cooking/Fletching capacity, membership, preparation and selection scenarios
remain the behavioral gates. The next embedded-knowledge seam is the remaining
Crafting/Fletching inference in UniversalActionRecipeResolver: suffix-based wood,
metal and composite input guesses must be replaced only with reviewed facts,
not transcribed into trusted data indiscriminately.

## Elemental battlestaff inference removed

Replaced the existing four-element Crafting assembly family with four reviewed
rows in the shared catalog. Deleted the six-line substring/element inference
branch in UniversalActionRecipeResolver; no replacement production Java was
needed. Net production delta: -6 lines / -284 characters / -71 estimated tokens.
This is semantic knowledge removal rather than a file move. Targeted scenarios
retain the four canonical recipes and reject invented higher-XP staff candidates
for Main/Iron/UIM; membership is explicit in the reviewed records. Remaining
Crafting gem, jewellery, leather, glass and bird-house inference still requires
its own evidence-backed migration. No broad method expansion is implied.

## Glassblowing inference removed

Seven existing calculator actions now reuse the shared reviewed schema. Deleted
the four-line glass-product substring rule, with no replacement production Java.
Net delta: -4 lines / -246 characters / -62 estimated tokens. Review distinguished
output-item membership from crafting membership and the calculator Fishbowl
label from the empty bowl produced. Tests preserve canonical input quantities
and reject filled/unknown products and members crafting on F2P accounts. No
schema, validator, per-method Java or broad method coverage was added.

## Ordinary dart inference removed

Eight reviewed rows replace the legacy two-line dart-suffix/first-word ingredient
guess. No replacement Java or schema was added: -2 production lines / -143
characters / -36 estimated tokens. Exact per-item quantities preserve the
existing ordinary family; unsupported atlatl and invented variants fail closed.
The atlatl input/XP discrepancy discovered during research is documented in
METHOD_INTELLIGENCE.md. Other projectile inference and legacy execution-profile
input transformations remain separate follow-up work, not certified by this
migration.

## Alternate profile path consolidated

Four existing execution profiles now consume reviewed recipe inputs instead of
repeating raw-food, wine and dart ingredient rules. The dart-tip inference enum
value and five-line switch branch are deleted. A generic reviewed-input dispatch
plus membership plumbing replaces them: net +4 Java lines / +316 characters /
+79 estimated tokens, with no new production file. This near-flat adapter closes
a separate inference path rather than adding another recipe validator. Regression
coverage compares both input paths and rejects unknown names that still match
profile terms. Remaining legacy profile transformations need separate migration.

## Both ordinary bolt inference paths removed

Nine reviewed records replace the universal metal-bolt inference and its
allowlist/exclusion helper. The existing execution profile uses the same source;
its UNFINISHED_BOLT enum and suffix-appending switch branch are removed too.
Net production change is -16 Java lines / -771 characters / -192 estimated
tokens, with no added schema, validator or production file. Exact IDs also remove
the fabricated spacing in the old adamant unfinished-item name. The RuneLite
dragon-bolt icon/label issue is documented separately rather than hidden behind
a speculative alias. No broad method expansion is implied.

## Final raw-name transformation removed

RAW_ACTION_ITEM and its prefix/suffix logic are deleted. The unresolved karambwan
profile now uses the reviewed-input boundary and cannot manufacture an ingredient
list while its cooking lesson and execution setup remain unobserved. Net change:
-5 production Java lines / -198 characters / -50 estimated tokens; no new
production file, schema, validator or recipe record. This deliberately preserves
the unresolved route instead of expanding support without an access contract.

## Checked recipe scaling shared across legacy and reviewed paths

Removed the saturating multiply helper and the independent reviewed-recipe
scaling loop. Legacy catalog rows, legacy inferred recipes and reviewed recipes
now use one checked quantity boundary plus the existing exact-input merger.
Overflow or incomplete identities discard the whole recipe rather than retaining
partial inputs or claiming an exact Integer.MAX_VALUE requirement. Duplicate
materials merge before guidance receives the recipe. Explicit no-consumable
activities keep their separate representation.

This correctness consolidation adds a net 7 production Java lines / 419
characters / 105 estimated tokens, with no new production file or catalog data.
The prior saturation regression now asserts rejection and a valid boundary;
additional cases cover catalog overflow, duplicate totals and invalid identities.
Existing recipe provenance and access limitations are unchanged.

## Both gem-cutting name transformations removed

Six reviewed deterministic records replace the universal gem-name inference and
the UNCUT_GEM profile transformation. The existing crafting_gems profile uses the
shared catalog; variable soft gems and the conflicting zenyte XP remain unresolved.
The gemName helper still serves legacy jewelry and is not claimed as removed.
Net production change: -7 Java lines / -358 characters / -90 estimated tokens,
without new production files, schemas or validators. No broad method expansion.

## Stage transitions share recipe and access checks

Adaptive stage resolution formerly used only name matching and future levels,
so an action rejected by execution selection could still shorten the current
stage. It now reuses the same profile-input boundary and membership policy,
with live membership supplied by RecommendationEngine. The legacy overload
fails closed to UNKNOWN. Both paths reject non-finite or non-positive XP.
Curated method level-band boundaries remain independent and preserved.

Net production change: +9 Java lines / +526 characters / +132 estimated tokens;
no added production file or data. This consolidates eligibility policy rather
than adding an action-specific exception. It does not certify future resources,
access unlocks or setup; it only prevents unsupported actions from creating a
spurious recipe transition.

## Adaptive resource coverage uses reviewed identities

AdaptiveActionSelector now uses the existing ItemIndex ID lookup when a recipe
supplies a positive item ID. Name-only legacy inputs retain their existing lookup.
This closes the gap between reviewed ingredient identity and selection scoring:
a display label cannot substitute for a different reviewed item, and a changed
label cannot hide stock with the correct ID. Existing mode-safe containers,
observation gating and group-storage opt-in remain in ItemIndex.

Net production change: 0 lines / +48 characters / +12 estimated tokens. No new
production file, catalog data or policy service. Regression scenarios cover all
six iron modes, UIM bank exclusion and enabled observed group storage; existing
name-only profile scenarios continue to cover the legacy path.

## Ownership queries respect explicit observation state

ItemIndex now uses ItemsState.isObserved for ordinary inventory, equipment and
bank evidence, rather than treating a non-null DTO as an observation. One shared
predicate replaces the parallel null checks across ownership completeness,
quantity queries and ranked-item queries. Unknown container payloads cannot
satisfy supplies; independently observed carried stock remains countable even
when the bank is unknown. A zero lower bound is not proof of an empty container.

Net production change: +5 Java lines / +131 characters / +33 estimated tokens.
No new production file or catalog data. Regression coverage distinguishes known
empty and explicitly unknown snapshots across all account modes, rejects
unobserved payloads, and preserves UIM's distinct resource/ownership boundaries.

## Container quantities share checked accumulation

ItemsState's single-ID, multi-ID and name-predicate totals now use one positive
stack accumulator. Duplicate requested IDs match a stack once; invalid negative
stacks cannot subtract observed stock. Totals stop at Integer.MAX_VALUE as an
ownership lower bound instead of wrapping into a shortage. This differs from
recipe requirements: an unrepresentable required quantity still fails closed.
Observation checks remain at the existing caller boundaries.

Net production change: +3 Java lines / +110 characters / +27 estimated tokens,
with no new production file or data. Three independent accumulation loops were
replaced. Regression coverage includes duplicate IDs, overflow through each
query surface, invalid stacks and the actual preparation consumer.

## Preparation shares ownership policy

MethodPreparationService now delegates purchase observation to ItemIndex's
primary ownership boundary and acquisition observation to its usable ownership
boundary. The duplicate inventory/equipment/bank/UIM/group completeness helper
and local observation helper are removed. The explicit UNKNOWN-mode acquisition
rejection remains; known carried or retrieved stock still resolves independently.

Net production change: -13 lines / -504 characters / -126 estimated tokens, with
no new production files or data. Added cross-mode acquisition scenarios verify
that unknown inventory or equipment cannot justify a detour, while known empty
observations can. Existing purchase and group-storage tests cover those paths.

## Explicit recipe scope replaces the broad review flag

The seven migrated execution profiles now declare exact recipe keys; the broad
reviewedInputs flag is removed. A shared catalog row is knowledge, not permission
to use that row in every method matching a substring. Validation and resolution
reuse the existing catalog and profile boundary, without a new service or file.

Net production change: +15 Java lines / +754 characters / +189 estimated tokens.
This is an intentional correctness boundary, not a source reduction claim. No
recipe facts were added. Cross-product coverage checks all seven profiles against
all 66 reviewed rows; a misleading ID/category cannot promote another activity.

## Paired bow inference paths removed

Reviewed standard-bow records replace both universal cutting/stringing heuristics
and the LOG_FOR_BOW profile branch/enum. The existing wood helper remains for
shield/stock and bird-house paths; it is not claimed as removed. Crossbows no
longer inherit a log recipe from an overbroad suffix. Exact profile references
separate cutting from stringing, and the conflicting Willow stringing XP stays
unresolved rather than receiving guessed support.

Net production change: -8 Java lines / -382 characters / -96 estimated tokens;
no new production file, schema or validator. Twenty-three evidence-backed records
replace existing inferred coverage, with no new training methods.

## Shared Smithing profile bar inference removed

Removed BAR_FOR_SMITHED_ITEM, its metal-name construction switch branch, and the
platebody-versus-one-bar default. All three consumers now reference the existing
reviewed recipe catalog. This corrects undercounted multi-bar bronze items and
prevents broad bronze search terms from admitting unrelated activities. No new
training method or schema was added. The universal smithingBarsFor fallback is
still present and is not counted as removed.

Net production change: -11 Java lines / -580 characters / -145 estimated tokens.
Twenty-eight verified recipe rows replace the profile heuristic; shared universal
lookup also reuses those rows. Source XP/action units were cross-checked against
current RuneLite, including the ten-tip batch represented by one Smithing action.

## Universal Smithing inference retired

Removed the remaining Smithing metal-name recipe constructor and smithingBarsFor
quantity classifier. Reviewed anvil records are now the sole anvil recipe source;
unsupported names fail closed. Existing exact furnace records remain unchanged.
Production reduction: 24 lines / 1,110 characters / 277 estimated tokens, with no
new production file. One reviewed iron 2h sword row preserves an existing F2P
route (Wiki revision 15320140, three iron bars, XP agrees with RuneLite).
Regression coverage exercises invented and unreviewed names across membership
states, plus retained reviewed quantities.

## Furnace recipe consolidation

Moved seven deterministic standard-furnace input records from the legacy recipe
list into the shared reviewed catalog and removed the unconditional iron ore
claim. No Java production growth or new schema. This checkpoint consolidates
existing knowledge and fixes uncertain supply arithmetic rather than adding a
training route. Regression tests protect iron uncertainty and retained furnace
input IDs/quantities across membership states.

## Shared material identity lookup

Consolidated ID-first MethodInput lookup in ItemIndex for adaptive selection,
universal ranking and account supply planning (including restricted-storage
reporting). Replaced the supply planner's name-only grouping key with identity
keys. No game-specific Java or catalog expansion. The small shared helper growth
fixes disagreement between selection and supply guidance; it is not represented
as a source reduction. Universal coverage totals now use long arithmetic.

## Checked supply merge consolidation

Removed AccountResourcePlanner's private merge, saturating addition and
MutableNeed carrier. It now delegates to the existing checked MethodInput merge;
both guidance consumers reject an unresolved supply plan. Existing strict
requirement-identity checks remain unchanged. No new schema, model or production file.
Net production change: -53 lines / -1,610 characters / -402 estimated tokens.

## Standard arrow identity correction

Replaced the six standard metal-arrow name guesses with exact reviewed recipe
rows pinned to OSRS Wiki revisions 15397319, 15397320, 15397322, 15397324,
15397326 and 15397327. RuneLite item IDs 39–44 retain their player-facing
`arrowtips` names throughout action guidance and the deterministic dependency
graph. Invented arrow names and non-members now fail closed instead of receiving
a fabricated `arrowhead` input. The generic javelin path remains separate and is
not claimed as reviewed by this checkpoint.

Broad arrows remain a distinct CHECK_NEEDED method because the 300-point Broader
Fletching unlock is not directly observed. The profile now uses RuneLite item
11874's player-facing `Broad arrowheads` name, while generic universal resolution
fails closed instead of implying the unlock is known. The mechanic and identity
were checked against Wiki revisions 15397287 and 15373576.

## Javelin tip inference removed

Replaced all eight RuneLite calculator javelin suffix guesses with exact reviewed
rows for bronze through rune, amethyst and dragon javelins. Each row uses one
javelin shaft and one matching player-facing `javelin tips` item per output;
unknown names and non-members fail closed. Source revisions are 15305303,
15305305, 15182590, 15182826, 15182726, 15372028, 15305300 and 15305299.
The obsolete projectile and first-word helpers were removed rather than retained
for a different family.

## Unobservable leather consumables fail closed

Removed the plain, hard-leather and dragonhide substring fallbacks. They counted
leather but omitted thread, whose five-use state is not observed, and could not
distinguish the thread-free costume-needle unlock. The same path also admitted a
members-only coif on free accounts and let invented names inherit recipes.
Universal leather actions now remain unresolved until a reviewed contract can
represent the needle/thread alternative and its live evidence; no existing
curated training method depended on this fallback.

## Unreviewed wood products fail closed

Removed bird-house, shield and crossbow-stock name inference. Bird-house
crafting counted logs while omitting required clockwork state; shield and stock
suffixes admitted invented names without membership or unlock evidence. These
unreviewed universal actions now remain unresolved, while the existing reviewed
bow recipes and exact headless-arrow recipe are unchanged. No curated training
method depended on the removed fallbacks, and the obsolete wood-name helpers
were removed with them.

## Firemaking inference fails closed

Removed the universal `contains("log")` recipe, which treated pyre logs and
invented future names as ordinary one-log actions. The curated F2P route now
matches only RuneLite's five F2P log-burning action IDs and consumes the action's
observed item identity. Pyre logs, sacred oil and other methods remain unresolved
until their additional inputs and access requirements have reviewed contracts.

## RuneCraft action families separated

The universal one-essence fallback now accepts only the six explicit RuneLite
F2P rune action IDs that have concrete altar guidance. Tiaras, cores, combination
runes, Zeah actions and unknown future runes no longer inherit a false essence
recipe. The relaxed blood and soul profiles now select their exact Arceuus action
IDs and count dark essence fragments. The lava profile was removed because pure
essence alone omitted its elemental-rune and binding-resource requirements.

## Universal Prayer inference retired

Removed the universal bones/ashes/head substring recipe. A calculator item alone
does not identify the selected route: ensouled heads also consume reanimation
runes, and Ectofuntus guidance needs its processing and slime requirements. The
existing F2P-bone and gilded-altar execution profiles retain exact action-item
identity; unsupported Prayer routes now remain CHECK_NEEDED instead of receiving
incomplete universal supply guidance.

## Fishing bait contracts corrected

Universal Fishing no longer claims that every catch has no consumed inputs.
Barbarian routes now select a concrete one-feather-per-catch contract, dark
crabs count dark fishing bait, and the standard anglerfish route counts
sandworms. The exact karambwan execution profile was removed because bait can
be lost on failed attempts; its existing variable guidance remains available.
Unsupported Fishing actions fail closed until a reviewed route identifies their
consumables.

## Farming sapling inference scoped to curated routes

Removed the universal `tree` suffix recipe, which invented sapling names for
unsupported actions and was wrong for special trees. The existing curated tree
profiles retain their selected-action mapping, with the fruit-tree profile now
correctly mapping RuneLite's Pineapple plant action to a pineapple sapling.
Unknown Farming actions remain unresolved instead of inheriting a guessed item.

## Magic curse suffix inference removed

Removed the universal `* curse` suffix recipe. The exact Curse action remains
covered by the existing catalog recipe, and the curated F2P method retains its
explicit execution profile. Invented or future action names no longer inherit
Curse's rune quantities merely from their suffix.

## Construction actions use exact RuneLite identities

Replaced seven legacy substring recipes with six exact RuneLite 1.13.6 action
names. The duplicate, nonexistent Oak Dungeon Door recipe was removed, and the
curated oak-door profile now selects RuneLite's actual
`runelite:construction:oak_door` action. Prefixed or invented furniture names no
longer inherit material quantities from a partial match.

## Legacy action recipes checked against RuneLite identities

Added a pinned-enum coverage invariant for every legacy recipe. It exposed a
dead High Alchemy alias and dose-less Herblore matches. The duplicate Magic row
was removed; Herblore now removes only RuneLite's terminal `(3)`/`(4)` output
dose before exact base-name lookup, and antifire uses its full potion name.
Invented prefixes still fail exact matching.

## Execution profiles require a live action

Added a reachability invariant that runs every execution profile through the
same action matcher used by adaptive selection. It found one dead profile:
Ardougne knights referenced names RuneLite does not expose. The profile now uses
the pinned `runelite:thieving:knight` identity; every execution profile matches
at least one maintained action.

## Birdhouse runs count consumed supplies

The Hunter birdhouse profile no longer claims zero consumed inputs. Nine exact
RuneLite tiers now use reviewed recipes pinned to Bird house trapping revision
15364256. Each emptied/reset house consumes its matching log and a concrete
10-potato-seed bait route; hammer, chisel, and the returned clockwork remain
reusable setup rather than inflated per-house costs.

## Headless arrows use reviewed identities

Moved the remaining headless-arrow Java recipe into the shared reviewed catalog.
The exact RuneLite `Headless arrow` action now consumes item 52 (Arrow shaft)
and item 314 (Feather), pinned to OSRS Wiki revision 15399603. The former plural
alias was not a RuneLite action and now fails closed. P2P gating is preserved.

Deleting the dedicated Fletching branch removes 276 production-Java characters
(about 69 char/4 proxy tokens) while adding 560 reviewed-data characters. The
full clean suite is 950/950, the packaged JAR is 1,255,814 bytes, and the current
source audit is 1,077,288 production-Java characters / 269,322 estimated tokens.
The project remains above the intervention threshold; this is one measured
knowledge-boundary reduction, not a claim that the total size issue is resolved.

## Spinning recipes use reviewed identities and membership

Moved the two spinning-wheel Crafting recipes from the legacy catalog into the
shared reviewed catalog. `Ball of wool` now consumes item 1737 (Wool) and stays
F2P, while `Bow string` consumes item 1779 (Flax) and correctly fails closed for
F2P and unknown membership. The exact RuneLite 1.13.6 action identities are
guarded, and the unsupported plural alias remains unresolved.

This migration changes no production Java, removes 216 legacy-data characters,
and adds 893 reviewed-data characters. The full clean suite is 952/952, the
packaged JAR is 1,255,893 bytes, and the production-Java source audit remains
1,077,288 characters / 269,322 estimated tokens.

## Construction recipes use reviewed plank identities

Moved the five exact Construction recipes from the legacy catalog into the
shared reviewed catalog. Oak larders and doors now use item 8778 (Oak plank),
teak garden benches and mounted mythical capes use item 8780 (Teak plank), and
mahogany tables use item 8782 (Mahogany plank). All five explicitly require P2P;
F2P and unknown membership now fail closed at the recipe boundary. Reusable
hammers, saws, and the returned mythical cape remain setup rather than consumed
inputs.

This migration changes no production Java, removes 642 legacy-data characters,
and adds 2,275 reviewed-data characters. The full clean suite is 953/953, the
packaged JAR is 1,256,012 bytes, and the production-Java source audit remains
1,077,288 characters / 269,322 estimated tokens.

## Magic recipes use reviewed rune identities

Moved the five exact universal Magic recipes from the legacy catalog into the
shared reviewed catalog: Wind Strike, Fire Bolt, Fire Blast, High Level Alchemy,
and Curse. Their base rune quantities now use RuneLite item identities and
pinned Wiki revisions, so universal resource evidence cannot substitute a
different display label. All five remain explicitly F2P. Existing staff-source
setup wording is preserved, and curated execution profiles remain separate;
this migration does not broaden or replace their input contracts.

This migration changes no production Java, removes 751 legacy-data characters,
and adds 2,594 reviewed-data characters. The full clean suite is 954/954, the
packaged JAR is 1,256,152 bytes, and the production-Java source audit remains
1,077,288 characters / 269,322 estimated tokens.

## F2P pottery uses reviewed attempt identities

Moved the six exact F2P pot, pie-dish and bowl shaping/firing actions from the
legacy catalog into the shared reviewed catalog. Shaping consumes item 1761
(Soft clay); firing consumes the matching unfired item identities. Firing setup
now states that quantities are per attempt and low-level pottery can crack, so
successful outputs are not promised. The members-only plant-pot and pot-lid
rows remain legacy and are not certified by this slice.

This migration changes no production Java, removes 705 legacy-data characters,
and adds 2,925 reviewed-data characters. The full clean suite is 956/956, the
packaged JAR is 1,256,350 bytes, and the production-Java source audit remains
1,077,288 characters / 269,322 estimated tokens.

## Plant pots reviewed; quest-locked pot lids fail closed

Moved the two plant-pot shaping/firing actions into the shared reviewed catalog
with explicit P2P access and exact Soft clay / Unfired plant pot identities.
Firing remains attempt-based and does not promise an output. Removed both pot-lid
legacy rows instead of certifying them: crafting pot lids requires partial One
Small Favour progress, which the universal recipe contract cannot currently
observe. They now remain unresolved across every membership state.

This migration changes no production Java, removes 494 legacy-data characters,
and adds 1,009 reviewed-data characters. The full clean suite is 957/957, the
packaged JAR is 1,256,325 bytes, and the production-Java source audit remains
1,077,288 characters / 269,322 estimated tokens.

## Molten glass reviewed; mould-bound tiaras fail closed

Moved conventional furnace `Molten glass` into the shared reviewed catalog as
an explicitly P2P recipe with exact Bucket of sand and Soda ash identities,
pinned to Wiki revision 15288555. The setup keeps Superglass Make outside this
contract because its spell requirements and variable yield differ. Removed the
two tiara legacy rows instead of continuing to treat silver or gold bars alone
as sufficient: both actions require a carried, reusable tiara mould, which the
consumed-input recipe contract cannot currently prove. Both tiaras now remain
unresolved across every membership state.

This boundary changes no production Java, removes 484 legacy-data characters,
and adds 511 reviewed-data characters. The full clean suite is 958/958, the
packaged JAR is 1,256,287 bytes, and the production-Java source audit remains
1,077,288 characters / 269,322 estimated tokens. The legacy catalog is now
confined to the separately bounded Herblore family.

## Repeatable Moons supplies use observed skill quality

Quest completion and the dungeon's infinite gathering tools no longer prove a
sustainable Moons supply loop by themselves. The reviewed preparation profile
now requires 60 Cooking, 55 Herblore, and either 50 Hunter or 60 Fishing before
the exact Moons evidence profile can report grind readiness. These are practical
repeat-farming floors pinned to Perilous Moons revision 15399389, not mandatory
quest-access requirements. The generic preparation contract supports required
skill levels plus one alternative skill group, so the analyzer remains shared
rather than adding a Moons-only branch.

This correction adds 29 production-Java lines / 1,476 characters (about 369
char/4 proxy tokens) and 103 catalog characters. The full clean suite is
960/960, the packaged JAR is 1,257,917 bytes, and the production-Java source
audit is 1,078,764 characters / 269,691 estimated tokens. The added generic
contract is bounded to the demonstrated false-positive and does not change
quest access, player-execution claims, or runtime networking.

## Repeat-farm combat floor stays separate from access

The Lunar Chests preparation profile now uses 70 Attack, Strength, and Defence
for verified repeat-farm readiness, pinned to the Moons money-making guide at
revision 15399704. This does not alter the lower mandatory quest requirements,
prevent an initial clear, require Piety, or claim player execution skill. It
prevents the practical farming goal from treating the quest-oriented 60-stat
recommendation as equivalent to the reviewed repeat-completion baseline.

This correction changes no production Java, adds 54 catalog characters, and
adds 25 packaged-JAR bytes. The full clean suite is 961/961, the packaged JAR
is 1,257,942 bytes, and the production-Java audit remains 1,078,764 characters
/ 269,691 estimated tokens.

## Unknown account modes fail closed for irreversible work

The final candidate safety gate now treats an unknown RuneLite account mode as
potentially Hardcore when a recommendation is irreversible or its build effect
is unknown. Harmless recommendations remain available. Moons regression
coverage now exercises Main, Ironman, Ultimate Ironman, both ranked Group
variants, Unranked Group Ironman, both Hardcore variants, and unknown modes.

This guard adds 52 production-Java characters (13 char/4 proxy tokens) and 14
packaged-JAR bytes. The full clean suite is 963/963, the packaged JAR is
1,257,956 bytes, and the production-Java audit is 1,078,816 characters /
269,704 estimated tokens.

## Moons guidance names a usable return route

The Moons location guidance now identifies the northern Cam Torum entrance and
offers a calcified moth or an already-unlocked Quetzal route. This makes travel
actionable without assuming that a particular landing site has been built.

This data-only correction changes no production Java, adds 55 player-text
characters, and adds 30 packaged-JAR bytes. The focused Moons suite is 16/16,
the packaged JAR is 1,257,986 bytes, and the production-Java audit remains
1,078,816 characters / 269,704 estimated tokens.

## First Herblore recipes use reviewed item identities

Moved Attack potion(3), Antipoison(3), Strength potion(3), and Restore potion(3)
from the legacy recipe table into the shared reviewed catalog. Exact clean-herb,
secondary, and vial identities are pinned to individual Wiki revisions and the
current RuneLite dose-bearing action names. All four production contracts are
P2P; unknown and F2P membership fail closed. The remaining nineteen Herblore
rows stay legacy and are not certified by this slice.

This migration changes no production Java, removes 752 legacy-data characters,
and adds 2,096 reviewed-data characters. The full clean suite is 964/964, the
packaged JAR is 1,258,234 bytes, and the production-Java audit remains
1,078,816 characters / 269,704 estimated tokens.

## Five common Herblore potions use reviewed identities

Moved Energy potion(3), Defence potion(3), Agility potion(3), Combat potion(3),
and Prayer potion(3) into the shared reviewed catalog. Their exact ingredients,
P2P production boundary, Wiki revisions, and current RuneLite action names are
now explicit. Fourteen Herblore rows remain in the legacy table.

This migration changes no production Java, removes 937 legacy-data characters,
and adds 2,623 reviewed-data characters. The full clean suite remains 964/964,
the packaged JAR is 1,258,357 bytes, and the production-Java audit remains
1,078,816 characters / 269,704 estimated tokens.

## Legacy action-recipe table retired

Moved the final fourteen Herblore rows into the shared reviewed catalog. The
thirteen dose-bearing potion/brew actions retain exact `(3)` RuneLite identities;
Weapon poison has its distinct non-dose action and setup contract. Every row is
P2P and carries exact item IDs, stackability, an individual Wiki revision, and a
review date. The legacy table is now empty and a regression test prevents new
unreviewed rows from returning.

This migration changes no production Java, removes 2,615 legacy-data characters,
and adds 7,309 reviewed-data characters. The full clean suite remains 964/964,
the packaged JAR is 1,258,432 bytes, and the production-Java audit remains
1,078,816 characters / 269,704 estimated tokens.

## Dead legacy resolver removed

With the legacy action-recipe table guarded empty, removed its runtime loader,
exact/substring matcher, Herblore dose-stripping shim, and private recipe DTO.
The reviewed catalog is now the only generic consumed-input path; the empty
legacy resource remains solely as an explicit regression boundary.

This cleanup removes 34 production-Java lines / 1,212 characters (303 char/4
proxy tokens) and 1,178 packaged-JAR bytes. The full clean suite remains
964/964, the packaged JAR is 1,257,254 bytes, and the production-Java audit is
1,077,604 characters / 269,401 estimated tokens.

## Shared source-route collection

`AccountResourcePlanner` had two implementations of the same multi-input
resource-route traversal: `mainRoutes` fixed the account mode and Wilderness
flag, while `sourceRoutes` accepted those values. Main planning now calls the
shared implementation with the same `MAIN` / no-Wilderness arguments. Route
ordering, duplicate removal, membership handling, Iron/UIM behavior, purchase
policy, and player-facing text are unchanged.

This removes 17 production-Java lines / 564 Unicode characters, reducing the
internal char/4 estimate by 141 tokens and the reproduced third-party proxy by
157 estimated tokens. The affected resource/preparation boundary passed 25
tests in three suites both before and after the change. The clean integration
gate compiled and built a 1,254,666-byte JAR, then exposed an unrelated RuneLite
1.13.8 quest-corpus update: 1,096 tests ran with four semantic quest failures
for four new quest identities. That baseline drift is recorded separately and
is not hidden as a successful full gate.

## Direct recommendation candidate implementation

`RecommendationEngine.recommendAll` previously forwarded all seven arguments
to a private `recommendAllInternal` method that had no other caller. The public
method is also the intentional override point used by focused strategy tests.
It now owns the unchanged candidate-building body directly, removing the
single-use signature and forwarding call without changing defaults, candidate
ordering, membership, group-storage, Wilderness, goal, preference, or
restricted-build behavior.

This removes 14 production-Java lines / 514 Unicode characters, reducing the
internal char/4 estimate by 129 tokens and the reproduced third-party proxy by
143 estimated tokens. The exact recommendation boundary passed 20 tests in
five suites both before and after the change. A fresh clean RuneLite 1.13.8
gate then passed 1,097 tests in 198 suites with zero failures, errors, or skips
and built a 1,255,425-byte JAR.
