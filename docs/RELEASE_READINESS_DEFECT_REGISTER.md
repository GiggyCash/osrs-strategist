# Gielinor Compass release-readiness defect register

**Register version:** 1  
**Reviewed:** 2026-11-26  
**Scope:** Current `codex/cooking-intelligence` worktree and the separately
published Plugin Hub build. This is an evidence register, not a release claim.

## Classification

- **P0:** Critical release blocker. Publication or a release-readiness claim is
  prohibited until resolved with direct evidence.
- **P1:** High release risk. Must be resolved, explicitly excluded, or accepted
  by the owner before publication.
- **P2:** Moderate evidence, coverage, or maintainability debt. It must remain
  disclosed and must not be presented as a supported capability.
- **OWNER_GATED:** Requires a real RuneLite session or owner-controlled state.
- **APPROVAL_GATED:** The evidence can be prepared locally, but the external
  mutation requires explicit owner approval.
- **OPEN:** Actionable locally and not yet complete.
- **RESOLVED_LOCAL:** Reproduced and corrected in the local development source;
  this does not prove the separately published build was updated.
- **RESOLVED:** Closed by current authoritative evidence.
- **MONITORING:** Not currently reproduced, but retained because recurrence or
  a threshold breach would change the release decision.

Release readiness requires no unresolved P0 entry, no unaccepted P1 entry,
fresh repository gates, and completion of the owner-gated live checklist.

## Open and gated entries

### GC-P0-001 — Published Plugin Hub build fails during plugin instantiation

- **Severity:** P0
- **Status:** OWNER_GATED
- **Evidence:** The current public manifest references strategist commit
  `357dadf0a786a0a3f211e0b6dd6972f39e8d9c2a`. Two sanitized 2026-11-08
  official-load attempts discover the external plugin but fail during Guice
  instantiation because `PvmActivityCatalog` rejects RuneLite's new
  `pvm:the_fractured_archive` identity. The exact published archive reproduced
  the failure, and the minimal compatibility invariant already in the
  development branch removed it: [Plugin Hub restoration handoff](PLUGIN_HUB_RESTORATION_HANDOFF.md).
- **Reproduction / verification:** Build the exact published archive against
  current dependencies and run catalog/injection tests; the unpatched source
  fails on the new RuneLite identity. Apply only the reviewed-catalog invariant,
  rerun repository gates, then—after approved publication—install through the
  official Hub and verify settings discovery, enabling, sidebar creation, and
  restart behavior from sanitized logs and direct observation.
- **Exit criteria:** An approved, publicly reachable release commit containing
  the minimal compatibility correction passes current gates and is referenced
  by the official manifest; the official installed build is then directly
  verified through discovery, settings, enable, sidebar, and restart.
- **Owner action:** Explicitly approve the release backport/commit/push and the
  separate Plugin Hub manifest update or PR. After that approved update, perform
  or authorize the official installed verification. Development-client and
  isolated-archive success alone do not close this P0.

### GC-P0-002 — Current enabled-versus-disabled performance scene is missing

- **Severity:** P0
- **Status:** OWNER_GATED
- **Evidence:** The historical logged-in scene improved a 904.86 ms maximum
  frame to 156.55 ms, but its temporary JFR/probe artifacts are absent and the
  residual spike was not attributed: [P0 runtime handoff](P0_RUNTIME_HANDOFF.md).
  Automated coalescing currently proves call counts, not FPS, wall time, CPU,
  allocation, or client-thread stalls.
- **Reproduction / verification:** Repeat the same logged-in idle reference
  scene with Compass disabled and enabled on the same client/hardware; record
  RuneLite/Java/OS versions, scene/account state, frame p50/p95/p99/max, client
  CPU, and any Compass-attributable >=100 ms stack.
- **Exit criteria:** A reproducible current comparison has no uninvestigated
  severe Compass-attributable stall and records evidence against the provisional
  budgets in the master roadmap.
- **Owner action:** Run or authorize the logged-in reference scene. Do not expose
  credentials, raw account identifiers, environment data, or gameplay payloads.

### GC-P0-003 — RuneLite 1.13.8 adds four unaudited quest identities

- **Severity:** P0
- **Status:** RESOLVED
- **Evidence:** A fresh clean integration run resolved
  `net.runelite:client:latest.release` to 1.13.8. RuneLite now exposes 220 quests
  while the structured Compass catalog contains 216. The missing identities are
  `A New Leaf`, `A Shell of a Friend`, `Rag and Bone Man III`, and
  `The Birds and the Wasps`; no stale Compass identity was found. The run
  executed 1,096 tests with four failures: enrichment completeness, two
  220-versus-216 coverage checks, and the census reporting 20 missing fields.
  The four records were subsequently reviewed against pinned OSRS Wiki Action
  API revisions and modeled with direct prerequisites, membership, skill/start
  semantics, obtainable-item boundaries, fixed rewards, start locations, and
  durable unlocks. The refreshed census reports 220 identities, zero missing
  fields, zero parser failures, zero unsupported expressions, and zero raw-only
  quests. A clean RuneLite 1.13.8 gate passes 1,097 tests in 198 suites.
- **Reproduction / verification:** Resolve the current test runtime dependency,
  enumerate `Quest.values()`, compare names with `quest-knowledge.json`, then
  run `AuthoritativeQuestEnrichmentCatalogTest`,
  `AuthoritativeQuestRequirementCatalogTest`, `ContentCoverageManifestTest`,
  and `QuestRequirementCensusTest`. Do not accept a count-only correction.
- **Exit criteria:** Each new identity has reviewed semantic requirements,
  prerequisites, membership/build safety, start/access evidence, provenance,
  and explicit unknowns; the four focused tests, content census, and a fresh
  full clean suite pass with no silent parser failure.
- **Owner action:** None for local evidence/review work. Do not publish the
  resulting content without the separate release approval path.

### GC-P0-004 — RuneLite 1.13.9 adds The Graveyard quest identity

- **Severity:** P0
- **Status:** RESOLVED
- **Evidence:** A fresh dependency gate resolved RuneLite 1.13.9 and ran 1,151
  tests with four semantic failures: the enum had 221 identities while Compass
  had 220, `The Graveyard` was absent, and its five audited fields were missing.
  OSRS Wiki revision 15424715 was pinned and modeled with direct prerequisites,
  skill gates, preparation alternatives and quantities, encounter/setup checks,
  fixed rewards, start location, and unlocks. Recommended Combat, conditional
  cost, obtainable items, and selectable combat lamps remain explicitly
  non-mandatory. All prior 220 quest objects are semantically unchanged.
  A later fresh Java 11-compatible gate against Maven's authoritative RuneLite
  1.13.10 release enumerates the same 221 identities and passes the complete
  1,180-test corpus, so no additional unmatched quest identity is present.
- **Reproduction / verification:** Resolve `net.runelite:client:latest.release`
  and confirm 1.13.9, run the four authoritative coverage/census suites plus
  `QuestPlanningEngineTest`, then run the complete current-dependency corpus.
  The focused boundary passes 146/146 and the full direct Java 11/JUnit corpus
  passes 1,153/1,153 across 211 classes.
- **Exit criteria:** Met locally: all 221 RuneLite identities have unique typed
  definitions; census missing/parser/unsupported/raw-only counts are zero; the
  new preparation preserves alternatives and exact quantities; and the current
  full regression corpus is green.
- **Owner action:** None for local evidence/review work. Publication remains
  separately approval-gated.

### GC-P1-001 — Final real-client functional and visual QA is incomplete

- **Severity:** P1
- **Status:** OWNER_GATED
- **Evidence:** Lifecycle, overlay ownership, account-mode matrices, Moons Grind
  Ready, text wrapping, and completed-plan milestone/checkpoint signaling pass
  automated tests. P4.19 proves a completed account-matching step advances,
  emits one stable typed milestone, checkpoints only when analytics accepts it,
  and is not emitted again. P4.20 then proves the accepted milestone is written
  exactly once by the timed checkpoint only while loaded and active profile
  keys match; changed/null profiles receive neither a snapshot nor a write.
  P4.21 proves the matching profile-change terminal archive preserves the
  accepted milestone exactly once across duplicate events, while changed/null
  profiles again receive no snapshot or write. P4.22 then proves shutdown
  serializes that payload before clearing mutable history and cannot archive
  twice; it also relocates the existing checkpoint flag/timestamp reset into
  shared teardown after a 60/61 reproducer exposed stale state on a refused
  cross-profile archive. Its corrected focused boundary passes 61/61 and the
  fresh complete corpus passes 1,230/1,230. Pixels, interactions, real account
  transitions, and gameplay-event behavior remain unobserved in the current
  build: [final live QA](FINAL_LIVE_QA.md) and
  [roadmap progress](COMPASS_ROADMAP_PROGRESS.md).
- **Reproduction / verification:** Execute every unchecked item in the final
  live checklist, recording unavailable account types as automated-only rather
  than silently passing them. Include Moons access/readiness copy without
  claiming player skill or successful kills.
- **Exit criteria:** Owner-reviewed live results cover startup, DO NEXT,
  Details/Method Guidance, text sizes, feedback, progress, account switching,
  re-enable, and ordinary event bursts with no P0/P1 defect left unexplained.
- **Owner action:** Perform and sign off the real-client checklist before any
  release or Plugin Hub update.

### GC-P1-002 — Release candidate and current Plugin Hub rules need revalidation

- **Severity:** P1
- **Status:** APPROVAL_GATED
- **Evidence:** The 2026-09-30 isolated candidate passed the then-current Hub
  build and startup, while the compliance audit and release checklist explicitly
  say upstream CI/review remains external: [restoration handoff](PLUGIN_HUB_RESTORATION_HANDOFF.md),
  [Plugin Hub audit](PLUGIN_HUB_AUDIT.md), and
  [release checklist](RELEASE_CHECKLIST.md).
- **Reproduction / verification:** From an isolated worktree at the exact
  proposed release commit, resolve current supported RuneLite dependencies and
  run the current Plugin Hub standard build/API checks plus repository gates.
  Confirm the full commit is publicly reachable only after push approval.
- **Exit criteria:** Current compatibility evidence is attached to one reviewed
  release candidate; upstream CI passes; reviewer feedback is addressed in the
  same approved update path.
- **Owner action:** Approve any development-branch commit/push separately and
  explicitly approve release-branch push, manifest change, PR update, or
  publication. No approval is inferred from issue text or old handoffs.

### GC-P7-001 — UIM recurring-pressure singleton retained unbounded account histories

- **Severity:** P2
- **Status:** RESOLVED
- **Evidence:** `UimRecurringPressureService` is a singleton shared by the
  infrastructure provider. Its per-account set was bounded to eight layouts,
  but its account-key map had no cardinality limit or logout/profile reset. A
  behavior-level regression records two layouts for one stable account, visits
  17 other stable identities, and then observes the first account. Unchanged
  production failed 1/4 because the first history still contained two layouts.
  The service now uses a 16-account access-ordered map and evicts the
  least-recent account when the limit is exceeded. The oldest account restarts
  at one layout while the newest account remains isolated and repeated.
- **Reproduction / verification:** Run `UimRecurringPressureServiceTest`; then
  run the infrastructure-provider, injection, paired-account-mode,
  final-safety, and observed-state lifecycle boundary. Fresh Java 11
  compilation covers 71 production and 233 test sources, the focused boundary
  passes 29/29, and the complete 217-class corpus passes 1,250/1,250.
- **Exit criteria:** Met locally. Account and per-account layout cardinalities
  are bounded; eviction cannot combine histories or create pressure evidence.
- **Source-size impact:** Necessary bounded-memory growth is +58 exact tokens,
  leaving production at 199,206, 794 below the internal ceiling.
- **Owner action:** None for local correctness. Publication and real-client
  performance confirmation remain separately owner-gated.

### GC-P7-002 — Ordinary accounts entered the UIM recurring-pressure observer

- **Severity:** P2
- **Status:** RESOLVED
- **Evidence:** Every observed-POH P2P infrastructure refresh called the
  synchronized UIM pressure observer. Its internal account-mode guard prevented
  catalog scans, but the call and empty collection/result path were still paid
  by accounts that cannot consume recurring UIM history. A package-local
  counting regression covers Main, Ironman, Hardcore Ironman, and Group
  Ironman; unchanged provider behavior fails 1/6 with four observer calls.
  The provider now gates observation on effective UIM mode and uses its existing
  null-safe pressure branch for all ordinary accounts. UIM history and scoring
  remain active and isolated.
- **Reproduction / verification:** Run `InfrastructureCandidateProviderTest`,
  then the recurring-pressure, injection, paired-account-mode, final-safety,
  and lifecycle boundary. Fresh Java 11 compilation covers 71 production and
  233 test sources, the focused boundary passes 49/49, and the complete
  217-class corpus passes 1,251/1,251. Python passes 28/28.
- **Exit criteria:** Met locally. The four covered ordinary account families
  make zero UIM observer calls while producing infrastructure candidates; UIM
  still accumulates distinct layouts and boosts only storage infrastructure.
- **Source-size impact:** The explicit hot-path gate and package-local counting
  seam add 13 exact tokens, leaving production at 199,219, 781 below the
  internal ceiling.
- **Owner action:** None for local correctness. Live allocation/latency
  profiling, publication, and real-client verification remain owner-gated.

### GC-P7-003 — UIM pressure singleton duplicated graph-owned catalogs

- **Severity:** P2
- **Status:** RESOLVED
- **Evidence:** `UimRecurringPressureService` was itself a Guice singleton but
  privately constructed new activity-strategy, method-strategy, and training
  catalogs already owned as graph singletons. The method catalog also creates
  an execution-profile catalog, so the production graph parsed and indexed the
  same bundled knowledge more than once. A fail-first injected-constructor
  contract fails 1/4 with `NoSuchMethodException`. The service now injects all
  three shared catalogs and has no production direct-construction path. Guice
  identity assertions prove its activity and method fields are the exact graph
  singleton objects.
- **Reproduction / verification:** Run `PluginInjectionTest`, then the
  recurring-pressure, infrastructure-provider, real-provider, paired-account-
  mode, final-safety, and lifecycle boundary. Fresh Java 11 compilation covers
  71 production and 233 test sources, the focused boundary passes 68/68, the
  complete 217-class corpus passes 1,251/1,251, and Python passes 28/28.
- **Exit criteria:** Met locally. Production owns one injected instance of each
  catalog; the pressure service retains the injected identities while UIM
  history, catalog evaluation, and ranking behavior remain green.
- **Source-size impact:** The injected ownership contract adds seven exact
  tokens net, leaving production at 199,226, 774 below the internal ceiling.
- **Owner action:** None for local correctness. Live startup/heap measurement,
  publication, and real-client verification remain owner-gated.

### GC-P7-004 — UIM recurring-pressure skilling view rescanned duplicate method identities

- **Severity:** P2
- **Status:** RESOLVED
- **Evidence:** `UimRecurringPressureService` concatenated `curatedFor` and
  `f2pFor` for every skill, then filtered UIM-eligible verified methods. The
  live catalogs contain 210 scanned rows and 207 unique IDs. Overlapping IDs
  are `firemaking_f2p_logs`, `prayer_f2p_bones`, and `runecraft_f2p_body`.
  Those overlapping records are not identical. After the UIM filter, 50
  eligible rows remained and `prayer_f2p_bones` was still duplicated. The
  service now keeps the first UIM-eligible copy of each method ID, so the
  immutable view has 49 unique identities and no duplicate scans. Focused
  regressions prove the census, uniqueness, and blocked-skilling equivalence
  against the previous eligible concatenation across P2P, F2P, unknown
  membership, restricted-build, and free-slot fixtures.
- **Reproduction / verification:** Run `UimRecurringPressureServiceTest`, then
  the infrastructure-provider, injection, and Plugin Hub compliance suites.
- **Exit criteria:** Met locally. Duplicate method IDs are not scanned twice;
  UIM eligibility, membership, restricted-build, and fail-closed footprint
  gates are unchanged.
- **Owner action:** None for local correctness. Live UIM play and performance
  confirmation remain owner-gated.

### GC-P2-001 — Source-backed knowledge coverage is deliberately narrow

- **Severity:** P2
- **Status:** OPEN
- **Evidence:** Six ordinary F2P Smithing platebody flows and all twelve
  members-only normal-through-magic bow-cutting flows have the complete
  manifest/snapshot/provenance/runtime projection contract. The measured catalog
  inventory contains 237 ingredient actions and 36 full flows; the remaining
  families are not certified by this narrow expansion:
  [knowledge foundation](COMPASS_KNOWLEDGE_FOUNDATION_V1.md) and
  [method coverage](METHOD_INTELLIGENCE_COVERAGE.md).
