# University compliance matrix

| Status | Rows |
|---|---:|
| NO INICIADO | 3 |
| EN CURSO | 26 |
| IMPLEMENTADO | 8 |
| VERIFICADO | 7 |
| **Total** | **44** |

## Baseline and authority

WP-151 / WP-219 · 15 December 2026 · [develop at 2361aba](https://github.com/Web-Programming-uce/Web-Programming-Doc-Work/commit/2361aba652a8a832000f64a09dd8072e82e5a0e4). The last column pins every row to the inspected tree. WP-116 and WP-118 remain historical lab observations. Unit 2 uses the merged team runs for SK-102 through SK-104. Instructor confirmation of the isolated lab is pending.

The academic source for this matrix is the supplied extraction of the reference copy titled `Implementation_Task_WEB_Programming.docx`. An authenticated instructor original is still pending under WP-153. Equivalence to the instructor version, submission format and any exceptions require written confirmation. The reference uses “Condition” for the shared store. The supplied WP-118 Jira context identifies Zustand as intended. The two labels are retained here for traceability.

Academic **RF** identifiers describe cross-cutting university evidence. SkillCheck **FR** identifiers describe product outcomes in the [Master Specification](SkillCheck_Master_Specification.md). RF-01 and RF-02 contribute to FR-01 and FR-08. RF-03 and RF-05 contribute to FR-02, FR-06, FR-07 and FR-08 as applicable. RF-06 and RF-07 contribute to FR-03, FR-04, FR-07 and FR-09. RF-04, RF-08, RF-09 and RF-10 span multiple FRs. Complete coverage must be demonstrated independently for each academic row.

## Evidence and status

| Status | Meaning |
|---|---|
| NO INICIADO | No qualifying implementation found. The row identifies the remaining work and expected evidence. |
| EN CURSO | Qualifying source or partial evidence exists. Part of the requirement or its integration still needs implementation. |
| IMPLEMENTADO | Source covers the stated academic requirement. Full verification evidence is still due. |
| VERIFICADO | The cited executed evidence meets the stated scope of the row, including an isolated demo where the assignment permits one. |

Owners should replace the revision, evidence link and status together when supplying new results, then recount the table. A dependency alone cannot prove a feature. Reproduce the React source check from the repository root.

```sh
git grep -nE 'tanstack/react-query|zustand|react-hook-form|formik' 2361aba -- apps/web/src apps/ui-labs
git grep -nE 'useUIStore|invalidateQueries|zodResolver' 2361aba -- apps/web/src
```

## Minimum functional requirements

| ID | Academic requirement | SkillCheck implementation or plan | Repository path | Related Jira issue | Verifiable evidence and remaining verification | Status | Revision |
|---|---|---|---|---|---|---|---|
| RF-01 | Authentication with login, logout and secure session management | OidcAuthClient and AuthProvider implement sign-in and logout. Verify session expiry with the issuer. | [Core][core], [product scenarios][ac], [web][web], [SK-408](../sprint-4/evidence/SK-408.md) | WP-94, WP-101 | Windows DEV sign-in and logout passed. Verify expiry, authenticated Android and live QA. | EN CURSO | `2361aba` |
| RF-02 | At least two roles with distinct permissions | RoleRoute gates client navigation. Core enforces administrator writes and summary access. | [Core security][security], [product UX][ux] | WP-94, WP-95, WP-98, WP-101, WP-103 | Security test source checks protected requests. Record ADMIN and USER results through the actual client and API. | EN CURSO | `2361aba` |
| RF-03 | Create, query, update and delete at least three related entities | Challenge CRUD is implemented. Attempt creation/read/audio update and preference read/update cover subsets. Confirm three related entities and finish justified lifecycle operations. | [Backend source][backend], [migrations][migration], [OpenAPI][openapi] | WP-94, WP-95, WP-96; remaining mapping TBD | Challenge tests, user/attempt migrations and API source. Verify all four operations for each selected related entity and their constraints. | EN CURSO | `2361aba` |
| RF-04 | Forms with validation, error messages and feedback | ProfilePage, ConsentForm and ChallengeFormDialog implement validated submissions and error feedback. | [UI][ui], [lab report][labreport], [product UX][ux] | WP-95, WP-101, WP-103, WP-115, WP-116 | Lab validation passed on synthetic input. Record valid/invalid submissions and accessible errors against real product contracts. | EN CURSO | `2361aba` |
| RF-05 | Search, filters and pagination | Catalog and HistoryPage consume paged results. Check combined search and filter cases against the API. | [OpenAPI][openapi], [Core][core], [web][web] | WP-95, WP-96, WP-99, WP-102 | Controller and service source expose filters and pages. Record combined filters, empty results and page boundaries in product UI. | EN CURSO | `2361aba` |
| RF-06 | Dashboard with summary indicators | DashboardPage queries summary data. Verify both roles against populated records. | [Core][core], [product UX][ux] | WP-98, WP-103 | Dashboard controller/service tests are present. Verify summaries with a populated store and authentic roles in the product. | EN CURSO | `2361aba` |
| RF-07 | API consumption and event notifications or updates | useAttemptStatus combines REST and the attempt socket. Verify the ingress and fallback across replicas. | [web][web], [Core][core], [gateway config][gateway] | WP-98, WP-99, WP-102 | Verify authenticated push and fallback on a running stack. | EN CURSO | `2361aba` |
| RF-08 | Functional mobile, tablet and desktop responsiveness | Web/packaged shell and responsive lab are present. Validate integrated product workflows at all target widths and in packaged clients. | [web][web], [mobile][mobile], [desktop][desktop], [lab report][labreport], [SK-408](../sprint-4/evidence/SK-408.md) | WP-89, WP-90, WP-99, WP-116 | Lab records 360/768/1280 px across routes/themes. Capture responsive product flows on browsers and real WebViews. | EN CURSO | `2361aba` |
| RF-09 | Actual database persistence | PostgreSQL/Flyway with Core repositories and transactions for challenges, preferences, attempts, scores and processed events. | [migrations][migration], [Compose][compose], [Core][core] | WP-92, WP-94–WP-98 | Migrations and repository code support actual storage. Record write/read after restart with non-seeded Sprint 3 records on a live database. | IMPLEMENTADO | `2361aba` |
| RF-10 | UI, network and service error management | ErrorBoundary and recording retries handle application and submission failures. Verify network recovery. | [web][web], [Core][core], [product scenarios][ac] | WP-96, WP-99–WP-103, WP-117 | Catalog tests simulate network and invalid data. Exercise timed-out, offline and sanitized service-failure cases end to end. | EN CURSO | `2361aba` |

## Unit 1 — React ecosystem

| ID | Academic requirement | SkillCheck implementation or plan | Repository path | Related Jira issue | Verifiable evidence and remaining verification | Status | Revision |
|---|---|---|---|---|---|---|---|
| U1-QUERY | TanStack Query with two queries, one mutation, loading/error states and cache invalidation | Catalog and admin queries coexist with mutations and cache invalidation. | [queries.tsx](../../apps/web/src/features/challenges/queries.tsx), [useAdminChallenges.ts](../../apps/web/src/features/admin/useAdminChallenges.ts) | WP-99, WP-103 | Exercise loading, error and refetch after mutation. | IMPLEMENTADO | `2361aba` |
| U1-TAILWIND | Substantial Tailwind utility usage and responsive styles | Product layout, catalog, administration, results and dashboard use responsive utility classes. | [SK-301](../sprint-4/evidence/SK-301.md), [native follow-up](../sprint-4/evidence/SK-408.md) | WP-155, WP-156 | Browser and Windows layouts checked. Physical Android public shell verified. Authenticated Android remains blocked. | IMPLEMENTADO | `2361aba` |
| U1-ZUSTAND | Zustand global store shared across components | Layout changes language and Catalog subscribes to the same UI store. Confirm the reference term “Condition”. | [uiStore.ts](../../apps/web/src/stores/uiStore.ts), [Layout.tsx](../../apps/web/src/shared/components/Layout.tsx), [Catalog.tsx](../../apps/web/src/features/challenges/Catalog.tsx) | WP-99 | Reproduce ES/EN changes and verify consumer updates in Catalog.test.tsx. | IMPLEMENTADO | `2361aba` |
| U1-RHF | Two validated React Hook Form forms | Preferences and consent each use useForm with a Zod resolver. | [ProfilePage.tsx](../../apps/web/src/features/auth/ProfilePage.tsx), [ConsentForm.tsx](../../apps/web/src/features/recording/components/ConsentForm.tsx) | WP-100, WP-101 | Check invalid and valid submissions and error focus in both forms. | IMPLEMENTADO | `2361aba` |
| U1-FORMIK | Additional Formik form and practical comparison with React Hook Form | Challenge administration uses Formik fields. The RHF forms register controls and delegate validation to Zod. | [ChallengeFormDialog.tsx](../../apps/web/src/features/admin/ChallengeFormDialog.tsx) | WP-103 | Record a like-for-like comparison of validation, errors and reset behavior. | EN CURSO | `2361aba` |
| U1-CHAKRA | Chakra UI integrated or isolated component demonstration | Chakra UI v3 comparative route with real controls, dialog and scoped themes. | [lab][lab], [lab report][labreport] | WP-116 | WP-116 measured the built chunks. WP-118 reproduced the browser flow in both themes and eight axe scans for this route. Isolated academic evidence. | VERIFICADO | `2361aba` |
| U1-MUI | Material UI demonstration and customization module | Material UI comparative route with theme overrides, color schemes, real controls and dialog. | [lab][lab], [lab report][labreport] | WP-116 | WP-116 measured the built chunks. WP-118 reproduced the browser flow in both themes and eight axe scans for this route. Isolated academic evidence. | VERIFICADO | `2361aba` |

## Unit 2 — Rendering and architecture

| ID | Academic requirement | SkillCheck implementation or plan | Repository path | Related Jira issue | Verifiable evidence and remaining verification | Status | Revision |
|---|---|---|---|---|---|---|---|
| U2-SSR | Next.js server-generated HTML from request-time data | Server HTML varies by request User-Agent. | [Route](../../apps/rendering-lab/src/app/ssr/headers/page.ssr.tsx), [SK-102](../sprint-4/evidence/SK-102.md) | WP-125, WP-132 | Compare both header responses in server mode. The export uses a fallback. | VERIFICADO | `2361aba` |
| U2-SSG | Next.js page generated statically at build time | Challenge pages are generated from build-time data. | [Route](../../apps/rendering-lab/src/app/ssg/[slug]/page.tsx), [SK-102](../sprint-4/evidence/SK-102.md) | WP-132 | Three generated routes returned 200 with the demo API stopped. | VERIFICADO | `2361aba` |
| U2-ISR | Next.js revalidation with verifiable content updates | Server pages refresh on a timer and on demand. | [Route](../../apps/rendering-lab/src/app/isr/[id]/page.ssr.tsx), [SK-103](../sprint-4/evidence/SK-103.md) | WP-133 | The recorded mutation appeared without rebuilding after revalidation. | VERIFICADO | `2361aba` |
| U2-CSR | Next.js interactive screen with browser-side queries | Client fetch populates a shell with no challenge data in the HTML. | [Route](../../apps/rendering-lab/src/app/csr/page.tsx), [SK-103](../sprint-4/evidence/SK-103.md) | WP-133 | Browser evidence captures loading, failure and populated states. | VERIFICADO | `2361aba` |
| U2-JAMSTACK | Next.js static presentation, APIs and decoupled distribution | A static export on port 3101 consumes a separate demo API. | [Route](../../apps/rendering-lab/src/app/jamstack/page.tsx), [SK-104](../sprint-4/evidence/SK-104.md) | WP-134 | The built snapshot remained available when the live service stopped. | VERIFICADO | `2361aba` |

## Unit 3 — Communication

| ID | Academic requirement | SkillCheck implementation or plan | Repository path | Related Jira issue | Verifiable evidence and remaining verification | Status | Revision |
|---|---|---|---|---|---|---|---|
| U3-REST | Functional REST endpoints | Product Core REST covers catalog, profile, attempt creation/upload/history and dashboards. | [Backend source][backend], [OpenAPI][openapi], [CI][ci] | WP-94, WP-95, WP-96, WP-98 | Controllers and test source exist. Capture real Sprint 3 requests/responses through the target ingress with a running database. | IMPLEMENTADO | `2361aba` |
| U3-WS | Real-time notification or status update via WebSocket | Gateway and Nginx forward attempt updates. The client supports REST polling when live updates are unavailable. | [Core][core], [gateway config][gateway], [Nginx][nginx] | WP-98, WP-102 | Handler/publisher tests are present. Prove authenticated delivery across replicas and REST polling fallback. | EN CURSO | `2361aba` |
| U3-WEBHOOK | HTTP event receiver with validation and verifiable action | Core verifies the test billing event signature, deduplicates IDs and updates the entitlement. | [Billing source][billing], [migrations][migration] | WP-98 | Webhook tests are available. Replay a signed synthetic event against a running service and verify the persisted entitlement and replay behavior. | IMPLEMENTADO | `2361aba` |
| U3-GRAPHQL | Minimal schema with a query and a mutation | Plan an independently runnable Week 4 demonstration. | [Master §4.3][master] | WP-139 | No module at baseline. Execute both operations and preserve schema plus reproducible output. | NO INICIADO | `2361aba` |
| U3-GRPC | Independent service-to-service demo with Protocol Buffers | Plan an independently runnable Week 4 server/client demonstration. | [Master §4.3][master] | WP-140 | No module at baseline. Run separate services, generate stubs from the checked-in proto and record a round trip. | NO INICIADO | `2361aba` |
| U3-SOAP | Implement or consume a SOAP operation and explain WSDL | Plan an independently runnable Week 4 demonstration including the WSDL and operation. | [Master §4.3][master] | WP-141 | No module at baseline. Show the WSDL contract, a working XML exchange and fault handling. | NO INICIADO | `2361aba` |

## Unit 4 — OWASP security

Control references use OWASP Top 10 **2025** category codes. For the detailed control rationale and test plan, use the Sprint 1 guide. Verification entries below distinguish available tests, actual execution and pending evidence. [Published OWASP Top 10:2025](https://top10.owasp.org/2025/) · [Sprint 1 security guide][owaspguide]

| ID | Academic requirement | SkillCheck implementation or plan | Repository path | Related Jira issue | Verifiable evidence and remaining verification | Status | Revision |
|---|---|---|---|---|---|---|---|
| MON-01 | Server-side input validation · A05, A06 | Core validates challenge requests, preferences, attempt metadata and upload limits. Extend scenario coverage at ingress and validate media semantics as needed. | [Core][core], [security guide][owaspguide] | WP-94, WP-95, WP-96 | Validation tests are present. Execute negative boundary and media validation cases against the real stack. | EN CURSO | `2361aba` |
| MON-02 | Secure credentials and session management · A04, A07 | OIDC client and JWT resource server are integrated. Verify renewal and logout with the configured issuer. | [Core security][security], [product scenarios][ac] | WP-94, WP-101 | JWT configuration and security tests are inspectable. Validate live OIDC/PKCE, session expiry and memory-only tokens. | EN CURSO | `2361aba` |
| MON-03 | Effective rejection of unauthorized actions · A01 | Owned records, role checks and English practice entitlement checks exist. Verify through ingress. | [Core security][security], [Core][core] | WP-94–WP-96, WP-98, WP-101, WP-103 | Test source covers selected auth/ownership failures. Record learner-to-admin, cross-account and Free-to-Premium rejections. | EN CURSO | `2361aba` |
| MON-04 | Parameterized queries or equivalent injection protection · A05 | Spring Data predicates and bound JDBC parameters are present in assessed Sprint 3 repositories. | [Backend source][backend], [security guide][owaspguide] | WP-95, WP-96, WP-98 | Inspect repository query binding, then run negative search/filter/request cases using synthetic data across the live API. | IMPLEMENTADO | `2361aba` |
| MON-05 | Secrets outside source and private data protection · A02, A04 | Environment templates, JWT auth and private local audio storage exist. Verify deployment secrets, provider retention and privacy controls. | [Core][core], [infra][infra], [security guide][owaspguide] | WP-94, WP-96, WP-98; deployment evidence TBD | Configuration contracts and ownership checks are present. Record redacted secrets review, object isolation and expiry/deletion evidence. | EN CURSO | `2361aba` |
| MON-06 | Controlled errors without internal detail leakage · A09, A10 | Core error envelope and generic storage failure messaging coexist with frontend catalog errors. Extend failure evidence across gateway and providers. | [Core][core], [web][web], [security guide][owaspguide] | WP-95, WP-96, WP-99 | Review exception handler and tests. Check client errors and operational logs for token, object-key and stack-trace leakage. | EN CURSO | `2361aba` |
| MON-07 | Justified CORS, cookies and CSRF · A01, A02, A07 | Gateway allowlist and stateless bearer security configuration exist. Verify deployed OIDC cookies and WebSocket origin policy. | [gateway][gateway], [Core security][security], [security guide][owaspguide] | WP-91, WP-94, WP-98, WP-101 | Config/test source is inspectable. Capture allowed/denied origins, credential policy and session/CSRF rationale through ingress. | EN CURSO | `2361aba` |
| MON-08 | Documented review of known vulnerabilities · A03, A08, A09 | WP-113 records dependency findings and remediation. Confirm image scans and the current hosted run. | [Review](../security/dependency-review.md) | WP-113, WP-145 | Check active dispositions and dates against the latest scans. | EN CURSO | `2361aba` |

## Unit 5 — UI/UX trends

| ID | Academic requirement | SkillCheck implementation or plan | Repository path | Related Jira issue | Verifiable evidence and remaining verification | Status | Revision |
|---|---|---|---|---|---|---|---|
| U5-RESPONSIVE | Responsive and adaptive design | Product and lab layouts exist. Verify packaged clients and intermediate widths. | [lab report][labreport], [web][web], [product UX][ux], [SK-408](../sprint-4/evidence/SK-408.md) | WP-99–WP-103, WP-116, WP-117 | WP-116 reports 18 lab viewport/theme combinations with no overflow. Record product flows at 360/768/1280 px and on native WebViews. | EN CURSO | `2361aba` |
| U5-MOBILE-FIRST | Mobile-first layout and interactions | Lab uses responsive CSS and common controls. Apply and validate small-screen-first behavior on product routes. | [lab][lab], [product UX][ux] | WP-99–WP-103, WP-116, WP-117 | Lab 360 px evidence is scoped. Verify small-screen hierarchy, control reachability and enlargement in the product. | EN CURSO | `2361aba` |
| U5-MINIMALISM | Functional and minimal design | Lab foregrounds task completion. Product specs define visual priority and error states. | [lab][lab], [product UX][ux] | WP-99–WP-103, WP-116, WP-117 | Lab task flow was exercised. Review implemented product layouts and capture usability evidence with representative tasks. | EN CURSO | `2361aba` |
| U5-DARK | Persistent Dark Mode | Product theme preferences persist. Verify cold launch and system theme changes. | [UI][ui], [lab report][labreport], [web][web], [SK-408](../sprint-4/evidence/SK-408.md) | WP-114, WP-116, WP-99 | Shared tests cover storage and system changes and lab uses the provider. Verify reload persistence and startup theme on product clients. | EN CURSO | `2361aba` |
| U5-MICRO | Microinteractions for status and feedback | RecordingPanel has live status, progress and dialogs. Confirm announcement timing and focus. | [UI][ui], [lab report][labreport] | WP-115, WP-116, WP-99–WP-103 | WP-116 recorded keyboard dismissal and reduced-motion spinner behavior. Validate product focus, progress announcements and reduced motion. | EN CURSO | `2361aba` |
| U5-A11Y | Accessibility and inclusion | Product axe specs and shared control tests exist. Manual reader sessions remain open under WP-152. | [UI][ui], [lab report][labreport], [product UX][ux], [SK-408](../sprint-4/evidence/SK-408.md) | WP-114–WP-117, WP-99–WP-103 | Lab reports 24 axe scans and 118 token pairs. Verify product keyboard use and NVDA, JAWS, VoiceOver, Android Capacitor and Windows WebView2/Tauri behavior. | EN CURSO | `2361aba` |
| U5-DESIGN-SYSTEM | Design System | Private workspace library provides semantic tokens, local Poppins, theme control and 13 components plus ToastRegion. Reference gallery uses the public API. | [UI][ui], [lab report][labreport], [web][web] | WP-114, WP-115, WP-116, WP-99 | Lab and package evidence cover the system itself. Capture adoption and consistency in actual product routes. | EN CURSO | `2361aba` |
| U5-AI | AI-assisted interfaces with documented limitations | ResultsPage discloses synthetic evaluation. Provider-backed clarity and speech processing remain pending. | [Core][core], [shared][shared], [product scenarios][ac] | WP-97, WP-102, WP-117; real provider ticket TBD | Fake adapter, rule logic and tests exist. Validate consented ES/EN processing with a real provider and demonstrate uncertainty/failure handling in the product. | EN CURSO | `2361aba` |

## Scope boundary and follow-up

PWA is explicitly excluded from the reference assignment. Product architecture and Week 4 academic demonstrations have separate evidence requirements. WP-118 makes the six communication mechanisms and the five rendering topics traceable without assigning unverified delivery owners. The current group record and instructor exception are in Master §10.2. [Master Specification][master]

[ac]: ../product/acceptance-criteria-sprint-3.md
[backend]: ../../apps/api/core/src/main/java/ec/edu/uce/skillcheck/core
[billing]: ../../apps/api/core/src/main/java/ec/edu/uce/skillcheck/core/billing
[ci]: ../../.github/workflows/ci.yml
[compose]: ../../infra/compose.yaml
[core]: ../../apps/api/core/README.md
[desktop]: ../../apps/desktop
[gateway]: ../../apps/api/gateway/src/main/resources/application.yml
[infra]: ../../infra/README.md
[lab]: ../../apps/ui-labs
[labreport]: ../frontend/ui-kits-comparison.md
[master]: SkillCheck_Master_Specification.md
[migration]: ../../apps/api/core/src/main/resources/db/migration
[mobile]: ../../apps/mobile
[nginx]: ../../infra/nginx
[openapi]: ../api/openapi.json
[owaspguide]: ../sprint-1/WP-31_Security_and_OWASP_Implementation_Guide.md
[security]: ../../apps/api/core/src/main/java/ec/edu/uce/skillcheck/core/security
[shared]: ../../packages/shared/README.md
[tailwind]: ../../packages/ui/tailwind-theme.css
[ui]: ../../packages/ui/README.md
[ux]: ../product/ux-specs-sprint-3.md
[web]: ../../apps/web
