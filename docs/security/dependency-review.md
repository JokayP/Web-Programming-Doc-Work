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
