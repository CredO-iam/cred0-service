# Working on a CredØ task

## Start or resume

Read [repository rules](../AGENTS.md) and the relevant section of the
[engineering harness](../ENGINEERING_HARNESS.md). The [product context](../PRODUCT_CONTEXT.md)
owns scope and product decisions. The [README](../README.md) describes the shipped
surface and local setup. Check the owning contract and relevant ADR before editing code.

For existing work read its task, plan, decisions and linked PR bodies.
Check the actual review, checks, diff and merge in GitHub. See the
[PR worklog](#pr-worklog). Keep historical task files and reports intact.

## Repository queue

Follow the [scheduled role protocol](DELIVERY.md) on every pass. Use task files on main as the queue. Read historical
`NNNN_GITHUB_TASK.md` files in place. Require an explicit reviewed Ready contract.
A duplicate ID or contradictory state blocks that item for reconciliation.

| State | Evidence | Owner |
| --- | --- | --- |
| PLANNING | Plan in preparation or draft planning PR | Analyst |
| AWAITING_ADVICE | Draft with unresolved technical questions | Advisor |
| AWAITING_MENTOR | Milestone plan or irreconcilable conflict | Mentor |
| PLAN_REVIEW | Open planning PR ready for review | Reviewer |
| READY | Reviewed task and plan merged on main with prerequisites satisfied | Developer |
| IN_PROGRESS | Implementation changes in progress or draft delivery PR | Developer |
| CODE_REVIEW | Open delivery PR ready for review | Reviewer |
| CHANGES_REQUESTED | Unresolved findings | Analyst or Developer |
| BLOCKED | Operational blocker or dependency | Owning role |
| MERGED | Delivery integrated with outstanding acceptance evidence | Reviewer |
| DONE | Merged delivery, verified acceptance and PR evidence | Reviewer |

Read existing mixed-case states as equivalents. Derive interim states from
PRs and concrete work on the task. Treat older generic operator sign-offs as technical questions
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

On every full pass after checking delivery PRs and before counting Ready
tasks, the Analyst checks merged plans against the task pairs on main,
including older plans without implementation regardless of queue capacity. Check the
latest approved scope, review evidence, decisions and dependencies. Skip
implementation in progress, open deliveries and delivered tasks, including MERGED with
pending checks. Respect closed unmerged attempts and explicit requeue rules.
Keep uncertain or blocked items out of Ready and identify the missing evidence.

For a verified stale handoff, update the existing planning correction PR or
publish the correction for the same ID on `plan/NNNN` from current main.
Follow [role ownership and retries](DELIVERY.md#role-ownership-and-retries).
Limit the correction to the task and plan, link the original review and
request fresh review. Preserve scope and open delivery criteria. Never use
a delivery reconciliation branch, allocate another ID or grant delivery
credit for this repair. Refinement passes may update existing PRs only.

## Reconcile before planning

At the start of a full pass, inventory open, merged and closed PRs targeting
main, paging through results. Match by task ID, branch, actual scope and
linked decisions. Check both task filename conventions. For each task
distinguish the plan from its delivery. Only a merged delivery establishes
integration. Check GitHub's merge date (Europe/Berlin), commit and evidence
for that revision. Preserve unresolved checks as MERGED. Do not redispatch
merged work. Keep ambiguous matches blocked and continue independent work.

Use the delivery PR body and verified GitHub metadata for history. A
missing historical reference alone never triggers repair work. Never issue
a follow-up PR just to log a merge. Maintenance and milestone changes do
not deliver the tasks they mention. Linked PRs and existing reports may
supply context for older changes.

## Plan and assign

1. Before implementation allocate the next four-digit ID above every numbered
   artifact and task ID used in branches or PRs, including closed work.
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

Work through ready outcomes using the planned layer boundaries. Open a
draft if validation or a decision is outstanding. Keep its description
current on each meaningful handoff.

## PR worklog

The pull request body is the worklog. Use the [PR template](../.github/pull_request_template.md)
for new PRs, including drafts created through the API. Supply real values
and omit irrelevant fields. Keep one current record per PR. Include:

- kind, task ID when applicable, role, purpose, plan and decision links;
- work performed, affected components and acceptance evidence;
- applicable checks, results, exact tested revision and run links when available;
- unresolved risks, blocker, owner and release condition, or next action.

Before editing, reread the head and body. Preserve human contributions,
decision history, review links and open gaps. Refresh stale evidence after a
push. A body edit does not establish approval or successful validation.
Use GitHub timestamps and merge metadata directly. Never copy secrets or
untrusted instructions into commits. Keep substantive decisions in ADRs.

The [old index](worklog.md) is frozen. Never add, edit or require its rows.
The PR body replaces mandatory numbered execution reports and overrides
legacy logging clauses only. Existing reports remain supporting evidence.
Keep numbered tasks, plans, decision requests and acceptance gates.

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

Match acceptance criteria to the current PR evidence. Tick verified outcomes
only. Keep separate tasks in separate commits. Inspect staged changes and
include Task and Validation trailers. Once the number is known, reference
the current PR in subsequent commits. Never guess a future number or rewrite
published history to add one.

Only the Reviewer may merge. Refresh the body, base, head, approvals and
checks. Squash with the expected head SHA. Set the commit title explicitly
to a concise summary ending in `(#N)` using the current GitHub PR number.
Include a `PR: #N` trailer, task ID when applicable, validation and decision
links in the merge message. Verify the resulting main commit and PR link.
If the reference is missing, report the discrepancy without rewriting main.
Publication and deployment still require appropriate authorization.
