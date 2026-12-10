
# SkillCheck web client

SkillCheck is a React and TypeScript application for practicing soft skills through structured speaking challenges.

The web client consumes the Gateway API and provides a shared frontend foundation for browser, Android, and Windows applications.

## Technology stack

- React and TypeScript
- Vite
- Tailwind CSS
- React Router
- TanStack Query
- Zustand
- Vitest and Testing Library
- Mock Service Worker (MSW)

## Local development

Use Node.js 24.15 or newer in the 24.x line, pnpm 12.25.1, and the repository's Docker and Python prerequisites.

Run the following commands from the repository root:

```sh
pnpm install --frozen-lockfile
node scripts/demo.mjs backend
pnpm --dir apps/web run dev
```

Open `http://127.0.0.1:5173`.

Vite forwards `/api/v1` requests to Gateway on port 8081.

Leave `VITE_API_BASE_URL` unset for browser builds.

## Frontend architecture

```text
src/
├── app/
│   ├── providers.tsx
│   ├── queryClient.tsx
│   └── router.tsx
├── features/
│   └── challenges/
├── shared/
│   ├── api/
│   └── components/
├── stores/
├── styles/
├── test/
│   └── mocks/
└── main.tsx
```

### Routing

The application uses hash-based routing to support static hosting and native application wrappers.

| Route | Purpose |
| --- | --- |
| `/` | Challenge catalog |
| `/retos/:challengeId/grabar` | Challenge recording |
| `/intentos/:attemptId` | Attempt results |
| `/historial` | Attempt history |
| `/login` | Login |
| `/registro` | Registration |
| `/perfil` | User profile |
| `/admin/retos` | Challenge administration |
| `/panel` | Dashboard |
| `*` | Not found |

The challenge catalog is functional. Other routes provide placeholders for upcoming Sprint 3 features.

### HTTP client

The shared HTTP client is located in `src/shared/api/http.ts`.

It provides:

- Centralized API URL construction.
- JSON request and response handling.
- Optional bearer token injection.
- HTTP and field-level error handling.
- Network error handling.
- Request cancellation.
- A 15-second request timeout.

`VITE_API_BASE_URL` represents the Gateway origin, without the `/api/v1` suffix.

### Server state

TanStack Query manages server-side data, caching, request cancellation, and retries.

Queries use a 30-second stale time.

Automatic retries are limited to two additional attempts for network failures and HTTP 5xx responses.

Mutations do not retry automatically.

### Client state

Zustand manages shared frontend state.

The UI store provides:

- Challenge language preference.
- Language persistence through localStorage.
- Toast notification state.

The language selector filters available challenges without changing the application interface language.

### Error handling

A global React ErrorBoundary and a router error fallback provide recovery interfaces for unexpected rendering and routing errors.

HTTP and query errors are handled separately from rendering errors.

## Testing

Run the complete frontend verification:

```sh
pnpm --dir apps/web run check
```

This command runs:

1. ESLint
2. TypeScript type checking
3. Vitest
4. Vite production build

Run only the automated tests:

```sh
pnpm --dir apps/web run test
```

MSW intercepts API requests during tests without requiring a running backend.

The test suite covers:

- Challenge catalog rendering and loading states.
- Empty and invalid API responses.
- Manual retry and request cancellation.
- Practice links and language filtering.
- Challenge contract validation.
- UI store operations.
- Error boundary recovery.
- HTTP client behavior.
- Query retry policies.
- Individual challenge queries.

## Production image

```sh
docker build -f apps/web/Dockerfile -t skillcheck-web:dev .
node scripts/demo.mjs start
node scripts/demo.mjs check
```

The demo serves the application at `http://127.0.0.1:8080`.

The image serves static files from `/usr/share/nginx/html` on port 80.

Its Nginx configuration uses the Compose `gateway` service for same-origin API calls.

See the [infrastructure runbook](../../infra/README.md) for the registry overlay.

## Native builds

Set `VITE_API_BASE_URL` to the approved Gateway origin before building the native bundle.

Capacitor copies `apps/web/dist` and Tauri builds it through its wrapper.

Gateway must allow the exact WebView origin.

Follow the [Android build instructions](../mobile/README.md) and [Windows build instructions](../desktop/README.md) for platform-specific requirements.
