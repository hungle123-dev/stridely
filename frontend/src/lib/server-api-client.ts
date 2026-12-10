import "server-only";

import { ApiError } from "./api-error";
import { serverEnv } from "./server-env";

/**
 * Gọi API từ phía server Next.js (đường ①, architecture.md mục 2): chỉ dữ liệu công khai, không cookie session.
 * Dữ liệu riêng của người dùng đi từ trình duyệt qua `browser-api-client.ts`.
 */
export const serverApiClient = {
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
