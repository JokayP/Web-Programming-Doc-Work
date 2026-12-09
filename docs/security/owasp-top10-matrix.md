# Sprint 3 security control matrix

The instructor's implementation assignment identifies these controls as SEG-01 through SEG-08. The sprint brief refers to the same eight positions as MON-01 through MON-08. Both identifiers appear below. Implementation evidence is scoped to the named behavior. Based on the [WP-31 security guide](../sprint-1/WP-31_Security_and_OWASP_Implementation_Guide.md) and the [official OWASP Top 10:2025](https://owasp.org/Top10/2025/).

| Instructor control / sprint ID | OWASP Top 10 risk (2025) | Planned implementation or existing class | Verifiable test or specification | State |
| --- | --- | --- | --- | --- |
| SEG-01 / MON-01 · Validate input on the server | A05 Injection | Challenge request constraints and WP-96 upload validation | Reject a missing challenge ID and unsupported audio type before persistence. | PLANIFICADO |
| SEG-02 / MON-02 · Authenticate requests | A07 Authentication Failures | WP-94 core resource server and WP-104 Keycloak realm | Expired and wrong-audience test credentials receive 401. | PLANIFICADO |
| SEG-03 / MON-03 · Enforce authorization | A01 Broken Access Control | WP-96 owner-scoped attempts and WP-94 role mapping | A second synthetic USER cannot read the first user's attempt. USER cannot administer challenges. | PLANIFICADO |
| SEG-04 / MON-04 · Prevent injection | A05 Injection | Core challenge search repository parameter binding | Exercise parameterized search with punctuation and verify literal filtering. | PLANIFICADO |
| SEG-05 / MON-05 · Protect private data and secrets | A04 Cryptographic Failures | WP-96 private audio storage and WP-98 externalized webhook signing key | Verify private storage permissions and that an invalid signature cannot change entitlement. | PLANIFICADO |
| SEG-06 / MON-06 · Handle errors without internal details | A10 Mishandling of Exceptional Conditions | Core GlobalExceptionHandler | ChallengeControllerTest.databaseFailureReturnsControlledJsonErrorWithoutStackTrace | VERIFICADO (local Java tests) |
| SEG-07 / MON-07 · Secure browser/API interactions | A02 Security Misconfiguration | GatewayCorsConfiguration handles exact origins. WP-105 adds browser security headers. | GatewayRoutingTest.rejectsUnlistedOrigin and permitsConfiguredCapacitorPreflightWithoutCredentials. Cookie/CSRF decisions and headers require separate evidence. | VERIFICADO (exact CORS only) |
| SEG-08 / MON-08 · Review vulnerable dependencies | A03 Software Supply Chain Failures | WP-113 dependency scans and decision log | Attach OSV and pnpm reports for the reviewed commit and record triage. | PLANIFICADO |

Related issues: [WP-94](https://uce-group-webprogramming.atlassian.net/browse/WP-94), [WP-96](https://uce-group-webprogramming.atlassian.net/browse/WP-96), [WP-98](https://uce-group-webprogramming.atlassian.net/browse/WP-98), [WP-104](https://uce-group-webprogramming.atlassian.net/browse/WP-104), [WP-105](https://uce-group-webprogramming.atlassian.net/browse/WP-105). Record the commit, test results and environment before changing a control to VERIFICADO.

## How to run the scans locally

Use Bash from the repository root with Docker, jq, Python 3, Java 21, Maven, Node 24 and the repository's pnpm version. SECURITY_FAIL_ON accepts HIGH (default, CVSS ≥7) or CRITICAL (≥9). Unscored OSV findings need manual review. Secret matches always fail. The SBOM job checks inventory completeness. pnpm audit supplies a separate report.

### Git history

```bash
docker run --rm -e GIT_CONFIG_COUNT=1 -e GIT_CONFIG_KEY_0=safe.directory -e GIT_CONFIG_VALUE_0=/repo \
  -v "$PWD:/repo:ro" -w /repo zricethezav/gitleaks:v8.30.1 git --redact --no-banner .
```

### OSV dependency gate

```bash
mkdir -p security-results
mvn -B -f apps/api/pom.xml org.cyclonedx:cyclonedx-maven-plugin:2.9.1:makeAggregateBom -DoutputFormat=json
cp apps/api/target/bom.json security-results/maven.cdx.json
# Extract the application document for scanners that read only the first pnpm YAML document.
awk '/^---[[:space:]]*$/ { doc++; next } doc >= 2 {print}' pnpm-lock.yaml > security-results/pnpm-lock.yaml
if ! test -s security-results/pnpm-lock.yaml; then cp pnpm-lock.yaml security-results/pnpm-lock.yaml; fi
status=0
docker run --rm -v "$PWD:/repo:ro" -w /repo ghcr.io/google/osv-scanner:v2.7.1 \
  scan source --format json -L security-results/pnpm-lock.yaml -L apps/api/pom.xml \
  -L apps/api/core/pom.xml -L apps/api/gateway/pom.xml -L security-results/maven.cdx.json > security-results/osv.json || status=$?
case "$status" in 0|1) ;; *) exit "$status";; esac
python3 docs/security/check-osv.py security-results/osv.json "$status"
```

### pnpm audit report

```bash
mkdir -p security-results
status=0
pnpm audit --audit-level=high --json > security-results/pnpm-audit.json || status=$?
jq -e 'type == "object" and (has("error") | not) and (has("metadata") or has("advisories"))' security-results/pnpm-audit.json >/dev/null
test "$status" -le 1
```

### Trivy container gate

```bash
export IMAGE=core  # Repeat for gateway and web
export RUNNER_TEMP="$(mktemp -d)"
case "${SECURITY_FAIL_ON:-HIGH}" in
  HIGH) levels=HIGH,CRITICAL ;;
  CRITICAL) levels=CRITICAL ;;
  *) echo "SECURITY_FAIL_ON must be HIGH or CRITICAL" >&2; exit 2 ;;
esac
case "$IMAGE" in
  core|gateway) docker build -f "apps/api/$IMAGE/Dockerfile" -t "skillcheck-$IMAGE:ci" apps/api ;;
  web) docker build -f apps/web/Dockerfile -t skillcheck-web:ci . ;;
  *) exit 2 ;;
esac
docker save "skillcheck-$IMAGE:ci" -o "$RUNNER_TEMP/$IMAGE.tar"
docker run --rm -v "$RUNNER_TEMP/$IMAGE.tar:/image.tar:ro" aquasec/trivy:0.77.0 \
  image --input /image.tar --scanners vuln --severity "$levels" --exit-code 1
```

### CycloneDX inventories

```bash
mkdir -p security-results
mvn -B -f apps/api/pom.xml org.cyclonedx:cyclonedx-maven-plugin:2.9.1:makeAggregateBom -DoutputFormat=json
cp apps/api/target/bom.json security-results/maven.cdx.json
docker run --rm -v "$PWD:/repo:ro" anchore/syft:v1.57.2 scan file:/repo/pnpm-lock.yaml \
  -o cyclonedx-json > security-results/pnpm.cdx.json
jq -e 'any(.components[]; .name == "react")' security-results/pnpm.cdx.json >/dev/null
jq -e 'any(.components[]; .name == "spring-core")' security-results/maven.cdx.json >/dev/null
```

Record findings in the [dependency review register](dependency-review.md).

Local evidence, 8 December 2026, application baseline b9e4fd0. Maven verify passed 12 core and 4 gateway tests, including the named error and origin cases. No QA or production run is recorded.
