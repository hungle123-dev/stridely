import "server-only";

import { apiClient } from "@/lib/api-client";
import type { components } from "@/types/api";

import type { CategoryNode } from "../types";

type CategoryResponse = components["schemas"]["CategoryResponse"];

/** Cây danh mục (GET /api/v1/categories). Dữ liệu công khai: gọi từ server, không token. */
export async function getCategories(): Promise<CategoryNode[]> {
  const response = await apiClient.get<CategoryResponse[]>("/api/v1/categories");
  return response.map(toCategoryNode);
}

export function toCategoryNode(response: CategoryResponse): CategoryNode {
  return {
    slug: response.slug,
    name: response.name,
    children: response.children.map(toCategoryNode),
  };
}