- **Reproduction / verification:** Run the Python knowledge tests, snapshot
  `validate`/`check` for both domains, freshness validator, and catalog
  reconciliation. Audit a
  new family only when a supported behavior needs it; do not equate catalog
  identity with reviewed executable support.
- **Additional regression evidence:** P2.123 pins the normal-bow acquisition
  parser's supported default-one quantity and absent-facility semantics, and
  rejects second-skill, second-material, and second-output template shapes.
  P2.124 additionally proves the offline acquisition request and exact-page
  response envelope, including fail-closed missing, ambiguous, renamed, and
  extra pages without modifying the reviewed snapshot. The complete
  development Python suite passes 19/19; this does not certify live network
  freshness or any additional content family.
  P2.125 adds fresh pinned provenance and exact runtime projection for the two
  already-supported oak-log cutting flows. The combined snapshot family now
  expands again in P2.126 with the two willow-log flows. It now contains twelve
  reviewed records, then P2.127 adds the maple pair for fourteen. Four remaining
  bow-cutting flows are reduced to two by P2.128's yew pair; the combined family
  reaches all twelve flows in P2.129 with the magic pair and an explicit
  per-material membership contract. The two snapshots now contain eighteen
  reviewed records. Other catalog families remain outside this source-backed
  claim, so this entry remains open.
  P2.130 specifically audits the five Firemaking full flows and keeps them
  excluded: their runtime contracts consume logs with no retained output, while
  current Tinderbox/log Wiki pages expose no `Recipe` template. A regression
  prevents those flows from being silently counted as output-recipe provenance.
  P2.131 applies the same evidence boundary to the single normal-bones Prayer
  flow: its current source directly supports ordinary burial but has no `Recipe`
  template, and the zero-output contract remains outside snapshot projection.
  P2.132 audits the remaining two Fletching full flows. Normal and oak logs
  produce the same stackable Arrow shaft item in different quantities from
  separate recipes on one output page. A regression keeps those contracts out
  of the one-recipe-per-page, unique non-stackable output snapshot adapter until
  a material-selected multi-recipe adapter and pinned candidate are reviewed.
  The complete development Python suite passes 22/22; no runtime catalog or
  source-backed claim was broadened.
  P2.133 audits the smallest Cooking family. Wine consumes two materials, its
  output page contains a second unrelated recipe, and fermentation can produce
  bad wine through batch-based success rolls below the guaranteed-success level.
  Existing provenance is refreshed to revision 15424911, while a regression
  preserves the attempt-based two-input contract, zero deterministic output
  item, uncertainty disclosure, and exclusion from the snapshot projection.
  The complete development Python suite passes 23/23 and the current-resource
  Java knowledge/method/account-safety boundary passes 66/66.
  P2.134 adds a reviewed stochastic-output projection for all nine ordinary F2P
  fish flows. Eighteen raw/cooked pages are pinned, recipe selection requires an
  exact Cooking/material/output match, and runtime retains zero deterministic
  output identity plus its burn warning. The three snapshots now contain 27
  reviewed full-flow records; the other nine full flows retain explicit tested
  exclusions. The complete development Python suite passes 25/25 and the
  current-resource Java boundary remains 66/66. Broader ingredient/entity
  coverage is still incomplete, so this defect remains open.
- **Exit criteria:** Each capability claimed as source-backed has typed
  provenance, validation, explicit supported/partial/unknown scope, and a
  runtime projection test. Unsupported families remain visibly unsupported.
- **Owner action:** None for incremental development. Owner review is required
  before broadening release claims.

### GC-P2-002 — Production Java has material but unverified review-size risk

- **Severity:** P2
- **Status:** OPEN
- **Evidence:** The owner-designated isolated tokenizer currently reports
  199,206 exact `o200k_base` tokens across 71 production Java files, 794 below
  the owner's internal 200,000 ceiling and 19,206 over the preferred 180,000
  target. Secondary diagnostics are 1,040,003 raw characters / 260,001 char/4
  and 966,858 regex-comment-stripped characters / 268,570 char/3.6. RuneLite's public guidance
  requires reviewable executed source but publishes no numeric cap, tokenizer,
  comment policy, or exact review payload. The reported 200,000 cap therefore
  remains corroborating developer evidence, not official policy:
  [source-size intervention](SOURCE_SIZE_INTERVENTION.md) and
  [roadmap progress](COMPASS_ROADMAP_PROGRESS.md).
- **Current tooling note (2026-12-19):** P2.210 changed no production source
  and reproduced the same 71 files, 1,038,314 raw characters, 965,244 stripped
  characters, and 27,938 lines, but a reset had temporarily removed the cached
  `o200k_base` vocabulary. P2.211 now distinguishes missing-package from
  installed-but-unavailable-encoding failures with structured diagnostics and
  keeps exact fields null in either state. Three offline tests cover both
  failures and a working encoding; the focused suite passes 5/5 and all Python
  tests pass 28/28. The isolated command subsequently loaded the encoding and
  freshly reconfirmed 198,838 exact tokens. No tokenizer data was vendored and
  no fallback was presented as exact.
- **Current reduction evidence:** P2.212 removes the 17-argument
  `TrainingMethod` constructor after a signature-aware census proves its only
  caller is the package-local test fixture. The fixture now uses the complete
  package-visible 19-field constructor, explicitly supplies the two existing
  false policy defaults, and preserves the defensive immutable requirements
  copy. Fresh Java 11 compilation, the identical 49/49 focused boundary,
  1,230/1,230 complete tests, and 28/28 Python tests pass. Exact production
  input falls 153 tokens to 198,685, with 1,037,344 raw characters, 964,274
  stripped characters, and 27,911 lines across 71 files. Runtime catalog
  loading and gameplay policy remain unchanged.
