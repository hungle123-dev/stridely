import { useMutation, useQueryClient } from "@tanstack/react-query";

import { browserApiClient } from "@/lib/browser-api-client";
import type { components } from "@/types/api";

import type { LogInInput } from "../schemas/log-in.schema";
import type { User } from "../types";
import { toUser } from "./get-me";
import { authKeys } from "./keys";

type UserResponse = components["schemas"]["UserResponse"];

export async function logIn(input: LogInInput): Promise<User> {
  return toUser(await browserApiClient.post<UserResponse>("/api/v1/auth/login", input));
}

/** Response đã có người dùng nên ghi thẳng vào `me`, khỏi gọi lại GET /me. */
export function useLogIn() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: logIn,
    onSuccess: (user) => queryClient.setQueryData(authKeys.me, user),
  });
}
