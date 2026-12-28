# LifeMaxxing OS agent team

## Configuration and activation

This repository uses **Copilot in VS Code (Copilot SDK/Agent Host)**. Native
`.github/agents/*.agent.md` profiles define seven roles; native
`.github/skills/*/SKILL.md` files define five reusable workflows. No extra agent
service, package, custom scheduler, or external orchestration framework is needed.

[AGENTS.md](../../AGENTS.md) is the single source of project standards. The small
[Copilot instruction entry](../../.github/copilot-instructions.md) points to it;
each profile explicitly requires reading it. Role boundaries below do not replace
the shared rules.

1. Open this repository with the Copilot harness in VS Code.
2. Run **Chat: Open Customizations**. Confirm the seven agents and five skills
   are listed from this workspace without errors. Use a new chat after adding
   configurations if an existing session retains its original inventory.
3. Choose **lifemaxxing-orchestrator** in the agent picker for development work.
   Every specialist is also user-invocable from the picker for a bounded task.
4. Ask for the named workflow, or use its `/lm-...` skill entry if offered by the
   client. Supply the requirement, scope, allowed changes, and acceptance criteria.
5. Check the delegation tool activity and returned evidence, not just the agent's
   assertion that delegation happened.

The orchestrator enables the documented `agent` tool alias. Specialist discovery
and delegation depend on the running host inventory and permissions. These files
do not add new enum values to an already-running session's task tool. If native
delegation is unavailable, report it and open a fresh correctly configured chat;
do not claim that reading a profile in a generic agent is native activation.

Profiles deliberately omit model overrides, Local-only `agents` frontmatter,
experimental handoff configuration, hooks, and unneeded MCP servers. Tool aliases
are native Copilot aliases. Architecture is read/search-only; Code Review has
shell access for diff inspection but is instructed not to write. Tool restrictions
and instructions are not file-level permissions or a security sandbox. The
orchestrator's ownership/approval checks still matter.

## Responsibilities and ownership

Paths below are relative to `app/src/main/java/com/example/` unless noted.
Ownership means eligibility for assignment, not permission to edit all those files.

| Profile | Responsibilities / eligible files | Boundaries and handoff |
| --- | --- | --- |
| [Project Orchestrator](../../.github/agents/lifemaxxing-orchestrator.agent.md) | Requirements, task/dependency ledger, exclusive file assignments, approvals, completion gates | No app implementation; consumes specialist evidence |
| [Architecture](../../.github/agents/lifemaxxing-architecture.agent.md) | Read-only architecture, Gradle/catalog review, state/data boundaries, reuse and impact analysis | No app edits or protected-change approval; gives constraints to coordinator |
| [Design System](../../.github/agents/lifemaxxing-design-system.agent.md) | Approved `ui/theme/` changes, visual specifications, explicitly assigned root `design-preview/` references | No screen migration or behavior changes; sends component specifications |
| [UI Component](../../.github/agents/lifemaxxing-ui-component.agent.md) | Assigned `ui/components/`, `ui/components/library/`, `ui/designsystem/components/`, previews and API docs | No unassigned screens/tokens/business logic; sends consumer and API evidence |
| [Screen Development](../../.github/agents/lifemaxxing-screen-development.agent.md) | Assigned production `ui/screens/` or explicitly requested alternate views | No local duplicate controls or protected logic; requests missing shared APIs |
| [QA & Regression](../../.github/agents/lifemaxxing-qa.agent.md) | Assigned `app/src/test/`, `app/src/androidTest/`, approved baseline changes, test reports | No production fixes or automatic baseline approval; failures block completion |
| [Code Review & Standards](../../.github/agents/lifemaxxing-code-review.agent.md) | Read-only scoped diff, consumer/test evidence, standards and risk review | Separate context; no self-review approval or fixes |

Existing layout helpers and components have overlapping names. Always trace actual
imports and call sites; the team does not designate a new canonical implementation
or start a migration simply by being installed.

## Workflows

These are native **skills containing ordered procedures**, not a deterministic
workflow engine or unattended CI pipeline. The orchestrator explicitly invokes
roles and enforces gates; saving a skill does not automatically execute it.

### Complexity and routing

Classify the request before choosing a workflow:

| Class | Default route | Escalate when |
| --- | --- | --- |
| Simple | One responsible specialist, or the orchestrator directly when no specialist is needed | A shared consumer, protected boundary, or material risk is discovered |
| Focused | One implementation owner, then only the minimum relevant QA or independent review gate | The change affects a shared API/token, protected behavior, or multiple screens |
| Shared/high-risk | Design or Architecture as applicable, implementation owner, independent QA, and independent review | Add only the gates justified by the discovered impact |

Do not invoke every role or workflow stage by default. A skipped stage must have
a recorded reason and must not weaken mandatory independent review for shared UI
or protected behavior, approval requirements, exclusive ownership, or targeted
validation.

