"use client";

import Link from "next/link";
import { useState } from "react";

import { Button } from "@/components/ui/button";
import type { Money } from "@/lib/money";
import { problemMessage } from "@/lib/problem-messages";

import { useCart } from "../hooks/use-cart";
import { CART_MAX_ITEMS, CART_MAX_QUANTITY } from "../lib/limits";

type AddToCartButtonProps = {
  product: { slug: string; name: string };
  /** Biến thể đã chọn; chưa chọn size thì là `undefined`. */
  variant: { id: string; size: string; color: string; price: Money } | undefined;
  /** Bấm khi chưa chọn size (US-02): nơi chọn size hiện thông báo. */
  onMissingSize: () => void;
  soldOut: boolean;
};

type Notice = { kind: "added" } | { kind: "error"; message: string };

/** Thêm một cái vào giỏ (US-04): gửi số lượng mới = số đang có + 1; backend quyết định còn đủ hàng hay không. */
export function AddToCartButton({ product, variant, onMissingSize, soldOut }: AddToCartButtonProps) {
  const cart = useCart();
  const [notice, setNotice] = useState<Notice>();

  if (soldOut) {
    return (
      <Button size="lg" disabled>
        Hết hàng
      </Button>
    );
  }

  async function handleClick() {
    setNotice(undefined);
    if (!variant) {
      onMissingSize();
      return;
    }
    const line = cart.items.find((item) => item.variantId === variant.id);
    const quantity = (line?.quantity ?? 0) + 1;
    if (quantity > CART_MAX_QUANTITY) {
      setNotice({ kind: "error", message: `Mỗi sản phẩm chỉ đặt tối đa ${CART_MAX_QUANTITY} cái.` });
      return;
    }
    if (!line && cart.items.length >= CART_MAX_ITEMS) {
      setNotice({ kind: "error", message: `Giỏ hàng có tối đa ${CART_MAX_ITEMS} sản phẩm.` });
      return;
    }
    try {
      await cart.setQuantity(
        {
          variantId: variant.id,
          productName: product.name,
          productSlug: product.slug,
          size: variant.size,
          color: variant.color,
          unitPrice: variant.price,
        },
        quantity,
      );
      setNotice({ kind: "added" });
    } catch (error) {
      setNotice({ kind: "error", message: problemMessage(error) });
    }
  }

  return (
    <div className="flex flex-col gap-2">
      <Button size="lg" onClick={handleClick} disabled={cart.status === "pending" || cart.isUpdating}>
        Thêm vào giỏ
      </Button>
      <p role="status" className="text-sm text-neutral-600">
        {notice?.kind === "added" && (
          <>
            Đã thêm vào giỏ.{" "}
            <Link href="/cart" className="font-semibold underline-offset-4 hover:underline">
              Xem giỏ hàng
            </Link>
          </>
        )}
      </p>
      {notice?.kind === "error" && (
        <p role="alert" className="text-sm text-red-600">
          {notice.message}
        </p>
      )}
    </div>
  );
}
