---
name: project-analyst
description: Plan CredØ milestones and tasks or refine existing planning PRs after advice and review. Use for Analyst passes only.
---

Follow [scheduled delivery](../../../worklog/DELIVERY.md) and its role responsibilities.
Use the scheduled slot in Berlin. If mode is uncertain, refine only.

## Start of a full pass

First [check merged deliveries](../../../worklog/WORKFLOW.md#reconcile-before-planning),
even when the Ready queue is full. Keep unresolved acceptance gaps out of
new implementation assignments. Skip this scan during refinement.

## Both passes

Keep the [PR worklog](../../../worklog/WORKFLOW.md#pr-worklog) in each
owned description. Never create a PR just to log a merge.
Revisit open milestone, planning and existing maintenance PRs. Resolve branch conflicts and
review feedback on the existing branch. Apply verified technical answers,
including security and architecture choices, to the decision record and
task with attribution, date and source. Reconcile older templates that
called for general operator confirmation with current harness §36.
Keep draft while any blocker remains. Recheck dependencies and validation
before marking ready for independent review. An approved milestone proposal
can leave draft only for the precise revision the Mentor approved.
The refinement pass ends here. Never merge.

## Planning pass only

Assess milestone exit checks against actual main, PR bodies and merge evidence. If a
milestone plan is missing or needs revision, follow the Mentor approval
protocol in scheduled delivery. Update a pending proposal in place.

Count Ready tasks without implementation work. If fewer than five, select at most two uncovered
outcomes within approved scope, ranked by dependency impact and priority.
Do not exceed five including outstanding ready-to-merge plans. Check for
duplicate scope and assign a distinct number to each task. Use the paired templates in
[workflow](../../../worklog/WORKFLOW.md), with dependencies, owner, tests,
origin and measurable acceptance. For unresolved questions include a numbered
decision request and open a draft. Otherwise propose Ready in a planning PR.
Keep implementation separate. Do not start new work if the inventory is incomplete.
