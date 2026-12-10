"use client";

import { useQuery } from "@tanstack/react-query";

import { useMe } from "@/features/auth";
import type { Money } from "@/lib/money";

import { cartQueryOptions } from "../api/get-cart";
import { useRemoveItem } from "../api/remove-item";
import { useSetItemQuantity } from "../api/set-item-quantity";
import { guestCart, useGuestCartItems } from "../stores/guest-cart.store";
import type { CartItem, CartVariant } from "../types";

type CartState =
  | { status: "pending" | "error"; items: CartItem[] }
  | { status: "guest"; items: CartItem[] }
  | { status: "account"; items: CartItem[]; subtotal: Money };

export type UseCartResult = CartState & {
  /** Đặt số lượng tuyệt đối; lỗi của backend (`out-of-stock`, `cart-full`) ném ra cho nơi gọi báo người dùng. */
  setQuantity: (variant: CartVariant, quantity: number) => Promise<void>;
  remove: (variantId: string) => Promise<void>;
  isUpdating: boolean;
};

/**
 * Một giao diện cho cả hai loại giỏ: khách chưa đăng nhập dùng giỏ tạm ở trình duyệt, người đã đăng nhập dùng giỏ trên
 * server. Component không phải biết đang ở loại nào.
 */
export function useCart(): UseCartResult {
  const me = useMe();
  const isLoggedIn = Boolean(me.data);
  const cart = useQuery({ ...cartQueryOptions(), enabled: isLoggedIn });
  const guestItems = useGuestCartItems();
  const setItemQuantity = useSetItemQuantity();
  const removeItem = useRemoveItem();

  const actions = {
    setQuantity: async (variant: CartVariant, quantity: number) => {
      if (isLoggedIn) {
        await setItemQuantity.mutateAsync({ variantId: variant.variantId, quantity });
      } else {
        guestCart.setQuantity({ ...variant, quantity });
      }
    },
    remove: async (variantId: string) => {
      if (isLoggedIn) {
        await removeItem.mutateAsync(variantId);
      } else {
        guestCart.remove(variantId);
      }
    },
    isUpdating: setItemQuantity.isPending || removeItem.isPending,
  };

  if (me.isError || cart.isError) {
    return { status: "error", items: [], ...actions };
  }
  if (me.isPending || (isLoggedIn && cart.isPending)) {
    return { status: "pending", items: [], ...actions };
  }
  if (cart.data) {
    return { status: "account", items: cart.data.items, subtotal: cart.data.subtotal, ...actions };
  }
  return { status: "guest", items: guestItems.map((item) => ({ ...item, inStock: true })), ...actions };
}
