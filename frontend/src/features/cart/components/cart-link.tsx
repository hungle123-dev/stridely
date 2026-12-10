"use client";

import Link from "next/link";

import { useCart } from "../hooks/use-cart";
import { useMergeGuestCart } from "../hooks/use-merge-guest-cart";

/** Link giỏ ở header, kèm tổng số cái. Header có mặt ở mọi trang nên cũng là chỗ gộp giỏ tạm sau khi đăng nhập. */
export function CartLink() {
  const cart = useCart();
  useMergeGuestCart();
  const count = cart.items.reduce((total, item) => total + item.quantity, 0);

  return (
    <Link href="/cart" className="text-sm font-semibold hover:underline">
      Giỏ hàng{count > 0 && ` (${count})`}
    </Link>
  );
}
