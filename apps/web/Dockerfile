FROM node:24-bookworm-slim AS build

WORKDIR /workspace
RUN corepack enable
COPY package.json pnpm-workspace.yaml pnpm-lock.yaml ./
COPY apps/web/package.json ./apps/web/package.json
COPY apps/mobile/package.json ./apps/mobile/package.json
COPY apps/desktop/package.json ./apps/desktop/package.json
COPY packages/ui/package.json ./packages/ui/package.json
RUN pnpm --filter @skillcheck/web install --frozen-lockfile

COPY apps/web/index.html apps/web/tsconfig.json apps/web/vite.config.ts ./apps/web/
COPY apps/web/src/ ./apps/web/src/
COPY packages/ui/ ./packages/ui/
ARG VITE_AUTH_MODE
ARG VITE_OIDC_AUTHORITY
ARG VITE_OIDC_CLIENT_ID
ENV VITE_API_BASE_URL=""
RUN pnpm --dir apps/web run build

FROM nginx:1.28-alpine
# The published nginx tag still ships OS packages with known CVEs (openssl,
# brotli, nginx itself). Upgrade them from the Alpine repository at build time.
RUN apk upgrade --no-cache

COPY infra/nginx/web.conf /etc/nginx/conf.d/default.conf
COPY --from=build /workspace/apps/web/dist/ /usr/share/nginx/html/
EXPOSE 80
