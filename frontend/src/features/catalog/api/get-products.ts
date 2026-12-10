import "server-only";

import { serverApiClient } from "@/lib/server-api-client";
import type { components } from "@/types/api";

import { toQueryString } from "../lib/product-search";
import type { ProductPage, ProductSearch, ProductSummary } from "../types";

type ProductPageResponse = components["schemas"]["PageResponseProductSummaryResponse"];
type ProductSummaryResponse = components["schemas"]["ProductSummaryResponse"];

export async function getProducts(search: ProductSearch): Promise<ProductPage> {
  const response = await serverApiClient.get<ProductPageResponse>(
    `/api/v1/products?${toQueryString(search)}`,
  );
  return {
    items: response.items.map(toProductSummary),
    page: response.page,
    totalItems: response.totalItems,
    totalPages: response.totalPages,
  };
}

function toProductSummary(response: ProductSummaryResponse): ProductSummary {
  return {
    slug: response.slug,
    name: response.name,
    categoryName: response.category.name,
    priceFrom: response.priceFrom,
    inStock: response.inStock,
  };
}
