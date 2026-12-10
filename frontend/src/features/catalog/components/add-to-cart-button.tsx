"use client";

import { useState } from "react";

import type { ProductVariant } from "../types";

type AddToCartButtonProps = {
  /** Biến thể đã chọn; chưa chọn size thì là `undefined`. */
  variant: ProductVariant | undefined;
  /** Bấm khi chưa chọn size (US-02): nơi chọn size hiện thông báo. */
  onMissingSize: () => void;
  soldOut: boolean;
};

/**
 * Giỏ hàng làm ở US-04: lúc đó nút gọi API giỏ, và backend quyết định còn hàng hay không (`409 out-of-stock`).
 * Bây giờ nút chỉ kiểm khách đã chọn size chưa.
 */
export function AddToCartButton({ variant, onMissingSize, soldOut }: AddToCartButtonProps) {
  const [notice, setNotice] = useState<string>();

  if (soldOut) {
    return (
      <button type="button" disabled className="rounded bg-neutral-300 px-6 py-3 font-semibold text-white">
        Hết hàng
      </button>
    );
  }

  function handleClick() {
    if (!variant) {
      setNotice(undefined);
      onMissingSize();
      return;
    }
    setNotice(`Đã chọn size ${variant.size}. Giỏ hàng sẽ có ở bản sau.`);
  }

  return (
    <div className="flex flex-col gap-2">
      <button
        type="button"
        onClick={handleClick}
        className="rounded bg-black px-6 py-3 font-semibold text-white hover:bg-neutral-800"
      >
        Thêm vào giỏ
      </button>
      <p role="status" className="text-sm text-neutral-600">
        {notice}
      </p>
    </div>
  );
}
