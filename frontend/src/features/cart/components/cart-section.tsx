"use client";

import Link from "next/link";
import { useState } from "react";

import { FormError } from "@/components/ui/form-error";
import { Loading } from "@/components/ui/loading";
import { SectionErrorBoundary } from "@/components/ui/section-error-boundary";
import { formatMoney } from "@/lib/money";
import { problemMessage } from "@/lib/problem-messages";

import { useCart } from "../hooks/use-cart";
import { CartLine } from "./cart-line";

/** Trang giỏ hàng (US-04). Dữ liệu riêng của người dùng nên lấy ở trình duyệt, không render sẵn trên server. */
export function CartSection() {
  return (
    <SectionErrorBoundary message="Không hiện được giỏ hàng.">
      <CartContent />
    </SectionErrorBoundary>
  );
}

function CartContent() {
  const cart = useCart();
  const [error, setError] = useState<string>();

  if (cart.status === "pending") {
    return <Loading label="Đang tải giỏ hàng..." />;
  }
  if (cart.status === "error") {
    return <FormError message="Không tải được giỏ hàng. Hãy tải lại trang." />;
  }
  if (cart.items.length === 0) {
    return (
      <p className="text-neutral-600">
        Giỏ hàng trống.{" "}
        <Link href="/products" className="font-semibold text-neutral-900 hover:underline">
          Xem sản phẩm
        </Link>
      </p>
    );
  }

  async function run(action: () => Promise<void>) {
    setError(undefined);
    try {
      await action();
    } catch (e) {
      setError(problemMessage(e));
    }
  }

  return (
    <div className="flex flex-col gap-6">
      <ul>
        {cart.items.map((item) => (
          <CartLine
            key={item.variantId}
            item={item}
            onQuantityChange={(quantity) => run(() => cart.setQuantity(item, quantity))}
            onRemove={() => run(() => cart.remove(item.variantId))}
            disabled={cart.isUpdating}
          />
        ))}
      </ul>
      <FormError message={error} />
      {cart.status === "account" ? (
        <p className="flex justify-between text-lg font-semibold">
          <span>Tạm tính</span>
          <span>{formatMoney(cart.subtotal)}</span>
        </p>
      ) : (
        <p className="text-neutral-600">
          <Link href="/login?next=%2Fcart" className="font-semibold text-neutral-900 hover:underline">
            Đăng nhập
          </Link>{" "}
          để xem tạm tính và đặt hàng. Giỏ hàng của bạn được giữ nguyên.
        </p>
      )}
    </div>
  );
}
