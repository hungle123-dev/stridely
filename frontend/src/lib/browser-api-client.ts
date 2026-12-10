import { ApiError } from "./api-error";

const CSRF_COOKIE = "XSRF-TOKEN";
const CSRF_HEADER = "X-XSRF-TOKEN";

type Method = "GET" | "POST" | "PUT" | "DELETE";

/**
 * Gọi API từ trình duyệt (đường ②, architecture.md mục 2): dữ liệu riêng của người dùng, đi kèm cookie session
 * (ADR-0003). Bản phía server là `server-api-client.ts`.
 *
 * - Cùng origin với trang: Nginx chuyển `/api/` tới backend (ADR-0005), nên không cần CORS và cookie tự đi kèm.
 * - Request ghi gửi lại cookie `XSRF-TOKEN` qua header `X-XSRF-TOKEN` (double-submit, G8.02 mục 4.2). Trang khác không
 *   đọc được cookie của ta nên không giả được header này.
 */
export const browserApiClient = {
  get: <T>(path: string) => request<T>("GET", path),
  post: <T>(path: string, body?: unknown) => request<T>("POST", path, body),
  put: <T>(path: string, body?: unknown) => request<T>("PUT", path, body),
  delete: <T>(path: string) => request<T>("DELETE", path),
};

async function request<T>(method: Method, path: string, body?: unknown, isRetry = false): Promise<T> {
  const headers: Record<string, string> = { Accept: "application/json" };
  if (body !== undefined) {
    headers["Content-Type"] = "application/json";
  }
  const csrfToken = method === "GET" ? undefined : readCookie(CSRF_COOKIE);
  if (csrfToken) {
    headers[CSRF_HEADER] = csrfToken;
  }

  const response = await fetch(new URL(path, window.location.origin), {
    method,
    headers,
    body: body === undefined ? undefined : JSON.stringify(body),
  });

  if (!response.ok) {
    const error = await ApiError.fromResponse(response);
    // Lần ghi đầu tiên chưa có cookie, hoặc token đã đổi sau khi đăng nhập: response 403 kèm cookie mới, gửi lại đúng một lần
    if (!isRetry && method !== "GET" && error.is("csrf-token-invalid")) {
      return request<T>(method, path, body, true);
    }
    throw error;
  }
  if (response.status === 204) {
    return undefined as T;
  }
  return (await response.json()) as T;
}

function readCookie(name: string): string | undefined {
  const prefix = `${name}=`;
  const cookie = document.cookie.split("; ").find((part) => part.startsWith(prefix));
  return cookie === undefined ? undefined : decodeURIComponent(cookie.slice(prefix.length));
}
