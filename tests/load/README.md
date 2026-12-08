# Gateway load tests

Start the demo with `node scripts/demo.mjs start`. From the repo root create `tests/load/results/`, then run:

```bash
k6 run --summary-export tests/load/results/catalog-read.json tests/load/catalog-read.js
k6 run --summary-export tests/load/results/instance-balance.json tests/load/instance-balance.js
k6 run --summary-export tests/load/results/search.json tests/load/search.js
k6 run --summary-export tests/load/results/attempts-flow.json tests/load/attempts-flow.js
```

BASE_URL defaults to http://127.0.0.1:8081 (origin only). Search aborts with SKIPPED if the endpoint returns 404. Balance samples exactly 200 responses and expects at least 30% from each replica. Attempts require a synthetic USER in TOKEN and support ATTEMPT_P95_MS (default 30000). DEV only. The manual GitHub workflow uses its local stack and the LOAD_TEST_TOKEN secret for attempts. Record the result, exit status, JSON and environment together, including skipped or failed runs. Stop the demo with `node scripts/demo.mjs stop`.
