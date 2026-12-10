import { http, HttpResponse } from "msw";
import { afterEach, describe, expect, it } from "vitest";

import { problem } from "@/test/msw/handlers";
import { server } from "@/test/msw/server";

import { ApiError } from "./api-error";
import { browserApiClient } from "./browser-api-client";

function setCsrfCookie(value: string) {
  document.cookie = `XSRF-TOKEN=${value}; path=/`;
}

describe("browserApiClient", () => {
  afterEach(() => {
    document.cookie = "XSRF-TOKEN=; path=/; expires=Thu, 01 Jan 1970 00:00:00 GMT";
  });

  it("gửi lại cookie XSRF-TOKEN qua header X-XSRF-TOKEN khi ghi", async () => {
    setCsrfCookie("token-1");
    let csrfHeader: string | null = null;
    server.use(
      http.post("*/api/v1/things", ({ request }) => {
        csrfHeader = request.headers.get("X-XSRF-TOKEN");
        return HttpResponse.json({ ok: true });
      }),
    );

    await browserApiClient.post("/api/v1/things", { name: "x" });

    expect(csrfHeader).toBe("token-1");
  });

  it("không gửi token CSRF khi đọc", async () => {
    setCsrfCookie("token-1");
    let csrfHeader: string | null = "chưa gọi";
    server.use(
      http.get("*/api/v1/things", ({ request }) => {
        csrfHeader = request.headers.get("X-XSRF-TOKEN");
        return HttpResponse.json([]);
      }),
    );

    await browserApiClient.get("/api/v1/things");

    expect(csrfHeader).toBeNull();
  });

  it("gặp 403 csrf-token-invalid thì gửi lại đúng một lần với token mới", async () => {
    const tokens: (string | null)[] = [];
    server.use(
      http.post("*/api/v1/things", ({ request }) => {
        tokens.push(request.headers.get("X-XSRF-TOKEN"));
        if (tokens.length === 1) {
          setCsrfCookie("token-moi"); // backend gửi cookie mới kèm response 403
          return problem(403, "csrf-token-invalid");
        }
        return HttpResponse.json({ ok: true });
      }),
    );

    await expect(browserApiClient.post("/api/v1/things")).resolves.toEqual({ ok: true });
    expect(tokens).toEqual([null, "token-moi"]);
  });

  it("không thử lại mãi khi token vẫn sai", async () => {
    let calls = 0;
    server.use(
      http.post("*/api/v1/things", () => {
        calls++;
        return problem(403, "csrf-token-invalid");
      }),
    );

    await expect(browserApiClient.post("/api/v1/things")).rejects.toBeInstanceOf(ApiError);
    expect(calls).toBe(2);
  });

  it("ném ApiError mang slug và số giây trong Retry-After", async () => {
    server.use(
      http.post("*/api/v1/auth/login", () =>
        problem(429, "login-locked", { headers: { "Retry-After": "840" } }),
      ),
    );

    const error = await browserApiClient.post("/api/v1/auth/login").catch((e: unknown) => e);

    expect(error).toBeInstanceOf(ApiError);
    expect((error as ApiError).slug).toBe("login-locked");
    expect((error as ApiError).retryAfterSeconds).toBe(840);
  });

  it("204 thì trả undefined, không đọc body", async () => {
    server.use(http.post("*/api/v1/auth/logout", () => new HttpResponse(null, { status: 204 })));

    await expect(browserApiClient.post("/api/v1/auth/logout")).resolves.toBeUndefined();
  });
});