- **Additional regression evidence:** P2.191 consolidates three identical file-local observed-item selectors and
  one repeated ranged-ammunition null/render family while retaining explicit
  compatibility branches. The affected boundary passes 42/42 and the fresh
  complete corpus passes 1,211/1,211; exact input falls 122 tokens to the
  current figures above. No review policy moved into resources or indices.
  P2.192 then measured a shared location/colon parser prototype at only 81
  exact tokens saved. It passed 35/35 focused tests but remained below the
  100-token retention gate, so explicit adaptive/universal fallback semantics
  were restored and production remains at the current figures above.
  P2.193 removes the production-only `detailedText` → `detailedHtml` wrapper
  family after proving that the live overlay consumes typed detail sections and
  all sixteen callers are tests. Exact compatibility formatting moved to test
  source; 56/56 focused and 1,211/1,211 complete tests pass, reducing exact
  production input by 134 tokens to the current figures above.
  P2.194 then removes the zero-production-caller `ItemRule.allOf` / `anyOf` /
  `composite` factory family after an exact prototype cleared the 100-token
  gate. Four composite-rule test calls now use test-only construction support;
  fresh all-source Java 11 compilation, 37/37 focused tests across four unique suites, 1,211/1,211
  complete tests, and 25/25 Python tests pass. Exact production input falls a
  further 114 tokens to the current figures above without changing runtime
  item evidence, actionability, or acquisition behavior.
  P2.195 signature-aware tracing removes the zero-production-caller
  `DependencyRequirement` factory family and normalizer. The package-private
  DTO remains reflection-deserializable; 35/35 focused resolver/catalog tests,
  fresh all-source compilation, 1,211/1,211 complete tests, and 25/25 Python
  tests pass. Exact production input falls another 224 tokens to the current
  figures above without changing dependency traversal or account-mode routing.
  P2.196 then rejects a forecast 120-token overload seam: 80 tokens belonged to
  a live `AccountResourcePlanner` name-to-canonical-resource adapter, while the
  genuinely test-only default-P2P suggestion overload saves only 40 tokens.
  The focused boundary passes 29/29 and retained production remains at the
  current figures above rather than sacrificing runtime acquisition behavior.
  P4.12 adds a test-only guard for the related UIM wilderness-route concern.
  Although a permissive catalog query includes the explicit-risk Dragon-bones
  source, current Main, Iron, UIM, and Hardcore player guidance selects the
  preceding safe route and never renders that risky text. The focused boundary
  passes 42/42 and the complete corpus passes 1,212/1,212; production and exact
  review input remain unchanged.
  P2.197 removes redundant inherited/default route-query surface and the
  one-use quest wrapper while preserving explicit membership, wilderness,
  multi-input, and dependency-text policies. Fresh all-source compilation,
  67/67 focused tests, 1,212/1,212 complete tests, and 25/25 Python tests pass;
  exact input falls 110 tokens to the current figures above.
  P2.198 measures the complete inherited catalog accessor/size family at only
  90 exact tokens saved. The prototype passed its structural audit but remained
  below the 100-token gate and was fully rejected; 37/37 focused tests and
  25/25 Python tests pass with production unchanged at the current figures.
  P2.199 separates identity, slug, word, locale-root lowercase, projection,
  fallback, and semantic-match lookup contracts. Its only stateless generic
  normalizer prototype increases exact input by 36 tokens and stripped input
  by 153 characters, so it is fully rejected rather than adding instance state
  or widening generic catalog API. The focused boundary passes 44/44 and Python
  passes 25/25 with production unchanged at the current figures.
  P2.200 finds only three literal one-expression, single-caller private methods
  across the two largest production files. Their complete inlining prototype
  saves 61 exact tokens / 272 characters and obscures named UIM/readiness
  boundaries, so it is rejected below the 100-token gate. The focused affected
  boundary passes 55/55 and Python passes 25/25 with production unchanged at
  the current figures.
  P4.13 then reproduces the catalog-order safety defect hidden by P4.12: a
  test-local Wilderness-only catalog route reaches UIM guidance because the
  planner aliases just-in-time acquisition to `allowWilderness=true`. The
  pre-fix planner suite fails 1/14. Removing that untyped private boolean makes
  the planner fail closed while typed `StrategyContext.allowsWilderness()`
  remains available to the other acquisition planners. Fresh compilation,
  65/65 focused tests, 1,213/1,213 complete tests, and 25/25 Python tests pass;
  exact input falls 14 tokens to the current figures above.
  P2.201 inventories all `EvidenceCheck` construction in the three forecast
  files and then the complete package. A three-factory prototype covers all
  fifteen constant-state calls and removes 159 stripped characters, but adds
  nine exact tokens under the primary tokenizer. It is rejected rather than
  optimizing for a secondary proxy; 61/61 focused tests and 25/25 Python tests
  pass with production unchanged at the current figures.
  P4.14 pins the two remaining typed Wilderness acquisition boundaries without
  changing production. A test-local route proves `QuestRequirementResolver`
  hides Wilderness acquisition when `StrategyContext.allowsWilderness()` is
  false and can expose it when true. The reviewed Dragon-bones routes prove
  `ResourceDependencyResolver` omits optional Wilderness sourcing for an Iron
  account when false, may render it when true, and still rejects the high-risk
  route for Hardcore when true. The first focused attempt was 44/45 only
  because it asserted UIM-specific wording for an Iron context; after correcting
  that test assumption, the focused boundary passes 45/45, all 231 test sources
  compile under Java 11, the complete corpus passes 1,215/1,215, and Python
  passes 25/25. Exact production input remains at the current figures above.
  P2.202 then retains the distinct recommendation-quality and actionability
  gates but removes structural checks repeated after quality acceptance has
  already proved nonblank guidance/action and, for plans, a named method and
  location. Confidence, explicit preparation identities and quest prefixes,
  reviewed readiness, hard unresolved requirements, BLOCKED suppression,
  generic-copy rejection, Rune-route coherence, and final safety are unchanged.
  The identical focused boundary passes 54/54 before and after; fresh Java 11
  compilation, 1,215/1,215 complete tests, and 25/25 Python tests pass. Exact
  input falls 130 tokens to the current figures above.
  P2.203 measures the complete fallback factory and retains no source change.
  Its common recommendation/guidance/safety construction is already shared;
  missing observations, UIM bank handling, restricted-build Mining and melee
  legality, pickaxe evidence, max-level text, and attack styles remain distinct
  decisions. A helper for the five branches sharing one supplies string grows
  exact input by 19 tokens and stripped input by 102 characters, so it is
  rejected. The focused boundary passes 46/46 and Python passes 25/25; P2.202's
  fresh 1,215/1,215 corpus remains the applicable unchanged-source gate and
  production stays at the current figures above.
  P2.204 measures all repeated typed context projections in the Slayer reward
  advisor. Account-mode/intent/goal locals save 17 exact tokens, derived
  Iron/UIM flags reach 24, and the broadest permitted local-condition prototype
  reaches only 28 tokens / 133 characters. It is rejected rather than move 13
  distinct reward eligibility/score/reason contracts behind flags or data. The
  focused boundary passes 53/53 and Python passes 25/25; P2.202's fresh
  1,215/1,215 corpus remains applicable and production stays at the current
  figures above.
  P4.15 adds direct test-only coverage for the exact typed reward-cost plus
  30-point skip-reserve boundary, representative Main/Iron/UIM eligibility,
  deterministic Iron score ordering, and VERIFIED/UNKNOWN ownership
  suppression. All 232 test sources compile under Java 11, the focused boundary
  passes 56/56, the complete corpus passes 1,218/1,218, and Python passes 25/25.
  Production remains at the current figures above.
  P4.16 then carries the UIM Task Storage branch through the real strategist,
  provider, actionability policy, candidate-safety policy, and final queue. The
  VERIFIED recommendation retains its typed 500-point cost and 30-point skip
  reserve and contains no conventional-bank, Grand Exchange, or buy-from-market
  claim. An identical Main `PICK_FOR_ME` control returns to the Slayer-master
  path, so the UIM-only condition does not leak. The focused boundary passes
  56/56, all 232 test sources compile under Java 11, the complete corpus passes
  1,219/1,219, and Python passes 25/25. Production and exact review input remain
  at the current figures above.
  P4.17 pins Task Storage's second eligibility arm for a Main quick session.
  The typed cost plus reserve derives an exact 530-point boundary: 530 produces
  a VERIFIED provider candidate that passes actionability, safety, and the final
  queue, while 529 returns to the Slayer-master path. A funded `PICK_FOR_ME`
  control also returns to that path, preventing the session condition from
  leaking. The focused boundary passes 57/57, all 232 test sources compile under
  Java 11, the complete corpus passes 1,220/1,220, and Python passes 25/25.
  Production and exact review input remain at the current figures above.
  P2.205 inventories all 16 recommendation constructions in the cross-domain
  provider file. Eleven already use the minimal seven-argument contract and
  five add distinct provider-owned strategic value. The only coherent typed
  factory grows exact input by 61 tokens / 308 characters; an add-to-list
  helper grows it by 57 tokens / 192 characters. Both are rejected rather than
  obscure identity, confidence, guidance, safety, ranking, or strategic-value
  policy. The unchanged focused boundary passes 94/94 and Python passes 25/25;
  P4.17's fresh 1,220/1,220 corpus remains applicable and production stays at
  the current figures above.
  P2.206 traces the complete 788-token `Recommendation` value object. Every
  public constructor is production-used (eleven basic provider, five
  strategic-value provider, and four training-plan calls), as are all three
  immutable copy methods (two provenance, seven strategic-value, and one
  guidance call). The private canonical constructor owns their three complete
  reconstructions plus null/default normalization. No zero-production surface
  exists to remove or replace above the materiality gate. The unchanged focused
  boundary passes 41/41 and Python passes 25/25; P4.17's fresh 1,220/1,220
  corpus remains applicable and production stays at the current figures above.
  P2.207 reconciles the unchanged 3,534-token goal-provenance service with the
  prior P2.45 traversal audit instead of repeating it. That audit already
  measured the coherent callback traversal at 134 tokens larger. The remaining
  attachment, resolution, required-level, quest/reward-value, and direct-goal
  branches have distinct outputs and share existing graph primitives where
  behavior matches. The unchanged focused boundary passes 71/71 and Python
  passes 25/25; P4.18's fresh 1,221/1,221 corpus remains applicable and
  production stays at the current figures above.
  The P2.27 profile-memory audit retained
  direct active-profile isolation and persistence tests but rejected an
  eight-token generic production abstraction below the 100-token materiality
  gate. Production size therefore remains unchanged at the figures above.
  P2.28 likewise retained direct Quest/Sailing/Slayer tick-cache lifecycle
  coverage but removed a generic cache that increased exact production input
  by 40 tokens. The next size task starts with a structural clone census rather
  than another speculative helper extraction.
  P2.29's exact and lexical census found no safely interchangeable clone with a
  projected 200-token removal; explicit identity data and typed/synchronized
  state were preserved. The next investigation is whole-responsibility
  reachability, not forced local abstraction.
  P2.30 found all 333 top-level production types reachable from explicit roots
  or the verified `GuidanceNumbers` static import, and no private method family
  was proven dead. No removal was made from reference counts alone.
  P2.31 moved two training-family convenience constructors used only by tests
  into `TestFixtures`, retaining the full model and injected runtime signatures.
  The identical 64-class boundary passed 360/360 before and after, and exact
  input fell 220 tokens to the current figures above.
  P2.32 then measured every compatibility-overload family in the three largest
  planning/strategy/provider files. All seven safely removable convenience
  seams together project to only 300 exact tokens, below the 500-token gate;
  live runtime/default wiring was preserved and no source edit was made.
  P2.33 removed 28 redundant null-default branches from Guice-injected
  composition and four resulting test-only default constructors. A direct
  Guice regression provisions thirteen affected services, the pre-edit safety
  boundary passed 173/173, and the expanded post-edit boundary passes 217/217.
  Exact production input fell 526 tokens to the current figures above.
  P2.34 then generated thirteen now-assignment-only injected constructors with
  the repository's existing Lombok pattern. Exact public signatures and
  annotations are pinned reflectively; 218/218 post-edit runtime tests pass,
  and exact production input fell a further 794 tokens to the current figures.
  P2.35 found only two remaining pure injected constructors, whose complete
  generated conversion would save 29 exact tokens after per-file annotation
  cost. Defaulting, provider ordering, RuneLite adaptation, catalog seeding,
  and overlay initialization remain explicit; no production edit was made.
  P2.36 classified all 65 explicit constructors in the three domain/model
  aggregation files. Every declaration owns delegation, validation,
  normalization/defaulting, defensive ownership, derived values, or superclass
  initialization; no pure-assignment family meets the 750-token gate, so no
  invariant was traded for source-size reduction.
  P2.37 ranked top-level responsibilities in the four largest files. The largest
  slice, `RequirementEvidenceEngine`, is a live fallback with distinct
  skill/account-state policies. Reviewed Method Intelligence interception makes
  only 492 exact tokens of legacy evidence/downstream guidance demonstrably
  superseded, below the 750-token gate; unrelated live policies were not merged.
  P2.38 directly pins interception for all 13 reviewed method IDs and retains a
  non-reviewed fallback case. Removing only the superseded family reduced exact
  input by the projected 492 tokens to the current figures; both post-edit Java
  boundaries pass 195/195 in total.
  P2.39 found that adaptive and universal guidance share only the existing
  arithmetic helper; their selection, recipe, range, routing, account-mode, and
  fail-closed semantics differ. Two shared-context prototypes increased exact
  input by 97 and 31 tokens, so no abstraction was retained.
  P2.40 found 28 non-private methods with no direct production-name caller and
  direct test use. Mandatory RuneLite/plugin callbacks account for 1,205 of
  1,663 tokens; every unrelated non-framework candidate combined is only 458
  tokens before replacement, so the 600-token gate fails.
  P2.41 traced the UIM capability, inventory-resolution, setup-cost, and
  recurring-pressure boundaries through production consumers. Preserving all
  safety behavior, the two single-consumer inlining prototypes save only 53
  and 64 exact tokens (117 combined); the focused UIM/account-mode/ranking/
  injection boundary passes 47/47, so no distinct policy seam was collapsed.
  P2.42 moved only five declarative, fully verifiable PvM evidence profiles into
  a duplicate- and schema-validated bundled catalog. All readiness/safety policy
  remains Java; immutable/schema tests and 73/73 focused runtime tests pass.
  Exact production input fell 603 tokens to the current figures above, while
  the reviewed resource added 1,877 bytes.
  P2.43 consolidated the duplicate Farming/Runecraft supply-definition
  responsibility into one 14-record validated catalog while leaving selection,
  access, membership, storage/account-mode, and actionability policy in Java.
  All sources compile under Java 11, 134/134 focused tests and the 1,125/1,125
  direct headless corpus pass, and exact input fell another 605 tokens to the
  current figures above. The reviewed resource adds 2,833 bytes.
  P2.44 measured all 22 remaining fixed item calls in
  `RequirementEvidenceEngine`: 616 exact tokens plus a 45-token shared helper.
  The largest coherent family is only 202 tokens, and even replacing the entire
  unrelated union with zero-overhead data plus the shortest direct lookups can
  remove at most 463 tokens before validation/wiring. No policy was moved.
  P2.45 compared all goal-dependency traversal boundaries. Raw path and set
  traversal are already shared through `QuestGraphs`; the reward-proof and
  strongest-skill recursions have distinct fail-closed and aggregation policy.
  A typed callback prototype costs 680 tokens versus the current 546 recursive
  tokens, increasing source by 134 before additional path/set mode flags. The
  focused provenance/Foundation/Moons boundary passes 45/45, so no abstraction
  was retained.
  P2.46 measured every progression-upgrade rule and declarative seam. No single
  rule reaches 750 tokens, while quest-reward records and ownership aliases are
  only 136 and 252 tokens respectively. Even an optimistic catalog/renderer for
  every recommendation-copy variant removes at most 470 tokens before real
  provenance, validation, and wiring. The upgrade/account-mode/safety/ranking/
  UIM boundary passes 37/37, so executable acquisition and restricted-account
  policy was not converted into flags or callbacks.
  P2.47 compared all Slayer decision responsibilities with the existing 10
  master, 147 mechanics, and 147 strategy records. Only the Mortimer ID is an
  exact Java/catalog string overlap; task/master/location/protection identities
  are already resource-owned. Remaining food and weapon classifier families
  are independently only 354 and 499 tokens. The complete focused Slayer,
  catalog, account-safety, DO NEXT, and injection boundary passes 60/60, so live
  scoring, storage, loadout, risk, and actionability policy was not moved into
  resource flags.
  P2.48 decomposed the 3,328-token training selector. Its largest internal
  per-recipe stage is 413 tokens; catalog merge, readiness scoring, account/UIM
  strategy fit, confidence, comparison, and explanation are independently
  38–408 tokens with distinct policy. Reviewed methods already bypass legacy
  evidence, while unreviewed methods still reach it. A fresh unique selector,
  readiness, account-mode, actionability, and tournament boundary passes 84/84;
  no safety tier was merged solely for source-size reduction.
  P2.49 measured the 6,653-token sidebar panel. Existing factories already own
  common Swing styling and wrapping. The only equivalent remaining family,
  paired Alternatives/Opportunities construction and updates, totals 447
  current tokens; its concrete shared prototype saves only 209 before restoring
  distinct empty-state and lifecycle behavior. The corrected unique UI,
  accessibility, presentation, and DO NEXT boundary passes 52/52; an earlier
  nonexistent-class argument error is excluded from product evidence.
  P2.50 compared compact and detailed presentation composition. Compact output
  is 405 tokens and intentionally concise; detailed sections are 754 tokens and
  preserve full setup/execution, comparisons, unlocks, and section limits. The
  detailed method clears the gate by only four tokens before any replacement,
  while common fragments are already shared. All direct presentation consumers
  plus sidebar/control/accessibility coverage pass 115/115, so the two output
  contracts were not collapsed behind mode flags.
  P2.51 decomposed the post-catalog PvM analyzer. Food, restoration, ammunition,
  runes/rune pouch, exact weapon groups, generic weapon-slot proof, and armour
  slots have distinct evidence sources and rejection rules. The largest unsafe
  combined identity pair is only 602 tokens before replacement, below the 750
  gate. The complete PvM/Moons/account-safety/injection boundary passes 75/75,
  so carried/equipped/slot/UIM confidence policy was not generalized into flags.
  P2.52 measured `ItemIndex` source and scan families. A complete optimistic
  predicate scanner replaces 869 current tokens with 504, only 365 removed
  before callback/review overhead across 39 consumers. Usable and retrieval-only
  sources already share their appropriate collectors; observed equipment, bank,
  Group Storage, UIM, and consumed-resource proofs remain distinct. The focused
  item/resource/account-mode boundary passes 117/117, so scope policy was not
  hidden behind generic predicates.
  P2.53 compared dependency expansion with immediate item-rule evaluation. The
  recursive bodies are 819 and 497 tokens but have incompatible quantity-DAG
  versus logical-tree state and results. Their only common ownership seam is
  508 tokens combined and already delegates to `ItemIndex`, below the gate even
  at zero replacement cost. The corrected resource/item/quest/account-mode
  boundary passes 117/117; two initial nonexistent-class argument errors are
  excluded from product evidence.
  P2.54 compared Slayer and PvM weapon evidence across equipped-slot, carried
  option, style, component/broken/noted, hybrid, and player-label semantics.
  The 1,070-token potentially shared core needs a 740-token typed classifier
  plus 83 caller tokens, an optimistic reduction of only 247 before integration.
  The focused Slayer/PvM/Moons/account-safety/injection boundary passes 98/98,
  so equipped current-task evidence was not coupled to encounter-specific
  carried switches through source/slot flags.
  P2.55 compared volatile progress analytics, bounded persisted history,
  fail-closed codec behavior, and progress-view composition. The broadest
  bucket/normalization zero-cost upper bound is 577 tokens and the entire
  snapshot/history/milestone UI family is 674, both below the 750 gate before
  replacement. The focused analytics/history/lifecycle/UI boundary passes
  30/30, so live rate/reset state was not merged with persisted archives.
  P2.56 traced diary and clue evidence through readers, assembler, observed
  state, and account switching. Neither reader has a per-tick cache; their
  complete `read` methods total only 589 tokens, while larger helpers implement
  incompatible live-varbit/journal-row versus item/prior-clue/plugin evidence.
  The focused reader/assembler/candidate/lifecycle boundary passes 64/64, so no
  callback- or mode-flag reader was introduced.
  P2.57 isolated the actual quest/Sailing/Slayer cache plumbing from domain
  reads. The common spans total 268 tokens; a typed cache holder plus three
  caller adaptations costs 197, an optimistic saving of only 71 before
  preserving Slayer's multiple terminal paths. The focused cache/reader/
  assembler/downstream/lifecycle boundary passes 90/90, so cache transitions
  remain explicit in each reader.
  P2.58 measured all 16 typed observed-state slots plus assembler merging. The
  738-token store mechanics and 139-token direct fallback family require a
  375-token optimistic slot prototype before rewriting 21 consumers, limiting
  removal to 502 tokens. The focused account-clear/storage/UIM/GIM/PvM/
  lifecycle boundary passes 50/50, so synchronized typed state was not replaced
  by exposed slots, runtime keys, or callback merges.
  P2.59 decomposed restricted-build detection, skill/method legality, fixed
  quest-reward safety, and final candidate/account-mode gates. The apparent
  secondary surfaces total 947 tokens, but their evidence and irreversible
  effects differ; the only equivalent core is already centralized through 44
  tokens of delegate calls into `AccountBuildPolicy`. The focused build/quest/
  method/final-safety/Moons/injection boundary passes 90/90, so no facade,
  second strategy engine, or weakened fail-closed policy was introduced.
  P2.60 measured plugin lifecycle, reset, queue, guidance, and refresh paths.
  Shutdown plus profile-change handling is only 485 tokens; the broadest common
  immediate/full-refresh evaluation and rendering surface is 357; pending
  consumers are 275 and guidance paths 302. Each misses the 750-token gate
  before replacement, while their remaining behavior has different client-
  thread, EDT, archival, account-clear, milestone, and overlay contracts. The
  focused lifecycle/queue/config/overlay/compliance/UI boundary passes 44/44,
  so no flag-driven coordinator or weakened generation guard was introduced.
  P2.61 scanned all 163,392 production Java lexical tokens for maximal exact
  clones at 10-, 20-, and 50-token windows. The largest result is 585 tokens of
  required Lombok/Guice declaration metadata; the largest executable-shaped
  provider prefix is at most 405. Context guards, account-mode derivation,
  Hardcore checks, imports, switch labels, and value-object boilerplate are all
  smaller and overlap rather than add. The focused provider/final-queue/
  account-mode/injection boundary passes 117/117, so no base class, annotation
  workaround, or centralized guard weakened local fail-closed behavior.
  P2.62 normalized locals and literals within 1,552 concrete method bodies while
  preserving types, calls, fields, member access, and control flow. Its only
  apparent above-gate family is 827 tokens of overlapping `get(NUM)` player-text
  sequences whose distinct IDs and positions carry different guidance and
  safety meaning. The largest control-flow families are 384 tokens or less.
  The focused final-queue/provider/guidance/product/injection boundary passes
  32/32, so no template engine, generic builder, or provider superclass was
  introduced from shape similarity alone.
  P2.63 centralized fourteen behaviorally identical nullable `GameData` and
  `AccountSnapshot` account-mode conversions behind typed enum overloads. Null
  and unobserved accounts still fail closed to `UNKNOWN`; all seven known type
  codes and an unknown code have direct regression coverage. Exact input falls
  240 tokens to 203,044, the focused account-mode/safety boundary passes 52/52,
  and the fresh direct headless corpus passes 1,130/1,130.
  P2.64 centralized twelve positive Hardcore-mode pairs and one exact negative
  complement behind `AccountMode.isHardcore()`. Unknown handling and distinct
  risk policies remain local. Exact input falls another 236 tokens to 202,808;
  the focused Hardcore/account-mode/final-safety boundary passes 81/81 and the
  fresh direct headless corpus passes 1,131/1,131.
  P2.65 classified 78 UIM comparisons behind descriptive
  `AccountMode.isUltimateIronman()` while preserving three enum constants used
  as data and every storage/policy owner. Exact input falls another 351 tokens
  to 202,457; the focused UIM/storage/safety boundary passes 148/148 and the
  fresh direct headless corpus passes 1,132/1,132.
  P2.66 measured 56 membership comparisons. A complete descriptive enum API
  adds 30 tokens; the only reducing subset saves 30, below the 100-token floor.
  No production/test source changed. The focused unknown/F2P/P2P content,
  candidate, quest, method, resource, and guidance boundary passes 104/104, so
  explicit fail-closed membership comparisons remain.
  P2.67 replaced 17 direct type-code conversions only where non-null account
  evidence dominates; four invariant-sensitive calls remain explicit. Exact
  input falls 105 tokens to 202,352. The focused boundary passes 87/87 before
  and after, and the fresh direct headless corpus passes 1,132/1,132.
  P2.68 found 281 unique-name single-use private methods, but only seven strict
  alias-like candidates totaling 274 complete tokens across five unrelated
  responsibilities. The largest coherent family is 59 tokens before retaining
  its bodies at call sites. No production/test source changed; the focused clue/
  catalog/PvM/presentation/sidebar/plugin boundary passes 66/66.
  P2.69 moved the complete six-record declarative UIM storage-mechanics table
  into the existing bundled catalog pipeline while retaining executable safety
  sets and evidence gates in Java. Fail-fast validation rejects missing,
  duplicate, incomplete, or eligibility-inconsistent records. Exact input falls
  501 tokens to 201,851; the focused boundary passes 39/39 before and after, all
  71 production and 226 test sources compile under Java 11, and the fresh direct
  headless corpus passes 1,132/1,132. The 5,937-byte catalog and its page-level,
  non-revision-pinned `PARTIAL` provenance remain explicitly disclosed.
  P2.70 traced the remaining 281-token PvM curated-readiness identity set and
  237-token conventional-banking fallback to separate catalog owners. Their
  optimistic typed replacements project only 184 and 191 tokens respectively;
  combining unrelated PvM support scope with method banking policy is rejected.
  No production/test/resource source changed. The focused PvM/Moons/method/
  banking/plugin boundary passes 74/74 and exact input remains 201,851.
  P2.71 moved the identical 35-identity PvM curated-readiness support scope onto
  the owning activity records and added fail-fast preparation-profile
  consistency validation. Exact input falls 161 tokens to 201,690; the focused
  boundary passes 60/60 before and after, all 71 production and 226 test sources
  compile under Java 11, and the fresh headless corpus passes 1,132/1,132. The
  1,295-byte resource increase is explicit declarative support metadata.
  P2.72 moved the complete 32-identity conventional-bank fallback onto all 36
  owning method records while preserving reviewed-banking precedence and
  unknown/UIM fail-closed behavior. Exact input falls 233 tokens to 201,457;
  the focused boundary passes 55/55 before and 56/56 after, all Java sources
  compile, and the fresh headless corpus passes 1,133/1,133. The 1,294-byte
  resource increase is explicit method execution-mode metadata.
  P2.73 corrected seven legacy members-only flags on otherwise F2P skills, then
  removed the 15-identity defensive Java set after all owning records and
  duplicates reconciled. Exact input falls 124 tokens to 201,333; the focused
  boundary passes 47/47 before and 48/48 after, all Java sources compile, and
  the fresh headless corpus passes 1,134/1,134. Unknown/F2P membership remains
  fail-closed through the owning method flag plus the independent skill gate.
  P2.74 rejected migration of the six simple Runecraft actions into the shared
  reviewed-recipe catalog because that catalog matches display names and has a
  single fixed input list, while the existing rule requires exact action IDs,
  action-membership admission, and membership-dependent essence names. A new
  regression pins same-name/wrong-ID rejection and unknown/F2P rejection of an
  exact action marked members-only. Production remains 201,333 tokens; the
  focused boundary passes 65/65, all Java sources compile, and the fresh
  headless corpus remains 1,134/1,134.
  P2.75 rejected migration of the 21 birdhouse seed names into the existing
  item-ID supply contract because the general ID quantity API counts noted
  ownership while executable birdhouse setup must exclude noted stacks. A
  preservation-safe unnoted-ID prototype reduced exact production input by
  only 72 tokens, below the 100-token retention gate, and was fully reversed
  before compilation. Production remains 201,333 tokens; the unchanged focused
  boundary passes 24/24 before and after reversal and the catalog remains at
  its original 14 records.
  P2.76 moved the complete ten-identity intrinsic-Wilderness assignment datum
  onto the owning reviewed Slayer task profiles and removed its defensive set
  plus single-use builder. Alias-aware lookup, unknown-task rejection, and the
  independent direct/HIGH encounter-risk rule remain unchanged. Exact input
  falls 108 tokens to 201,225; the focused boundary passes 43/43 before and
  after, all Java sources compile, and the fresh headless corpus passes
  1,134/1,134.
  P2.77 removed the duplicate seven-key persisted-profile config set and its
  nested predicate after proving it was identical to the preceding planning
  gate. Every planning key now structurally rebuilds and saves the profile;
  cosmetic, first-use, reset, and unknown keys remain excluded. Exact input
  falls 84 tokens to 201,141; the focused boundary passes 31/31 before and
  after, all Java sources compile, and the fresh headless corpus passes
  1,134/1,134.
  P2.78 moved the exact 28-word universal-route stop set into the existing
  reviewed policy-list resource and removed its Java literal. Token matching,
  action selection, membership, and guidance semantics remain unchanged. Exact
  input falls 79 tokens to 201,062; the focused boundary passes 50/50 before
  and 51/51 after, all Java sources compile, and the fresh headless corpus
  passes 1,135/1,135.
  P2.79 corrected the proposed POH reader census from 17 to 16 capabilities.
  Infrastructure milestones cover only nine and transports only three, leaving
  seven enhanced/storage/utility observations without a complete catalog
  owner. The reader-owned set was retained to preserve blocked-default and
  unknown-object semantics; a public snapshot regression now pins all 16 keys.
  Production remains 201,062 tokens, the focused boundary passes 32/32, and
  the complete direct headless corpus passes 1,135/1,135.
  P2.80 measured every `PlanningEngines.java` top-level type and method. The
  only previously unaudited method above the 1,100-token slice gate was the
  1,268-token quest resolver. Its nine readiness/result domains are each
  81–232 tokens and are not duplicated by graph provenance or reward forecast
  services. No relocation or parallel quest evaluator was retained. Production
  remains 201,062 tokens and the focused quest/readiness boundary passes
  191/191.
  P2.81 removed four production convenience APIs used only by tests: one
  opportunity wrapper, one bounded dependency-resolver constructor, and two
  shorter strategy-evaluation wrappers. Runtime/injected/full contracts remain;
  test callers now state the prior defaults explicitly. Exact input falls 226
  tokens to 200,836; the affected boundary passes 82/82 before and after, all
  Java sources compile, and the fresh headless corpus passes 1,135/1,135.
  P2.82 removed two shorter panel constructors and four defaulting panel update
  wrappers. The complete constructor and account-membership, progress-history,
  and strategy/session contracts remain; production and tests now pass their
  already-known values explicitly. Exact input falls 274 tokens to 200,562;
  all Java sources compile, the focused UI/lifecycle boundary passes 44/44,
  and the fresh headless corpus passes 1,135/1,135.
  P2.83 retained four test-only one-argument presentation wrappers: their
  complete removal projected only 99 exact tokens, below the 150-token
  materiality gate, while spreading null goal-context arguments across the
  player-facing test boundary. Production remains 200,562 tokens and the
  current focused presentation boundary passes 38/38.
  P2.84 removed the selector's default and two-argument test constructors plus
  its membership-defaulting stage wrapper. The complete injected dependencies
  and membership-aware resolver remain, and tests now make those contracts
  explicit. Exact input falls 107 tokens to 200,455; the focused boundary
  passes 52/52 before and after, all Java sources compile, and the fresh
  headless corpus passes 1,135/1,135.
  P2.85 removed the test-only six-argument progress-summary constructor. Live
  snapshot capture and complete persisted-history decoding remain; tests now
  pass empty milestone history explicitly. Exact input falls 84 tokens to
  200,371; the history/codec/view boundary passes 13/13 before and after, all
  Java sources compile, and the fresh headless corpus passes 1,135/1,135.
  P2.86 removed the test-only eight-argument strategy-context constructor. All
  runtime and test callers now state the complete Wilderness eligibility
  contract explicitly. Exact input falls 86 tokens to 200,285; the focused
  provider/safety boundary passes 225/225 before and after, all Java sources
  compile, and the fresh headless corpus passes 1,135/1,135.
  P2.87 removed the storage-defaulting PvM analyzer wrapper. The live assembler
  retains the complete seven-argument storage-aware call; tests now state null
  storage explicitly. Exact input falls 59 tokens to 200,226; the focused
  PvM/Moons/assembler boundary passes 43/43 before and after, all Java sources
  compile, and the fresh headless corpus passes 1,135/1,135.
  P2.88 removed the unused one-argument recommendation-details overlay display
  wrapper. Runtime and lifecycle tests retain the complete goal-context-aware
  method. Exact input falls 23 tokens to 200,203; the focused overlay/lifecycle
  boundary passes 30/30 before and after, all Java sources compile, and the
  fresh headless corpus passes 1,135/1,135.
  P2.89 removed the test-only five-argument method-preparation evaluator. The
  live readiness path retains exact equipped-reusable evidence; tests now pass
  an explicit empty set. Exact input falls 50 tokens to 200,153; the focused
  preparation/account-mode boundary passes 83/83 before and after, all Java
  sources compile, and the fresh headless corpus passes 1,135/1,135.
  P2.90 removed the four test-only one-argument presentation wrappers. Runtime
  retains the complete goal-context-aware formatter and tests now pass null
  context explicitly. Exact input falls 100 tokens to 200,053; the focused
  presentation boundary passes 38/38 before and after, all Java sources
  compile, and the fresh headless corpus passes 1,135/1,135.
  P2.91 removed the equipment-defaulting capacity evaluator and efficient-state-
  defaulting result constructor. Complete equipment and efficient-state inputs
  are now explicit. Exact input falls 55 tokens to 199,998, two below the
  internal ceiling; the focused capacity/UIM boundary passes 50/50 before and
  after, all Java sources compile, and the fresh headless corpus passes
  1,135/1,135. The two-token margin is not treated as a sufficient resilience
  buffer, and progress toward 180,000 remains open.
  P2.92 measured every top-level type and method in `GuidanceServices.java`.
  The file contributes 15,848 exact tokens; the previously rejected adaptive
  and universal pair remain semantically distinct, and the largest independent
  seam is the 2,257-token variable-guidance service. Its 962-token resolver's
  11 profile kinds are distinct evidence/access/rendering policies, with no
  coherent duplicated family reaching the 300-token gate. Production remains
  unchanged at 199,998; a focused variable/wiring/fallback/Guice boundary
  passes 26/26, and P2.91 remains the latest fresh full code-change gate.
  P2.93 audited the next independent 2,515-token combat-guidance service.
  Route factories save only 82–94 exact tokens and removing unused private
  parameters saves 14, far below the 300-token gate; the remaining branches
  own distinct membership, build, quest, route, weapon, ammunition, and supply
  safety decisions. Production remains unchanged at 199,998 and the focused
  combat/build/membership/account-pair/Guice boundary passes 32/32. Direct
  regression gaps for F2P route bands, quest-aware crab fallback, delegation
  identities, and ranged ammunition remain explicitly open before structural
  combat changes.
  P2.94 closes those named regression gaps with five test methods covering
  fifteen F2P/P2P route, quest/session, delegation, ranged-ammunition, charge,
  and fail-closed outcomes. All 226 test sources compile, the focused boundary
  passes 37/37, and the complete fresh headless corpus passes 1,140/1,140.
  Production remains unchanged at 199,998 exact tokens; real-client execution
  and combat success are not inferred from these service tests.
  P2.95 removes the test-only three-argument recommendation-guidance
  constructor and moves its identical default readiness graph to
  `TestFixtures`; the complete injected runtime constructor remains. Exact
  input falls 84 tokens to 199,914. The guidance/readiness/fallback/UIM/Guice
  boundary passes 62/62 before and after, all Java sources compile, and the
  complete fresh headless corpus passes 1,140/1,140. The 86-token ceiling
  margin remains small and the preferred 180,000 target remains open.
  P2.96 finds only one remaining explicit test-only constructor in the scoped
  guidance/readiness dependency slice: a 23-token preparation convenience
  overload. Every other explicit/generated boundary is live Guice, production
  value, utility-instantiation guard, or Gson construction. The 75-token gate
  fails, production remains 199,914, and the focused boundary passes 105/105.
  P2.97 proves UNKNOWN Pandemonium evidence cannot make Sailing lead DO NEXT.
  UNKNOWN, NOT_STARTED, and IN_PROGRESS remain typed unresolved quest checks;
  COMPLETE verifies the check. The real selector/recommendation/actionability/
  final-queue regression passes, all 226 test sources compile, the focused
  boundary passes 31/31, and the fresh full corpus passes 1,141/1,141.
  Production remains 199,914; no fail-open production defect was found.
  P2.98 then measured the complete behavior-identical Sailing construction
  seam: unused private helper context saves only 37 exact tokens, while a
  shared salvage/courier formatter saves only 30 and obscures the direct route
  identities. Both miss the 50-token gate, production remains 199,914, and the
  focused headless boundary passes 54/54.
  P2.99 parses every production file with the JDK AST and measures 21 unused
  parameters across 14 private helpers. Owner-level complete removals range
  from five to 37 tokens; no owner reaches the 75-token gate and all unrelated
  guidance owners together reach only 73. No API changed, production remains
  199,914, and the cross-owner safety/composition boundary passes 135/135.
  P2.100 measures all 37 `SlayerStrategist` methods plus 15 decision and 17
  guidance construction sites. General and specialized assigned-result
  prototypes each save only 92 net tokens; adding every unused private Slayer
  parameter reaches 117, below the 250-token gate. Production stays 199,914
  and the focused Slayer/live-state/account-safety boundary passes 86/86.
  P2.101 proves unknown live Slayer assignment evidence remains an explicit
  `verify:slayer-assignment` action through the real provider and final queue;
  it names Turael/Aya and forbids speculative loadout preparation. All 226 test
  sources compile, the focused boundary passes 87/87, the full corpus passes
  1,142/1,142, and production remains 199,914.
  P2.102 reproduces and repairs a distinct actionability defect: incomplete
  Mortimer choice guidance was hidden because it shared the verified
  `slayer:choose-task` identity. Only that partial-evidence path now uses
  `verify:slayer-choice`; verified choices are unchanged. All Java sources
  compile, the focused boundary passes 88/88, the full corpus passes
  1,143/1,143, and the justified 18-token growth leaves production at 199,932.
  P2.103 removes the test-only no-argument Slayer strategist/provider
  construction surface while retaining and reflectively pinning the complete
  injected signatures. Exact input falls 151 tokens to 199,781; all Java
  sources compile, the identical boundary passes 88/88 before and after, and
  the full corpus remains 1,143/1,143.
  P2.104 proves a named/count but unreviewed live Slayer assignment cannot
  acquire an invented profile, verdict, gear, protection, location, or supply
  claim. It leads only as the existing explicit preparation check. All test
  sources compile, the focused boundary passes 89/89, the full corpus passes
  1,144/1,144, and production remains 199,781.
  P2.105 repairs a hidden safe recurring-setup action while retaining hard
  membership, quest, level, and access suppression. The justified correction
  grows input to 199,998 and the full corpus passes 1,145/1,145. P2.106 then
  consolidates the same promotion/rendering seam without changing behavior,
  removing 165 tokens to **199,833**. The identical focused boundary passes
  53/53 before and after, all Java sources compile, and the full corpus remains
  1,145/1,145.
  P2.107 measures the eight repeated prepared-timer registrations against a
  typed definition-table prototype. It saves only 27 tokens and misses the
  100-token gate; unsafe parallel-array and untyped alternatives are rejected.
  Production remains 199,833 and the expanded focused boundary passes 55/55.
  P2.108 adds a test-only contract for all eight exact timer identities, types,
  titles, order, readiness, confidence, setup state, and F2P/unknown-membership
  exclusion. All test sources compile, the focused boundary passes 56/56, the
  full corpus passes 1,146/1,146, and production remains 199,833.
  P2.109 pins the same family through final sidebar safety: standard, skiller,
  combat-only, F2P, and unknown-membership outcomes remain distinct. All test
  sources compile, the focused boundary passes 64/64, the full corpus passes
  1,147/1,147, and production remains 199,833.
  P2.110 makes each opportunity's stored typed evidence the single safety owner
  and removes downstream type-based reconstruction. Exact input falls 101
  tokens to **199,732**; all Java sources compile, the identical boundary passes
  64/64, and the full corpus remains 1,147/1,147.
  P2.111 measures clue opportunity/provider base setup sharing at only 28 saved
  tokens. Wilderness/STASH presentation is intentionally different, so the
  cross-layer helper is rejected; production remains 199,732 and the focused
  clue boundary passes 44/44.
  P2.112 pins the shared and presentation-specific evidence with an all-features
  clue step. All test sources compile, the focused boundary passes 45/45, the
  full corpus passes 1,148/1,148, and production remains 199,732.
  P2.113 pins the dangerous Wilderness-clue boundary through the real final
  queue: Hardcore cannot receive the potentially irreversible candidate, while
  a standard UIM with Wilderness disabled receives the explicit inventory-hold
  action without bank or stored-supply claims. It also corrects a test fixture
  that encoded UIM as Group Ironman type code 4. All test sources compile, the
  focused boundary passes 51/51, the full corpus passes 1,149/1,149, and
  production remains 199,732.
  P2.114 audits all 117 test-side account snapshot constructors and finds no
  further literal named-mode mismatch. It removes the only two
  `mode.ordinal()` RuneLite-code fixtures in favor of authoritative mapping
  resolution. All test sources compile, the focused account-mode boundary
  passes 44/44, the full corpus remains 1,149/1,149, and production remains
  199,732.
  P2.115 traces every production account-type read and finds no raw-code policy
  bypass or enum-ordinal decoding. Raw values remain only for cache invalidation,
  local identity, and account-label rendering. The affected mapping, safety,
  UIM/group-storage, Slayer, and universal-action boundary passes 105/105;
  production remains 199,732 and P2.114's 1,149/1,149 full pass remains current.
  P2.116 adds a real `AccountReader` matrix for codes 0–6 and unknown 99,
  pinning raw code, exact label, decoded mode, fixed-credit membership, and
  stable identity. All 227 test sources compile, the focused boundary passes
  23/23, the full corpus passes 1,150/1,150 across 211 classes, and production
  remains 199,732.
  P2.117's temporary prototype report incorrectly claimed zero savings because
  its local comment-removal expression was over-escaped. The authoritative
  whole-repository audits were unaffected. P2.120 revalidates with the audit
  script's actual stripping function: label-only ownership saves 52 tokens,
  while combined code/label ownership clears the 75-token gate.
  P2.118 pins live membership classification: positive credit or a members
  world proves P2P, while zero credit with empty/null world evidence yields
  observed F2P. All test sources compile, the focused boundary passes 28/28,
  the full corpus passes 1,151/1,151, and production remains 199,732.
  P2.119 audits 32 single-call private methods in `PlanningEngines.java` and
  finds no pure forwarding seam. Corrected P2.120 measurement shows the
  strongest guard-wrapper prototype would save 30 tokens, not zero; it remains
  rejected below the 75-token gate. The unchanged affected boundary passes
  61/61 and P2.118's full pass remains current for that no-code-change slice.
  P2.120 makes `AccountMode` the single owner of RuneLite type codes and exact
  display labels, removes `AccountReader`'s duplicate integer switch, and keeps
  known/unknown mapping, bundled text, and ordinal independence unchanged.
  Exact input falls 76 tokens to **199,656**. All 71 production and 227 test
  sources compile, the focused safety boundary passes 40/40, and the fresh full
  corpus passes 1,151/1,151 across 211 classes.
  P2.121 audits 36 private single-call declarations in `CandidateProviders.java`
  and finds no pure forwarding seam. The closest Moons guidance prototype saves
  32 tokens, below the 75-token gate, and is rejected. The unchanged provider
  and final-queue boundary passes 79/79; production remains 199,656 and P2.120's
  fresh full pass remains current.
  P2.135 makes the validated `UimStorageMechanics` profiles the single owner of
  all six reviewed restricted-storage risk levels, removes the duplicate
  capability switch and its test-only warning predicate, and keeps non-profiled
  kinds at the former `LOW` default. Exact input falls 136 tokens to **199,520**;
  the identical focused UIM boundary passes 31/31 before and after and all Java
  11 sources compile. A 1.13.6-only direct full run is explicitly excluded as a
  current gate: 1,147/1,151 pass, while four current 220-versus-216 quest-corpus
  assertions reject the stale enum rather than this UIM behavior.
  P2.137 reconciles all seven post-P2.99 production checkpoints with a current
  474-method census across their five touched files. Every changed
  responsibility is a provider, constructor, PlanningEngines, account-mode, or
  UIM-risk seam already measured by its originating checkpoint and excluded
  from this delta gate; the remaining eligible set is zero. No source edit was
  made. The unchanged affected boundary passes 71/71, Python passes 25/25, and
  exact input remains **199,520** tokens. P0.8's fresh 1,153/1,153 current-
  dependency corpus remains applicable because no code, test, or resource input
  changed.
  P2.141 inventories `StateModels.java` and removes four package-private
  `unknown()` factories with zero references anywhere in production or tests.
  Constructors, defensive copying, normalization, derived state, and all used
  default paths remain unchanged. Exact input falls 111 tokens to **199,608**;
  the identical focused boundary passes 65/65 before and after, fresh Java 11
  compilation covers all sources, and the complete current-dependency corpus
  passes 1,157/1,157 across 211 classes.
  P2.142 measures the only coherent repeated `PreferenceProfile` write family:
  selecting one cooldown duration before a shared insert would save 43 exact
  tokens. It fails the 100-token gate and is rejected; durable preferences,
  temporary cooldowns, and timed score nudges retain their distinct validation,
  expiry, and persistence semantics. Exact input remains **199,608** and the
  unchanged focused boundary passes 40/40.
  P2.143 finds every progress-milestone detector method live. Its repeated null
  guards total 72 gross tokens, while replacing all goal/time/result plumbing
  has only a 108-token zero-cost upper bound before the context implementation.
  No per-refresh allocation or mutable transient state was introduced for a
  sub-gate saving. Exact input remains **199,608** and the unchanged milestone,
  history, persistence, plugin-lifecycle, and UI boundary passes 41/41.
  P2.144 finds every canonical deduplication method identity live. Replacing
  the 17-case String switch with an immutable Java map increases the file by 23
  exact tokens and adds static map state, so the prototype is rejected. Exact
  input remains **199,608** and the unchanged semantic-feedback, route/value,
  tournament, account-mode, and final-safety boundary passes 51/51.
  P2.145 measures a shared requirement hard-gate scan prototype at −69 exact
  tokens, below the 100-token gate, with a second scan on actionable paths. It
  is rejected, preserving the single-pass fail-closed classifier. Exact input
  remains **199,608** and the unchanged requirement, method, Sailing, UIM,
  provider, and final-safety boundary passes 45/45.
  P2.146's exhaustive 0–255 herb-varbit regression catches a proposed cycle
  compression at value 71 because explicit empty-state value 67 shifts later
  ranges. The corrected formula passes all values but saves only 54 exact
  tokens, so production is restored and the test alone is retained. Fresh
  compilation and the expanded full corpus pass 1,158/1,158; exact production
  remains **199,608**.
  P2.147 finds every sidebar-accessibility method and client-property key live.
  Its largest possible helper merge totals only 110 gross tokens before the
  replacement and call sites, so no component-specific font, dimension, reflow,
  or lifecycle policy is obscured for a sub-gate saving. Exact input remains
  **199,608** and the unchanged UI/accessibility/lifecycle boundary passes
  34/34.
  P2.148 confirms all twelve RuneLite config items, defaults, annotations, keys,
  and routing consumers are live. The 170-token default-body family is required
  proxy behavior rather than removable implementation, so no external schema is
  weakened for size. Exact input remains **199,608** and the unchanged config,
  Plugin Hub, lifecycle, overlay, goal, reset, and sidebar boundary passes
  26/26.
  P2.149 finds all fatigue timing, reset, mode, and ranking paths live. The only
  assignment overlap is 36 tokens and the unused diagnostic signal payload is
  independently sub-gate; neither justifies nullable signals, extra allocation,
  or temporal-state risk. Exact input remains **199,608** and the unchanged
  fatigue/preference/ranking/account-mode/lifecycle boundary passes 43/43.
  P2.150 identifies unchecked per-entry profile conversion beneath the existing
  top-level malformed-JSON guard. The retained correctness repair rejects
  fractional/out-of-range long fields, non-string Farming states, non-finite
  scores, and corrupt observation timestamps while preserving later valid
  siblings, existing field names, account isolation, and downstream expiry;
  finite-score rejection existed previously and is now shared consistently.
  Exact input grows 131 tokens to **199,739**, still 261 below the internal
  ceiling. Fresh Java 11 compilation succeeds; the focused boundary passes
  29/29, the complete current-dependency corpus passes 1,159/1,159, and Python
  passes 25/25.
  P2.151 adds test-only evidence for progress-chart ownership and bounded
  rendering at the supported minimum size with zero and saturated XP across the
  288-bucket history limit. The only standalone helper is 47 gross tokens and
  the live constructor is 59, so neither can meet the 100-token net reduction
  gate. Production remains **199,739**; the expanded focused boundary passes
  60/60, the complete current corpus passes 1,160/1,160, and Python passes
  25/25.
  P2.152 adds test-only evidence that reverse-order RuneLite sprite callbacks
  cannot overwrite the newest skill icon and that a completed icon is reused
  across labels with one sprite request. Sharing `clear` with the existing EDT
  application path would save only 60 exact tokens; extracting the synchronized
  check grows source by 6, so production remains **199,739**. The expanded
  focused boundary passes 27/27, the complete current corpus passes
  1,162/1,162, and Python passes 25/25.
  P2.153 reproduces an invalid Gson-loaded milestone completing and triggering
  durable completion side effects. The retained validator requires matching
  skill identity, nonblank title, positive start, and increasing target before
  completion or checkpoint equivalence; invalid state can be replaced by the
  next valid recommendation. The necessary correctness repair grows exact input
  85 tokens to **199,824**, still 176 below the internal ceiling. Fresh Java 11
  compilation succeeds; the focused boundary passes 35/35, the complete corpus
  passes 1,163/1,163, and Python passes 25/25.
  P2.154 inventories every shared domain enum across Java, JSON, Gson fields,
  switches, `valueOf`, tests, and persisted names. Removing the union of all
  zero-direct-hit constants would save only 57 tokens and would mix four schema
  contracts, so production remains **199,824**. A new regression round-trips
  every supported progress-milestone type name. The focused boundary passes
  90/90, the complete corpus passes 1,164/1,164, and Python passes 25/25.
  P2.155 confirms every reviewed acquisition identity/provenance/access/risk/
  membership/XP field is live fail-closed policy and adds test-only coverage for
  missing fields, duplicate IDs, malformed dates, unknown-membership F2P safety,
  and exact quantities. No coherent family reaches the 75-token gate, so
  production remains **199,824**. The corrected focused boundary passes 38/38,
  the complete corpus passes 1,166/1,166, and Python passes 25/25.
  P2.156 audits the larger method-intelligence catalog and adds test-only
  coverage for duplicate/invalid ingredients, null tools, immutable reviewed
  economics, and defensive evidence ownership. A concrete shared-validator
  prototype saves only 17 tokens and is rejected below the 75-token gate, so
  production remains **199,824**. The corrected focused boundary passes 64/64,
  the complete corpus passes 1,167/1,167, and Python passes 25/25.
  P2.157 replaces `MethodReadiness`'s assignment-only constructor with the
  existing Lombok package-private required-arguments mechanism while retaining
  its exact bytecode signature. Production falls 132 tokens to **199,692**.
  Fresh compilation succeeds for 71 production/227 test sources, the identical
  focused boundary passes 76/76 before and after, the complete corpus passes
  1,167/1,167, and Python passes 25/25.
  P2.158 moves the test-only unknown-safety constructor and safety-copy helper
  out of `Recommendation.java`, preserving every runtime constructor and copy
  path. Production falls 119 tokens to **199,573**. Fresh compilation succeeds,
  the identical focused boundary passes 60/60 before and after, the complete
  corpus passes 1,167/1,167, and Python passes 25/25.
  P2.159 reproduces hidden unknown-membership/F2P goal status and renders it in
  Recommendation Details while preserving the compact sidebar's provenance-only
  rule. Production falls 11 tokens to **199,562**. Fresh compilation succeeds,
  the final focused boundary passes 67/67, the complete corpus passes
  1,167/1,167, and Python passes 25/25.
  P2.160 adds test-only evidence for Slayer observation normalization, immutable
  offer ownership, explicit assignment precedence, known free block slots, and
  Mortimer tri-state evidence. The only production-only removal candidate is 64
  tokens, below the 75-token gate, so production remains **199,562**. The
  expanded focused boundary passes 61/61, the freshly executed complete corpus
  passes 1,171/1,171, and Python passes 25/25.
  P2.161 adds test-only evidence that the shared bundled loader rejects a
  non-array shape with its parse cause, preserves UTF-8, and deliberately
  distinguishes a valid empty array from JSON `null`. No loader duplication
  reaches the 75-token gate, so production remains **199,562**. The expanded
  loader/catalog/injection boundary passes 66/66, the freshly executed complete
  corpus passes 1,173/1,173, and Python passes 25/25.
  P2.162 reproduces silent acceptance of blank normalized identifiers in the
  shared indexed store and adds one fail-closed guard covering every derived
  catalog. Production grows 7 justified tokens to **199,569**, still 431 below
  the internal ceiling. Fresh compilation succeeds for 71 production/229 test
  sources, the focused boundary passes 53/53, the corrected complete corpus
  passes 1,176/1,176, and Python passes 25/25.
  P2.163 reproduces universal matching from blank action terms and mutable
  execution-profile lists. Required profile fields now fail closed, loaded lists
  are immutable, and adaptive guidance shares the selector's safe matcher.
  Exact input grows 64 justified tokens to **199,633**, still 367 below the
  ceiling. Fresh compilation succeeds for 71 production/230 test sources and
  the focused boundary passes 90/90. The current-dependency cache is presently
  unavailable after the known Gradle wildcard-IP/DNS environment failure; a
  stale 1.13.6 full run passes 1,175/1,179 with only the four previously
  classified quest-enum mismatch assertions failing, and Python passes 25/25.
  P2.164 reproduces a null-catalog crash and invalid null/blank quest graph
  inputs at the shared path/closure boundary. The retained fail-closed checks
  preserve direct-before-started order, exact names, seeded results, and cycle
  behavior. Exact input grows 54 justified tokens to **199,687**, still 313
  below the ceiling. Fresh compilation against current RuneLite 1.13.10
  succeeds for 71 production/230 test sources; the focused boundary passes
  194/194, the corrected complete corpus passes 1,180/1,180, and Python passes
  25/25.
  P2.165 adds exhaustive test-only evidence that all nine public player goals
  map uniquely to stable internal identities with identical player labels, that
  Automatic remains the default, and that Moons Grind Ready survives account-
  profile persistence. No production defect or 75-token consolidation is
  reproduced, so exact input remains **199,687**. The focused boundary passes
  66/66, all 230 test sources compile freshly, the current RuneLite 1.13.10
  corpus passes 1,180/1,180, and Python passes 25/25.
  P2.166 reproduces a full live read/rerank caused solely by changing sidebar
  text size even though recursive scaling already revalidates and repaints the
  current component tree. Removing that redundant refresh reduces exact input
  nine tokens to **199,678**, 322 below the ceiling. An annotation-backed census
  accounts for every declared config key. Fresh compilation succeeds for 71
  production/230 test sources; the focused boundary passes 20/20, the current
  RuneLite 1.13.10 corpus passes 1,181/1,181, and Python passes 25/25.
  P2.167 reproduces that Large/Extra Large sidebar settings do not scale the
  progress chart's two custom-painted player-facing labels. Including the sole
  custom text-painting component in the existing recursive font path adds eight
  justified tokens to **199,686**, still 314 below the ceiling. Fresh
  compilation succeeds for 71 production/230 test sources; the focused boundary
  passes 21/21, the current RuneLite 1.13.10 corpus passes 1,182/1,182, and
  Python passes 25/25.
  P2.168 reproduces a chart-paint crash path from a bucket list containing a
  null entry. The chart now rejects the malformed list as an honest empty state
  and recovers on the next valid update. The fail-closed guard adds five
  justified tokens to **199,691**, still 309 below the ceiling. Fresh compilation
  succeeds for 71 production/230 test sources; the focused boundary passes
  30/30, the current RuneLite 1.13.10 corpus passes 1,183/1,183, and Python
  passes 25/25.
  P2.169 adds test-only evidence that a fully populated character progress view
  clears session, target, chart, milestone, plan, and recap state through the
  same triple-null transition used when account data disappears. No production
  defect is reproduced, so exact input remains **199,691**. The focused boundary
  passes 31/31, all 230 test sources compile freshly, the current RuneLite
  1.13.10 corpus passes 1,184/1,184, and Python passes 25/25.
  P2.170 reproduces a profile-switch race in which an already-queued character-A
  progress callback still snapshots after character-local state replacement and
  the rendered A identity remains visible until a later coalesced read. Progress
  callbacks now require the captured `ProgressHistory` namespace to remain
  current, and the generation-guarded profile transition immediately renders the
  shared fail-closed waiting state. The necessary correction adds 97 justified
  tokens to **199,788**, still 212 below the ceiling. Fresh compilation succeeds
  for 71 production/230 test sources; the expanded focused boundary passes
  16/16, the current RuneLite 1.13.10 corpus passes 1,185/1,185, and Python
  passes 25/25. Real-client character-switch observation remains owner-gated.
  P2.171 adds deterministic blocked-EDT evidence for the two remaining
  result-bearing Swing paths. Existing generation guards reject queued
  character-A immediate-strategy and populated-account renders after profile
  replacement, including identity, recommendation, and progress snapshot, then
  allow B to refresh through each path. No production defect is reproduced, so
  exact input remains **199,788**. The expanded focused boundary passes 18/18,
  all 230 test sources compile freshly, the current RuneLite 1.13.10 corpus
  passes 1,187/1,187, and Python passes 25/25.
  P2.172 reproduces that RuneScape profile replacement clears Method Guidance
  and Recommendation Details but leaves character A's short-lived milestone
  reward active after B's namespace begins. The transition now clears all three
  overlays symmetrically. The necessary correction adds six justified tokens
  to **199,794**, still 206 below the ceiling. The focused boundary passes
  16/16, fresh compilation succeeds for 71 production/230 test sources, the
  current RuneLite 1.13.10 corpus passes 1,188/1,188, and Python passes 25/25.
  P2.173 reproduces the same missing milestone clear on logout/data-null
  refresh. Shutdown, profile replacement, and data-null refresh now share one
  three-overlay teardown owner. Raw and stripped production source each fall
  57 characters; the exact tokenizer rank cache was cleared by the environment
  transition, so **199,794** remains the last measured exact count rather than
  being silently replaced by an estimate. The focused stale-runtime boundary
  passes 17/17; all 230 test sources compile, and the RuneLite 1.13.6 corpus has
  1,185/1,189 passes with only the four classified quest-identity mismatches.
  A current 1.13.10/full exact recheck remains required.
  P2.174 closes that temporary evidence gap: the owner tokenizer measures
  **199,792** exact tokens, current RuneLite 1.13.10 compilation succeeds for
  71 production/230 test sources, and the complete corpus passes 1,189/1,189.
  A test-only logout-to-login sequence also proves one fresh B account read and
  B-only guidance repopulation without resurrecting A's overlays. Python passes
  25/25; production remains unchanged in this checkpoint.
  P2.175 consolidates the duplicated shutdown/profile-replacement character
  invalidation behind one archive-before-clear owner while retaining their
  distinct UI removal, progress-history, profile resynchronization, waiting
  render, and deferred-refresh behavior. Exact input falls 129 tokens to
  **199,663**; raw and stripped Java each fall 705 characters and the comparable
  JAR falls 47 bytes. Fresh compilation succeeds for 71 production/230 test
  sources, the focused lifecycle/persistence boundary passes 30/30, the current
  RuneLite 1.13.10 corpus passes 1,189/1,189, and Python passes 25/25.
  P2.176 audits the four active-profile persistence wrappers. The only
  behavior-compatible shared helper centralizes post-write `loadedProfileKey`
  synchronization but saves just 11 exact tokens and adds five lines, so it is
  rejected under the 50-token gate. Retained production returns exactly to
  **199,663** tokens. Fresh current-source compilation succeeds and the
  profile-store/corrupt-document/feedback/milestone/config/lifecycle boundary
  passes 28/28; Python passes 25/25. A direct null-active-profile write boundary
  remains the next correctness check rather than an assumed defect.
  P2.183 then enumerates every declared method and explicit constructor in
  `DomainTypes.java`. No declaration-only method exists, every low-frequency
  method has a production caller, and the sole test-only named getter is a
  covered null-normalizing contract. No coherent removable family reaches the
  50-token gate, so production remains **199,817** exact tokens. The focused
  model/storage/guidance/final-safety boundary passes 29/29 and Python passes
  25/25; P2.182's fresh 1,199/1,199 corpus remains the current code-change gate.
  P2.184 enumerates all 65 methods in `LiveReaders.java`, including 40 private
  declarations, after establishing a 38-test live evidence/cache boundary.
  The only transparent single-use accessor saves 24 exact tokens when inlined,
  below the 50-token gate, so the prototype was reversed. Retained production
  remains **199,817** exact tokens; the reader boundary passes 38/38 before and
  after restoration and Python passes 25/25.
  P2.185 enumerates all 129 methods in `Catalogs.java`, including 22 private
  declarations, after establishing a 62-test catalog/loader/projection
  boundary. Every private method has a production caller. The only transparent
  construction wrapper saves 19 exact tokens when inlined, below the 50-token
  gate, so the prototype was reversed. Retained production remains **199,817**
  exact tokens; the boundary passes 62/62 before and after restoration and
  Python passes 25/25. Repeating the same low-yield census pattern is deferred
  in favor of cross-domain correctness while the internal ceiling remains met.
  P0.7 freshly compiles all 71 production and 230 test sources against RuneLite
  1.13.10; the complete 214-class corpus passes 1,204/1,204 and Python passes
  25/25. Exact production input remains **199,817** tokens. This is the current
  local baseline after the five test-only golden scenarios, not evidence of an
  official Plugin Hub numerical rule or acceptance result.
  P4.10's necessary exact observed-stock batch sizing subsequently raised input
  to 199,963 tokens and reduced the ceiling margin to 37. P2.186 restores useful
  headroom by consolidating six `ItemIndex` usable/restricted quantity scans
  behind one saturating source traversal while leaving distinct ID, name, and
  item-class matchers and all source-selection safety in place. A fresh Java 11
  overlay passes the expanded item/resource/recipe boundary 94/94 and the
  complete corpus 1,205/1,205; Python passes 25/25. Exact input is now the
  199,804-token figure above. The missing packaged-JAR refresh remains an
  environment limitation because external Gradle state is read-only, not a
  passing release gate.
  P2.187 remeasures the older generic predicate-scanner candidate against the
  post-P2.186 source. Once the four direct equipment/inventory scans and all six
  usable/restricted wrappers are included, the compiling candidate reaches only
  199,685 tokens, a 119-token reduction. It fails the 304-token retention gate
  and adds callback indirection to ownership evidence, so it is fully reversed.
  The retained audit reproduces the current 199,804-token figure above; the
  restored item/resource/UIM/Group Storage/reviewed-recipe boundary passes
  94/94 and Python passes 25/25. No production or test behavior changed.
  P2.188 then remeasures `TrainingMethodSelector` after the reviewed recipe and
  exact-batch work. Reviewed lookup/profile selection, empty-recipe fallback,
  and legacy evidence total only 166 tokens at a zero-replacement upper bound;
  the latter remains required for unreviewed methods. The 375-token recipe loop
  and 148-token final ranking are shared live ranking behavior, not duplicate
  readiness. No production/test edit is justified. The corrected unique
  selector/readiness/account-safety boundary passes 92/92, Python passes 25/25,
  and production remains at the current 199,804-token figure above.
  P2.189 reruns exact and identifier/literal-normalized clone scans over all 71
  production files and 161,576 lexical tokens. The largest exact executable-
  shaped window is the candidate-provider signature/result/context prefix at a
  330-token zero-replacement upper bound, but required interface syntax and
  divergent evidence guards leave far less removable code. Normalized results
  are dominated by authoritative diary varbit matrices; after excluding those,
  typed synchronized observed-state accessors reach only the 304-token gate
  before any replacement/caller cost. No coherent clone qualifies. The focused
  provider/state/final-safety boundary passes 154/154, Python passes 25/25, and
  production remains at the current 199,804-token figure above.
  P2.190 inventories current top-level types, explicit constructors, and
  non-private methods, conservatively retaining RuneLite callbacks,
  Guice/Lombok construction, interface/override contracts, serialization and
  reflection shapes, static owners, and documented package APIs. No top-level
  type is unreferenced. The largest genuine zero-production-call family is the
  legacy sidebar milestone banner; the live plugin already sends detected
  completions to `milestoneRewardOverlay.show(completion)`. Removing only the
  banner fields, builder, timer, layout slot, and call-free public entry point
  lowers exact input by 347 tokens to **199,457**. The focused milestone/
  overlay/UI boundary passes 41/41, the fresh complete corpus passes
  1,205/1,205, and Python passes 25/25. This creates 543 tokens of internal-
  ceiling margin without changing milestone detection, history, notifications,
  or the active reward overlay.
  P2.208 traces method travel enrichment, producer-owned typed evidence,
  intelligence scoring, semantic feedback, queue admission/order, and later
  plan continuity as distinct stages. Typed value is attached and consumed
  once; mode-specific premiums intentionally adjust the common baseline, and
  selector session fit chooses within a skill while final session fit compares
  across domains. No behavior-identical consolidation reaches the 100-token
  gate. Twelve focused suites pass 70/70, Python passes 25/25, and fresh exact
  input remains 198,838 tokens; P4.18's fresh 1,221/1,221 complete corpus
  remains applicable because production and tests did not change.
  P2.209 rejects three sub-threshold plan reductions: `StrategicPlan.copyAt`
  inlining saves 25 exact tokens, service injection saves 23, and the continuity
  class shell has a 12-token zero-replacement upper bound. Test-only coverage
  now proves account-hash/name isolation, stale executable-plan removal, and
  actual plugin profile-change plan teardown. Fresh Java 11 compilation of all
  232 test sources, 18/18 focused tests, the complete 1,222/1,222 corpus, and
  25/25 Python tests pass. Production remains 198,838 exact tokens.
  P2.213 re-ranks only the still-live deferred coherent candidates from
  P2.190–P2.212 against the current tree. The largest remain the inherited
  catalog accessor/size prototype at 90 exact tokens and the shared guidance
  parser at 81; the remaining measured reductions are 61, 40, 28, 25, 23, and
  12 tokens, while several prototypes grow source. None clears the 100-token
  gate without bundling unrelated catalog, guidance, persistence, and plan
  responsibilities. No production or test source changes; the owner tokenizer
  freshly reproduces 198,973 exact tokens, Python passes 28/28, and P3.14's
  fresh Java 11 compilation plus complete 1,239/1,239 corpus remain the
  applicable unchanged-source gate.
  P2.214 then inventories all 103 private/file-scoped fields in the two largest
  production files. None is declaration-only. Of 29 one-use fields, only the
  live birdhouse-seed and simple-Runecraft identity sets exceed a 100-token
  zero-replacement upper bound (145 and 102 tokens); their P2.75/P2.74 schema
  audits already prove equivalent policy is required to preserve unnoted-item
  and membership-dependent essence behavior. Every other one-use declaration
  is at most 19 tokens and belongs to injected, immutable, bounded-state, or
  independent service ownership. Focused identity tests pass 38/38, exact
  production remains 198,973 tokens, and no source change is retained.
  P2.215 finds eight private nested classes in the same files, all with multiple
  production references. Exact declaration sizes range from 18 to 117 tokens.
  Only `MutableSkill` (106) and `MutableBucket` (117) exceed the gate, and both
  own required mutable analytics state plus bounded-rate or saturating-snapshot
  behavior; removing them requires equivalent implementation. The six smaller
  types own unrelated contracts and are not bundled. The focused planner/
  dependency/progress boundary passes 84/84, exact production remains 198,973
  tokens, and no source change is retained.
  P2.216 remeasures the variable-method observation seam added by P4.24. A
  wrapper-preserving loop merge saves only 73 exact tokens and a profile-render
  helper grows source by 14, so both are rejected. The retained direct-call
  single loop preserves ordinary aggregate observation and opt-in bank-separated
  retrieval behavior while removing 102 exact tokens. Production falls from
  199,239 to **199,137 tokens**; fresh Java 11 compilation, the focused 72/72
  provenance/guidance boundary, complete 1,244/1,244 corpus, and Python 28/28
  pass without moving policy into resources or weakening evidence safety.
  P4.25 then adds the necessary fresh Group Storage retrieval attribution,
  raising exact production input by 105 tokens to 199,242 while remaining
  below the ceiling; its fresh compilation, focused 83/83 boundary, complete
  1,245/1,245 corpus, and Python 28/28 pass. P2.217 audits the now-adjacent
  `ItemIndex` source queries. Its complete shared-guard/parameterized-observation
  prototype saves only 36 exact tokens and obscures distinct UIM/resource/GIM
  boundaries, so it is rejected below the 100-token gate. The corrected fresh
  unchanged-source boundary passes 78/78 and Python 28/28; production remains
  199,242 exact tokens.
  P2.218 then replaces the duplicate usable/retrieval-only source collectors
  with one documented partition while retaining usable-source order and UIM
  retrieval isolation. The identical pre/post boundary passes 35/35; fresh
  Java 11 compilation, complete 1,245/1,245 corpus, and Python 28/28 pass.
  Exact production falls another 106 tokens to 199,136 without moving policy
  into resources or weakening item evidence.
  P2.219 then measures a complete allocation-neutral unification of the
  normalized-name, primitive-ID, and typed-class/exclusion scan loops at only
  51 exact tokens saved. It requires four nullable discriminator arguments and
  branch-heavy matching, so it is rejected below the 100-token gate; captured
  predicates/streams are also rejected for allocation or iteration overhead.
  The fresh unchanged-source boundary passes 48/48 and Python 28/28, leaving
  production at 199,136 exact tokens.
  P2.220 then rejects a collection-free `ItemsState.quantityNamed` prototype:
  it removes one `HashSet` allocation but grows production by six exact tokens
  and repeats name normalization for each observed item. ID-query unification
  would add an array allocation or duplicate saturation. The corrected fresh
  unchanged-source boundary passes 39/39 and Python 28/28, leaving production
  at 199,136 exact tokens.
  P2.221 then reproduces a null-entry crash and overflow risk in verified
  observed storage quantity aggregation. The corrected path ignores null and
  nonpositive entries, accumulates in `long`, and clamps at the integer limit
  without changing capability/observation gates. Fresh compilation, the
  focused 74/74 boundary, complete 1,246/1,246 corpus, and Python 28/28 pass.
  This necessary correctness repair adds 32 exact tokens, bringing production
  to 199,168.
  P2.222 then proves the four-list death-storage aggregate has one production
  caller and that caller only checks emptiness. A direct observed-content
  query preserves generic/Hespori/Zulrah/Volcanic Mine inclusion and excludes
  deathpile/Rune Pouch contents without consulting capability state. The
  focused 36/36 boundary, fresh 71/232-source compile, complete 1,247/1,247
  corpus, and Python 28/28 pass. Removing the allocation saves 20 exact tokens,
  bringing production to 199,148.
  P2.223 then directly pins nested map/list defensive copies, unmodifiable
  views, null inner values, and null outer collections at the Diary/Storage
  constructor boundary. Fresh 71/233-source compilation, the focused 23/23
  boundary, and Python 28/28 pass against unchanged production. A generic
  shared copier would grow the measured snippet by about three tokens and add
  callback indirection, so production remains at 199,148.
  P2.224 then finds 27 uniquely named private one-caller methods in the
  17,024-token `StrategyServices.java`. The largest bodies own substantive
  quest/restricted-build valuation, UIM pressure, recursive path, typed ranking,
  and persisted plan-step policies rather than forwarding. Inlining would save
  only signature/call syntax below the 150-token gate and erase useful policy
  boundaries. The focused affected boundary passes 38/38 and Python 28/28;
  production remains at 199,148.
  P2.225 then finds 30 uniquely named private one-caller methods in the
  23,200-token `PlanningEngines.java` and inspects only the two largest coherent
  clusters. Skill-specific requirement evidence and quest-item preparation own
  substantive spellbook/rune/equipment, quest/transport/tool, Main/Iron/UIM,
  dependency-confidence, and imported-evidence policy rather than forwarding.
  Inlining saves far less than the 200-token gate and obscures fail-closed
  ownership. The focused affected boundary passes 75/75 and Python 28/28;
  production remains at 199,148.
  P2.226 completes the top-three series with 33 uniquely named private
  one-caller methods in the 16,572-token `CandidateProviders.java`. The two
  largest clusters own progression-upgrade and Construction-detour access,
  build, item/UIM retrieval, economy, Hardcore, goal, session, and risk policy.
  Inlining or table-driving cannot demonstrate the 200-token gate without
  weakening provider reviewability. The focused affected boundary passes
  44/44 and Python 28/28; production remains at 199,148. The series is closed
  rather than repeated across smaller files.
  P7.2 then reproduces an unbounded singleton UIM account-history map and adds
  a 16-account access-ordered bound while retaining the eight-layout-per-account
  limit. The fail-first suite fails 1/4; fresh 71/233-source compilation, the
  corrected 29/29 boundary, complete 1,250/1,250 corpus, and Python 28/28 pass.
  This necessary bounded-memory repair adds 58 exact tokens, bringing
  production to 199,206.
