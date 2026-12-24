# Gielinor Compass — Best-in-Class Product Roadmap & Autonomous Execution Contract

**Version:** 1.0  
**Created:** 2026-11-15  
**Applies to:** the existing Gielinor Compass RuneLite plugin, development branch `codex/cooking-intelligence`, and its existing Codex Goal.  
**North star:** *Your account. Your next move.* The most trustworthy, actionable, personalized progression planner available to an OSRS player inside RuneLite.

**Integration note (2026-12-24):** `cursor/integrate-compass-histories-b4d5` reconciles `remote-development`, `december-local`, and the Plugin Hub compatibility fixes. P7.5 is complete locally. Phase boxes below remain the original plan. Current evidence and classifications live in `docs/COMPASS_ROADMAP_PROGRESS.md`. Release readiness is **NOT VERIFIED**. Remaining work is owner live QA and approved Plugin Hub upload.

> **Important:** This is a forward-looking plan, **not** a statement that the application or any milestone is already complete. "100%" means all explicitly scoped release gates pass with recorded evidence and human sign-off. It is not a promise of universal perfection, complete knowledge of future game updates, or superiority over competitors without comparison tests. The local worktree, untracked files, account data, and unverified work must be preserved.

## 0. Autonomous mission — read on every new supervisor-initiated Codex turn

**Mission:** Restore, finish, verify, and continuously improve Gielinor Compass into the safest, most useful, most transparent **player-controlled OSRS progression decision assistant** on RuneLite. Operate from the current local working tree, not an idealized clean checkout. Choose the highest-value unmet milestone, finish a bounded slice, run relevant checks, record evidence, and repeat while authorized and within the existing quota policy.

**Do not confuse activity with progress.** A successful Codex turn, a giant diff, and a historical green test report are **not** acceptance evidence for a feature. Start with a worktree audit, not a new rewrite. Keep the existing Codex thread and Goal; do not make another Goal or replace the account. Never delete or overwrite existing uncommitted or untracked work, reset/clean/stash the repo, force push, or run destructive migration without approval. Never buy credits, change quota/reset settings, or redeem earned resets except through the already authorized supervisor logic (weekly exhaustion only, with the established natural-refresh guard). Do not merge main, submit Plugin Hub updates, publish releases, or change user-facing monetization without explicit owner approval. Do not silently enable telemetry, hosted services, player-data collection, paid-feature gates, or gameplay automation.

**Every bounded development slice:** (1) Read this roadmap, `README.md`, `AGENTS.md` if present, and `docs/COMPASS_ROADMAP_PROGRESS.md`; (2) inspect git status and previous evidence; (3) select one small milestone and state the invariant; (4) implement only the necessary files; (5) run the relevant focused tests, full suite when justified, `git diff --check`, and any content checks; (6) update the progress ledger with what changed, proof, remaining risks, and exact next task; (7) stop gracefully on quota exhaustion, review/approval needs, unsafe ambiguity, or non-quota failures. Do **not** promise results not tested. A new turn must resume from the evidence ledger, not restart the plan or perform repeated broad research.

**Worktree coordination:** The supervisor may be active while someone is reading reports. Never create parallel writers to the same Codex thread, never assume no one edited a file merely because it is old, and never run a blind broad formatter across preexisting changes. Use focused diffs and document boundaries. User approval is required before any GitHub push/PR or Plugin Hub update unless the owner separately authorizes a checkpoint policy.

## 1. Product definition and differentiation

### User promise

Within seconds of opening the sidebar, the player should know:

1. **DO NEXT:** the one highest-value *currently feasible* step for their goal and account, plus worthwhile alternatives.
2. **WHY:** transparent priority, prerequisites, tradeoffs, and the reason this action outranks alternatives.
3. **METHOD / BRING / WHERE / DO:** an executable sequence tailored to present inventory, skills, membership, account rules, and observed unlocks—not generic filler text.
4. **NOW → NEXT → TARGET:** the dependency path, progress evidence, and honest confidence / ETA uncertainty.
5. **WHAT IS UNKNOWN:** evidence the client cannot safely infer and how to confirm it without risky guesses.

### Positioning against adjacent tools (verify again at release)

