"use client";

import { useState } from "react";

import { Button } from "@/components/ui/button";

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
      <Button size="lg" disabled>
        Hết hàng
      </Button>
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
      <Button size="lg" onClick={handleClick}>
        Thêm vào giỏ
      </Button>
      <p role="status" className="text-sm text-neutral-600">
        {notice}
      </p>
    </div>
  );
}
