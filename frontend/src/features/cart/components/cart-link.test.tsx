import { screen } from "@testing-library/react";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";

import { server } from "@/test/msw/server";
import { renderWithProviders } from "@/test/render";

import { guestCart } from "../stores/guest-cart.store";
import { CartLink } from "./cart-link";

const PRICE = { amount: "1890000", currency: "VND" };

function addGuestItem(variantId: string, quantity: number) {
  guestCart.setQuantity({
    variantId,
    productName: "Aero Run 3",
    productSlug: "aero-run-3",
    size: "41",
    color: "black",
    unitPrice: PRICE,
    quantity,
  });
}

describe("CartLink", () => {
  it("khách thấy tổng số cái trong giỏ tạm", async () => {
    addGuestItem("v-41", 2);
    addGuestItem("v-42", 1);
    renderWithProviders(<CartLink />);

    expect(await screen.findByRole("link", { name: "Giỏ hàng (3)" })).toHaveAttribute("href", "/cart");
  });

  it("US-04: đăng nhập rồi thì gộp giỏ tạm vào giỏ tài khoản đúng một lần và xóa giỏ tạm", async () => {
    addGuestItem("v-41", 2);
    const merged: unknown[] = [];
    server.use(
      http.get("*/api/v1/me", () =>
        HttpResponse.json({ id: "u1", email: "an@example.com", fullName: "Nguyễn An", role: "CUSTOMER" }),
      ),
      http.get("*/api/v1/cart", () =>
        HttpResponse.json({ items: [], subtotal: { amount: "0", currency: "VND" } }),
      ),
      http.post("*/api/v1/cart/merge", async ({ request }) => {
        merged.push(await request.json());
        return HttpResponse.json({
          items: [
            {
              variantId: "v-41",
              sku: "AR-BLACK-41",
              productName: "Aero Run 3",
              productSlug: "aero-run-3",
              size: "41",
              color: "black",
              unitPrice: PRICE,
              quantity: 3,
              lineTotal: { amount: "5670000", currency: "VND" },
              inStock: true,
            },
          ],
          subtotal: { amount: "5670000", currency: "VND" },
        });
      }),
    );
    renderWithProviders(<CartLink />);

    expect(await screen.findByRole("link", { name: "Giỏ hàng (3)" })).toBeVisible();
    expect(merged).toEqual([{ items: [{ variantId: "v-41", quantity: 2 }] }]);
    expect(localStorage.getItem("stridely.guest-cart")).toBeNull();
  });
});