| Existing approach | Its strength | Compass must uniquely deliver |
|---|---|---|
| RuneLite Quest Helper | Detailed quest execution | Choose *which quest/unlock and why*, with verified prerequisites; defer detailed walkthroughs to Quest Helper |
| RuneLite XP Tracker | Skill XP/session tracking | Connect skill progress to meaningful account-wide goals and available actions |
| OSRS Goal Planner / RunePath-style planning | Goal dependencies and routes | Live, local RuneLite account evidence, cross-domain candidate comparison, honest blockers, and practical next action |
| Wise Old Man | History, gains, groups | Local, immediate actionable advice; do not copy or require its online tracking |
| Generic lists/spreadsheets/AI advice | Broad brainstorming | Deterministic, source-backed recommendations constrained by actual OSRS mechanics and account mode |

**Competitive differentiation hypothesis:** Make the *decision* demonstrably better, not the screen busier. Validate through blinded scenario comparisons, user testing, and repeatability. Avoid implementing duplicate Quest Helper or boss-mechanics tools, or market-leading claims that cannot be demonstrated.

### Explicit non-goals

No gameplay bot, mouse/keyboard automation, auto-chat, packet manipulation, illegal combat assistance, high-end PvM next-attack prediction, dynamic invasive overlays, forced account linking, automatic external player data export, or uncontrolled web scraping from the plugin. Do not monetize core planning via a paid external service. The player always makes the gameplay decision and performs the action.

## 2. Prioritization model

Evaluate each backlog item using 0–5 scores and document why:

- **Player benefit (35%)** — how much real confusion, wasted time, unsafe guidance, or bad advice is removed.
- **Safety/correctness (30%)** — probability and impact of wrong, impossible, or dangerous recommendations; critical blockers override scoring.
- **Evidence and testability (15%)** — available observed state, trusted game sources, reproducible tests, and clear acceptance conditions.
- **Reach and reuse (10%)** — benefits across modes, goals, and multiple existing systems.
- **Effort/maintenance cost (10%)** — favor small reliable reusable changes over expensive fragile breadth.

For effort, higher score means lower cost. Resolve security, game-rule, data-loss, regression, and client-stall issues **before** feature expansion regardless of score. Prefer *one vertical end-to-end slice* over adding many unverified catalog entries. No arbitrary token-spending loops, rewrites for style, or feature creep to appear busy.

## 3. Roadmap phases and release gates

### P0 — Preserve, audit, and establish trusted baseline (blocker)

**Objective:** Obtain a reliable picture of what exists before changing it.

- [ ] Inventory Git branch, last commit, tracked edits, untracked files, code/config/content architecture, owner-owned changes, active Codex thread, CI and saved build artifacts. Protect all preexisting work; never attempt to "clean" the tree.
- [ ] Reconcile current local code against `README.md`, `docs/CONTENT_CENSUS.md`, `docs/PRODUCT_COMPLETION_ARCHITECTURE.md`, `docs/P0_RUNTIME_HANDOFF.md`, `docs/MOONS_GRIND_READY_REVIEW.md`, and the three local Foundation V1 docs; mark missing files "unverified" rather than inventing their contents.
- [ ] Investigate the **quest-knowledge.json change (1 insertion / 6,672 deletions; 1 physical line)**. Parse both current and HEAD revisions; compare semantic IDs, quest count, requirements, descriptions, provenance, and parser behavior. One-line JSON may be merely minified; **do not assume loss or correctness from line count**. Restore nothing blindly.
- [ ] Verify the unusually large `AuthoritativeQuestRequirementCatalogTest.java` expansion is meaningful, not a brittle generated snapshot or test asserting its own fixtures. Compare test coverage to actual live quest data.
- [ ] Run focused validation and full `./gradlew clean test --warning-mode all` when safe; review build reports, failures, skips, test chronology, and stale reports. `compass-status` previously showed 1,085 tests/zero failures in saved XML; that is a **historical report, not a freshly verified release gate**.
- [ ] Re-establish known P0 startup/config/thread-safety and measured RuneLite latency behavior on a reproducible reference scene. Record OS/Java/RuneLite versions and client state.
- [ ] Create/update a real coverage and defect register with P0/P1/P2 severity, steps to reproduce, owner-gated tasks, and explicit evidence links.