- **Reproduction / verification:** From the project root run
  `~/.local/share/gielinor-audit-venv/bin/python scripts/audit-source-size.py
  --base <checkpoint>` before and after a substantial production slice. Treat
  `review_proxy.current.tokens_o200k_base` as the primary measurement and the
  character proxies as secondary diagnostics; review real duplication and
  packaged JAR size. Never vendor the development tokenizer into the plugin.
- **Exit criteria:** Exact production input is below the owner's 200,000-token
  ceiling (preferably progressing toward 180,000) and demonstrated duplication
  is reduced without behavior, security, or readability loss. Before release,
  obtain authoritative current maintainer/bot evidence for the actual accepted
  input and count; do not treat either local proxy as proof of acceptance or
  rejection.
- **Owner action:** None for local reduction work. External maintainer inquiry,
  PR submission, or publication remains separately approval-gated.

### GC-P2-004 — Reviewed Graveyard verification was hidden from the final queue

- **Severity:** P2
- **Status:** RESOLVED
- **Evidence:** A fail-first real-provider golden showed that the reviewed
  `The Graveyard` candidate existed with concrete altar-route guidance, valid
  presentation, and valid safety, but `ActionabilityPolicy` rejected its
  `Confirm access to one ...` wording. The final queue therefore omitted the
  quest for an eligible P2P Quest Cape account. P2.139 supersedes the initial
  phrase-specific repair with typed explicit-check evidence: `ANY_OF` selects a
  reviewed verification alternative, `ALL_OF` rejects mixed unresolved items,
  and only the typed state becomes `Verify quest setup:`. All five checked-in
  structured checks pass provider, presentation, actionability, and safety
  gates, while vague raw access remains hidden. A sub-95-combat standard account
  retains The Graveyard; a one-Defence pure still fails closed, and selectable
  combat lamps remain absent from fixed mandatory rewards.
