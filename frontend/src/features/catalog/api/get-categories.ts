import "server-only";

import { serverApiClient } from "@/lib/server-api-client";
import type { components } from "@/types/api";

import type { CategoryNode } from "../types";

type CategoryResponse = components["schemas"]["CategoryResponse"];

export async function getCategories(): Promise<CategoryNode[]> {
  const response = await serverApiClient.get<CategoryResponse[]>("/api/v1/categories");
  return response.map(toCategoryNode);
}

export function toCategoryNode(response: CategoryResponse): CategoryNode {
  return {
    slug: response.slug,
    name: response.name,
    children: response.children.map(toCategoryNode),
  };
}