**Exit:** Worktree safely preserved; baseline evidence and known issues recorded; full tests attempted with trustworthy results; quest data semantics verified or a blocker explicitly logged; no known uninvestigated destructive changes.

### P1 — Runtime reliability, safe integration, and local-first privacy (blocker)

- [ ] Startup/enable/disable/re-enable, config proxy, and sidebar lifecycle work with logged-out, logged-in, world-hop, character-switch, and repeated session tests.
- [ ] All RuneLite client state reads and callbacks run on permitted threads; stale callbacks from prior enable cycles are rejected; no client-thread blocking I/O.
- [ ] Dependencies use RuneLite-injected services (including `Gson` and `OkHttp` where applicable). No forbidden reflection/JNI/process launches, in-plugin code download, direct credentials, forbidden client actions, prohibited language/runtime patterns.
- [ ] Isolate player identities and preferences locally without raw account-hash exposure. Clear per-character namespace, reset, export/delete controls; safe unknown account or membership states.
- [ ] Audit all account modes: Main, Ironman, HCIM, UIM, Group Ironman and group/hardcore/unranked variants. UIM retrieval, unobserved bank/group storage, hardcore risk, restricted builds, irreversible XP, and group permissions fail closed.
- [ ] Plugin shutdown leaves no active tasks/listeners, retained account state from a previous character, or corrupt configuration.

**Exit:** Deterministic lifecycle tests, manual RuneLite smoke checklist, and zero known P0 reliability/privacy faults.

### P2 — Evidence-backed OSRS knowledge foundation and content pipeline

- [ ] Define typed entities for quests, diaries, combat achievements, skills, items, equipment, bosses/activities, transport unlocks, clue/STASH requirements, locations, shops, drops, rewards, and prerequisites, with IDs/aliases and provenance.
- [ ] Maintain original source, revision/date, allowed usage/licensing, retrieval method, and confidence for each reviewed fact. Separate game facts from variable strategies, crowd estimates, prices, and player preferences.
- [ ] Validate JSON schema, referential integrity, duplicate IDs, cycles, resource yield/input arithmetic, contradictions, impossible level gates, and unsupported inferences.
- [ ] Build deterministic offline refresh tooling; no network dependency, downloaded code, or hidden content service in the shipped plugin. Update policies respect OSRS weekly releases and changed requirements.
- [ ] Define honest coverage matrices: supported vs partially supported vs unknown for every goal/method category, with explicit exclusions and player-visible fallback guidance.
- [ ] Convert large generated snapshots to maintainable fixtures when justified. Require semantic corpus tests, not line-count expectations.
- [ ] Confirm data licensing/attribution before reuse, especially third-party Wiki and community work; avoid unattributed wholesale copies.

**Exit:** Reproducible content pipeline, complete schema checks, source/provenance audit, and no known silently fabricated facts in supported scenarios.

### P3 — Unified prerequisite, readiness, and cross-domain progression engine

- [ ] One coherent prerequisite graph for quests, levels, items, transport, diaries, gear, PvM unlocks, bank setup, and consumables; handle shared dependencies, cycles, alternatives, and blocked evidence.
- [ ] Maintain **required vs recommended vs optional** distinctions; don't turn suggestions into false hard access gates. Specifically verify Moons of Peril quest access vs repeat-farming readiness.
- [ ] Rank feasible **NOW** steps, with truthful **NEXT** and **TARGET** paths; reroute when evidence changes or a requirement is already satisfied.
- [ ] Enforce account mode, membership, risk, inventory, bank observability, and restricted-build policies at both candidate and final presentation boundaries.
- [ ] Explain why actions were excluded, why an alternative lost, estimated tradeoffs, and information needed to unlock previously blocked options.
- [ ] Guarantee that unknown evidence does not silently become a confident recommendation. Provide safe setup/observation steps.

**Exit:** Golden progression scenarios for new accounts, returning mains, irons, UIM, HCIM, and restricted accounts show correct blockers and actionable first steps; cross-domain cycles and contradictions are detected.

### P4 — Real method intelligence and transparent economics

