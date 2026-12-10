import { useMutation, useQueryClient } from "@tanstack/react-query";

import { browserApiClient } from "@/lib/browser-api-client";

import { authKeys } from "./keys";

export async function logOut(): Promise<void> {
  await browserApiClient.post<void>("/api/v1/auth/logout");
}

/**
 * Đặt `me` là khách rồi xóa mọi dữ liệu khác đã cache: dữ liệu riêng của người vừa đăng xuất (giỏ, đơn) không được còn
 * lại cho người dùng tiếp theo trên cùng máy. Không dùng `queryClient.clear()`: nó gỡ luôn query `me` mà header đang
 * theo dõi, nên header vẫn hiện người cũ.
 */
export function useLogOut() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: logOut,
    onSuccess: () => {
      queryClient.setQueryData(authKeys.me, null);
      queryClient.removeQueries({ predicate: (query) => query.queryKey[0] !== authKeys.me[0] });
    },
  });
}
