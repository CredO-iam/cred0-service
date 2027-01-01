# 0022 · Draft decisions and backend checks

[Task](0022_TASK.md) · Phase 0 · Operator request

## Current revision

Revision 1 · 2027-01-01 · Establish evidence for review readiness.

## Execution steps

- [x] [Agent] Check #23 and #25 for unresolved decisions and validate their transitions.
- [x] [Agent] Define both outcomes and verify the backend workflow statically.
- [ ] [Reviewer] Verify independent review and GitHub Actions results.

## Risks and readiness checks

An old approval cannot cover changed scope. Compare substantive content.
An old build cannot cover a new head. Check the actual job and preserve
failures, including any pre-existing mapper regressions.
