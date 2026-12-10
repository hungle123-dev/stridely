import { queryOptions } from "@tanstack/react-query";

import { browserApiClient } from "@/lib/browser-api-client";
import type { components } from "@/types/api";

import type { Cart } from "../types";
import { cartKeys } from "./keys";

type CartResponse = components["schemas"]["CartResponse"];

/** GET /api/v1/cart. Chỉ gọi khi đã đăng nhập: giỏ của khách nằm ở trình duyệt (stores/guest-cart.store.ts). */
export async function getCart(): Promise<Cart> {
  return toCart(await browserApiClient.get<CartResponse>("/api/v1/cart"));
}

export const cartQueryOptions = () => queryOptions({ queryKey: cartKeys.cart, queryFn: getCart });

export function toCart(response: CartResponse): Cart {
  return {
    items: response.items.map((item) => ({
      variantId: item.variantId,
      productName: item.productName,
      productSlug: item.productSlug,
      size: item.size,
      color: item.color,
      unitPrice: item.unitPrice,
      quantity: item.quantity,
      lineTotal: item.lineTotal,
      inStock: item.inStock,
    })),
    subtotal: response.subtotal,
  };
}
