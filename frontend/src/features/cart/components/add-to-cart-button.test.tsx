import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";

import { problem } from "@/test/msw/handlers";
import { server } from "@/test/msw/server";
import { renderWithProviders } from "@/test/render";

import { useGuestCartItems } from "../stores/guest-cart.store";
import { AddToCartButton } from "./add-to-cart-button";

const PRODUCT = { slug: "aero-run-3", name: "Aero Run 3" };
const SIZE_41 = { id: "v-41", size: "41", color: "black", price: { amount: "1890000", currency: "VND" } };

function cartResponse(quantity: number) {
  return {
    items: [
      {
        variantId: "v-41",
        sku: "AR-BLACK-41",
        productName: "Aero Run 3",
        productSlug: "aero-run-3",
        size: "41",
        color: "black",
        unitPrice: { amount: "1890000", currency: "VND" },
        quantity,
        lineTotal: { amount: String(1890000 * quantity), currency: "VND" },
        inStock: true,
      },
    ],
    subtotal: { amount: String(1890000 * quantity), currency: "VND" },
  };
}

function loggedIn() {
  server.use(
    http.get("*/api/v1/me", () =>
      HttpResponse.json({ id: "u1", email: "an@example.com", fullName: "Nguyễn An", role: "CUSTOMER" }),
    ),
  );
}

function GuestCartQuantities() {
  const items = useGuestCartItems();
  return (
    <output aria-label="Giỏ tạm">
      {items.map((item) => `${item.variantId}x${item.quantity}`).join(",")}
    </output>
  );
}

function renderButton() {
  return renderWithProviders(
    <>
      <AddToCartButton product={PRODUCT} variant={SIZE_41} soldOut={false} onMissingSize={() => {}} />
      <GuestCartQuantities />
    </>,
  );
}

describe("AddToCartButton", () => {
  it("US-04: khách chưa đăng nhập thêm cùng biến thể hai lần thì giỏ tạm có một dòng số lượng 2", async () => {
    const user = userEvent.setup();
    renderButton();
    const button = await screen.findByRole("button", { name: "Thêm vào giỏ" });
    await expect.poll(() => button).toBeEnabled();

    await user.click(button);
    await user.click(button);

    expect(screen.getByText("Đã thêm vào giỏ.", { exact: false })).toBeVisible();
    expect(screen.getByLabelText("Giỏ tạm")).toHaveTextContent("v-41x2");
  });

  it("US-04: đã đăng nhập thì gửi số lượng mới bằng số đang có cộng 1", async () => {
    loggedIn();
    const sent: unknown[] = [];
    server.use(
      http.get("*/api/v1/cart", () => HttpResponse.json(cartResponse(1))),
      http.put("*/api/v1/cart/items/v-41", async ({ request }) => {
        sent.push(await request.json());
        return HttpResponse.json(cartResponse(2));
      }),
    );
    const user = userEvent.setup();
    renderButton();
    const button = await screen.findByRole("button", { name: "Thêm vào giỏ" });
    await expect.poll(() => button).toBeEnabled();

    await user.click(button);

    expect(await screen.findByText("Đã thêm vào giỏ.", { exact: false })).toBeVisible();
    expect(sent).toEqual([{ quantity: 2 }]);
    expect(screen.getByLabelText("Giỏ tạm")).toBeEmptyDOMElement();
  });

  it("US-04: không đủ hàng thì báo lỗi", async () => {
    loggedIn();
    server.use(
      http.get("*/api/v1/cart", () =>
        HttpResponse.json({ items: [], subtotal: { amount: "0", currency: "VND" } }),
      ),
      http.put("*/api/v1/cart/items/v-41", () => problem(409, "out-of-stock")),
    );
    const user = userEvent.setup();
    renderButton();
    const button = await screen.findByRole("button", { name: "Thêm vào giỏ" });
    await expect.poll(() => button).toBeEnabled();

    await user.click(button);

    expect(await screen.findByRole("alert")).toHaveTextContent("Không đủ hàng cho số lượng này.");
  });

  it("không gửi quá 10 cái một biến thể", async () => {
    loggedIn();
    server.use(http.get("*/api/v1/cart", () => HttpResponse.json(cartResponse(10))));
    const user = userEvent.setup();
    renderButton();
    const button = await screen.findByRole("button", { name: "Thêm vào giỏ" });
    await expect.poll(() => button).toBeEnabled();

    await user.click(button);

    expect(await screen.findByRole("alert")).toHaveTextContent("tối đa 10 cái");
  });
});
