import { apiFetch } from "../../shared/api/http";

export const attemptStatuses = ["CREATED", "UPLOADED", "PROCESSING", "SCORED", "REVIEW_REQUIRED", "FAILED"] as const;
export type AttemptStatus = typeof attemptStatuses[number];
export const statusLabels: Record<AttemptStatus, string> = {
  CREATED: "Creado", UPLOADED: "Enviado", PROCESSING: "Procesando", SCORED: "Evaluado",
  REVIEW_REQUIRED: "Requiere revisión", FAILED: "Error",
};
export const isPendingAttempt = (status: AttemptStatus | undefined) =>
  status === "UPLOADED" || status === "PROCESSING";

export interface AttemptSummary {
  id: string;
  challengeId: string;
  language: "ES" | "EN";
  status: AttemptStatus;
  durationMs: number | null;
  createdAt: string;
}

export interface Attempt extends AttemptSummary {
  updatedAt: string;
  expiresAt: string;
}

export interface Page<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export const attemptKey = (id: string) => ["attempt", id] as const;
export function getAttempt(id: string, signal?: AbortSignal) {
  return apiFetch<Attempt>(`/attempts/${encodeURIComponent(id)}`, { auth: true, signal });
}
export const isAttemptId = (value: unknown): value is string =>
  typeof value === "string" && /^[a-f\d]{8}(?:-[a-f\d]{4}){3}-[a-f\d]{12}$/i.test(value);
