# SkillCheck infrastructure

Dennis retains WP-91 ownership. Darwin Toapanta implemented this emergency recovery for the Scrum team.

## DEV and CI

Use Docker Engine and Compose 2.24.4 or newer. The default project is `skillcheck-dev`, with loopback ports 8081 for the gateway and 8080 for web. Database, core and balancer ports stay internal.

```sh
docker compose -f infra/compose.yaml config --quiet
docker compose -f infra/compose.yaml build core-a gateway
docker compose -f infra/compose.yaml up -d --no-build gateway
python3 tests/smoke/smoke_gateway.py --base-url http://127.0.0.1:8081 --attempts 10 --wait 120 --expected-catalog-size 3
docker compose -f infra/compose.yaml ps
```

Targeting `gateway` starts PostgreSQL, two replicas and the balancer. When WP-93 lands, run `docker compose -f infra/compose.yaml up -d --build` for web, then repeat the smoke against `http://127.0.0.1:8080`. The service expects the root-context `apps/web/Dockerfile` to serve `apps/web/dist` from `/usr/share/nginx/html` on port 80 in Nginx. The mounted config proxies `/api/v1/**` to Gateway.

## AWS Academy QA and PROD

1. Use only the approved EC2 instance and architecture. Install Docker Engine and Compose 2.24.4+. If required, authenticate to Docker Hub with an approved account and credential helper or `docker login --password-stdin` from the secret store.
2. Download the reviewed QA workflow's `deployment-manifest.json` and verify its commit and namespace. Select `linux/arm64` instead on the approved ARM host.

   ```sh
   cd infra
   python3 deploy/manifest_env.py /path/to/deployment-manifest.json --platform linux/amd64 > .env.qa.images
   cp deploy/.env.example .env.qa
   chmod 600 .env.qa
   ```

3. Populate `.env.qa` privately, including a dedicated database name and strong password, a loopback web port such as 18080, and exact ingress, Capacitor (`https://localhost`) and Tauri origins. Use project `skillcheck-qa`. For instructor-approved PROD use project `skillcheck-prod`, separate `.env.prod` and digest file, and distinct database credentials, database name and loopback port. Promote the digest artifact from the approved QA candidate. Compose isolates project networks and volumes.
4. Configure the host TLS ingress for the approved DNS name to proxy to the chosen loopback web port, preserving the path and Host. Allow 443 only from the authorized audience and restrict SSH (22) to approved operators. Keep 5432, 8080, 8081 and the loopback web port closed on the security group.
5. Use the same options for `config --quiet`, `pull`, `up -d --wait`, `ps`, `stop` or `restart`. Keep the named database volume during maintenance.

   ```sh
   docker compose --env-file .env.qa --env-file .env.qa.images -p skillcheck-qa \
     -f compose.yaml -f compose.registry.yaml config --quiet
   ```

6. Run the catalog and ten-request identity smoke from outside EC2 against the approved HTTPS ingress. Verify native clients there and record image digests, deployment commit and results. Two replicas on one EC2 instance show replica balancing and recovery.

See the [QA runbook](../docs/workflow/QA_RUNBOOK.md).
