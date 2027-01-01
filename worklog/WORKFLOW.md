# Working on a CredØ task

## Start or resume

Read [repository rules](../AGENTS.md) and the relevant section of the
[engineering harness](../ENGINEERING_HARNESS.md). The [product context](../PRODUCT_CONTEXT.md)
owns scope and product decisions. The [README](../README.md) describes the shipped
surface and local setup. Check the owning contract and relevant ADR before editing code.

For an existing task read its latest dated report entry, current plan and acceptance
contract. Use the linked planning and delivery PRs for coordination.
The [index](worklog.md) tracks merged deliveries. Active plans can exist without an
index row. Follow the operator's current priorities and keep deferred work open.

## Repository queue

Follow the [scheduled role protocol](DELIVERY.md) on every pass. Use task files on main as the queue. Read historical
`NNNN_GITHUB_TASK.md` files in place. Never dispatch a legacy record solely
because its index row is missing. Require an explicit reviewed Ready contract.
A duplicate ID or contradictory state blocks that item for reconciliation.

| State | Evidence | Owner |
| --- | --- | --- |
| PLANNING | Reserved plan branch and proposal | Analyst |
| AWAITING_ADVICE | Draft with unresolved technical questions | Advisor |
| AWAITING_MENTOR | Milestone plan or irreconcilable conflict | Mentor |
| PLAN_REVIEW | Open planning PR ready for review | Reviewer |
| READY | Reviewed task and plan merged on main with prerequisites satisfied | Developer |
| IN_PROGRESS | Reserved implementation branch | Developer |
| CODE_REVIEW | Open delivery PR ready for review | Reviewer |
| CHANGES_REQUESTED | Unresolved findings | Analyst or Developer |
| BLOCKED | Operational blocker or dependency | Owning role |
| MERGED | Delivery integrated with outstanding acceptance evidence | Reviewer |
| DONE | Merged delivery, verified acceptance, report and index | Reviewer |

Read existing mixed-case states as equivalents. Derive interim states from
PRs and claims. Treat older generic operator sign-offs as technical questions
under §36 unless they concern milestone approval or a genuine conflict.
Keep explicit product constraints and unresolved decisions in effect.

Branch and PR state overlay the last merged task status. Planning authors set
the proposed status to Ready only after resolving blockers. Developers set Done
in the delivery diff when checks pass. Both transitions take effect after merge.
Closed unmerged work requires an explicit requeue decision. Keep decisions and
dependencies in the files. Never infer approval from elapsed time.

Follow the [PR answer protocol](PR_ANSWERS.md) for technical questions,
verified Mentor decisions and conflict alerts.

## Planning handoff

For each implementation plan, the Analyst proposes `Status: Ready` in the
task and names the Developer with the relevant specialty. Before approving,
the Reviewer checks the current plan revision against the task, verifies
dependencies and recorded answers, and returns stale ownership, status or
unresolved blockers to the Analyst. An open planning PR stays in PLAN_REVIEW
even if its proposed task says Ready. Only a reviewed merge releases work.

On every full pass after delivery reconciliation and before counting Ready
tasks, the Analyst checks merged plans against the task pairs on main,
including older unclaimed plans regardless of queue capacity. Check the
latest approved scope, review evidence, decisions and dependencies. Skip
active claims, open deliveries and delivered tasks, including MERGED with
pending checks. Respect closed unmerged attempts and explicit requeue rules.
Keep uncertain or blocked items out of Ready and identify the missing evidence.

For a verified stale handoff, update the existing planning correction PR or
atomically claim the available `plan/NNNN` from current main for the same ID.
If the ref is occupied, report the claim conflict and leave it intact.
Limit the correction to the task and plan, link the original review and
request fresh review. Preserve scope and open delivery criteria. Never use
a delivery reconciliation branch, allocate another ID or grant delivery
credit for this repair. Refinement passes may update existing PRs only.

## Reconcile before planning

At the start of each full pass the Analyst inventories merged PRs targeting
main and checks the numbered tasks, reports and index. Page through the
inventory. One verified recent delivery cannot establish coverage of older
ones. Check the newest merge even if the previous pass wrote the PR.
Match the task ID, actual diff, scope and merge evidence. Check both task
filename conventions. Exclude open, closed unmerged, planning-only and
milestone PRs. Keep ambiguous matches blocked for investigation.

Build one entry per verified (task ID, delivery PR) pair. Use the actual
change and original task scope. A numbered workflow delivery can also repair
other reports. For example, PR #22 delivered 0018 and repaired seven prior
records. It still needs its own handoff. A report touched incidentally earns
no new delivery. Exclude pure reconcile/worklog-* repairs limited to the
index and reports. A title containing "reconcile" cannot establish that scope.

