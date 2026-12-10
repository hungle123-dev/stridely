import "server-only";

import { ApiError } from "./api-error";
import { serverEnv } from "./env";

/**
 * Gọi API từ phía server Next.js (đường ①, architecture.md mục 2): chỉ dữ liệu công khai, không token.
 *
 * Bản client (gắn Bearer, refresh khi 401, ADR-0003) sẽ thêm ở US-03 khi có dữ liệu riêng của người dùng.
 */
export const apiClient = {
  async get<T>(path: string, init?: RequestInit): Promise<T> {
    const response = await fetch(new URL(path, serverEnv.STRIDELY_API_URL), {
      ...init,
      headers: { Accept: "application/json", ...init?.headers },
    });
    if (!response.ok) {
      throw await ApiError.fromResponse(response);
    }
    return (await response.json()) as T;
  },
};
