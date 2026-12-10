# SkillCheck infrastructure

Dennis retains WP-91 ownership. Darwin Toapanta implemented this emergency recovery for the Scrum team.

## DEV and CI

Use Docker Engine and Compose 2.24.4 or newer. The default project is `skillcheck-dev`, with loopback ports 8081 for the gateway and 8080 for web. Database, core and balancer ports stay internal.

```sh
node scripts/demo.mjs start
node scripts/demo.mjs status
node scripts/demo.mjs stop
```

The launcher starts Gateway, PostgreSQL, two replicas and the balancer. When the web package and Dockerfile are present, it also builds web and verifies its same-origin API on `http://127.0.0.1:8080`. Use `node scripts/demo.mjs backend` to explicitly exercise the backend. Stop preserves PostgreSQL volumes. The service expects the root-context `apps/web/Dockerfile` to serve `apps/web/dist` from `/usr/share/nginx/html` on port 80 in Nginx. The mounted config proxies `/api/v1/**` and `/ws/**` to Gateway (see [Edge configuration](#edge-configuration-wp-105)).

## Edge configuration (WP-105)

Request path: `web` Nginx (`infra/nginx/web.conf`) → `gateway` (Spring Cloud Gateway) → `load-balancer` Nginx (`infra/nginx/load-balancer.conf`) → `core-a` / `core-b`.

| Concern | Where | Behaviour |
| --- | --- | --- |
| REST | all hops, `/api/v1/**` | Keep-alive upstream connections (`Connection ""`); gateway response timeout 10 s; load balancer retries the other replica on error/timeout. |
| WebSocket | all hops, `/ws/**` | Gateway route `skillcheck-ws` to `${GATEWAY_WS_UPSTREAM_URL:-ws://load-balancer:8080}` (the `ws://` scheme enables the upgrade). Nginx `/ws/` locations set `Upgrade`/`Connection "upgrade"` and 3600 s read/send timeouts. The gateway's 10 s HTTP response timeout does not close WebSocket sessions (verified idle for 30 s). Each socket stays on the replica that accepted it; Core events are replica-local (see the Core README). |
| Body size | both Nginx `/api/v1/` | `client_max_body_size 12m`, matching Core multipart limits (10 MB file, 12 MB request). Larger bodies get `413` from the web Nginx before reaching the gateway. |
| CORS | gateway, `/api/v1/**` | Exact allowlist `GATEWAY_ALLOWED_ORIGINS`; methods `GET, HEAD, OPTIONS, POST, PUT, DELETE`; headers `Accept, Content-Type, Authorization, Idempotency-Key`; exposed `X-Request-Id, Location`; no credentials. |
| WebSocket origins | Core | Core checks `Origin` on `/ws/attempts` itself. Proxies forward the browser `Origin` unchanged, so `WEBSOCKET_ALLOWED_ORIGINS` (Compose) lists the same origins as `GATEWAY_ALLOWED_ORIGINS` plus `http://127.0.0.1:5173`. |
| Request ID | gateway | `X-Request-Id` is kept when it is a valid UUID, otherwise replaced by a new UUID; it is sent to Core and returned to the client (also on `429`). |
| Shared audio | `core-a`, `core-b` | Named volume `audio-data` at `/data/audio` (`AUDIO_STORAGE_PATH`). The Core image creates `/data/audio` owned by the non-root `skillcheck` user, so a new volume is writable. |

### Security headers (`web.conf`)

Set at `server` level with `always`, so they are added to every response, including errors such as `413`. Locations must not use their own `add_header` (it would drop the inherited ones). Core's duplicate `X-Frame-Options` / `X-Content-Type-Options` are hidden with `proxy_hide_header`.

```text
X-Content-Type-Options: nosniff
X-Frame-Options: DENY
Referrer-Policy: no-referrer
Permissions-Policy: microphone=(self)
Content-Security-Policy: default-src 'self'; script-src 'self'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; media-src 'self' blob:; font-src 'self'; connect-src 'self' ws: wss: http://127.0.0.1:8180; frame-ancestors 'none'
```

- `Permissions-Policy: microphone=(self)` allows recording on the app origin only; without it some browsers block the microphone.
- `script-src 'self'` works because the built `index.html` has no inline script. Adding one (for example a theme-initialisation script) requires a CSP hash or nonce in `web.conf`.
- `connect-src http://127.0.0.1:8180` is the **DEV** Keycloak (WP-104). QA/PROD must replace it with their approved issuer.

### Rate limiting (gateway, optional)

`RequestRateLimiter` backed by Redis applies to `/api/v1/**` only (not WebSocket or health). It is **off by default** (`SKILLCHECK_GATEWAY_RATE_LIMIT_ENABLED=false`): the base stack and CI create no limiter and open no Redis connection. The WP-106 overlay (`compose.datastores.yaml`) enables it and passes `SPRING_DATA_REDIS_*`.

| Variable | Default | Meaning |
| --- | --- | --- |
| `SKILLCHECK_GATEWAY_RATE_LIMIT_ENABLED` | `false` | Turn the limiter on |
| `SKILLCHECK_GATEWAY_RATE_LIMIT_REPLENISH_RATE` | `10` | Tokens added per second per client IP |
| `SKILLCHECK_GATEWAY_RATE_LIMIT_BURST_CAPACITY` | `20` | Maximum burst per client IP |
| `SKILLCHECK_GATEWAY_RATE_LIMIT_REQUESTED_TOKENS` | `1` | Cost of one request |
| `SKILLCHECK_GATEWAY_RATE_LIMIT_TRUSTED_PROXIES` | `web` | Internal proxy hosts/IPs whose `X-Forwarded-For` is trusted |

Rejected requests get `429` with `X-RateLimit-Remaining`, `X-RateLimit-Burst-Capacity`, `X-RateLimit-Replenish-Rate` and `X-RateLimit-Requested-Tokens`.

- **Fail-open.** If Redis is unreachable, Spring Cloud Gateway 4.3.5 `RedisRateLimiter` logs `Error calling rate limiter lua` and **allows** the request (`X-RateLimit-Remaining: -1`). Redis timeouts are 500 ms, so each request is delayed by up to about 0.5 s while Redis is down; monitor that log as an alert.
- **Health is independent of Redis.** `management.health.redis.enabled` is always `false`. Because the limiter fails open, a Redis outage must not mark the gateway `DOWN` and make Compose or a load balancer remove a gateway that still serves traffic.
- **Client IP.** The key is the client IP. `X-Forwarded-For` is trusted **only when the TCP peer is the internal web Nginx** (`SKILLCHECK_GATEWAY_RATE_LIMIT_TRUSTED_PROXIES`, default `web`, re-resolved every 10 s off the request path); then the last entry, which that Nginx appends from the real peer (`$proxy_add_x_forwarded_for`), is used and earlier client-supplied entries are ignored. Any other peer, such as a direct call to the DEV gateway port 8081, is keyed by its own address and its `X-Forwarded-For` is ignored, so a forged header cannot skip the limit. If the proxy name does not resolve, nothing is trusted. Behind an additional QA host proxy, the web Nginx sees that proxy as the peer; per-client limits there need the host proxy's address handling reviewed.

### Verification

```sh
python tests/smoke/smoke_edge.py   # CORS, X-Request-Id, 413, WebSocket 101, security headers
```

QA/PROD: `compose.registry.yaml` requires `WEBSOCKET_ALLOWED_ORIGINS` (same approved origins as `GATEWAY_ALLOWED_ORIGINS`) and mounts `audio-data` on both replicas.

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
