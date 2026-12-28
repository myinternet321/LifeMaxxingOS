---
name: lm-refactor-screen
description: Safely coordinate an existing LifeMaxxing OS screen UI refactor with component reuse and behavior-preserving regression gates.
---

Read [AGENTS.md](../../../AGENTS.md). The `lifemaxxing-orchestrator` coordinates
this workflow using the [handoff contract](../../../docs/agents/README.md#handoffs).

Input: one screen or bounded screen group, requested visual changes, original
behavior contract, baseline evidence, and exclusions.

Classify first. Simple isolated docs/config/lookups bypass this workflow. For a
focused presentation-only refactor, use one Screen Development owner and only
the minimum regression or review gate. Activate Architecture for embedded
protected logic or uncertain boundaries, Design System for shared reuse/tokens,
and retain independent QA and Code Review for shared UI or protected behavior.

1. Screen Development audits the screen. Activate Architecture when embedded
   business logic or protected navigation/state boundaries are present.
2. Activate Design System when shared component or token decisions are involved;
Design System identifies component equivalents across all existing UI layers,
   confirms visual compatibility, and records reuse/gaps.
3. Orchestrator resolves component gaps through
   [component development](../lm-new-component/SKILL.md) before screen migration.
4. Screen Development migrates only approved presentation call sites, preserving
   callback arguments, layouts, filter/sort/selection logic, scroll, and navigation.
5. Activate QA when behavior, integration, or visual risk warrants it; it compares
the original interaction contract with implementation and runs
   targeted regression and screenshot verification; include actual app/device
   validation when integration behavior is affected.
6. Activate Code Review for shared UI, protected behavior, or material risk; it
independently reviews the diff, reuse map, and regression evidence.
   Orchestrator closes only after all active gates pass.

Use the exact role names in the agent guide. Stop on incompatible shared APIs,
unapproved protected changes, missing baseline evidence, or failed validation.
Do not weaken tests or record new baselines to conceal a regression.

In explicitly requested rehearsal mode, perform audit, component mapping,
proposed migration, QA gap analysis, and review without modifying the screen.
Label the migration stage proposed, not implemented.

Record per active handoff: elapsed time, tool calls, agent handoffs, context/scan
cost, and test duration. Use actual values or honest `unavailable`/estimated
values with a basis.
