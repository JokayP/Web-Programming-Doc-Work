# Dependency review register

Attach the OSV and pnpm JSON reports, Trivy job and CycloneDX artifact to the issue. For an accepted risk, record rationale, accountable owner, approval, expiry and the follow-up issue. Acceptance records do not suppress CI findings.

| Date | Package and version | CVE or advisory | Decision and rationale | Owner | Evidence / expiry |
| --- | --- | --- | --- | --- | --- |

## Local review on 8 December 2026

Application baseline b9e4fd0. pnpm audit reported one critical, 23 high and one moderate advisory. OSV blocked the HIGH gate. The resolved Maven inventory and pnpm lockfile both contributed findings. Gitleaks detected no secrets across the 19 baseline commits. Both CycloneDX inventories were generated. Image scans and hosted CI evidence remain pending.

| Date | Package and version | Advisory | Decision | Triage owner |
| --- | --- | --- | --- | --- |
| 2026-12-08 | cross-spawn 7.0.6 (development dependency) | GHSA-ghv9-86vm-4v8m, reported CVSS 9.2 | Open. Review dependency paths and remediation with the module owner. | Scrum Master coordinates triage |

No risk acceptance recorded.

### Module handoff

Local Trivy 0.77.0 scans of the CycloneDX inventories reported the following HIGH and CRITICAL findings. Counts are scanner records per inventory and can overlap across tools.

| Inventory | High | Critical | Follow-up |
| --- | ---: | ---: | --- |
| pnpm | 23 | 1 | Jordan: review the web lint toolchain (`eslint → cross-spawn@7.0.6`, two high and one critical). Jostin: review the mobile development CLI (`@capacitor/cli → tar@7.5.24`, 21 high). Test the owning module after updating its dependencies or lockfile. |
| Maven reactor | 13 | 11 | José (core) and Jostin (gateway): review the resolved dependency trees together, including shared Spring dependencies, before changing the parent BOM. Rerun Maven verify and regenerate the inventory. |

Denis: rerun OSV, pnpm audit and the inventory scans against the updated commit. Preserve the full reports and rerun the three final-image scans when a Linux container engine is available. The Windows host reported firmware virtualization disabled. The inventory scans do not cover OS packages or image layers.

Local reproduction after generating the inventories:

```sh
trivy sbom --scanners vuln --severity HIGH,CRITICAL --format json --output trivy-pnpm.json pnpm.cdx.json
trivy sbom --scanners vuln --severity HIGH,CRITICAL --format json --output trivy-maven.json maven.cdx.json
```

### Integrated baseline, 9 December 2026

Rechecked develop `2a116bb` with the WP-113 workflow policy. pnpm audit returned 1 moderate, 23 high and 1 critical. OSV scanned the application lockfile, Maven manifests and resolved Maven inventory; the HIGH threshold exited 1. Trivy with the locally cached advisory database reported 23 high and 1 critical on the pnpm SBOM, and 13 high and 11 critical on the Maven SBOM. These inventory records may overlap. Existing web, mobile, core and gateway triage assignments remain open. No risk was accepted. Gitleaks reported zero matches in the 51 commits it scanned on the integration checkout. Final-image Trivy scans and a hosted CI run remain pending.
