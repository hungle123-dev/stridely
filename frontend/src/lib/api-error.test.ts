import { describe, expect, it } from "vitest";

import { ApiError } from "./api-error";

describe("ApiError.fromResponse", () => {
  it("đọc Problem Details và nhận diện theo slug của type", async () => {
    const response = new Response(
      JSON.stringify({
        type: "https://stridely.dev/problems/out-of-stock",
        title: "Sản phẩm không đủ hàng",
        status: 409,
        requestId: "6f1c2a9e",
      }),
      { status: 409, headers: { "content-type": "application/problem+json" } },
    );

    const error = await ApiError.fromResponse(response);

    expect(error.status).toBe(409);
    expect(error.is("out-of-stock")).toBe(true);
    expect(error.is("stock")).toBe(false);
    expect(error.problem.requestId).toBe("6f1c2a9e");
  });

  it("vẫn tạo lỗi có nghĩa khi body không phải Problem Details", async () => {
    const response = new Response("<html>Bad Gateway</html>", {
      status: 502,
      statusText: "Bad Gateway",
      headers: { "content-type": "text/html", "x-request-id": "abc123" },
    });

    const error = await ApiError.fromResponse(response);

    expect(error.status).toBe(502);
    expect(error.problem.title).toBe("Bad Gateway");
    expect(error.problem.requestId).toBe("abc123");
  });
});
