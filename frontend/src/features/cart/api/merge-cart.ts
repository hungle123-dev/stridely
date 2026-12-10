import { useMutation, useQueryClient } from "@tanstack/react-query";

import { browserApiClient } from "@/lib/browser-api-client";
import type { components } from "@/types/api";

import { guestCart } from "../stores/guest-cart.store";
import type { Cart, GuestCartItem } from "../types";
import { toCart } from "./get-cart";
import { cartKeys } from "./keys";

type CartResponse = components["schemas"]["CartResponse"];

export async function mergeCart(items: GuestCartItem[]): Promise<Cart> {
  return toCart(
    await browserApiClient.post<CartResponse>("/api/v1/cart/merge", {
      items: items.map(({ variantId, quantity }) => ({ variantId, quantity })),
    }),
  );
}

/**
 * Gộp xong thì xóa giỏ tạm, để lần sau không gộp lại lần nữa (gộp cộng dồn số lượng). Gộp lỗi thì giữ giỏ tạm, lần tải
 * trang sau thử lại.
 */
export function useMergeCart() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: mergeCart,
    onSuccess: (cart) => {
      queryClient.setQueryData(cartKeys.cart, cart);
      guestCart.clear();
    },
  });
}
