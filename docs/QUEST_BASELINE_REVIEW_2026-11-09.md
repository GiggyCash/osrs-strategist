# Quest baseline review — 2026-11-09

RuneLite 1.13.6 exposes 216 quest identities. The five identities added after
the previous 211-record snapshot were reviewed against the OSRS Wiki Action API
and added to the existing `QuestKnowledgeCatalog`; no runtime networking was
introduced.

| RuneLite identity | Reviewed Wiki page | Revision | Membership |
| --- | --- | ---: | --- |
| A Ruff Situation | A Ruff Situation | 15383246 | Members |
| Crab Quest | Crab Quest | 15396724 | Members |
| The Fractured Archive | The Fractured Archive (miniquest) | 15386187 | Members |
| Mudfoot's Big Adventure | Mudfoot's Big Adventure | 15396352 | Free-to-play |
| The Writing's on the Wall | The Writing's on the Wall | 15396809 | Members |

The Fractured Archive identity is the miniquest, not the same-named raid page.
Its direct prerequisite is While Guthix Sleeps, and completion requires a full
raid run; the planner therefore retains explicit combat/setup checks rather
than treating lobby access as completion readiness. Mudfoot's four selectable
combat lamps are intentionally not represented as fixed skill XP.

The pinned `A Ruff Situation` details expose no conventional item field. Its
reviewed local contract therefore models needle plus thread or a costume
needle, requires grain, and keeps the accepted-fur choice as an explicit check
rather than guessing which fur identities are valid.

## Resolved validation baseline

The three previously reported quest-data failures were baseline-drift failures,
not accepted product failures. Updating the quest census from 211 to the 216
RuneLite 1.13.6 identities and making unreviewed new hiscore bosses fail closed
resolved them without weakening catalog validation. The focused coverage,
authoritative quest, quest-census, and PvM catalog suites now pass; the full
clean suite is tracked in draft PR #12.

## RuneLite 1.13.8 semantic refresh — 2026-11-26

RuneLite 1.13.8 exposes 220 quest identities. The four identities added after
the 216-record baseline were reviewed through the OSRS Wiki Action API and
added without introducing runtime networking.

| RuneLite identity | Reviewed Wiki page | Revision | Timestamp (UTC) | Membership |
| --- | --- | ---: | --- | --- |
| A New Leaf | A New Leaf | 15416375 | 2026-11-26T09:55:10Z | Members |
| A Shell of a Friend | A Shell of a Friend | 15411858 | 2026-11-22T08:55:49Z | Members |
| Rag and Bone Man III | Rag and Bone Man III | 15415952 | 2026-11-25T23:49:22Z | Members |
| The Birds and the Wasps | The Birds and the Wasps | 15407112 | 2026-11-19T01:33:51Z | Members |

The Rag and Bone Man III graph stores its six direct prerequisites and leaves
their transitive chains to the existing quest graph. Items explicitly available
during these quests are recorded as preparation checks rather than false
pre-owned inventory blockers. A New Leaf retains only its vial of water and
spade as typed item requirements; its other listed materials are given or
obtainable during the quest. Its selectable 2,500-XP combat lamp is deliberately
excluded from fixed `rewardXp`, while every deterministic skill reward is kept.
The Farming-contract completion gate is represented explicitly and no
recommended combat level is promoted into a mandatory requirement.

## RuneLite 1.13.9 semantic refresh — 2026-12-06

RuneLite 1.13.9 exposes 221 quest identities. The single identity added after
the 220-record baseline was reviewed through the OSRS Wiki Action API and added
without runtime networking.

| RuneLite identity | Reviewed Wiki page | Revision | Timestamp (UTC) | SHA-1 | Membership |
| --- | --- | ---: | --- | --- | --- |
| The Graveyard | The Graveyard | 15424715 | 2026-12-06T01:23:49Z | `d6adb38a90322b742374073e8b0fe2f0d109d721` | Members |

The local graph stores the three direct prerequisites—The Fremennik Exiles,
Olaf's Quest, and Pandemonium—and leaves their transitive chains to the existing
quest graph. The exact 65 Sailing, 65 Agility, 56 Woodcutting, and 54 Fletching
requirements are retained. Preparation models parchment-or-spade, knife,
seven arctic pine logs, 21 soul runes, hammer-or-chisel, and an explicit runic
altar route check; the axe and spyglass remain obtainable-during-quest checks,
and 5,000 coins remain conditional on choosing Volf's ship. Recommended 95
Combat is not promoted into a mandatory gate, while the Ræun and skeleton
encounters remain a concrete legal-setup check. Only the four deterministic
skill rewards are fixed `rewardXp`; the two selectable combat lamps are
deliberately excluded so restricted-build policy cannot infer unavoidable
Attack, Strength, Defence, Hitpoints, or Prayer XP.
