---
name: lm-new-screen
description: Coordinate a LifeMaxxing OS screen from architecture and visual specification through shared UI implementation and validation.
---

Read [AGENTS.md](../../../AGENTS.md). The `lifemaxxing-orchestrator` coordinates
this workflow using the [handoff contract](../../../docs/agents/README.md#handoffs).

Input: screen purpose, entry/back routes, state and callback contracts, layouts,
empty/error states, acceptance criteria, and approved behavioral changes.

Classify first. Simple isolated docs/config/lookups do not use this workflow.
For a focused presentation-only screen, use one implementation owner and only
the minimum QA or review gate. Activate Architecture for protected state,
navigation, coupling, or uncertain ownership; activate Design System for shared
visual standards or component reuse. Shared or high-risk changes retain
independent QA and review.

1. Activate `lifemaxxing-architecture` for protected state, navigation, coupling,
   or uncertain ownership; it identifies state ownership, dependencies, production
   entry points, protected boundaries, and allowed files.
2. Activate `lifemaxxing-design-system` for shared visual standards or component
   reuse; it specifies layout, tokens, shared component reuse,
   Light/Dark states, and accessibility.
3. `lifemaxxing-screen-development` assembles the screen without new local standard
   controls. Missing shared UI blocks dependent work and starts
   [component development](../lm-new-component/SKILL.md) through the orchestrator.
4. Activate `lifemaxxing-qa` when behavior, navigation, shared consumers, or
visual risk warrants it; it validates rendering, callbacks,
   forward/back/form navigation,
   state/scroll restoration, and affected workflows with existing tooling.
5. Activate `lifemaxxing-code-review` for shared UI, protected behavior, or
material risk; it reviews the diff and test evidence independently.
6. Orchestrator maps acceptance criteria to evidence before closing.

Serialize stages and overlapping files. Return failed gates to the responsible
owner; do not bypass missing component, approval, QA, or review dependencies.
In explicitly requested rehearsal mode, return contracts/plans only, no app edits.

Record per active handoff: elapsed time, tool calls, agent handoffs, context/scan
cost, and test duration. Use actual values, or `unavailable` / labelled
estimates with a basis; do not fabricate timing.
