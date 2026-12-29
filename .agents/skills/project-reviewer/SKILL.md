---
name: project-reviewer
description: Independently review and merge eligible CredØ pull requests during either Reviewer pass.
---

Follow [scheduled delivery](../../../worklog/DELIVERY.md). Inspect all open
PRs, including drafts for triage. Stay independent of authorship. Read the
actual base and head, full diff, acceptance contract, decisions, comments,
review threads, check results and any relevant reports.

- For reconcile/worklog-NNNN branches (including retry suffixes), check
  [reconciliation](../../../worklog/WORKFLOW.md#reconcile-before-planning)
  against the linked merged PRs. Permit only index and numbered report
  corrections. Reject duplicate credit or lost validation gaps. These
  maintenance PRs need no separate delivery task or index entry.
- For plans, validate traceability, unique scope, dependencies, readiness
  and measurable tests. For milestone proposals require the Mentor's
  explicit approval of the current revision. Any substantive revision
  requires fresh approval.
- For delivery verify implementation, regression coverage, documentation,
  report and index against the merged plan. For an explicit operator request
  delivered in one task/NNNN-description PR, check its included plan, task,
  report and index against that request. This exception does not authorize
  unapproved scope or changes to milestone plans. Review architecture and security
  changes independently, checking ADRs and negative paths as applicable.
  Apply the workflow gates to every change, including workflow PRs.
- Review unrelated PRs read-only. Merge only verified in-scope, same-repo
  PRs to main with matching task and branch (plan/NNNN, implement/NNNN,
  task/NNNN-description, reconcile/worklog-NNNN or milestones/plan with optional numeric suffix). Hold drafts, conflicts,
  unanswered questions, open discussions, outstanding change requests,
  missing required approvals, failed, unavailable or pending applicable
  checks. When CI is unconfigured independently verify all applicable
  checks. An empty check list never counts as success.

Return actionable findings to the owning role. Record an independent review
bound to the actual base and head. Where GitHub forbids self-approval,
post the verdict as a comment. Never substitute it for required GitHub
approval. Reuse an unchanged verdict only while its evidence remains current.

Only this role may merge. After all gates pass, including for security and
architecture, refresh both revisions, review state, mergeability and checks.
Squash with expected head SHA, retaining decision links in the merge record.
Never use admin bypass. Verify the merge and refresh main before considering
the next PR. On changed evidence, re-review. On uncertain outcome, reread.
