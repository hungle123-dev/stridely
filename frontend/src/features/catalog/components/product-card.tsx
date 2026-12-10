import { formatMoney } from "@/lib/money";

import type { ProductSummary } from "../types";

type ProductCardProps = {
  product: ProductSummary;
};

/** Chưa có ảnh sản phẩm (US-07), nên dùng khung giữ chỗ cùng tỉ lệ. */
export function ProductCard({ product }: ProductCardProps) {
  return (
    <article className="flex flex-col gap-2">
      <div aria-hidden className="aspect-square rounded-md bg-neutral-100" />
      <h3 className="font-medium">{product.name}</h3>
      <p className="text-sm text-neutral-500">{product.categoryName}</p>
      <p className="font-semibold">Từ {formatMoney(product.priceFrom)}</p>
      {!product.inStock && <p className="text-sm text-red-600">Hết hàng</p>}
    </article>
  );
}