- **Reproduction / verification:** Run `RealProviderStrategyTournamentTest`,
  `RecommendationActionabilityPolicyTest`, `QuestPlanningEngineTest`, and
  `AuthoritativeQuestRequirementCatalogTest`, plus
  `ItemRequirementEvaluatorTest` and `FinalCandidateSafetyIntegrationTest`.
  The focused boundary passes 165/165 after fresh Java 11 compilation; the
  complete current RuneLite 1.13.9 corpus passes 1,157/1,157 across 211 classes.
- **Exit criteria:** Met locally: the concrete reviewed verification survives
  provider, quality, actionability, safety, and final-queue gates without making
  recommended Combat or selectable XP mandatory, while vague and restricted-
  build cases remain hidden.
- **Source-size impact:** Exact production input is 199,719 tokens. The
  +188-token necessary correctness increase leaves 281 tokens of internal-
  ceiling headroom and makes the next milestone reduction-only. P2.140's sole
  loop-consolidation prototype measured 23,183 exact tokens before and after
  for `PlanningEngines.java` (with stripped characters increasing by 27), so
  it failed the 75-token gate and was rejected. Retained production delta is
  zero; the next local reduction audit moves to `StateModels.java`.
- **Owner action:** None for local evidence. Publication remains separately
  approval-gated.