| Entry | Sequence |
| --- | --- |
| [lm-new-component](../../.github/skills/lm-new-component/SKILL.md) | Requirement -> applicable design/implementation -> minimum QA/review gates |
| [lm-new-screen](../../.github/skills/lm-new-screen/SKILL.md) | Requirement -> applicable architecture/design -> implementation -> minimum QA/review gates |
| [lm-refactor-screen](../../.github/skills/lm-refactor-screen/SKILL.md) | Audit -> applicable reuse/implementation -> regression/review gates |
| [lm-global-design](../../.github/skills/lm-global-design/SKILL.md) | Token update -> affected consumer validation -> visual regression/review gates |
| [lm-bug-fix](../../.github/skills/lm-bug-fix/SKILL.md) | Analysis -> owner fix -> minimum regression/review gates |

### Evidence and measurement

Every handoff reports elapsed time, tool-call count, agent handoffs,
context/scan cost (for example files or consumers inspected), and test duration.
Use actual measurements where available; otherwise report `unavailable` or a
clearly marked estimate with the reason. Never invent timing or call counts.

All work returns to the orchestrator. Failed gates return to the implementation
owner; fixes must pass affected QA and review again. Normal development mode
implements approved work. Explicit **rehearsal mode** instead audits an existing
component/screen or an in-memory proposal without editing app code.

## Handoffs

Use this compact packet in native task requests and responses:

```text
Task ID / workflow / stage:
Role / status:
Objective and measurable acceptance criteria:
Allowed files (one writer each):
Protected/excluded files:
Dependencies and received evidence:
Assumptions / explicit user approvals:
Changes or proposed changes:
Validation commands / exit codes / counts / report locations:
Findings / blockers / unverified behavior:
Measurements (elapsed time, tool calls, agent handoffs, context/scan cost, test duration; actual, estimated, or unavailable with basis):
Released files / next owner:
```

Statuses and ownership are session coordination conventions, not configuration
keys. Keep the ledger in native session task/todo tools. Do not create repository
planning files for every request. Parallel assignments require disjoint writes;
QA/review can read only a stable handed-off version. When another writer changes
that version, affected evidence is stale and needs revalidation.

## Validation and sample requests

See [validation evidence](validation.md) for what was actually exercised and what
remains unverified. Configuration checks, instruction-driven rehearsals, native
invocation, and actual Android tests are different forms of evidence.

### Independent invocation checklist

In a fresh chat select each role and request a read-only acknowledgement: report
its configured name, tools, shared instruction path, one protected boundary, and
the next handoff. Confirm actual tool access and that it reads the shared rules.
Do not infer runtime activation from a correctly spelled file.

Then select the orchestrator and run:

```text
Rehearsal only. Use lm-new-component for a reusable card with a title, content
slot, optional click callback, and Light/Dark styling. Inspect existing BasicCard
in ui/components/library/composite/Cards.kt before proposing anything new.
Delegate design, component, QA, and independent review stages to the named
project agents. Do not edit application files, tests, baselines, versions, or APKs.
Return each handoff, actual delegation evidence, reuse decision, and validation gaps.
```

```text
Rehearsal only. Use lm-refactor-screen on TasksScreen. Audit its current contract,
map shared components, and propose the smallest presentation-only migration.
Delegate architecture, design, screen, QA, and independent review work to the
named project agents. No application edits, baseline recording, or migration.
Preserve every callback, filter/sort/selection behavior, navigation, and scroll
contract. Return evidence and blockers; label migration proposed, not implemented.
```

QA may execute existing targeted tests without source edits. Do not record
screenshots or build/deliver an APK for setup alone. Device tests require an
available, approved target. A rehearsal can pass its coordination criteria while
production implementation or native-host discovery remains unverified.

## Extending the team

First check existing profiles and installed customizations for overlap. Add a new
role only when it has a distinct recurring responsibility. Create a native
`.github/agents/<unique-name>.agent.md` with a description, minimal supported tools,
and an explicit shared-instruction link; omit model preferences unless required.
Define owned paths, exclusions, inputs, output evidence, and stop conditions.
Update this matrix and only affected workflow stages. Never duplicate shared
standards or invent a new frontmatter field for ownership/dependencies.

Verify picker discovery, independent invocation, actual delegation, instruction
loading, and a bounded sample in a fresh host session. Record limitations.
For new reusable procedures, use a uniquely named skill directory with matching
`name` and `description` frontmatter rather than another orchestration service.

## Native format references

- [VS Code custom agent file reference](https://code.visualstudio.com/docs/agents/reference/custom-agent-file-reference)
- [Copilot custom agent configuration and tool aliases](https://docs.github.com/en/copilot/reference/custom-agents-configuration)
- [VS Code native agent skills](https://code.visualstudio.com/docs/agent-customization/agent-skills)

These references describe supported formats, not proof that a particular running
session has refreshed its inventory. Existing user/plugin skills remain untouched.
