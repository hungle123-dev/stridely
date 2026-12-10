import "server-only";

import type { Metadata } from "next";

import { getProduct } from "./get-product";

/** Dùng chung lời gọi API với trang nhờ `cache` trong `getProduct`. */
export async function getProductMetadata(slug: string): Promise<Metadata> {
  const product = await getProduct(slug);
  if (!product) {
    return { title: "Không tìm thấy sản phẩm | Stridely" };
  }
  return {
    title: `${product.name} | Stridely`,
    description: product.description || `${product.name}, ${product.categoryName}`,
  };
}
