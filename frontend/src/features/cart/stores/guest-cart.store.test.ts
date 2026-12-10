import { renderHook } from "@testing-library/react";
import { describe, expect, it } from "vitest";

import { guestCart, useGuestCartItems } from "./guest-cart.store";

const ITEM = {
  variantId: "v-41",
  productName: "Aero Run 3",
  productSlug: "aero-run-3",
  size: "41",
  color: "black",
  unitPrice: { amount: "1890000", currency: "VND" },
  quantity: 1,
};

describe("guestCart", () => {
  it("cùng biến thể thì thay số lượng, không thêm dòng", () => {
    guestCart.setQuantity(ITEM);
    guestCart.setQuantity({ ...ITEM, quantity: 4 });

    const { result } = renderHook(() => useGuestCartItems());

    expect(result.current).toEqual([{ ...ITEM, quantity: 4 }]);
  });

  it("dữ liệu trong localStorage sai dạng thì coi như giỏ rỗng", () => {
    localStorage.setItem("stridely.guest-cart", JSON.stringify([{ variantId: "v-41", quantity: "nhiều" }]));

    const { result } = renderHook(() => useGuestCartItems());

    expect(result.current).toEqual([]);
  });
});
