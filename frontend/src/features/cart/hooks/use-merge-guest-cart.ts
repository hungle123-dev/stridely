"use client";

import { useEffect, useRef } from "react";

import { useMe } from "@/features/auth";

import { useMergeCart } from "../api/merge-cart";
import { useGuestCartItems } from "../stores/guest-cart.store";

/**
 * US-04: khách thêm hàng rồi mới đăng nhập thì giỏ tạm được gộp vào giỏ tài khoản. Chạy ở header nên áp dụng cho mọi
 * cách đăng nhập (trang đăng nhập, đăng ký, phiên còn hạn khi mở lại trình duyệt).
 */
export function useMergeGuestCart() {
  const userId = useMe().data?.id;
  const items = useGuestCartItems();
  const mergeCart = useMergeCart();
  const { mutate } = mergeCart;
  // Gộp cộng dồn số lượng nên không được gửi hai lần; ref đặt ngay, không chờ re-render như `isPending`
  const merging = useRef(false);

  useEffect(() => {
    if (!userId || items.length === 0 || merging.current) {
      return;
    }
    merging.current = true;
    mutate(items, { onSettled: () => (merging.current = false) });
  }, [userId, items, mutate]);
}
