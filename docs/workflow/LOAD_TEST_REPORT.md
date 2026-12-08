# WP-111 local load test — 8 December 2026

Application baseline `b9e4fd0`. Environment: Windows, two native Spring Boot core processes, one Spring gateway, Nginx 1.28.0 and PostgreSQL 16.16. Used existing local application JARs from the Sprint 2 checkout. Nginx used the repository upstream configuration with loopback addresses in place of Compose DNS. Docker Desktop could not start its Linux engine. These measurements describe the local stack.

k6 1.3.0. Set `BASE_URL=http://127.0.0.1:18094`. From the repo root, for each scenario run `k6 run --quiet --summary-export tests/load/results/<scenario>.json tests/load/<scenario>.js`.

| Scenario | Criterion | Observed | Outcome |
| --- | --- | --- | --- |
| catalog-read | HTTP failures <1%; p95 <500 ms; each response contains three valid ES challenges | 456 requests, 0 HTTP failures, p95 4.56 ms, 456 successful checks | Passed, exit 0 |
| instance-balance | Exactly 200 calls, at least 30% per core | 100 core-a, 100 core-b, zero failures | Passed, exit 0 |
| search | Search p95 <800 ms | Initial probe returned HTTP 404. No timed search workload | Skipped |
| attempts-flow | Successful evaluation with synthetic USER; default p95 <30 s | Script inspected. Authenticated endpoint unavailable on this baseline | Pending |

[Catalog JSON](../../tests/load/results/catalog-read.json) · [Replica JSON](../../tests/load/results/instance-balance.json) · [Search probe JSON](../../tests/load/results/search.json). The JSON files are local artifacts. GitHub Actions publishes a separate artifact for each dispatched run.
