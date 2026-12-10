import "server-only";

import { cache } from "react";

import { serverApiClient } from "@/lib/server-api-client";
import { ApiError } from "@/lib/api-error";
import type { components } from "@/types/api";

import type { ProductDetail } from "../types";

type ProductDetailResponse = components["schemas"]["ProductDetailResponse"];

/**
 * GET /api/v1/products/{slug}. Không có (hoặc đã ẩn) thì trả `null` để trang gọi `notFound()`.
 *
 * Bọc trong `cache` của React: `generateMetadata` và trang cùng cần sản phẩm, trong một request chỉ gọi API một lần.
 * Không cache giữa các request vì có cờ còn hàng (architecture.md mục 6.4).
 */
export const getProduct = cache(async (slug: string): Promise<ProductDetail | null> => {
  try {
    const response = await serverApiClient.get<ProductDetailResponse>(
      `/api/v1/products/${encodeURIComponent(slug)}`,
    );
    return toProductDetail(response);
  } catch (error) {
    // Chỉ nuốt đúng lỗi "không tìm thấy"; mọi lỗi khác (kể cả tín hiệu nội bộ của Next.js) ném tiếp
    if (error instanceof ApiError && error.is("not-found")) {
      return null;
    }
    throw error;
  }
});

export function toProductDetail(response: ProductDetailResponse): ProductDetail {
  return {
    slug: response.slug,
    name: response.name,
    description: response.description,
    categorySlug: response.category.slug,
    categoryName: response.category.name,
    priceFrom: response.priceFrom,
    images: response.images.map(({ url, color }) => ({ url, color })),
    variants: response.variants.map(({ id, sku, size, color, price, inStock }) => ({
      id,
      sku,
      size,
      color,
      price,
      inStock,
    })),
  };
}
