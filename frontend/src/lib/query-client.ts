import { QueryClient } from "@tanstack/react-query";

import { ApiError } from "./api-error";

const MAX_RETRIES = 2;

/**
 * Lỗi 4xx là trả lời có chủ đích của backend (401 khách, 404 không có): thử lại vẫn ra kết quả đó. Chỉ thử lại lỗi mạng
 * và 5xx.
 */
export function makeQueryClient(): QueryClient {
  return new QueryClient({
    defaultOptions: {
      queries: {
        staleTime: 60_000,
        retry: (failureCount, error) =>
          failureCount < MAX_RETRIES && !(error instanceof ApiError && error.status < 500),
      },
    },
  });
}
