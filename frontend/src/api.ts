export type Role = "ADMIN" | "REQUESTER" | "APPROVER" | "BUYER" | "RECEIVER";

export type AppUser = {
  id: string;
  email: string;
  roles: Role[];
  active: boolean;
  createdAt: string | null;
};

export type Page<T> = {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
};

export type Product = {
  id: string;
  sku: string;
  name: string;
  description: string | null;
  unit: string;
  reorderPoint: number;
  onHand: number;
  active: boolean;
  version: number;
  createdAt: string;
  updatedAt: string;
};

export type Vendor = {
  id: string;
  name: string;
  contactName: string | null;
  email: string | null;
  phone: string | null;
  active: boolean;
  version: number;
  createdAt: string;
  updatedAt: string;
};

export type RequestStatus = "DRAFT" | "SUBMITTED" | "APPROVED" | "REJECTED";
export type RequestLine = { id: string; productId: string; sku: string; productName: string; quantity: number; estimatedUnitPriceMinor: number };
export type RequestAudit = { actorId: string; actorEmail: string; action: string; summary: string; createdAt: string };
export type PurchaseRequest = {
  id: string; requesterId: string; requesterEmail: string; title: string; reason: string; status: RequestStatus;
  lines: RequestLine[]; decision: "APPROVE" | "REJECT" | null; approverEmail: string | null; decisionComment: string | null;
  audit: RequestAudit[]; createdAt: string; updatedAt: string; submittedAt: string | null; version: number;
};
export type OrderStatus = "DRAFT" | "SENT" | "PARTIALLY_RECEIVED" | "RECEIVED";
export type OrderLine = { id: string; sku: string; productName: string; unit: string; orderedQuantity: number; receivedQuantity: number; unitPriceMinor: number };
export type PurchaseOrder = { id: string; orderNumber: string; requestId: string; vendorName: string; vendorEmail: string | null; status: OrderStatus; lines: OrderLine[]; createdAt: string; sentAt: string | null; version: number };
export type StockMovement = { id: string; productId: string; sku: string; productName: string; delta: number; sourceType: string; sourceId: string; actorEmail: string; createdAt: string };
export type SummaryReport = { activeProducts: number; activeVendors: number; totalUnitsOnHand: number; reorderRequired: number; requestsAwaitingApproval: number; approvedRequests: number; openPurchaseOrders: number; pendingNotifications: number; generatedAt: string };
export type ActivityItem = { id: string; entityId: string; actorEmail: string; action: string; summary: string; createdAt: string };

type Problem = { title?: string; detail?: string; code?: string; fields?: Record<string, string> };
type CsrfResponse = { token: string; headerName: string };

export class ApiError extends Error {
  constructor(message: string, readonly status: number, readonly fields?: Record<string, string>) {
    super(message);
    this.name = "ApiError";
  }
}

export async function api<T>(path: string, options: { method?: string; body?: unknown; headers?: HeadersInit } = {}): Promise<T> {
  const method = options.method ?? "GET";
  const headers = new Headers({ Accept: "application/json" });
  new Headers(options.headers).forEach((value, key) => headers.set(key, value));
  let csrf: CsrfResponse | undefined;
  if (!new Set(["GET", "HEAD", "OPTIONS"]).has(method.toUpperCase())) {
    csrf = await request<CsrfResponse>("/api/v1/auth/csrf", { method: "GET" });
    headers.set(csrf.headerName, csrf.token);
  }
  if (options.body !== undefined) headers.set("Content-Type", "application/json");
  const response = await fetch(path, {
    method,
    credentials: "same-origin",
    headers,
    body: options.body === undefined ? undefined : JSON.stringify(options.body),
  });
  return readResponse<T>(response);
}

async function request<T>(path: string, options: RequestInit): Promise<T> {
  const response = await fetch(path, { credentials: "same-origin", headers: { Accept: "application/json" }, ...options });
  return readResponse<T>(response);
}

async function readResponse<T>(response: Response): Promise<T> {
  if (response.status === 204) return undefined as T;
  const contentType = response.headers.get("content-type") ?? "";
  const payload: unknown = contentType.includes("json") ? await response.json() : undefined;
  if (!response.ok) {
    const problem = (payload ?? {}) as Problem;
    throw new ApiError(problem.detail ?? "Request could not be completed.", response.status, problem.fields);
  }
  return payload as T;
}