For each pair the Analyst checks both conditions independently and the
Reviewer repeats them on the proposed result:

1. Exactly one index row exists for the task.
2. The numbered report records that specific PR as merged into main, with
   a direct link, Berlin merge date, outcome and remaining checks. A row,
   a reference to another PR or a pre-merge instruction to verify later
   leaves this condition open.

Check main first. For gaps, inspect the current open repair diff. Classify
each pair once as verified on main, covered by the pending repair or still
missing evidence or correction. Reconcile these counts with the inventory
before claiming a clean pass. Keep incomplete coverage and ambiguous matches
visible. Preserve valid pending edits and only add the missing evidence.
After merge the same scan must yield no further edits for those pairs.

For a missing delivery row, insert one linked entry in numeric order using
the merge date in Europe/Berlin. Preserve existing dates and the three columns.
For a missing or stale delivery handoff, append a dated report entry linking
the delivery PR with its merge date, outcome and remaining checks. Preserve
prior observations. If a report is missing, reconstruct only verified facts.
Mark outstanding acceptance as MERGED. Never dispatch a merged delivery
again or count it as DONE until the gates pass.

Batch verified differences in one worklog-only PR on reconcile/worklog-NNNN
using the highest affected ID. Reuse an existing open reconciliation PR
and address review feedback there. For later batches with the same ID add
a unique suffix. Compare against main and pending corrections before writing.
Never allocate a task or count a reconciliation-only PR as a delivery.
Validate links, whitespace, unique rows and source PRs. If nothing differs,
make no writes. Continue planning unrelated work from the verified snapshot.

## Plan and assign

1. Before implementation allocate the next four-digit ID above every numbered
   artifact and index entry, across all phases. Check active work for collisions.
2. Create both `NNNN_TASK_PLAN.md` and `NNNN_TASK.md` from the
   [plan](templates/TASK_PLAN.md) and [task](templates/TASK.md) templates.
   Replace placeholders, link the pair in both directions and link the originating
   requirement. Use [0001's plan](0001_TASK_PLAN.md) and [task](0001_GITHUB_TASK.md) for contract detail.
3. Give each outcome a checkbox and an executor (Agent, Operator or Agent + Operator).
   Record dependencies, affected paths, external behavior, risks and measurable
   acceptance checks. Resolve blocking decisions before marking the task Ready.
4. For material scope changes record approval, date and rationale in a new numbered
   revision section of the same plan. Preserve earlier revisions and identify the
   current one in the task. Update minor wording and checkboxes in place.
   Put independently deliverable future scope in a separate task when approved.

## Execute and hand off

Work through ready outcomes using the planned layer boundaries. Record progress in
`NNNN_AGENT_REPORT.md` using the [report template](templates/AGENT_REPORT.md).
Append a dated entry when handing over, pausing, changing a decision or completing
work. Include what changed, evidence, blockers and the next action with its owner.
Keep the report with its plan and task so another session can resume directly.

For operator-owned work provide the next actionable step and its expected result.
Wait for confirmation before dependent work. Identify operator-reported evidence
and keep credentials out of tasks, logs and chat. For corrections to completed work or recurring mistakes, follow the
[lessons-learned procedure](../.agents/skills/lessons-learned/SKILL.md).

## Verify the outcome

Choose checks for the behavior changed and record the working directory, command,
result and remaining gaps. The harness quality gates in section 37 also apply.

| Change | Verification |
|---|---|
| Backend | Run `./gradlew test` in `core/`. Cover new logic with unit tests and changed endpoints with success and error cases. |
| Admin UI | Run `npm run build` in `admin-ui/` after installing dependencies. Exercise the affected browser interaction, including error feedback. Record the automated coverage gap where applicable. |
| OAuth2/OIDC | Check the relevant protocol contract and negative paths. For MVP acceptance run the full PKCE, JWKS and UserInfo journey defined in Product Context §4.3. |
| Deployment | Validate Compose configuration and the changed service's readiness. Record environment-specific deployment, restore and recovery evidence when claiming release readiness. |
| Documentation | Run `git diff --cached --check` after staging, resolve changed local links and check task traceability. |

## Close

Match acceptance criteria to evidence in the report. Tick verified outcomes only.
Record review, CI and PR references when available, including outstanding checks.
For a completed task add one linked row to the index using its ID and ISO completion
date. Preserve its three columns and earlier rows. Keep completed tasks in separate
commits, inspect the staged diff and include the ID and validation result in
`Task:` and `Validation:` trailers. Follow the harness branch and PR workflow
for delivery. Publication and deployment require the appropriate authorization.
