# 0017 · Scheduled delivery

[Task](0017_TASK.md) · [Plan](0017_TASK_PLAN.md)

## 2026-12-29 · Operator decision and setup

The operator requested both follow-up passes and autonomous Reviewer merges
after all questions and checks are settled, including security and architecture.
The operator then clarified that the Analyst submits milestone plans to the
Mentor for approval. This supersedes the general human approval rules in
[0011](0011_AGENT_REPORT.md) and [0016](0016_AGENT_REPORT.md).

Configured five active schedules on the current subscription. Analyst shares
one schedule across planning and refinement. Reviewer uses both slots.
Read back prompts, time zones and exact schedules. Expanded the saved recurrence
rules with dateutil and compared all 31 times with the delivery table.
Independent review verified the times and identified draft transitions,
single-PR evidence and lock recovery. Updated those instructions.

The Reviewer checked and merged PRs 18 and 19. The Analyst prepared the
[initial milestone proposal](https://github.com/CredO-iam/cred0-service/pull/20)
for Mentor review. It remains a draft. The first unattended cycle, delayed
execution and concurrency recovery require runtime evidence. Verify them
in subsequent runs. No product code changed.

Validated all five skills with quick_validate.py. Checked modified local links,
anchors and staged whitespace. The public changes exclude private research
instructions. Role schedules read trusted main after merge.

## 2026-12-29 · Delivery reconciliation

[PR 21](https://github.com/CredO-iam/cred0-service/pull/21) merged into main on 2026-12-29. The scheduled role instructions are on main. Unattended execution and concurrency recovery still require runtime evidence.