- [ ] Cover practical training and production choices for all supported skills and relevant non-skilling activities, with typed recipe inputs, outputs, inventory needs, tools, transport, membership, and access conditions.
- [ ] Compare realistic methods by time, attention, cost/profit, resources, goals/unlocks, failure risk, and preference. Distinguish measured rates, trusted estimates, unknown prices, RNG, and dynamic market inputs.
- [ ] Account for real availability: inventory, known bank only after observed, UIM no ordinary bank assumptions, Ironman acquisition paths, shop stock uncertainty, world/membership gates, and GE pricing only where authorized/available.
- [ ] Safely choose among multi-stage preparation, gathering, production, and travel. Show `METHOD / BRING / WHERE / DO` with an achievable next action.
- [ ] Implement ranked alternatives and counterfactual tests (why method A instead of B) with user-visible evidence.
- [ ] Audit `reviewed-action-recipes.json`, method intelligence catalog, execution profiles, economics tests, and PVM readiness against pinned game facts.

**Exit:** Supported methods generate executable, resource-correct instructions in representative profiles; no hard-blocked methods presented as immediately feasible; uncertainty is disclosed.

### P5 — Goal catalog and account-wide intelligence

- [ ] Goal coverage: early/late game quest chains, achievement diaries, skill thresholds, Slayer unlocks, travel, gear upgrades, combat achievements, clues/STASH, collections, recurring opportunities, and money/resource preparation as appropriate to observed API data.
- [ ] Specific deep verticals: Moons of Peril access vs grind-ready vs sustainable farming; gear style requirements; repeatable Neypotzli supply planning; honest boss skill uncertainty and hardcore safeguards.
- [ ] Dynamic goal selection when "Automatic" is enabled, but allow manual goal pinning, strategies (Efficient/Balanced/Relaxed), session styles (Short/AFK/Focused/Long), budget/risk constraints, and player feedback (Do This/Later/Dislike/Not Today).
- [ ] Account-specific "why now" explanation, unlock chains, and milestones; graceful transition when a goal completes or becomes irrelevant.
- [ ] Reliable progress evidence from observed RuneLite APIs, without treating missing access as completion.
- [ ] Do not attempt every OSRS niche at once. Sequence by actual usage, correctness, and reference data readiness; unsupported goals must be visibly unsupported.

**Exit:** Each *supported* goal has a valid route or explicit blocker/unknown case and meaningful alternatives, across documented account profiles.

### P6 — Best-in-class sidebar, accessibility, and trust

- [ ] One clear DO NEXT card; compact summary plus expandable WHY, alternate choices, blocker details, route context, prerequisites, and last-observed timestamps.
- [ ] Progressive disclosure: minimal reading during gameplay, detailed context when requested. Never truncate away a critical safety disclaimer or required setup step.
- [ ] Human-readable method labels and localizable player text; no internal enum/ID leakage, broken HTML, or misleading precision.
- [ ] Predictable controls for goal, strategy, session style, risk, learned feedback, reset, and privacy; explain consequences of each option.
- [ ] Accessibility: keyboard navigation, contrast, scalable text, semantic labeling, and operation at narrow RuneLite sidebar widths.
- [ ] New-user and returning-user flows; unknown-state onboarding; stable layout under long localized text, offline mode, low-level accounts, and missing bank observations.
- [ ] Progress view measures session XP, time, confidence-qualified ETAs, milestones, and last session recap without inventing progress during inactivity.
- [ ] Gather usability feedback from real players, including iron/UIM and beginner scenarios. Avoid novelty features that make the answer harder to read.

**Exit:** Passing reproducible UI scenarios and owner-reviewed screenshots/live flows for onboarding, everyday use, blockers, different modes, and edge cases.

### P7 — Performance, resilience, and maintainability

