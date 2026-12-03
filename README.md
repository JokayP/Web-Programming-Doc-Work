# SkillCheck — Improvement and Discovery of Soft Skills

> **Status (02 December 2026):** Documentation, monorepo workspace and a verified Tauri desktop shell exist. The shared React frontend, Android client, Java backend, gateway and load balancer are still pending. No deployed environment or production readiness is claimed.

SkillCheck helps university students and job seekers practice spoken communication through 60–90-second challenges, transparent 30/40/30 assessment, progress history and AI-assisted recommendations. The product targets web, mobile and desktop from one coordinated codebase.

## Project links

- **Official repository:** https://github.com/Web-Programming-uce/Web-Programming-Doc-Work
- **Master Specification (Confluence):** https://uce-group-webprogramming.atlassian.net/wiki/spaces/WPS/pages/295265
- **Sprint 2 specification:** https://uce-group-webprogramming.atlassian.net/wiki/spaces/WPS/pages/1015828
- **Jira project:** https://uce-group-webprogramming.atlassian.net/jira/software/projects/WP

## Mandatory technical boundaries

The [versioned Master Specification](docs/requirements/SkillCheck_Master_Specification.md) governs the system. R01–R26 are mandatory; OPT-01 is optional. The required stack includes Java 21/Spring Boot, React + TypeScript, a monorepo, microfrontends, web/mobile/desktop clients, four datastore categories, Docker/Docker Hub, GitHub Actions tests and OWASP controls. Some architecture selections remain proposed baselines.

R23 uses the team-supplied expansions **SDD = Spec-Driven Development** and **ODD = Organic Driven Development**; instructor acceptance remains pending.

## Branch workflow

```text
issue branch (feat|fix|docs|test|chore)/WP-XX-topic
        -> develop  (daily integration, peer review + CI)
        -> qa       (reviewed promotion, functional/integration evidence)
        -> main     (release after QA acceptance + explicit instructor approval)
```

- Individual PRs target `develop` only; promotion PRs target `qa`, then `main`.
- Never push directly to `develop`, `qa` or `main`; never force-push or delete them.
- `main` remains the default branch unless the repository administrator explicitly changes it.
- Full policy: [`docs/workflow/GIT_WORKFLOW.md`](docs/workflow/GIT_WORKFLOW.md) and [`ADR-0001`](docs/decisions/ADR-0001-proposed-architecture-and-workflow.md).

## Repository structure

| Folder | Scope | Current state |
| --- | --- | --- |
| [`apps/api/`](apps/api/) | Java 21 / Spring Boot core and gateway | Documentation-only placeholder; backend/gateway pending |
| [`apps/web/`](apps/web/) | React + TypeScript web shell and microfrontends | Placeholder; pending owner implementation |
| [`apps/site/`](apps/site/) | Astro public site | Placeholder |
| [`apps/mobile/`](apps/mobile/) | Capacitor packaging | Placeholder |
| [`apps/desktop/`](apps/desktop/) | Tauri 2 Windows desktop shell | Merged to `develop` (PR #3, 02 Dec 2026); shared React UI integration pending |
| [`packages/`](packages/) | Shared UI and API contracts | Placeholder |
| [`infra/`](infra/) | Docker Compose, cloud and infrastructure | Placeholder; Compose pending |
| [`tests/`](tests/) | Test strategy, smoke and integration suites | Gateway smoke script available; application suites pending |
| [`docs/workflow/`](docs/workflow/) | Workflow, QA runbook, evidence and bootstrap | Available |
| [`docs/requirements/`](docs/requirements/) | Master Specification snapshot | Available |
| [`docs/sprint-1/`](docs/sprint-1/) | Sprint 1 architecture, stack, AI and security documents | Available |

## Monorepo workspace

Required tooling: Node.js 24.x, pnpm 12.25.1 (declared in `package.json` and `.nvmrc`), Java 21, Maven 3.9+, Rust/Cargo MSVC for the desktop shell, and Docker for integration.

```powershell
pnpm install      # resolve workspace packages and refresh pnpm-lock.yaml
pnpm check        # repository baseline + available workspace checks
pnpm build        # run "build" in every package that defines it
pnpm test         # run "test" in every package that defines it
```

The pnpm workspace covers `apps/web`, `apps/site`, `apps/mobile`, `apps/desktop`, `packages/*` and `tests` when those folders contain a `package.json`. Java modules under `apps/api` are built with Maven.

## CI

- **Repository checks** run on PRs and pushes to `develop`, `qa` and `main`.
- **CI** (`.github/workflows/ci.yml`) has independent, conditional jobs for React/TypeScript, Java 21/Maven, Tauri on Windows and Docker Compose smoke on Linux.
- Jobs for missing modules report **pending** in the summary; they are not application test passes.
- Windows-specific builds run only on `windows-latest`.

## QA and evidence

- Reproducible commands: [`docs/workflow/QA_RUNBOOK.md`](docs/workflow/QA_RUNBOOK.md)
- Evidence template: [`docs/workflow/QA_EVIDENCE_TEMPLATE.md`](docs/workflow/QA_EVIDENCE_TEMPLATE.md)
- Gateway smoke: `python3 tests/smoke/smoke_gateway.py --base-url http://127.0.0.1:8081`

## How to contribute

1. Read [`CONTRIBUTING.md`](CONTRIBUTING.md), the Master Specification and the Jira issue.
2. Create an issue branch from current `origin/develop` and change only your assigned scope.
3. Open a PR targeting `develop` with commands, actual results, evidence and limitations.
4. Obtain peer review, pass applicable CI, merge to `develop` and update Jira.
5. Promote only through reviewed `develop` → `qa` → `main` PRs; `main` requires instructor approval.

## Security

Do not commit secrets, user recordings, transcripts, private documents, access tokens or real payment credentials. Stripe remains in test mode only. Do not claim unrun tests, unavailable environments or production high availability.

**License:** not selected; public visibility is not equivalent to an open-source license.

## Sprint 2 integration

Follow the [QA runbook](docs/workflow/QA_RUNBOOK.md) and [WP-90 evidence](docs/sprint-2/integration-evidence.md) for module availability, Docker Hub publication, AWS Academy EC2 QA and the release gates. Develop is DEV, qa is QA, and main is the instructor-approved PROD release branch.
