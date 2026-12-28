---
name: lm-bug-fix
description: Coordinate a LifeMaxxing OS bug investigation, responsible-owner fix, focused regression test, and independent review.
---

Read [AGENTS.md](../../../AGENTS.md). The `lifemaxxing-orchestrator` coordinates
this workflow using the [handoff contract](../../../docs/agents/README.md#handoffs).

Input: expected/actual behavior, reproduction, environment, scope, and evidence.

Classify first. Simple isolated docs/config/lookups use one responsible owner,
orchestrator-direct when no specialist is needed. Focused presentation fixes
use the smallest owner plus targeted regression or review gate. Protected,
shared, cross-layer, or high-risk fixes activate Architecture as needed and
retain independent QA and Code Review; skip unrelated stages with a recorded
reason.

1. Orchestrator requests issue analysis from the responsible specialist; use
   Architecture for uncertain ownership or cross-layer/protected behavior.
2. Assign the smallest root-cause fix to Design System, UI Component, or Screen
   Development as appropriate. For protected business/database bugs, obtain
   explicit user approval and a bounded implementation assignment before edits;
   do not relabel a business bug as presentation work.
3. The owner implements the fix with a focused regression case and releases files.
4. Activate QA for behavioral, regression, integration, or protected fixes; it
reproduces the original failure where feasible, executes the regression and
   affected workflows, and reports commands, results, and remaining gaps.
5. Activate Code Review for protected, shared, or material-risk fixes; it
independently reviews the fix, root-cause evidence, and QA results.
6. Orchestrator closes only when the reported issue and acceptance criteria are
   verified. Unreproduced or environment-blocked cases remain explicitly limited.

Do not expand into unrelated cleanup. Fixes that fail QA or review return to their
owner and repeat those gates. Explicit rehearsal mode analyzes a supplied fixture
without app edits and must not claim that the real issue is fixed.

Record per active handoff: elapsed time, tool calls, agent handoffs, context/scan
cost, and test duration. Use actual values or honest `unavailable`/estimated
values with a basis.