- [ ] Benchmark client enable, recompute after state changes, logged-in idle, busy scene, quest lookup, catalog loading, and sidebar repaint. Record p50/p95/p99, worst-case stalls, CPU and memory, with Compass enabled vs disabled on identical scenes.
- [ ] Treat existing reported near-second stall fixes as historical evidence; recheck remaining ~157 ms spikes from `docs/P0_RUNTIME_HANDOFF.md` and identify plugin-attributable causes.
- [ ] Establish measurable **provisional** budgets: no regular Compass-attributable frame stalls >= 100 ms; low single-digit-ms p95 incremental client-thread work; bounded heap growth; no unbounded refresh loop. Refine budgets using actual baseline hardware rather than faking precision.
- [ ] Use immutable/snapshot-local indexes, caches with invalidation semantics, bounded graphs, event-driven refresh, and teardown-safe cancellation without prohibited APIs.
- [ ] Reduce unnecessary broad source rewrites and generated artifacts. Extract well-tested modules only when it improves auditability; respect Java 11 / Plugin Hub build constraints.
- [ ] Document reproducible startup, smoke, benchmark, content refresh, and developer workflow.

**Exit:** Independent reference-scene performance comparisons, zero uninvestigated severe stalls, maintainable boundaries, and measurable regression gates.

### P8 — Correctness, adversarial testing, and ranking quality

- [ ] Full Gradle unit/integration suites green and fresh. Preserve tests that reveal real bugs; never weaken expectations merely to achieve green reports.
- [ ] Regression suites for lifecycle, auth-free privacy, account mode differences, membership uncertainty, UIM/HCIM, restrictions, quest prereqs, resource chains, variable routes, prices, clue/STASH, and PvM.
- [ ] Property-based or matrix tests for cycles, aliases, negative quantities, inconsistent observations, missing catalogs, large player state, and impossible combinations.
- [ ] Create a versioned **golden scenario set** with representative player profiles and expected feasible actions, blockers, excluded dangerous actions, and rationale.
- [ ] Run blinded comparison against existing tools or an independently curated expert baseline on **at least 100 representative decisions** across account modes; record wins/ties/losses and disagreement adjudication. *Target* >= 80% recommendations rated useful/actionable, and >= 70% preference vs generic baseline; targets are ambitions, not claims.
- [ ] Zero known high-severity invalid or unsafe *verified-confidence* recommendations in release corpus; any safety contradiction blocks release.
- [ ] Verify packaging with RuneLite Plugin Hub build on supported Java version, dependency verification, and review-safe APIs.

**Exit:** Fresh passing tests, content validation, reproducible evaluation record, documented benchmark scores, and zero open critical/high correctness bugs.

### P9 — Real RuneLite beta and evidence-based polish (owner-gated)

- [ ] Manual logged-in smoke tests on real RuneLite: enable, disable, restart, login/logout, mode/profile changes, plugin coexistence, and representative goal progression. Do not simulate a live player account or assert real gameplay validation from unit tests.
- [ ] Cross-account validation with volunteers only after explicit consent. No raw account IDs or credentials in reports; redact sensitive screenshots and telemetry.
- [ ] Triage bad recommendations into missing observation, incorrect data, invalid prerequisites, poor ranking, stale price/rate, UI confusion, or genuine bug, each with reproducer and regression fixture.
- [ ] Repeat UX/comparative evaluation after fixes; record tester feedback, unresolved blockers, and planned exclusions. Confirm no dangerous or prohibited functionality.
- [ ] Verify RuneLite version compatibility and Plugin Hub packaging against current rules. Recheck existing RuneLite team comments/reviews, build results, and any requested changes before proposing an update.

**Exit:** Human reports from real sessions and owner sign-off. This phase **cannot** be declared complete autonomously without game testing and review.

### P10 — Release readiness, review, and sustained maintenance

- [ ] Stage a release candidate on a development branch with versioned change log, feature/coverage matrix, known limitations, security and privacy review, license compliance, and repeatable test evidence.
- [ ] Audit incremental Git diffs including all pre-existing work; propose logical tested commits. Do not automatically stage/commit/push unless separately authorized, and never force push or merge main.
- [ ] Prepare RuneLite Plugin Hub update only for explicit owner review. Read maintainer/bot comments, review threads, required changes, CI, and dependency restrictions. Never submit/merge without approval.
- [ ] Maintain a changelog for game updates, knowledge revisions, regression results, data freshness, player issue severity, and compatibility with new RuneLite builds.
- [ ] Establish periodic quality checks and a prioritized backlog. Avoid infinite churn after all supported release gates are met: report release readiness, owner-dependent tasks, and maintenance-only opportunities instead of inventing new work.

