import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { act, renderHook } from "@testing-library/react";
import type { ReactNode } from "react";
import { HttpResponse, http } from "msw/http";
import { afterEach, expect, it, vi } from "vitest";
import { server } from "../../test/mocks/server";
import { setTokenGetter } from "../../shared/api/http";
import { uploadWithProgress } from "../../shared/api/uploadWithProgress";
import { useRecordingSubmission } from "./useRecordingSubmission";

vi.mock("../../shared/api/uploadWithProgress", () => ({ uploadWithProgress: vi.fn() }));
const id = "a5555555-aaaa-4aaa-aaaa-aaaaaaaaaaaa";

afterEach(() => {
  setTokenGetter(() => null);
  vi.resetAllMocks();
});

it("reuses creation identity and the owned attempt after transient failures", async () => {
  const keys: (string | null)[] = [];
  setTokenGetter(() => "synthetic-session");
  server.use(
    http.post("*/api/v1/attempts", ({ request }) => {
      keys.push(request.headers.get("Idempotency-Key"));
      return keys.length === 1 ? HttpResponse.error() : HttpResponse.json({ id }, { status: 201 });
    }),
    http.get("*/api/v1/attempts/:id", () => HttpResponse.json({ id, status: "CREATED" })),
  );
  const upload = vi.mocked(uploadWithProgress);
  upload.mockRejectedValueOnce(new Error("Upload rejected")).mockResolvedValueOnce({ id, status: "UPLOADED" });
  const client = new QueryClient();
  const { result } = renderHook(() => useRecordingSubmission("test"), {
    wrapper: ({ children }: { children: ReactNode }) => <QueryClientProvider client={client}>{children}</QueryClientProvider>,
  });
  const blob = new Blob(["synthetic"], { type: "audio/webm" });
  const recording = { blob, durationMs: 1500, fileName: "sample.webm", mimeType: blob.type, sizeBytes: blob.size };

  await act(async () => { await expect(result.current.submit(recording)).rejects.toThrow(); });
  await act(async () => { await expect(result.current.submit(recording)).rejects.toThrow("Upload rejected"); });
  await act(async () => { await expect(result.current.submit(recording)).resolves.toBe(id); });

  expect(keys).toHaveLength(2);
  expect(keys[0]).toMatch(/^[a-f0-9-]{36}$/i);
  expect(keys[1]).toBe(keys[0]);
  expect(upload.mock.calls.map(([path]) => path)).toEqual([`/attempts/${id}/audio`, `/attempts/${id}/audio`]);
  expect(upload.mock.calls[1][1].get("durationMs")).toBe("1500");
  expect((upload.mock.calls[1][1].get("file") as File).name).toBe("sample.webm");
});
