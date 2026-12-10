import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { describe, expect, it, vi } from "vitest";

import { server } from "@/test/msw/server";
import { renderWithProviders } from "@/test/render";

import { UserMenu } from "./user-menu";

vi.mock("next/navigation", () => ({ usePathname: () => "/products/aero-run-3" }));

describe("UserMenu", () => {
  it("khách thấy link đăng nhập, đăng nhập xong quay lại trang đang xem", async () => {
    renderWithProviders(<UserMenu />);

    expect(await screen.findByRole("link", { name: "Đăng nhập" })).toHaveAttribute(
      "href",
      "/login?next=%2Fproducts%2Faero-run-3",
    );
  });

  it("US-03: đăng xuất xong trở về trạng thái khách", async () => {
    server.use(
      http.get("*/api/v1/me", () =>
        HttpResponse.json({ id: "u1", email: "an@example.com", fullName: "Nguyễn An", role: "CUSTOMER" }),
      ),
      http.post("*/api/v1/auth/logout", () => new HttpResponse(null, { status: 204 })),
    );
    renderWithProviders(<UserMenu />);

    await userEvent.click(await screen.findByRole("button", { name: "Đăng xuất" }));

    expect(await screen.findByRole("link", { name: "Đăng nhập" })).toBeVisible();
    expect(screen.queryByText("Nguyễn An")).not.toBeInTheDocument();
  });
});
