import type { ProductVariant } from "../types";
import { compareSizes } from "./size-order";

/** Các màu của sản phẩm, theo thứ tự xuất hiện trong danh sách biến thể. */
export function colorsOf(variants: ProductVariant[]): string[] {
  return [...new Set(variants.map((variant) => variant.color))];
}

/** Màu chọn sẵn khi mở trang: màu đầu tiên còn hàng, để khách không gặp ngay một hàng size toàn ô mờ. */
export function defaultColor(variants: ProductVariant[]): string {
  const variant = variants.find((candidate) => candidate.inStock) ?? variants[0];
  if (!variant) {
    // Backend không trả sản phẩm không có biến thể (ProductDetailView), nên tới đây là hợp đồng API bị phá
    throw new Error("Sản phẩm không có biến thể nào");
  }
  return variant.color;
}

/** Các biến thể của một màu, sắp theo size. */
export function sizesOf(variants: ProductVariant[], color: string): ProductVariant[] {
  return variants.filter((variant) => variant.color === color).sort((a, b) => compareSizes(a.size, b.size));
}

/**
 * Đổi màu thì giữ size đang chọn nếu màu mới có size đó còn hàng; không thì bỏ chọn, để khách không vô tình thêm một
 * biến thể hết hàng hay một size mình không chọn.
 */
export function keepSizeAcrossColors(
  variants: ProductVariant[],
  selected: ProductVariant | undefined,
  newColor: string,
): ProductVariant | undefined {
  if (!selected) {
    return undefined;
  }
  return variants.find(
    (variant) => variant.color === newColor && variant.size === selected.size && variant.inStock,
  );
}