**Exit:** Release candidate accepted by owner; release/publishing remains a separate explicit action. Full "best on the market" positioning requires real comparison data and sustained user trust, not self-certification.

## 4. Feature / evidence matrix to maintain

For each row below, track **Supported / Partial / Blocked / Unverified**, source revision, latest test run, representative scenario, and next meaningful defect. Do not mark "complete" based only on number of JSON entries.

| Area | Minimum evidence |
|---|---|
| Plugin lifecycle/settings | Logged-in and login-screen smoke tests; teardown/re-enable tests |
| Account snapshots/privacy | Mode-specific observed-state fixtures; no raw credentials/identifiers |
| Quest and diary knowledge | Pinned prerequisite corpus, quest-state integration, cycle/alias cases |
| Item/bank/group/UIM state | Observed vs unknown, stackability and quantities, storage restrictions |
| Skill and money-making methods | Typed recipe contract, supply feasibility, rates/cost uncertainty |
| PvM/Moons and gear | Access vs readiness split, risk fences, no combat automation |
| Travel and resource acquisition | Unlock/membership checks; realistic alternatives |
| Candidate ranking | Independent expected outcomes and reasoned alternative comparison |
| Goal/session customization | Matrix tests for Efficient/Balanced/Relaxed and all session lengths |
| UI and progress | Real screenshot walkthroughs, accessibility and bounded text |
| Content pipeline | Offline build, schema, provenance, stale data detection |
| Performance and stability | Enabled/disabled benchmark and live smoke evidence |
| Packaging/review compliance | Java 11, Plugin Hub build, forbidden API scan, review response |

## 5. Release acceptance scorecard — no artificial "100%" claims

A category may be marked PASS **only** with a specific artifact/date/check command or manual reviewer. Suggested pass gates:

1. **Safety & compliance** — 100% of known prohibited patterns absent; zero open critical safety/security/data-loss issues; all high-severity account-mode risks handled (automated + reviewed).
2. **Correctness** — 0 known high-severity invalid "verified" recommendations in versioned golden corpus; no silently fabricated prerequisites; supported coverage matrix documented.
3. **Build & tests** — fresh Java 11 Plugin Hub-compatible build; fresh full test suite green, no skipped critical tests; focused and property/matrix tests preserved; `git diff --check` clean for new work.
4. **Content provenance** — all high-impact game facts reviewed, schema/referential/cycle validations pass, source rights and version recorded, update process reproducible.
5. **Decision quality** — at least 100 diverse blinded/reference scenarios tested, ranking/feasibility scored, comparative target measured and published as a benchmark (not an unsupported market claim).
6. **UX** — first-use, blocked, typical, restricted, and advanced account flows manually checked; no hidden safety copy; usable sidebar sizes and accessible controls.
7. **Performance** — measured enabled-vs-disabled client baseline and repeated regression run; no unexplained severe stalls, no uncontrolled memory/task growth.
8. **Privacy** — all account-specific data local by default, no nonconsensual telemetry, clear deletion/reset behaviors.
9. **Real-game verification** — human-approved logged-in playtest and explicit list of untestable/owner-gated scenarios.
10. **Release operations** — current RuneLite rules/reviewer feedback addressed, known limitations documented, owner approves exact deployment candidate.

**Completion formula:** 100% *release-gate coverage* only when all ten pass, with owner-dependent gates shown separately until confirmed. Not every OSRS item/quest/boss must have exact strategic knowledge to attain this gate, but every advertised supported feature must be accurate or explicitly qualify uncertainty. After a release-ready candidate, shift to controlled maintenance rather than endless speculative feature additions.

## 6. Autonomous runbook and progress evidence

For each new Codex turn, choose **one** task in this order: P0/P1 critical defect → data safety/integrity blocker → confidence gap in high-frequency DO NEXT → cross-domain correctness → test/benchmark evidence → UI polish → supported-content expansion → low-priority novelty.

**Before work:** Read local `git status --short` (never assume uncommitted diffs are yours), inspect this roadmap plus `docs/COMPASS_ROADMAP_PROGRESS.md`, identify affected files, get baseline tests. Avoid huge research dumps and long documentation-only sessions unless materially needed for a gate.

