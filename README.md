# CredØ

CredØ is an open-source identity and access management service for applications that use OAuth2 and OpenID Connect. It combines a Spring backend with a web interface for managing users, roles and registered applications. The source is available under the [MIT license](LICENSE).

## Planned distribution

| Offering | How it will work |
| --- | --- |
| Self-hosted | Run one Docker image containing the service and its admin UI, ready to use with documented defaults. |
| Free SaaS | Create and manage your own OAuth2 clients in a shared hosted environment. |
| Paid SaaS | Provision an isolated instance of the same service. Open its admin UI from the common SaaS admin portal. |

Each instance represents one security domain with its own issuer. The default distribution focuses on OAuth2 and OpenID Connect. Additional modules may provide other protocols, including SAML. The [product context](PRODUCT_CONTEXT.md) defines the delivery vision and the first MVP acceptance criteria.

## Current checkout

The Java 21 backend in [core](core/) uses Spring Boot, Spring Security and JPA. It exposes REST endpoints under `/admin/users`, `/admin/groups`, `/admin/roles` and `/admin/registered-clients`. The Vue 3 frontend in [admin-ui](admin-ui/) provides login and management screens for these resources. At startup the backend creates an initial administrator, the admins group and the system_admin role. Administrative routes currently require an authenticated session.

Local development uses H2 in memory and recreates the schema at startup. The first MVP requires PostgreSQL persistence and an end-to-end Authorization Code flow with PKCE, ID token signature verification and UserInfo. The combined application image and SaaS offerings are planned deliverables.
[ADR 0024](core/doc/adr/0024-postgresql-persistence.md) defines PostgreSQL
initialization, same-volume restart and recovery for the future MVP deployment.

Password authentication writes one INFO record to the application log for each accepted or rejected login. Filter for `event=password_authentication` and read `outcome=success` or `outcome=failure`. These records contain only the event name and outcome in their message.

## Run locally

1. In `core/`, run `./gradlew bootRun` with Java 21. The bootstrap account is configured with `CRED0_BOOTSTRAP_ADMIN_USERNAME` and `CRED0_BOOTSTRAP_ADMIN_PASSWORD`. Local defaults appear in the [application configuration](core/src/main/resources/application.yaml).
2. In `admin-ui/`, run `npm install` and then `npm run dev`.
3. Open `http://localhost:5173`. Vite forwards admin and login requests to the backend on port 8080.

For the optional local Nginx proxy, run `docker compose up` from the repository root while the backend and frontend are running. Open `http://localhost:8088`. The current [Compose file](docker-compose.yml) starts the proxy only.

## Public URL and issuer

Set `CRED0_PUBLIC_URL` to the external HTTPS origin before starting the packaged
backend. For example, from `core/` after `./gradlew bootJar` run

```sh
CRED0_PUBLIC_URL=https://auth.example.com java -jar build/libs/core-0.0.1-SNAPSHOT.jar
```

Include a public port such as `:8443` if needed (1–65535). Omit credentials,
paths, trailing slashes, query strings and fragments. Missing or invalid settings
stop startup. Restart after changes and coordinate issuer changes with clients.

For local development, Gradle `bootRun` and tests default to the `dev` profile.
Only that profile used alone allows HTTP on localhost and supplies
`http://localhost:8080` when the variable is absent. An empty value is invalid.
For an IDE launch select `dev` explicitly or supply an HTTPS URL.

Behind a TLS proxy, use the public origin even if the proxy connects to
`http://core:8080`. The setting supplies Spring Security's issuer exactly as
configured, independently of request headers. It does not configure the listener,
proxy routing or TLS. Discovery and token issuance remain planned.

## Contributor references

- [Registered-client API specification](core/doc/SPEC.md)
- [Engineering process](ENGINEERING_HARNESS.md)
- [Task workflow](worklog/WORKFLOW.md) and [PR worklogs](https://github.com/CredO-iam/cred0-service/pulls?q=is%3Apr+is%3Amerged+base%3Amain)
- [Historical worklog](worklog/worklog.md) (read-only archive)
- [Lessons learned from operator corrections](.agents/skills/lessons-learned/SKILL.md)

## Project status

Ask Codex to `Use $project-coordinator to review CredØ progress` in a checkout
of this repository. The [coordinator](.agents/skills/project-coordinator/SKILL.md)
summarizes merges from the last 24 hours and PRs awaiting review in one or two
sentences. Ask explicitly for a detailed dashboard. A scheduled task can read the same instructions from main through GitHub.
For fresh tests and builds, provide an isolated main checkout with Java 21,
the Gradle wrapper JAR or matching Gradle installation, Node.js and npm.
Connector-only runs use available CI evidence.

## Repository delivery

Five [scheduled roles](worklog/DELIVERY.md) share the [repository queue](worklog/WORKFLOW.md#repository-queue).
Roles coordinate through tasks and PRs without service branches or reservations.
See [role ownership](worklog/DELIVERY.md#role-ownership-and-retries).
The Analyst proposes milestone plans to the Mentor and prepares tasks. The
Advisor answers technical questions. The Developer implements reviewed plans,
including architecture decisions. The Analyst checks [planning handoffs](worklog/WORKFLOW.md#planning-handoff)
for merged plans that never reached the queue.
Authors maintain the [worklog in each PR body](worklog/WORKFLOW.md#pr-worklog).
The Reviewer alone merges after all questions and checks are settled and
includes the PR number in every squash commit.
The Coordinator reports progress each evening. The Mentor approves milestone
plans and resolves irreconcilable conflicts. Personal schedules live outside
the repository.