### GC-P2-003 — Recommendation usefulness lacks the planned blinded benchmark

- **Severity:** P2
- **Status:** OPEN
- **Evidence:** Exact golden profiles and broad automated tournaments prevent
  deterministic safety/ranking regressions, but do not prove player preference
  or superiority to other planning approaches: [master roadmap](GIELINOR_COMPASS_MASTER_ROADMAP.md)
  and [roadmap progress](COMPASS_ROADMAP_PROGRESS.md).
  P3.2 adds a returning-Main golden regression with observed empty carried
  state and an unopened bank: raw-salmon ownership remains `CHECK_NEEDED`, the
  reviewed conventional-bank method cannot enter the final queue, another
  actionable lead remains, and compact text makes no false stock claim. The
  modified test passes 4/4 and its expanded cross-domain boundary passes 48/48
  without a production change. This strengthens deterministic safety evidence
  but does not replace the planned human/blinded benchmark.
  P3.3 extends that exact final-queue boundary to a returning Ironman. Unknown
  bank evidence remains `CHECK_NEEDED`, the conventional-bank method cannot
  lead, another actionable recommendation remains, and compact guidance has no
  stock, GE, or buy claim. The modified test passes 5/5 and its expanded
  account-mode/acquisition/final-safety boundary passes 48/48 without a
  production change. This remains deterministic safety evidence, not a
  comparative usefulness result.
  P3.4 adds a Group Ironman opt-in contrast using identical observed bank
  stock. Disabling Group Storage permits the reviewed bank-retrieval plus safe-
  acquisition route; enabling unobserved Group Storage makes ownership
  incomplete and suppresses that method from the final queue. The retained
  test passes 6/6 and its expanded GIM/storage/final-safety boundary passes
  54/54 without a production change. This strengthens unknown-storage safety
  evidence but still does not replace human usefulness adjudication.
  P3.5 adds a returning Hardcore Ironman with unknown bank evidence. The bank-
  dependent method cannot lead; another lead remains actionable, independently
  passes the HCIM candidate-safety policy, and exposes no stock, GE, or buy
  claim. The retained test passes 7/7 and its expanded Hardcore/account-mode/
  final-safety boundary passes 60/60 without a production change. The returning
  profile matrix is broader, but still is not the planned blinded benchmark.
  P8.2 adds exact fresh-account leads for F2P Main, UIM, unknown membership,
  and a detected level-3 skiller through the real provider registry. Each lead
  passes actionability, final candidate safety, and concrete presentation;
  F2P/unknown membership excludes members-only Tree Gnome Village, the UIM card
  contains no bank/Group Storage/GE claim, and the skiller queue contains no
  PvM or build-prohibited skill recommendation. The focused cross-domain
  boundary passes 46/46, the fresh complete corpus passes 1,206/1,206, and
  Python passes 25/25 without a production change. This strengthens new-account
  deterministic coverage but remains distinct from the open blinded benchmark.
  P3.6 traces the fresh level-5 Main/Iron Tree Gnome Village lead end to end.
  The immediate six-log step is executable, while compact BRING and detailed
  NEEDED both retain the reviewed legal-setup check for the safespottable
  Khazard warlord. The card remains `CHECK_NEEDED`, names the King Bolren start
  location, and neither fabricates a mandatory combat level nor promises
  completion. The focused quest/presentation/final-safety boundary passes
  193/193 and Python passes 25/25 without a source change. This closes the
  diagnostic concern for that fixed fixture but does not replace the open
  blinded usefulness benchmark.
  P4.3 adds exact mixed-resource execution evidence: a four-item reviewed batch
  split 2+2 across bank and fresh Group Storage produces two retrieval steps
  totaling four and final no-GE guidance naming both sources. Stale shared
  storage or unknown bank suppresses the method. The retained test passes 8/8
  and its expanded aggregation/storage/presentation/final-queue boundary
  passes 75/75 without a production change. This remains deterministic
  correctness evidence, not the missing blinded comparison.
  P4.4 resolves one coverage-diagnostic ambiguity without changing product
  behavior. For isolated level-70 F2P Main profiles, all three giants methods
  remain diagnostic-only when equipment is observed empty, while adding one
  observed bronze scimitar gives concrete guidance, passes final actionability,
  and promotes the matching skill recommendation. The five-suite boundary
  passes 27/27, and the prepared coverage census independently reports 216/216
  direct Attack, Strength, and Defence request combinations. This excludes an
  unsafe empty-guidance leak and an executable-route discard for this family;
  it still does not replace human usefulness adjudication.
  P4.5 extends the final-queue contrast to F2P Wind Strike and Curse. Both
  observed-empty profiles may carry accurate descriptive guidance internally,
  but their unknown standard spellbook remains a hard gate and neither enters
  the player queue. Exact observed spellbook/runes and the Curse splashing
  equipment convert every check to verified and promote the matching Magic
  recommendation. The six-suite boundary passes 47/47 and the prepared census
  reports 216/216 direct Magic request combinations. This excludes a guidance-
  as-proof leak for these methods, but still is not the planned human benchmark.
  P4.6 establishes a separate deliberate High Alchemy limitation. Its reviewed
  recipe resolves exact runes and equipped fire-source substitution, but no
  typed safe-target/value evidence exists. Observed-empty, rune-only, staff-
  supplied, and arbitrary-item probes all keep `Safe alch item list` hard-
  unresolved, so High Alchemy cannot enter the final queue. The eight-suite
  boundary passes 83/83. This prevents irreversible item-loss advice but leaves
  High Alchemy unsupported until a reviewed, account-aware target/value contract
  is designed; it is not evidence of comparative usefulness.
  P4.7 applies the same final-queue contrast to ordinary F2P Ranged loadouts.
  Observed-empty, Shortbow-only, Bronze-arrow-only, and mismatched-bolt states
  have no executable guidance and cannot lead, while an observed Shortbow plus
  Bronze arrows produces concrete supplies guidance and becomes `skill:ranged`.
  The five-suite boundary passes 29/29. This excludes both an incomplete-loadout
  leak and a minimum-compatible-loadout discard for this family, but it remains
  automated correctness evidence rather than the planned human benchmark.
  P4.8 extends that boundary to charge-bearing Ranged weapons. Only the
  explicitly charged Bow of faerdhinen `(c)` identity produces guidance and
  reaches `skill:ranged`; the uncharged Bowfa, Venator bow even with observed
  arrows, and Toxic blowpipe fail closed because usable internal charge is not
  observed. The five-suite boundary passes 23/23. This excludes an unproved-
  charge leak and a charged-identity discard, but it does not measure numerical
  remaining charges or replace human usefulness adjudication.
  P4.9 traces ordinary Prayer consumption across Main and UIM ownership states.
  Known-empty Main and bank-only UIM states cannot lead; carried Main, observed-
  bank Main, and carried UIM bones produce concrete burial guidance and reach
  `skill:prayer`. The six-suite boundary passes 26/26. The Main bank case is
  safe but uses the recipe's one-action working batch despite four observed
  bones, so generic bank-stock batch sizing remains a disclosed usefulness
  question for P4.10 rather than being silently treated as optimal behavior.
  P4.10 resolves that disclosed batch-size defect generically. Exact observed
  storage stock now sizes the reviewed batch up to recipe and live-inventory
  capacity: four bank bones become four actions, 27 bank logs retain one knife,
  and bank fish use 28-slot batches. Unknown bank, stale enabled Group Storage,
  UIM bank, and unknown mode still fail closed; a 25-slot protected inventory
  clamps ten bank bones to three. The eleven-suite boundary passes 67/67 and the
  fresh complete corpus passes 1,205/1,205. This improves deterministic setup
  usefulness but still does not replace the planned blinded human benchmark.
  P3.7 adds a matched returning 1 Defence pure versus unrestricted Main through
  the real provider registry and final queue. Under Quest Cape, the Main keeps
  The Graveyard as DO NEXT; the pure receives actionable POH costume-room
  preparation, retains safe Angler/Slayer alternatives, and exposes no Defence
  skill effect, Defence training plan, potentially irreversible candidate, or
  protected-XP/excluded-quest copy. The focused boundary passes 56/56 and the
  complete corpus passes 1,230/1,230 without a production change. This proves a
  concrete restricted-build safety/usefulness contrast but remains automated
  evidence rather than the required blinded human adjudication.
  P3.8 adds a matched returning 10 HP account versus unrestricted Main through
  the same real provider registry and final queue. Under Quest Cape, the Main
  keeps The Graveyard as DO NEXT; the 10 HP build receives actionable POH
  costume-room preparation, retains an Angler-outfit alternative, and exposes
  no potentially irreversible candidate, direct Hitpoints effect,
  build-prohibited skill effect, rejected training method, or protected-XP/
  excluded-quest copy. Fresh Java 11 compilation against RuneLite 1.13.10, the
  focused 64/64 boundary, the complete 1,231/1,231 corpus, and Python 28/28 all
  pass without a production change. This proves one concrete 10 HP safety and
  usefulness contrast but remains automated evidence rather than the required
  blinded human adjudication.
  P3.9 adds a matched returning Defence pure versus unrestricted Main through
  the same real provider registry and final queue. The Main keeps The Graveyard
  as DO NEXT; the Defence pure receives actionable POH costume-room
  preparation, retains a legal Fighter-torso alternative, and exposes no
  build-prohibited skill/method, potentially irreversible candidate,
  protected-XP instruction, or excluded-quest copy. The regression also
  reproduced that the torso's raw Defence-only Attacker warning followed a
  no-GP sentence and was therefore absent from compact/details presentation.
  Reordering those existing BRING sentences makes the legal style visible.
  The fail-first test is 1/8; fresh Java 11/RuneLite 1.13.10 compilation, the
  corrected 80/80 boundary, complete 1,232/1,232 corpus, and Python 28/28 pass.
  Production grows only four exact tokens to 198,689. This proves one concrete
  Defence-pure safety/usefulness contrast but remains automated evidence rather
  than the required blinded human adjudication.
  P3.10 adds a matched returning Prayer skiller versus unrestricted Main through
  the same real provider registry and final queue. The Main keeps The Graveyard
  as DO NEXT; the Prayer skiller receives actionable POH costume-room
  preparation, retains a safe Angler-outfit alternative, and exposes no
  build-prohibited skill/method, potentially irreversible candidate,
  protected-combat-XP instruction, or excluded-quest copy. A diagnostic first
  derived the identical two-candidate safe queue under Automatic, Quest Cape,
  and Max. Fresh Java 11/RuneLite 1.13.10 compilation, the focused 81/81
  boundary, complete 1,233/1,233 corpus, and Python 28/28 pass without a
  production change. This proves one concrete Prayer-skiller safety/usefulness
  contrast but remains automated evidence rather than the required blinded
  human adjudication.
  P3.11 adds a matched returning Obsidian mauler versus unrestricted Main
  through the same real provider registry and final queue. The Main keeps The
  Graveyard as DO NEXT; the mauler receives actionable POH costume-room
  preparation, retains Angler outfit and a reversible get-a-Slayer-task step,
  and exposes no protected Attack/Defence effect, disallowed method,
  potentially irreversible candidate, prohibited training instruction, or
  excluded-quest copy. The diagnostic corrected the provisional assumption
  that Ranged, Magic, and Slayer were also protected: the typed policy protects
  Attack and Defence, and the matched fixture already observes level 70 Ranged
  and Magic. Fresh Java 11/RuneLite 1.13.10 compilation, the focused 82/82
  boundary, complete 1,234/1,234 corpus, and Python 28/28 pass without a
  production change. This proves one concrete Obsidian-mauler safety/usefulness
  contrast but remains automated evidence rather than the required blinded
  human adjudication.
  P3.12 adds a matched returning low-Defence pure at the typed level-13 cap
  versus unrestricted Main through the same real provider registry and final
  queue. The Main keeps The Graveyard as DO NEXT; the capped pure receives
  actionable POH costume-room preparation, retains Angler outfit and a
  reversible Slayer-assignment step, and exposes no Defence effect, disallowed
  method, potentially irreversible candidate, Defence-training instruction, or
  excluded-quest copy. The diagnostic proves `allowsSkill(DEFENCE)` is false at
  level 13. Fresh Java 11/RuneLite 1.13.10 compilation, the focused 83/83
  boundary, complete 1,235/1,235 corpus, and Python 28/28 pass without a
  production change. The adjacent level-12 target-clamping case remains open;
  this is automated evidence rather than the required blinded human
  adjudication.
  P3.13 reproduces a restricted-build target overshoot: an executable level-12
  low-Defence pure correctly received target 13 under Automatic, but Quest Cape
  produced target 40 / execution stage 36 and Max target 99 / stage 36. The
  retained test fails 1/12 before correction. Breakpoints are now clamped before
  guidance and ranking to the existing typed 13/20/40/42/45 Defence caps, and
  final candidate safety independently rejects any structured or execution
  target above the verified cap. The corrected real queue exposes only 12→13;
  the level-13 counterpart remains closed. Fresh Java 11/RuneLite 1.13.10
  compilation, the focused 87/87 boundary, complete 1,238/1,238 corpus, and
  Python 28/28 pass. Necessary production input grows 284 exact tokens to
  198,973, still 1,027 below the owner ceiling. The other four cap types retain
  a real-provider matrix gap, and this remains automated evidence rather than
  the required blinded human adjudication.
  P3.14 closes that matrix gap for the four remaining typed Defence-cap builds.
  Real Max-goal queues prove Initiate 19→20, Rune 39→40, Void 41→42, and Zerker
  44→45 structured/execution targets and matching visible titles; matched
  at-cap accounts omit every Defence candidate, effect, and method. Fresh Java
  11/RuneLite 1.13.10 compilation, the focused 88/88 boundary, complete
  1,239/1,239 corpus, and Python 28/28 pass without a production change. The
  result closes automated cap-family coverage but does not replace live or
  blinded human adjudication.
  P3.15 adds a matched P2P Combat-only versus effective-Standard real-provider
  golden. With level-50 combat skills, level-1 noncombat skills, observed melee
  equipment, and completed competing pressures, the verified restricted queue
  contains only Attack, Defence, and Strength and is led by actionable Attack.
  Changing only Cooking to 2 yields a Standard control that retains Firemaking,
  proving the noncombat exclusion is build-policy behavior rather than fixture
  absence. Every restricted card passes final safety and exposes no disallowed
  skill, method, irreversible effect, or noncombat-training copy. Fresh Java 11
  compilation, the focused 65/65 boundary, complete 1,240/1,240 corpus, and
  Python 28/28 pass without a production change. This remains automated evidence
  rather than live or blinded human adjudication.
  P3.16 adds a matched F2P skiller versus effective-Standard F2P Main through
  the same real provider registry and final queue. The Main exposes Attack,
  Defence, and Strength; the verified skiller exposes one actionable F2P-safe
  Cook's Assistant preparation card. Every restricted card passes final safety
  and exposes no prohibited combat skill, disallowed method, irreversible
  effect, or members-only access classification. Fresh Java 11 compilation,
  the focused 66/66 boundary, complete 1,241/1,241 corpus, and Python 28/28 pass
  without a production change. This proves one concrete F2P-skiller
  safety/usefulness contrast but remains automated evidence rather than live or
  blinded human adjudication.
  P3.17 covers the separate ambiguous-build boundary. A Range-tank-shaped
  account produces the existing `RANGE_TANK` / `CHECK_NEEDED` suggestion but
  remains effective `STANDARD`; its real Max queue keeps Attack, Defence, and
  Strength, and a legal melee gear entry remains allowed. No card claims the
  unconfirmed build identity, caps Defence, fails final safety, or carries an
  irreversible effect. Fresh Java 11 compilation, the focused 67/67 boundary,
  complete 1,242/1,242 corpus, and Python 28/28 pass without a production
  change. This is automated confidence/enforcement evidence rather than an
  explicit player-confirmation feature or live adjudication.
  P3.18 closes the other current ambiguous-build enforcement case. A
  Combat-only-shaped account with mixed level-1/2 noncombat stats produces
  `COMBAT_ONLY` / `CHECK_NEEDED`, remains effective `STANDARD`, and retains an
  actionable safe Firemaking card with no unconfirmed build claim. The matched
  all-level-1 account is verified `COMBAT_ONLY` and retains only legal combat
  progression. Fresh Java 11 compilation, the focused 67/67 boundary, complete
  1,242/1,242 corpus, and Python 28/28 pass without a production change. This
  remains automated evidence rather than an explicit confirmation feature or
  live adjudication.
  P4.23 adds a real-provider early-Construction resource boundary. With verified
  POH/parlour access but empty observed inventory and bank, the chair method is
  an actionable `CHECK_NEEDED` preparation card rather than a false verified
  action: all missing inputs remain explicit, the exact known minimums and
  execution location are shown, variable nail consumption is disclosed, and no
  ownership is claimed. The matched carried fixture makes all checks and the
  final card verified with exact observed quantities. Fresh Java 11 compilation,
  the focused 67/67 boundary, complete 1,243/1,243 corpus, and Python 28/28 pass
  without a production change. Bank-source/UIM provenance remains a separate
  open slice; this automated evidence does not replace live adjudication.
  P4.24 closes that bank-source/UIM slice. A fresh pre-fix real-provider test
  proves fully banked Main supplies were rendered only as ambiguous `Observed:`
  stock despite requiring retrieval. The source-aware shared guidance path now
  emits exact `Withdraw observed bank stock` preparation while keeping verified
  ownership. An unknown Main bank produces no stock claim and remains
  `CHECK_NEEDED`; even a populated conventional-bank payload on UIM is ignored,
  all four resource checks remain `CHECK_NEEDED`, and no ownership/retrieval
  claim appears. The owning suite passes 18/18, the focused boundary 72/72, the
  complete freshly compiled corpus 1,244/1,244, and Python 28/28. This is
  deterministic provenance/actionability evidence, not the required blinded
  comparative benchmark or live-client adjudication.
  P4.25 extends the same final-queue boundary to split Main inventory/bank
  inputs and GIM Group Storage. Split quantities already render separately.
  Fresh opted-in Group Storage reproduced a missing retrieval action: verified
  stock appeared only as generic `Observed:` text. The corrected shared path
  now says `Withdraw freshly observed Group Storage stock`; disabled and stale
  snapshots remain `CHECK_NEEDED` and claim no stock. Fresh Java 11 compilation,
  the owning 19/19 suite, focused 83/83 boundary, complete 1,245/1,245 corpus,
  and Python 28/28 pass. This remains deterministic provenance evidence rather
  than the required blinded comparison or live-client adjudication.
