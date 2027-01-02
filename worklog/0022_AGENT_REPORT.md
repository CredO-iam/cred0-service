# 0022 · Review readiness

[Task](0022_TASK.md) · [Plan](0022_TASK_PLAN.md)

## 2027-01-01 · Operator correction

The Analyst retained drafts awaiting its own readiness. The shared protocol
now requires a transition or an actionable reason. Verified the planning
pair and MVP scope in [#23](https://github.com/CredO-iam/cred0-service/pull/23)
and compared [#25](https://github.com/CredO-iam/cred0-service/pull/25) with
the [approved revision](https://github.com/CredO-iam/cred0-service/pull/20#issuecomment-8259956182).
Both had current bases, clean added lines and no open review threads.
GitHub confirmed both left draft. Independent review remains separate.

Local backend validation in [#17](https://github.com/CredO-iam/cred0-service/pull/17)
stalled during plugin resolution. The workflow uses Java 21 and Gradle 9.4.0
from setup actions because the checkout lacks the wrapper JAR. The Gradle
build includes the full test task. No project secrets or write token needed.

Ran actionlint 1.7.7 and YAML assertions on the workflow, checked local links
and staged whitespace in an isolated snapshot. Actual build and test results
remain pending GitHub Actions. Check the run on this PR and on the updated
0014 branch after integration. Do not waive failed tests.

## 2027-01-02 · Fix the two failing mapper tests

[Run 53197638373](https://github.com/CredO-iam/cred0-service/actions/runs/53197638373)
compiled the application and failed two of 87 tests. Both fixtures asked
the basic mapper for IDs. The controllers select the basic projection for
reads and the relationship projection for updates. Both tests now check
the complete lists for both projections on a populated entity. Production
code, test selection and CI failure handling are unchanged. Recheck the
new head in Actions before merge. Task 0014 still requires its own run.
