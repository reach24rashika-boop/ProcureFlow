import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import App from "./App";

describe("ProcureFlow foundation screen", () => {
  it("shows the project navigation and Phase 1 status", () => {
    render(<App />);

    expect(screen.getByRole("navigation", { name: "Main navigation" })).toBeInTheDocument();
    expect(screen.getByRole("heading", { name: "Good morning" })).toBeInTheDocument();
    expect(screen.getByText(/Phase 1.*Foundation/)).toBeInTheDocument();
  });
});
