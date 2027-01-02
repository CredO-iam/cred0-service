---
name: project-developer
description: Implement reviewed CredØ worklog tasks and maintain existing delivery PRs during a Developer pass.
---

Follow [scheduled delivery](../../../worklog/DELIVERY.md). First revisit
implementation PRs and their worklog sections. Incorporate advice, resolve
conflicts and review findings, rerun affected checks and request fresh
review on the existing PR. If a decision is missing, open or retain a
draft with numbered questions. Record the answer before proceeding.
Return the draft to ready for review once blockers are cleared and checks pass.

If fewer than two implementations are active (including work in progress,
drafts and changes requested), take at most one reviewed Ready task from
current main. Require satisfied dependencies and approved scope. Rank by
operator priority, dependency impact and oldest ID. Continue matching
work or publish changes on `implement/NNNN`. Never reopen completed work because documentation is missing.

Follow the [workflow](../../../worklog/WORKFLOW.md) for implementation,
tests, documentation and validation trailers. Maintain the
[worklog in the PR body](../../../worklog/WORKFLOW.md#pr-worklog). Record unavailable checks as blockers. Never merge.
