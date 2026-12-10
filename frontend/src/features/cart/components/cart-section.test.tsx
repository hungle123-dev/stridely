import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";

import { problem } from "@/test/msw/handlers";
import { server } from "@/test/msw/server";
import { renderWithProviders } from "@/test/render";

import { guestCart } from "../stores/guest-cart.store";
import { CartSection } from "./cart-section";

const PRICE = { amount: "1890000", currency: "VND" };

function line(variantId: string, size: string, quantity: number, inStock = true) {
  return {
    variantId,
    sku: `AR-BLACK-${size}`,
    productName: "Aero Run 3",
    productSlug: "aero-run-3",
    size,
    color: "black",
    unitPrice: PRICE,
    quantity,
    lineTotal: { amount: String(1890000 * quantity), currency: "VND" },
    inStock,
  };
}

function loggedInWithCart(items: ReturnType<typeof line>[], subtotal: string) {
  server.use(
    http.get("*/api/v1/me", () =>
      HttpResponse.json({ id: "u1", email: "an@example.com", fullName: "Nguyễn An", role: "CUSTOMER" }),
    ),
    http.get("*/api/v1/cart", () =>
      HttpResponse.json({ items, subtotal: { amount: subtotal, currency: "VND" } }),
    ),
  );
}

describe("CartSection", () => {
  it("US-04: hiện các dòng kèm thành tiền và tạm tính", async () => {
    loggedInWithCart([line("v-41", "41", 2), line("v-42", "42", 1, false)], "5670000");
    renderWithProviders(<CartSection />);

    expect(await screen.findByText("Tạm tính")).toBeVisible();
    expect(screen.getAllByRole("listitem")).toHaveLength(2);
    expect(screen.getByText(/5\.670\.000/)).toBeVisible();
    expect(screen.getByText(/Không đủ hàng cho số lượng này/)).toBeVisible();
  });

  it("US-04: đặt số lượng vượt tồn kho thì báo lỗi và giữ số lượng cũ", async () => {
    loggedInWithCart([line("v-41", "41", 2)], "3780000");
    server.use(http.put("*/api/v1/cart/items/v-41", () => problem(409, "out-of-stock")));
    const user = userEvent.setup();
    renderWithProviders(<CartSection />);
    const quantity = await screen.findByRole("combobox", { name: /Số lượng của Aero Run 3, size 41/ });

    await user.selectOptions(quantity, "5");

    expect(await screen.findByRole("alert")).toHaveTextContent("Không đủ hàng cho số lượng này.");
    expect(quantity).toHaveValue("2");
  });

  it("xóa một dòng thì giỏ hiện kết quả server trả về", async () => {
    loggedInWithCart([line("v-41", "41", 1)], "1890000");
    server.use(
      http.delete("*/api/v1/cart/items/v-41", () =>
        HttpResponse.json({ items: [], subtotal: { amount: "0", currency: "VND" } }),
      ),
    );
    const user = userEvent.setup();
    renderWithProviders(<CartSection />);

    await user.click(await screen.findByRole("button", { name: /Xóa Aero Run 3, size 41/ }));

    expect(await screen.findByText(/Giỏ hàng trống/)).toBeVisible();
  });

  it("khách chưa đăng nhập thấy giỏ tạm và lời mời đăng nhập, không có tạm tính", async () => {
    guestCart.setQuantity({
      variantId: "v-41",
      productName: "Aero Run 3",
      productSlug: "aero-run-3",
      size: "41",
      color: "black",
      unitPrice: PRICE,
      quantity: 3,
    });
    renderWithProviders(<CartSection />);

    const item = await screen.findByRole("listitem");
    expect(within(item).getByRole("combobox")).toHaveValue("3");
    expect(screen.getByRole("link", { name: "Đăng nhập" })).toHaveAttribute("href", "/login?next=%2Fcart");
    expect(screen.queryByText("Tạm tính")).not.toBeInTheDocument();
  });
});
