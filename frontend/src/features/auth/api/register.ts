import { useMutation, useQueryClient } from "@tanstack/react-query";

import { browserApiClient } from "@/lib/browser-api-client";
import type { components } from "@/types/api";

import type { RegisterInput } from "../schemas/register.schema";
import type { User } from "../types";
import { toUser } from "./get-me";
import { authKeys } from "./keys";

type UserResponse = components["schemas"]["UserResponse"];

export async function register(input: RegisterInput): Promise<User> {
  return toUser(await browserApiClient.post<UserResponse>("/api/v1/auth/register", input));
}

/** Đăng ký xong backend đăng nhập luôn (US-03), nên ghi người dùng vào `me` như khi đăng nhập. */
export function useRegister() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: register,
    onSuccess: (user) => queryClient.setQueryData(authKeys.me, user),
  });
}
