import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { afterEach, describe, expect, it, vi } from "vitest";
import App from "./App";

const user = { id: "u1", email: "admin@example.test", roles: ["ADMIN"], active: true, createdAt: null };
function json(body: unknown, status = 200) { return new Response(JSON.stringify(body), { status, headers: { "content-type": "application/json" } }); }
afterEach(() => { cleanup(); vi.unstubAllGlobals(); });

describe("ProcureFlow Phase 2 access and catalogue UI", () => {
  it("shows sign-in when there is no session and sends login with CSRF", async () => {
    const fetchMock = vi.fn(async (input: RequestInfo | URL, _init?: RequestInit) => String(input).endsWith("/auth/me") ? json({}, 401) : String(input).endsWith("/auth/csrf") ? json({ token: "csrf", headerName: "X-CSRF-TOKEN" }) : json(user));
    vi.stubGlobal("fetch", fetchMock);
    render(<App />);
    expect(await screen.findByRole("heading", { name: "Sign in" })).toBeInTheDocument();
    fireEvent.change(screen.getByLabelText("Email"), { target: { value: user.email } });
    fireEvent.change(screen.getByLabelText("Password"), { target: { value: "a-secure-test-password" } });
    fireEvent.click(screen.getByRole("button", { name: "Sign in" }));
    expect(await screen.findByRole("navigation", { name: "Main navigation" })).toBeInTheDocument();
    const loginCall = fetchMock.mock.calls.find(([input]) => String(input).endsWith("/auth/login"));
    expect(loginCall).toBeDefined();
    expect(new Headers(loginCall?.[1]?.headers).get("X-CSRF-TOKEN")).toBe("csrf");
  });

  it("hides administrator and buyer areas for a requester", async () => {
    const requester = { ...user, roles: ["REQUESTER"] };
    vi.stubGlobal("fetch", vi.fn(async () => json(requester)));
    render(<App />);
    expect(await screen.findByRole("navigation", { name: "Main navigation" })).toBeInTheDocument();
    const nav = screen.getByRole("navigation", { name: "Main navigation" });
    expect(nav.querySelectorAll("button")).toHaveLength(4);
    expect(nav).not.toHaveTextContent("Users");
    expect(nav).not.toHaveTextContent("Vendors");
  });

  it("shows protected catalogue controls only after an admin session", async () => {
    vi.stubGlobal("fetch", vi.fn(async (input: RequestInfo | URL) => String(input).endsWith("/auth/me") ? json(user) : json({ content: [], page: 0, size: 20, totalElements: 0, totalPages: 0 })));
    render(<App />);
    const nav = await screen.findByRole("navigation", { name: "Main navigation" });
    fireEvent.click([...nav.querySelectorAll("button")].find(button => button.textContent === "Products")!);
    await waitFor(() => expect(screen.getByRole("heading", { name: "Product catalogue" })).toBeInTheDocument());
    expect(screen.getByRole("button", { name: "Add product" })).toBeInTheDocument();
  });

  it("shows the Phase 3 request and approval workspace", async () => {
    const fetchMock = vi.fn(async (input: RequestInfo | URL) => String(input).endsWith("/auth/me") ? json(user) : json({ content: [], page: 0, size: 100, totalElements: 0, totalPages: 0 }));
    vi.stubGlobal("fetch", fetchMock);
    render(<App />);
    const nav = await screen.findByRole("navigation", { name: "Main navigation" });
    fireEvent.click(nav.querySelector("button:nth-child(2)")!);
    expect(await screen.findByRole("heading", { name: "Purchase requests & approvals" })).toBeInTheDocument();
    expect(screen.getByRole("button", { name: "New request" })).toBeInTheDocument();
  });

  it("shows the Phase 4 order and inventory screens", async () => {
    vi.stubGlobal("fetch", vi.fn(async (input: RequestInfo | URL) => String(input).endsWith("/auth/me") ? json(user) : json({ content: [], page: 0, size: 100, totalElements: 0, totalPages: 0 })));
    render(<App />);
    const nav = await screen.findByRole("navigation", { name: "Main navigation" });
    fireEvent.click([...nav.querySelectorAll("button")].find(button => button.textContent === "Orders")!);
    expect(await screen.findByRole("heading", { name: "Purchase orders" })).toBeInTheDocument();
    fireEvent.click([...nav.querySelectorAll("button")].find(button => button.textContent === "Inventory")!);
    expect(await screen.findByRole("heading", { name: "Inventory movement ledger" })).toBeInTheDocument();
  });
});
