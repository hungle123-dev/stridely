import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { problem } from "@/test/msw/handlers";
import { server } from "@/test/msw/server";
import { renderWithProviders } from "@/test/render";

import { LogInForm } from "./log-in-form";

const replace = vi.fn();
vi.mock("next/navigation", () => ({ useRouter: () => ({ replace }) }));

async function submit(email = "an@example.com", password = "dung-mat-khau") {
  const user = userEvent.setup();
  await user.type(screen.getByLabelText("Email"), email);
  await user.type(screen.getByLabelText("Mật khẩu"), password);
  await user.click(screen.getByRole("button", { name: "Đăng nhập" }));
}

describe("LogInForm", () => {
  beforeEach(() => {
    replace.mockReset();
    window.history.replaceState(null, "", "/login");
  });

  it("US-03: đăng nhập xong quay lại trang trong ?next=", async () => {
    window.history.replaceState(null, "", "/login?next=%2Fproducts%2Faero-run-3");
    server.use(
      http.post("*/api/v1/auth/login", () =>
        HttpResponse.json({ id: "u1", email: "an@example.com", fullName: "An", role: "CUSTOMER" }),
      ),
    );
    renderWithProviders(<LogInForm />);

    await submit();

    await vi.waitFor(() => expect(replace).toHaveBeenCalledWith("/products/aero-run-3"));
  });

  it("không chuyển sang domain khác dù ?next= trỏ ra ngoài", async () => {
    window.history.replaceState(null, "", "/login?next=%2F%2Fevil.example");
    server.use(
      http.post("*/api/v1/auth/login", () =>
        HttpResponse.json({ id: "u1", email: "an@example.com", fullName: "An", role: "CUSTOMER" }),
      ),
    );
    renderWithProviders(<LogInForm />);

    await submit();

    await vi.waitFor(() => expect(replace).toHaveBeenCalledWith("/"));
  });

  it("US-03: sai mật khẩu thì báo chung, không nói sai email hay sai mật khẩu", async () => {
    server.use(http.post("*/api/v1/auth/login", () => problem(401, "invalid-credentials")));
    renderWithProviders(<LogInForm />);

    await submit();

    expect(await screen.findByRole("alert")).toHaveTextContent("Email hoặc mật khẩu không đúng.");
    expect(replace).not.toHaveBeenCalled();
  });

  it("US-03: bị khóa thì báo số phút đọc từ Retry-After", async () => {
    server.use(
      http.post("*/api/v1/auth/login", () =>
        problem(429, "login-locked", { headers: { "Retry-After": "840" } }),
      ),
    );
    renderWithProviders(<LogInForm />);

    await submit();

    expect(await screen.findByRole("alert")).toHaveTextContent("Thử lại sau 14 phút.");
  });

  it("email sai định dạng thì báo ngay, không gọi API", async () => {
    let called = false;
    server.use(
      http.post("*/api/v1/auth/login", () => {
        called = true;
        return HttpResponse.json({});
      }),
    );
    renderWithProviders(<LogInForm />);

    await submit("khong-phai-email", "abc");

    expect(await screen.findByText("Email không hợp lệ.")).toBeVisible();
    expect(called).toBe(false);
  });
});
