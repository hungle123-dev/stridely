import { useMutation, useQueryClient } from "@tanstack/react-query";

import { browserApiClient } from "@/lib/browser-api-client";
import type { components } from "@/types/api";

import type { Cart } from "../types";
import { toCart } from "./get-cart";
import { cartKeys } from "./keys";

type CartResponse = components["schemas"]["CartResponse"];

export async function removeItem(variantId: string): Promise<Cart> {
  return toCart(
    await browserApiClient.delete<CartResponse>(`/api/v1/cart/items/${encodeURIComponent(variantId)}`),
  );
}

/** Response là cả giỏ nên ghi thẳng vào cache, khỏi gọi lại GET /cart. */
export function useRemoveItem() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: removeItem,
    onSuccess: (cart) => queryClient.setQueryData(cartKeys.cart, cart),
  });
}
