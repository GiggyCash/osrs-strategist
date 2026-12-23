# OSRS Strategist Repository Instructions

## Branch safety
- Work only on feature/content-meat-and-potatoes unless explicitly told otherwise.
- Never modify or push directly to main.
- Check git status and the current branch before substantial work.

## Build and test discipline
- Run ./gradlew clean test after substantial changes.
- Do not weaken production safety rules just to make tests pass.
- Add regression tests for bugs and edge cases.
- Keep the branch green before calling a batch complete.

## OSRS correctness
- Do not guess or fabricate OSRS facts.
- Prefer current RuneLite data, live game state, or verified OSRS Wiki facts.
- Exact counts are allowed only when the game mechanics are deterministic.
- Variable XP, kill counts, rounds, drops, burn rates, or RNG must not be presented as exact unless proven.

## Membership safety
- F2P must never receive members-only methods, quests, upgrades, rewards, or training routes.
- Unknown membership must fail closed to explicitly safe F2P content.
- P2P may use all valid members content.

## Account modes
- Main, Ironman, Hardcore Ironman, Ultimate Ironman, Group Ironman, Hardcore Group Ironman, and Unranked Group Ironman must remain distinct where mechanics differ.
- Main accounts may buy verified shortfalls when appropriate.
- Iron accounts must self-source instead of receiving GE instructions.
- GIM Group Storage counts only when enabled and observed.
- UIM conventional bank contents must never count as immediately usable supplies.
- UIM retrieval-only resources such as looting bag, death storage, and deathpiles require explicit retrieval/setup logic.

## Restricted builds
- Account mode and restricted build are separate concepts.
- Restricted builds fail closed on irreversible XP or unsafe quest rewards.
- Preserve legal progression for builds such as 1 Defence pure, Defence pure, level 3 skiller, Prayer skiller, 10 HP, and other low-stat builds.
- Never recommend protected combat XP just because the unrestricted route scores well.

## Recommendation engine
- DO NEXT must always be actionable.
- BLOCKED recommendations never appear.
- CHECK_NEEDED may lead only when the remaining work is known, ordinary preparation and the guidance tells the player exactly what to do.
- Unknown access, quest, build, item, or unlock requirements must never lead DO NEXT.
- A high score must never override actionability.
- If a recommendation cannot give the player a useful action or verification step, hide it instead of showing empty Needs Info text.
- Skills, quests, upgrades, detours, PvM, diaries, minigames, money making, and other candidates should compete in the same final decision layer.

## Strategy quality
- Optimize for the account's actual goals, unlock value, opportunity cost, resources, gear, session intent, preferences, risk, and future time saved.
- Do not simply recommend the lowest skill.
- Consider whether a detour is worth the time before recommending it.
- Balanced and Relaxed may prefer sustainable or lower-fatigue routes.
- Efficient mode should prioritize efficiency without violating safety.
- UIM should avoid unnecessary setup destruction and inventory churn.

## Resource planning
- Never treat an unobserved bank or storage as empty.
- Merge duplicate ingredients correctly.
- Separate consumables from reusable equipment.
- Count only resources that are actually usable for the current account state.
- An equipped reusable item may satisfy a requirement when mechanically valid. A banked item must not be treated as equipped.
- Rune pouch contents count only when live state proves the pouch is actually carried and the runes are present.

## Quests and unlocks
- Quest recommendations must eventually resolve actual requirements, prerequisite quests, start location, combat/build safety, membership, rewards, and unlock value.
- If a quest is blocked by a known prerequisite, recommend the prerequisite instead of the quest.
- Do not fabricate details for new or changing quests.

## Slayer
- Use live Slayer task state when available.
- Do not invent kills-to-level.
- Expand task-specific mechanics, required items, preferred locations, safe gear, cannon/barrage options, skips/blocks, extensions, and Iron drop goals carefully.
- Restricted builds and Hardcore accounts must remain protected.

## Gear and BIS
- There is no universal BIS without encounter context.
- Gear recommendations should consider acquisition chain, account mode, budget, target mechanics, style, risk, and whether the upgrade is worth the detour.
- Main and Iron acquisition logic must differ.
- UIM setup risk must be considered.
- Do not call an item BIS unless the target/context model supports it.

## UI
- Sidebar is the compact WHAT TO DO NEXT view.
- Recommendation Details overlay is the fuller explanation/setup view.
- Method Guidance overlay is the live execution/checklist view.
- Preserve readable font sizes.
- Do not solve clipping by shrinking text into unreadability.
- Player-facing text must not expose internal debug wording such as "Strategist will verify".
- Long text must wrap correctly.

## Product boundaries
- Core/local planning, build safety, resource planning, local guidance, and local profile behavior must remain independent from future paid hosted capabilities.
- Premium groundwork should stay behind a centralized entitlement boundary.
- Do not scatter billing/paywall checks through gameplay logic.

## Code quality
- Keep non-obvious OSRS logic documented with concise comments.
- Prefer reusable policy/services over repeated special-case logic.
- Avoid padding line count for its own sake.
- Functional coverage and regression safety matter more than LOC.