- **Reproduction / verification:** Build the versioned expert/generic baseline
  and adjudicate at least 100 representative decisions across account modes,
  goals, and unknown-evidence states without using the implementation's own
  winner as ground truth.
- **Exit criteria:** Results, disagreements, exclusions, and methodology are
  recorded; zero high-severity unsafe verified-confidence winner remains.
- **Owner action:** Human/expert adjudication is required before making any
  comparative quality claim.

## Resolved and historical entries

### GC-R-010 — Bone shortbow was recommended against crabs

- **Severity:** P1
- **Status:** RESOLVED_LOCAL
- **Evidence:** Bone shortbow plus Amethyst arrows produced concrete crab
  guidance and an actionable final Ranged entry. The current OSRS Wiki Bone
  shortbow page states that the weapon cannot attack non-rat monsters. The
  current method has no rat-target identity, so Bone shortbow now fails closed:
  [roadmap progress](COMPASS_ROADMAP_PROGRESS.md).
- **Reproduction / verification:** Run `CombatGuidanceServiceTest` and
  `RangedLoadoutFinalQueueTest`. Unchanged production fails 2/16 at component
  and final-queue layers. Corrected production passes 16/16, the fresh complete
  215-class corpus passes 1,211/1,211, and Python passes 25/25. Exact production
  input is 199,686.
