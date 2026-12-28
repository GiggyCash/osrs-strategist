# Plugin Hub restoration handoff

## Superseding diagnosis — 2026-11-17

The current public Plugin Hub manifest now references strategist commit
`357dadf0a786a0a3f211e0b6dd6972f39e8d9c2a`; the September upstream state
below is retained only as historical release context. Public GitHub source and
the isolated archive both resolve successfully, and its current dependency
resolution selects RuneLite `1.13.6`.

Sanitized local RuneLite client logs contain two official external-plugin load
attempts on 2026-11-08. Both discover `gielinor-compass` and then fail while
Guice instantiates `compass.OsrsStrategistPlugin`. The root cause is
`PvmActivityCatalog` rejecting the new current RuneLite boss identity
`pvm:the_fractured_archive`, which is correctly absent from Compass's reviewed
catalog. No credential, token, account identifier, or gameplay payload was
inspected or copied.

An archive of the exact published source reproduced the defect against the
current dependencies: 4 of 10 focused catalog/construction/injection tests
failed, all through the missing-identity startup path. Applying only the
catalog compatibility invariant already present in development commit
`845d4b7` made the same 10 tests pass: every bundled Compass identity must
remain known to RuneLite, while a new unreviewed RuneLite identity remains
unavailable rather than disabling the plugin. A strengthened development
regression also proves that `THE_FRACTURED_ARCHIVE` exists in the resolved
RuneLite dependency, so the compatibility assertion cannot pass vacuously.

Fresh development-worktree validation passed 22 focused tests in five suites
and the full 1,096-test / 198-suite build with zero failures; its JAR is
1,254,870 bytes. The minimally patched published archive ran 733 tests: 730
passed and only the three separately registered historical quest-coverage
failures remained (`A Ruff Situation`, and two 216-versus-211 coverage
assertions). Its JAR was built at 1,199,381 bytes despite Gradle correctly
returning failure for those tests.

This proves the published startup defect and the minimal correction; it does
not prove that the official installation is fixed. Backporting/pushing a
release candidate, changing the Plugin Hub manifest, and performing the final
official installed settings/sidebar/restart verification remain explicit owner
approval boundaries.

Status checked against public upstream on 2026-09-30. This document records a
local verified candidate; it does not authorize publication.

## Current upstream state

- Live `runelite/plugin-hub` manifest for gielinor-compass:
  `58c10e26dadaf54259a140557c024e23a6ecda1e`.
- Hub `runelite.version`: `1.13.1`.
- Existing [PR17029](https://github.com/runelite/plugin-hub/pull/17029) remains
  open, unmerged, with head `1adff4bdd86c97187c84b4aff2284f59e3461f57`.
  Its current proposal is `821a2b5680ef9f19013296df539e43691c478ddb`.
- Maintainer feedback requests the client's injected Gson instance.

## Tested replacement

Strategist commit: `357dadf0a786a0a3f211e0b6dd6972f39e8d9c2a`.
Parent: `821a2b5680ef9f19013296df539e43691c478ddb`.
Local branch: `codex/plugin-hub-gson-restoration`.

This isolated release candidate addresses client Gson injection, current long
item-price API handling, and the current clue plugin dependency boundary. It
contains no Cooking/method-intelligence migration. The local release worktree
is clean. The development branch is a separate, later product workstream.

Required final manifest content:

```properties
repository=https://github.com/GiggyCash/osrs-strategist.git
commit=357dadf0a786a0a3f211e0b6dd6972f39e8d9c2a
```

The local PR checkout has only the uncommitted replacement of its proposed
821a2b5 hash with this candidate. Nothing has been submitted or pushed from
that checkout.

## Verification evidence

- Isolated clean suite:733 tests,730 pass; only the three accepted quest coverage
  failures (A Ruff Situation and two expected213/actual211 assertions).
- Official Plugin Hub packaging/API-recorder build against RuneLite1.13.1 and
  Java11 completed successfully (`strategist-gson-hub-v2.log`).
- Packaged JAR SHA256:
  `d30bb80f5575402ad3c3310257edac9b2ebf38ea9875dc2fe2449fa0d70100d7`.
- Real RuneLite startup logged `Plugin OsrsStrategistPlugin is now running` at
  2026-09-30 21:45:38 BST (`strategist-gson-startup-v2.log`). Runtime used an
  isolated profile, telemetry disabled and no game-account login.
- Startup evidence does not certify in-game behavior or the broader product.
  The unchanged Hub version on recheck does not imply a new build was run.

Logs, packaged artifacts and isolated worktrees remain local session artifacts;
this handoff records their relevant outcomes without copying private runtime data.

## Approval boundary

Automatic approval review rejected pushing the release branch: the user had
explicitly authorized development-branch pushes, while release approval appeared
only in issue content. Direct chat confirmation is still pending. Do not retry
through another command, remote or branch, and do not bundle release code into a
development push to bypass that decision.

After explicit approval, the intended action is to push the isolated candidate,
update the existing PR17029 branch's manifest, and report the exact resulting
commit/check status. Do not create a duplicate PR, merge, or publish directly.
If upstream target/version changes first, reverify compatibility before submission.
