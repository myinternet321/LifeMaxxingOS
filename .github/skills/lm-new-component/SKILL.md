---
name: lm-new-component
description: Coordinate a new or extended reusable LifeMaxxing OS Compose component through design, implementation, QA, and review.
---

Read [AGENTS.md](../../../AGENTS.md). The `lifemaxxing-orchestrator` coordinates
this workflow using the [handoff contract](../../../docs/agents/README.md#handoffs).

Input: user requirement, intended consumers, required states/interactions, and
acceptance criteria. Missing visual or behavioral decisions go back to the user.

Classify first. Simple isolated documentation/configuration or lookup requests
use one owner and skip this workflow. For a focused component change, activate
only the design, implementation, QA, and review stages required by shared API
impact and risk. A new shared component or protected/high-risk behavior requires
the relevant independent gates below.

1. Orchestrator scopes the requirement and assigns files.
2. Activate `lifemaxxing-design-system` when visual tokens, shared interaction
standards, or reuse decisions are material; it searches existing components and
supplies a reuse
   decision, token mapping, Light/Dark state matrix, and API acceptance criteria.
   If an existing component fully meets the need, reuse it; no duplicate is needed.
3. `lifemaxxing-ui-component` implements the approved gap, with previews and usage
   documentation. Inventory consumers when changing an existing shared API.
4. Activate `lifemaxxing-qa` for behavior, shared consumers, accessibility, or
visual risk; it independently validates callbacks, state, semantics, rendering,
   and affected consumers, adding only focused tests in assigned files.
5. Activate `lifemaxxing-code-review` for shared UI, protected behavior, or
material risk; it independently reviews the scoped diff and QA evidence.
6. Orchestrator closes only when all acceptance criteria have evidence.

Each stage depends on its predecessor's handoff. Block on protected changes,
unresolved design decisions, missing required validation, or critical failures.
Return fixes to their owner, then repeat affected QA and independent review.

Rehearsal mode must be explicitly requested: use an existing component and an
in-memory proposed requirement; stages return decisions/contracts without editing
application files or claiming a new component was delivered.

Record per active handoff: elapsed time, tool calls, agent handoffs, context/scan
cost, and test duration. Report `unavailable` or a labelled estimate with its
basis when measurement is not available.
