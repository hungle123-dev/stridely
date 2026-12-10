import { useMutation, useQueryClient } from "@tanstack/react-query";

import { browserApiClient } from "@/lib/browser-api-client";
import type { components } from "@/types/api";

import type { Cart } from "../types";
import { toCart } from "./get-cart";
import { cartKeys } from "./keys";

type CartResponse = components["schemas"]["CartResponse"];

export type SetItemQuantityInput = {
  variantId: string;
  quantity: number;
};

/** PUT với số lượng tuyệt đối: gửi lại vẫn cùng kết quả (api.md mục 2.3). */
export async function setItemQuantity({ variantId, quantity }: SetItemQuantityInput): Promise<Cart> {
  return toCart(
    await browserApiClient.put<CartResponse>(`/api/v1/cart/items/${encodeURIComponent(variantId)}`, {
      quantity,
    }),
  );
}

/** Response là cả giỏ nên ghi thẳng vào cache, khỏi gọi lại GET /cart. */
export function useSetItemQuantity() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: setItemQuantity,
    onSuccess: (cart) => queryClient.setQueryData(cartKeys.cart, cart),
  });
}
