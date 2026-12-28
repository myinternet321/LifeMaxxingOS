# Agent ecosystem validation

## Scope and evidence levels

Validation performed on 2026-12-28 against an already dirty workspace.
No design-system migration is part of this setup.

- **Configuration:** seven Copilot profiles, five native skills, one shared
  instruction source, and a responsibility/handoff guide.
- **Instruction-driven rehearsal:** generic runners explicitly read the role
  profiles and simulate the ordered planning stages. This tests procedure
  clarity, not native profile discovery or independent role execution.
- **Native invocation:** must be demonstrated separately in the host; a valid
  file or a generic runner adopting a role does not count.
- **Application validation:** actual test execution is recorded separately from
  static inspection, proposed tests, and pre-existing reports.

## Existing environment

The initial inspection found root `AGENTS.md`, VS Code Android build/run tasks,
one Gradle `:app` module, existing shared Compose UI in three overlapping
directories, and JUnit/Robolectric/Compose/Roborazzi tests. No repository custom
agent profiles or workflow skills existed. Available plugin skills did not
provide this project's seven-role team. No new runtime or dependencies were
installed; no user/global configuration was changed.

The current host is Copilot SDK in VS Code. Its initial task-tool inventory
contains built-in roles, not the newly added project names; there is no agent
selector argument on its session-creation tool. A fresh native validation session
was created to test discovery/delegation rather than assuming hot reload. That
session reported all seven names in its native task inventory and began invoking
the orchestrator directly, but remained in progress without returning a completed
handoff during this validation turn. It is therefore recorded as incomplete, not
as a passing native invocation.

## Static and preservation checks

- Contract checks passed for seven profile headers and five skill headers:
  matching names, descriptions, supported tool aliases, user/model invocation
  settings, and no model overrides or Local-only `agents`/`handoffs` fields.
  These are text-contract checks, not a replacement for host YAML validation.
- All 45 local Markdown links resolved; `git diff --check -- AGENTS.md` passed.
- VS Code diagnostics for `.github/` reported no errors.
- SHA256 comparison against the initial 195-file snapshot found only the intended
  `AGENTS.md` modification. The other **194 pre-existing files were byte-identical**,
  including application source, Gradle configuration, tests, screenshot baselines,
  preview files, APK deliverables, and pre-existing uncommitted work.
- The only new files were the 16 agent/instruction/skill/documentation files.
  Gradle-generated reports/caches are not application source changes.

## Component workflow rehearsal

**Requirement:** reusable card with a title, content slot, optional action, and
Light/Dark styling.

**Actual instruction-driven run:** a separate generic runner read the workflow,
shared instructions, orchestrator/design/component profiles, all three design
references, existing implementation, themes, and relevant tests.

1. Coordinator stage established read-only scope, acceptance criteria, no file
   writer, and protected behavior exclusions.
2. Design stage selected existing `BasicCard` plus `CardTitle`, not a duplicate.
   It mapped semantic surface/border/ink, existing shape and typography, optional
   click behavior, and long-title handling.
3. Component stage returned a compatible composition contract and a direct
   consumer inventory: 23 call sites in eight library files. Transitive production
   reachability was not claimed. No API or component was added.
4. QA handoff identified missing dedicated BasicCard callback/semantics coverage,
   interactive-child propagation, font scaling, and explicit Light/Dark coverage.
   The proposal needs a 48dp interaction check; existing BasicCard does not
   explicitly impose minimum height.

**Result:** ordered handoff/reuse rehearsal completed through the implementation
proposal stage. This is not a delivered component or native invocation pass.

## Screen-refactoring workflow rehearsal

**Target:** existing production `TasksScreen`.

**Actual instruction-driven run:** another generic runner read the shared rules,
architecture/design/screen profiles, workflow, production call sites, candidate
components, all three design references, and tests.

1. Architecture stage traced the production entry in MainActivity and preserved
   state/callback ownership, embedded filtering/sorting/date logic, selection,
   reminder behavior, navigation, and scroll restoration.
2. Design stage mapped existing shared header, filter/sort controls,
   `UnifiedItemCard`, empty-state cards, and primary buttons. It rejected
   replacements whose APIs lose selection, long-press, reminder, or layout details.
3. Screen stage proposed only two empty-state button replacements with
   `AppPrimaryButton`. It explicitly blocked implementation pending visual metric
   approval and baseline evidence. No migration was performed.
4. QA handoff covered reset callback arguments, filter/date boundaries, sort
   ties, selection, reminder-first behavior, scroll, actual app navigation,
   accessibility, and both themes.

**Result:** audit, reuse mapping, proposed migration, and QA acceptance handoff
completed. Actual Android tests below do not prove the unimplemented proposal.

## Executed Android checks

Run from the repository root:

```powershell
.\gradlew.bat --no-configuration-cache :app:testDebugUnitTest --tests "com.example.ComponentLibraryTests" --tests "com.example.FunctionalRegressionTests" --tests "com.example.NavigationAndHeaderTests"
```

Exit code **0**, `BUILD SUCCESSFUL`; the test task executed, rather than returning
UP-TO-DATE. XML reports in `app/build/test-results/testDebugUnitTest/` reported:

| Suite | Tests | Failures | Errors | Skipped |
| --- | ---: | ---: | ---: | ---: |
| ComponentLibraryTests | 3 | 0 | 0 | 0 |
| FunctionalRegressionTests | 13 | 0 | 0 | 0 |
| NavigationAndHeaderTests | 3 | 0 | 0 | 0 |
| Total | 19 | 0 | 0 | 0 |

These are existing tests, not new coverage for a feature. They exercise component
and screen harnesses, not all app/device workflows. No emulator, hardware-button,
locked-screen alarm, persistence upgrade, or release validation is claimed.

## Independent QA and code review

Two separate read-only specialist reviews completed:

- **QA result: BLOCKED for runtime completion.** Static checks confirmed seven
  profiles, five skills, shared-instruction references, ownership documentation,
  and the 19 existing test results. QA correctly blocked completion because native
  profile invocation, delegation, and independent runtime handoffs were not
  observed. It also noted that the preservation hash snapshot is session-local and
  not independently reproducible from the repository.
- **Code Review result: no blockers.** The reviewer confirmed the frontmatter
  fields and skill format are supported by VS Code/Copilot, local links resolve,
  role boundaries avoid app migration, and validation claims are appropriately
  qualified. It recommended keeping tool restrictions advisory because `execute`
  is not a security sandbox for the Code Review profile.

These reviews are independent evidence, but they do not override the QA runtime
blocker or convert generic rehearsals into native invocation evidence.

## Acceptance status

| Criterion | Status |
| --- | --- |
| Seven definitions and five workflows created | Implemented |
| Shared instruction references and ownership matrix | Implemented |
| Editor diagnostics for `.github/` | No errors reported |
| Profile/skill contracts and 45 local links | Passed |
| Existing targeted Android regression checks | Passed, 19 tests |
| Component and screen non-mutating planning rehearsals | Executed as described above |
| Native discovery | Fresh session reports all seven roles available |
| Native independent invocation of all seven profiles | Blocked: validation session incomplete |
| Native orchestrator delegation | Blocked: no completed handoff returned |
| Independent QA and Code Review of setup/rehearsals | QA blocked runtime completion; Code Review no blockers |
| App/source/baseline/APK preservation | Passed, 194 files unchanged |

The ecosystem is **statically validated and independently reviewed, but not fully
runtime-validated**. Before using it as a release-grade automated team, open a
fresh VS Code Copilot chat, select each profile, and capture completed native
handoffs using the checklist and sample prompts in [the guide](README.md). No
design-system migration has started.