**After work:** Update `docs/COMPASS_ROADMAP_PROGRESS.md` with UTC date, phase/task ID, concrete behavior change, affected files, tests and results, source revisions, measured confidence, remaining blockers, **single next task**, and manual review requirements. Include confidence only with evidence. When quota hits, stop; do not infer a successful test from previous XML.

**Stop / escalate:** Any data destruction risk, unknown account state that would create unsafe gameplay advice, ambiguous API compliance, non-quota crash, human RuneLite verification need, third-party code license uncertainty, release/PR/push/paid purchase, conflict with local changes, or suspicious divergent goal status. The supervisor's existing allowance/reset policy remains the only authority for quota use. This roadmap does not grant new spending or GitHub permissions.

## 7. Immediate prioritized work queue (derived from known evidence; re-verify locally)

1. **P0.1** Reconcile 79 modified tracked and ~17 untracked files; inspect current `AGENTS.md` and Foundation V1 documents before modifying anything. Confirm repo baseline without discarding work.
2. **P0.2** Semantically validate 1-line `quest-knowledge.json` against HEAD and dependent catalog consumers; ensure the 6,672 removed text lines reflect legitimate compaction, not missing quests/requirements.
3. **P0.3** Verify the large quest catalog test extension and get a new, timestamped `./gradlew clean test --warning-mode all` report. Historic `compass-status` XML showed 1,085 tests with zero failures as of Nov 15, 2026; verify rather than assume.
4. **P1.1** Recheck plugin enable/re-enable and client-thread lifecycle against the existing Oct P0 fix and observed RuneLite regressions.
5. **P3.1** End-to-end test "DO NEXT" for goal blockers and safe player-evidence fallbacks, prioritizing quests and Moons grind-ready.
6. **P4.1** Audit recipes, prerequisite alternatives, material quantities, and realistic method guidance across Main, Ironman, UIM, hardcore, and unknown account modes.
7. **P8.1** Build golden evaluation profiles and measure recommendation quality against existing OSRS planning tools/generic baseline.
8. **P6.1** Run UI usability passes on small RuneLite sidebar, onboarding, decision explanation and progress view.
9. **P7.1** Profile client-thread work, identify any remaining measurable spikes, and protect with regression benchmarks.
10. **P9/P10** Prepare owner-reviewed real-client beta and release candidate; **do not** self-publish.

This list is a starting hypothesis, not immutable. Reprioritize with evidence, preserve the full mission, and avoid skipping safety gates for speed.

## 8. Sources and rule-check links

Recheck these near release; game, policies, and competitive landscape change. The roadmap incorporates public external facts as of November 15, 2026, but local uncommitted code has **not** been inspected by the roadmap author.

- Gielinor Compass repository README and baseline docs: `https://github.com/GiggyCash/osrs-strategist/tree/codex/cooking-intelligence` (remote branch; local work may be newer).
- RuneLite Plugin Hub README and submission/build guidance: `https://github.com/runelite/plugin-hub/blob/master/README.md`.
- RuneLite rejected/rolled-back features and forbidden APIs: `https://github.com/runelite/runelite/wiki/Rejected-or-Rolled-Back-Features`.
- RuneLite Plugin Hub review scope (security and rules, **not** quality/performance): `https://github.com/runelite/runelite/wiki/Plugin-Hub-Review`.
- RuneLite Plugin Hub warning for third-party external network use: `https://github.com/runelite/runelite/wiki/Information-about-the-Plugin-Hub`.
- RuneLite official example plugin guardrails: `https://github.com/runelite/example-plugin/blob/master/AGENTS.md`.
- Competitive reference examples: `https://runepath.net/`; compare current Quest Helper, XP Tracker, OSRS Goal Planner, Wise Old Man capabilities at actual test time rather than relying on marketing claims.

---

**Autonomous success condition:** Deliver a **human-verifiable, high-quality Gielinor Compass release candidate** that satisfies every release gate, with transparent evidence and owner-held publication authority. The most valuable next action is always more important than producing the biggest diff or the longest Codex session.
