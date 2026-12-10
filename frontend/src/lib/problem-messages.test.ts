import { describe, expect, it } from "vitest";

import { ApiError } from "./api-error";
import { problemMessage } from "./problem-messages";

function apiError(status: number, slug: string, retryAfterSeconds?: number) {
  return new ApiError(
    status,
    { type: `https://stridely.dev/problems/${slug}`, title: slug, status },
    retryAfterSeconds,
  );
}

describe("problemMessage", () => {
  it("báo số phút còn bị khóa, làm tròn lên", () => {
    expect(problemMessage(apiError(429, "login-locked", 61))).toBe(
      "Bạn đã nhập sai quá nhiều lần. Thử lại sau 2 phút.",
    );
    expect(problemMessage(apiError(429, "login-locked", 30))).toContain("sau 1 phút");
  });

  it("không lộ detail của server với lỗi chưa biết", () => {
    expect(problemMessage(apiError(500, "internal-error"))).toBe("Có lỗi xảy ra. Hãy thử lại.");
  });

  it("lỗi không phải từ API (mất mạng) thì báo kiểm tra kết nối", () => {
    expect(problemMessage(new TypeError("Failed to fetch"))).toContain("Không kết nối được máy chủ");
  });
});
