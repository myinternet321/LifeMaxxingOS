---
name: lm-global-design
description: Coordinate global LifeMaxxing OS token changes with component validation, application-wide impact analysis, and visual regression gates.
---

Read [AGENTS.md](../../../AGENTS.md). The `lifemaxxing-orchestrator` coordinates
this workflow using the [handoff contract](../../../docs/agents/README.md#handoffs).

Input: approved visual change, affected tokens/themes, intended consumers, and
before/after acceptance criteria. Capture baseline evidence before token edits.

Classify first. Simple isolated docs/config/lookups bypass this workflow. Use a
shorter owner-plus-targeted-validation path when no shared token or consumer is
affected. Shared token changes retain the applicable Design System, Architecture
impact analysis, independent QA, and Code Review gates; skip unrelated stages
with a recorded reason.

1. Design System inventories token consumers and updates only approved central
   tokens, with Light/Dark mappings and a documented visual decision.
2. Activate UI Component only when affected shared component variants, previews,
or compatibility require it; it checks affected variants and compatibility.
   QA executes focused component checks when QA criteria apply.
3. Activate Architecture and Screen Development when application-wide impact or
screen follow-up is present, including
   typography wrapping, touch targets, insets, forms, and every consuming screen.
   Assign non-overlapping follow-up fixes through the orchestrator.
4. Activate QA for affected visual or functional risk; it verifies visual
regressions across affected screens/themes and functional
   interactions. Report missing baselines/coverage; recording requires approval.
5. Activate Code Review for shared/high-risk changes; it independently reviews
the complete scoped diff and QA evidence.
6. Design System confirms the shared visual standard; Orchestrator closes only
   when application-wide criteria pass.

Block on unexplained visual differences, inaccessible states, protected changes,
or missing required validation. Re-run affected stages after fixes.
Explicit rehearsal mode produces mappings and impact analysis only, no token edits.

Record per active handoff: elapsed time, tool calls, agent handoffs, context/scan
cost, and test duration. Use actual values or honest `unavailable`/estimated
values with a basis.
