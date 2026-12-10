import { useEffect, type ReactNode } from "react";
import { useQueryClient } from "@tanstack/react-query";
import { createOidcClient } from "./OidcAuthClient";
import { createMockClient } from "./MockAuthClient";
import { useAuthStore } from "./authStore";
import { apiFetch, configureSession } from "../../shared/api/http";

export const mockAuth = import.meta.env.DEV && import.meta.env.VITE_AUTH_MODE === "mock";

export function AuthProvider({ children }: { children: ReactNode }) {
  const queries = useQueryClient();

  useEffect(() => {
    let active = true;
    const { VITE_OIDC_AUTHORITY: authority, VITE_OIDC_CLIENT_ID: clientId } = import.meta.env;
    const client = mockAuth ? createMockClient() :
      authority && clientId ? createOidcClient(authority, clientId) : null;
    let session = new AbortController();
    let renewal: Promise<string | null> | undefined;

    function clearSession() {
      session.abort();
      session = new AbortController();
      useAuthStore.setState({ user: null, status: "anonymous" });
      void queries.cancelQueries();
      queries.clear();
    }

    async function renew() {
      if (!client || !useAuthStore.getState().user) return null;
      const currentSession = session;
      renewal ??= client.renew().catch(() => null).then(async (token) => {
        if (currentSession.signal.aborted) {
          await client.clear();
          return null;
        }
        if (!token) {
          clearSession();
          await client.clear();
        }
        return token;
      }).finally(() => { renewal = undefined; });
      return renewal;
    }

    configureSession(client ? {
      token: async () => (await client.getAccessToken()) ?? renew(),
      renew,
      signal: () => session.signal,
      mock: mockAuth,
    } : undefined);

    useAuthStore.setState({
      client,
      signOut: async () => {
        clearSession();
        await renewal;
        await client?.logout();
      },
    });
    if (client) {
      void Promise.resolve().then(() => active ? client.initialize() : undefined).then(async (destination) => {
        if (!active) return;
        if (client.user && !mockAuth) {
          const profile = await apiFetch<{ roles: string[] }>("/me", { auth: true, signal: session.signal });
          client.user = { ...client.user, roles: profile.roles };
        }
        if (!active) return;
        useAuthStore.setState({ user: client.user, status: client.user ? "authenticated" : "anonymous" });
        if (destination) location.hash = destination;
      }).catch(async () => {
        if (active) {
          clearSession();
          await client.clear();
        }
      });
    } else {
      useAuthStore.setState({ status: "anonymous" });
    }
    return () => {
      active = false;
      session.abort();
      configureSession(undefined);
    };
  }, [queries]);

  return children;
}