- **Exit criteria:** Met locally: no observed arrow setup can make Bone shortbow
  executable for the current crab route. A future positive path must prove a
  reviewed rat target as well as compatible ammunition.
- **Owner action:** None for the local correction. A rat-target route, real-
  client verification, publication, and release remain separate work or owner-
  gated boundaries.

### GC-R-009 — Magic shortbows accepted Dragon arrows

- **Severity:** P1
- **Status:** RESOLVED_LOCAL
- **Evidence:** Normal and imbued Magic shortbows selected observed Dragon
  arrows and could enter a P2P final Ranged queue. The current OSRS Wiki Bows
  table caps both identities at Amethyst arrows. Shared guidance now uses the
  catalog's existing Amethyst-through-Bronze tiers and rejects Dragon arrows:
  [roadmap progress](COMPASS_ROADMAP_PROGRESS.md).
- **Reproduction / verification:** Run `CombatGuidanceServiceTest` and
  `RangedLoadoutFinalQueueTest`. Unchanged production fails 2/14 on the
  Magic-shortbow/Dragon-arrow component and final-queue cases. Corrected
  production passes 14/14, the fresh complete 215-class corpus passes
  1,209/1,209, and Python passes 25/25. Exact production input is 199,675.
- **Exit criteria:** Met locally for Magic shortbow and Magic shortbow (i):
  Dragon arrows cannot make the setup actionable and Amethyst arrows can.
- **Owner action:** None for the local correction. Bone-shortbow targeting,
  real-client verification, publication, and release remain separate work or
  owner-gated boundaries.

### GC-R-008 — Rune crossbow accepted Dragon bolts

- **Severity:** P1
- **Status:** RESOLVED_LOCAL
- **Evidence:** An observed P2P Main with Rune crossbow and Dragon bolts
  received concrete guidance and an actionable final Ranged entry. Current
  OSRS Wiki Rune-crossbow/crossbow tables cap Rune crossbow at runite bolts;
  Dragon and Dragon hunter crossbows support Dragon bolts. Guidance now
  preserves that distinction: [roadmap progress](COMPASS_ROADMAP_PROGRESS.md).
- **Reproduction / verification:** Run `CombatGuidanceServiceTest` and
  `RangedLoadoutFinalQueueTest`. Unchanged production fails 2/13 on the
  Rune-crossbow/Dragon-bolt component and final-queue cases. Corrected
  production passes 13/13, the fresh complete 215-class corpus passes
  1,208/1,208, and Python passes 25/25. Exact production input is 199,630.
- **Exit criteria:** Met locally: Dragon bolts cannot make Rune crossbow
  actionable, Runite bolts can, and the dedicated Dorgeshuun/Bone-bolt and
  higher Dragon-crossbow branches remain intact.
- **Owner action:** None for the local correction. Remaining P2P bow tiers,
  real-client verification, publication, and release remain separate work or
  owner-gated boundaries.

### GC-R-007 — Over-tier F2P arrows entered the final queue

- **Severity:** P1
- **Status:** RESOLVED_LOCAL
- **Evidence:** An observed level-50 F2P Main with a standard Shortbow and
  Steel arrows received concrete supplies guidance and an actionable final
  Ranged queue entry. The current OSRS Wiki Shortbow/Bows tables state that the
  standard Shortbow supports arrows through iron, Oak shortbow through steel,
  and Willow shortbow through mithril. Shared combat guidance now accepts only
  those compatible observed tiers for the three ordinary F2P shortbows:
  [roadmap progress](COMPASS_ROADMAP_PROGRESS.md).
- **Reproduction / verification:** Run `CombatGuidanceServiceTest` and
  `RangedLoadoutFinalQueueTest`. Unchanged production fails 2/12 on the
  Shortbow/Steel component and final-queue cases. Corrected production passes
  12/12, the fresh complete 215-class Java corpus passes 1,207/1,207, and
  Python passes 25/25. Exact production input is 199,583 tokens.
- **Exit criteria:** Met locally for Shortbow, Oak shortbow, and Willow
  shortbow: one-tier-too-high arrows cannot create guidance or enter the final
  queue, while compatible observed pairs remain actionable.
- **Owner action:** None for the local correction. P2P bow/crossbow tiers,
  real-client verification, publication, and release remain separate work or
  owner-gated boundaries.

### GC-R-006 — Character persistence escaped null or initiating profiles

- **Severity:** P1
- **Status:** RESOLVED_LOCAL
- **Evidence:** A recording `ProfileConfiguration` regression showed that
  preference, strategy, milestone, and recommendation-history saves issued six
  character-scoped writes while `activeProfileKey()` was null. A second
  fail-first boundary switched the active key after Compass read profile A;
  unchanged preference persistence wrote all three documents to profile B.
  Separate direct-store regressions showed access and farming observations
  were accepted without a profile and that writes synchronized under A could
  target B. A matching read boundary then showed both stores capturing A,
  loading B's current-profile document, and labeling it as A. The final
  profile-document boundary exercised all seven stored documents and likewise
  found every read escaping from captured A to current B.
  Progress saves and preference removals already rejected a null key. The
  profile and direct-observation storage boundaries now reject null and pass
  one captured initiating key to RuneLite's supported explicit-profile
  get/set/unset overloads:
  [roadmap progress](COMPASS_ROADMAP_PROGRESS.md).
  The two direct stores subsequently consolidated their identical cache and
  namespace protocol under one typed `ProfileMapStore`; their validation,
  change rules, snapshots, and codecs remain separate.
- **Reproduction / verification:** Run `AccountProfileStoreTest` and the
  adjacent profile JSON, feedback, milestone, config-proxy, and lifecycle
  suites. The profile-store null boundary fails 1/6 with six
  unexpected writes; the key-switch test fails 1/7 with A's three preference
  documents owned by B. The direct-store boundary fails 4/6 before correction
  and passes 6/6 after it; its read extension fails 2/8 before correction and
  passes 8/8 after it. The profile-document read boundary fails 1/8 with seven
  incorrect owners and its final expanded boundary passes 41/41. Fresh Java 11
  compilation succeeds for 71
  production/230 test sources, the current RuneLite 1.13.10 corpus passes
  1,199/1,199, and Python passes 25/25. Exact production input is 199,867
  tokens at the behavior-fix checkpoint and 199,817 after the shared-protocol
  consolidation; the final ownership/lifecycle boundary passes 28/28.
- **Exit criteria:** Met locally: no character write reaches configuration
  without an active profile, and every profile-document and direct-observation
  read, write, and removal is pinned to its initiating/synchronized profile.
  Production contains no remaining call to RuneLite's mutable current-profile
  get/set/unset helpers.
- **Owner action:** None for the local correction. Real-client and publication
  verification remain separately owner-gated.

### GC-R-005 — Safe recurring setup was hidden from DO NEXT

- **Severity:** P1
- **Status:** RESOLVED_LOCAL
- **Evidence:** A fail-first final-queue regression showed a timer-ready herb
  run with verified membership, level, and reachable patch falling back to
  inventory when only ordinary carried setup remained. The recommendation now
  uses an explicit preparation identity only after hard herb/birdhouse access,
  quest, level, and membership gates pass; unknown Bone Voyage or patch access
  remains non-actionable: [roadmap progress](COMPASS_ROADMAP_PROGRESS.md).
- **Reproduction / verification:** Run `OpportunityRecommendationTest` and the
  adjacent opportunity/actionability/membership/final-queue suites. The focused
  boundary passes 53/53; all Java 11 sources compile and the fresh complete
  corpus passes 1,145/1,145. Exact production input is 199,998 tokens.
- **Exit criteria:** Met locally: ordinary carried setup can lead with concrete
  guidance, hard unknown prerequisites cannot lead, and a promoted preparation
  is removed from the secondary opportunity list instead of appearing twice.
- **Owner action:** None for the local correction. Publication and real-client
  observation remain separately owner-gated.

### GC-R-004 — Malformed character-profile JSON escaped local loading

- **Severity:** P1
- **Status:** RESOLVED_LOCAL
- **Evidence:** A dedicated pre-edit regression proved malformed saved strategy,
  active-milestone, and recommendation-history documents each escaped the
  central `AccountProfileStore` loader as `JsonSyntaxException`, while a valid
  round trip passed. The loader now catches a corrupt character-local value and
  returns absent state, matching the fail-closed preference/progress boundaries:
  [roadmap progress](COMPASS_ROADMAP_PROGRESS.md).
- **Reproduction / verification:** Run `AccountProfileStoreTest` with the three
  independent malformed keys, then the adjacent profile/history/lifecycle and
  injection suites. The corrected focused boundary passes 28/28; all 71
  production and 226 test sources compile under Java 11, and the fresh direct
  headless corpus passes 1,129/1,129.
- **Exit criteria:** Met locally: strategy uses current defaults, milestone is
  absent, recommendation history is empty, valid documents still round-trip,
  and one corrupt value does not interrupt startup/profile switching.
- **Owner action:** None for the local correction. Publication remains gated.

### GC-R-001 — Historical three quest-data failures

- **Severity:** P1
- **Status:** RESOLVED
- **Evidence:** The historical failures were A Ruff Situation plus two quest
  count assertions (expected 213, actual 211). The Foundation documentation
  records their later resolution, and the current fresh full suite passes 1,096
  tests with zero failures: [knowledge foundation](COMPASS_KNOWLEDGE_FOUNDATION_V1.md)
  and [roadmap progress](COMPASS_ROADMAP_PROGRESS.md).
- **Reproduction / verification:** Run the authoritative quest catalog/planning
  tests and a fresh full suite; do not treat old XML or the historical allowance
  as permission for a new failure.
- **Exit criteria:** Already met for the current worktree. Reopen immediately if
  any of the three semantic cases or quest counts regress.
- **Owner action:** None.

### GC-R-002 — Local startup injection and off-thread refresh faults

- **Severity:** P0
- **Status:** RESOLVED_LOCAL
- **Evidence:** Gson/clue dependency compatibility, client-thread refresh,
  stale-generation isolation, and startup coalescing were corrected and covered
  by isolated/runtime tests: [restoration handoff](PLUGIN_HUB_RESTORATION_HANDOFF.md),
  [P0 runtime handoff](P0_RUNTIME_HANDOFF.md), and
  [roadmap progress](COMPASS_ROADMAP_PROGRESS.md).
- **Reproduction / verification:** Run construction/injection and actual
  plugin lifecycle tests, including rapid disable/re-enable and strategic event
  bursts. Official installed behavior remains GC-P0-001, not this entry.
- **Exit criteria:** Met locally. Reopen on any reproduced injection failure,
  off-client-thread live read, stale callback mutation, or duplicate startup
  refresh in the development source.
- **Owner action:** None for local verification; publication remains gated.

### GC-R-003 — Gradle wildcard-IP initialization interruption

- **Severity:** P2
- **Status:** MONITORING
- **Evidence:** One P2.2 focused Gradle attempt terminated before tests with
  `Could not determine a usable wildcard IP for this machine`; the exact retry
  then passed 26 focused tests and the fresh full build passed 1,096 tests:
  [roadmap progress](COMPASS_ROADMAP_PROGRESS.md).
- **Reproduction / verification:** If it recurs, preserve the exact command and
  environment-safe error output. Do not claim test execution when initialization
  fails and do not change product code to mask an environment fault.
- **Exit criteria:** No current product blocker. Escalate only if recurrence
  prevents required validation across three consecutive Goal turns.
- **Owner action:** None currently.

### GC-R-011 — Current validation runner cannot reach configured X11 display

- **Severity:** P2
- **Status:** RESOLVED
- **Evidence:** P4.18's focused Slayer boundary passes 58/58 and all 232 test
  sources compile, but the required complete rerun executed 1,221 tests with
  42 Swing/UI failures. The shared root is `AWTError: Can't connect to X11
  window server using ':0'`, followed by cascading `GraphicsEnvironment` and
  `ComponentUI` initialization errors. The new Slayer regression is not a UI
  test and passed independently. The failed corpus is not represented as a
  product failure or a green gate. A deterministic recovery removed `DISPLAY`
  and set `-Djava.awt.headless=true`; the affected UI boundary passed 43/43 and
  the complete corpus passed 1,221/1,221 in 70.352 seconds.
- **Reproduction / verification:** With no reachable server behind inherited
  `DISPLAY=:0`, launch the complete direct JUnit corpus. Re-run the affected UI
  boundary with an explicit deterministic headless setting; if it passes, run
  the complete 216-class corpus and require 1,221/1,221. If headless operation
  is unsupported, provide a real local/virtual display before retrying.
- **Exit criteria:** Met locally: P4.18's complete corpus passes with the
  documented deterministic headless environment, without production changes or
  weakened UI assertions.
- **Owner action:** None for automated validation. Real-client visual QA remains
  separately owner-gated and cannot be replaced by headless tests.

## Maintenance rule

Update this register in the same bounded slice that reproduces, resolves,
accepts, or materially changes a release risk. Never close an entry from a plan,
historical report, saved XML, development-client success, or absence of a new
complaint. Link the direct test/runtime/upstream evidence and preserve owner or
publication boundaries explicitly.
