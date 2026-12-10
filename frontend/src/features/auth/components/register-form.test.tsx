import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { problem } from "@/test/msw/handlers";
import { server } from "@/test/msw/server";
import { renderWithProviders } from "@/test/render";

import { RegisterForm } from "./register-form";

const replace = vi.fn();
vi.mock("next/navigation", () => ({ useRouter: () => ({ replace }) }));

async function submit({ fullName = "Nguyễn An", email = "an@example.com", password = "12345678" } = {}) {
  const user = userEvent.setup();
  await user.type(screen.getByLabelText("Họ tên"), fullName);
  await user.type(screen.getByLabelText("Email"), email);
  await user.type(screen.getByLabelText("Mật khẩu"), password);
  await user.click(screen.getByRole("button", { name: "Tạo tài khoản" }));
}

describe("RegisterForm", () => {
  beforeEach(() => {
    replace.mockReset();
    window.history.replaceState(null, "", "/register");
  });

  it("US-03: đăng ký xong là đã đăng nhập, về trang chủ", async () => {
    let body: unknown;
    server.use(
      http.post("*/api/v1/auth/register", async ({ request }) => {
        body = await request.json();
        return HttpResponse.json(
          { id: "u1", email: "an@example.com", fullName: "Nguyễn An", role: "CUSTOMER" },
          { status: 201 },
        );
      }),
    );
    renderWithProviders(<RegisterForm />);

    await submit();

    await vi.waitFor(() => expect(replace).toHaveBeenCalledWith("/"));
    expect(body).toEqual({ fullName: "Nguyễn An", email: "an@example.com", password: "12345678" });
  });

  it("US-03: mật khẩu dưới 8 ký tự thì báo ngay dưới ô, không gọi API", async () => {
    renderWithProviders(<RegisterForm />);

    await submit({ password: "1234567" });

    expect(await screen.findByText("Mật khẩu tối thiểu 8 ký tự.")).toBeVisible();
    expect(screen.getByLabelText("Mật khẩu")).toHaveAttribute("aria-invalid", "true");
  });

  it("US-03: email đã có tài khoản thì báo lỗi", async () => {
    server.use(http.post("*/api/v1/auth/register", () => problem(409, "email-already-used")));
    renderWithProviders(<RegisterForm />);

    await submit();

    expect(await screen.findByRole("alert")).toHaveTextContent("Email này đã có tài khoản.");
    expect(replace).not.toHaveBeenCalled();
  });

  it("lỗi 422 từ backend hiện dưới đúng ô", async () => {
    server.use(
      http.post("*/api/v1/auth/register", () =>
        problem(422, "validation-error", {
          errors: [{ field: "email", code: "invalid", message: "Email không hợp lệ" }],
        }),
      ),
    );
    renderWithProviders(<RegisterForm />);

    await submit();

    expect(await screen.findByText("Email không hợp lệ")).toBeVisible();
    expect(screen.getByLabelText("Email")).toHaveAttribute("aria-invalid", "true");
  });
});
