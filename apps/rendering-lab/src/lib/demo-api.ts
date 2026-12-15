/**
 * Server-side client for the lab demo API.
 *
 * Only Server Components use it: the browser never calls the demo API from
 * these routes. Every call has to be able to fail, because the acceptance
 * criteria include running with the demo API stopped.
 */

export type Tip = {
  id: string;
  title: string;
  createdAt: string;
};

export type TipsResult = {
  tips: Tip[];
  error: string | null;
};

export type FetchTipsOptions = {
  /**
   * `no-store` for per-request reads (SSR), `force-cache` for reads that are
   * supposed to happen once, at build time (SSG).
   */
  cache?: "no-store" | "force-cache";
  timeoutMs?: number;
};

export const DEMO_API_URL = (
  process.env.DEMO_API_URL ?? "http://127.0.0.1:4010"
).replace(/\/+$/, "");

const DEFAULT_TIMEOUT_MS = 1500;

export async function fetchTips(
  options: FetchTipsOptions = {},
): Promise<TipsResult> {
  const { cache = "no-store", timeoutMs = DEFAULT_TIMEOUT_MS } = options;

  try {
    const response = await fetch(`${DEMO_API_URL}/api/tips`, {
      cache,
      headers: { accept: "application/json" },
      signal: AbortSignal.timeout(timeoutMs),
    });

    if (!response.ok) {
      return { tips: [], error: `demo API answered HTTP ${response.status}` };
    }

    const payload: unknown = await response.json();
    const tips =
      typeof payload === "object" && payload !== null && "tips" in payload
        ? (payload as { tips: unknown }).tips
        : undefined;

    if (!Array.isArray(tips)) {
      return { tips: [], error: "demo API returned an unexpected payload" };
    }

    return { tips: tips as Tip[], error: null };
  } catch (error) {
    const reason = error instanceof Error ? error.message : String(error);
    return {
      tips: [],
      error: `demo API unreachable at ${DEMO_API_URL} (${reason})`,
    };
  }
}
