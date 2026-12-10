import { queryOptions, useQuery } from "@tanstack/react-query";

import { ApiError } from "@/lib/api-error";
import { browserApiClient } from "@/lib/browser-api-client";
import type { components } from "@/types/api";

import type { User } from "../types";
import { authKeys } from "./keys";

type UserResponse = components["schemas"]["UserResponse"];

/**
 * GET /api/v1/me. `401` nghĩa là khách, không phải lỗi, nên trả `null`. Phiên thật nằm ở cookie `HttpOnly`; JavaScript
 * không đọc được nên phải hỏi backend (architecture.md mục 6.5).
 */
export async function getMe(): Promise<User | null> {
  try {
    return toUser(await browserApiClient.get<UserResponse>("/api/v1/me"));
  } catch (error) {
    if (error instanceof ApiError && error.status === 401) {
      return null;
    }
    throw error;
  }
}

export const meQueryOptions = () => queryOptions({ queryKey: authKeys.me, queryFn: getMe });

export const useMe = () => useQuery(meQueryOptions());

export function toUser(response: UserResponse): User {
  return {
    id: response.id,
    email: response.email,
    fullName: response.fullName,
    role: response.role,
  };
}
