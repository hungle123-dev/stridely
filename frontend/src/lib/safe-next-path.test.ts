import { describe, expect, it } from "vitest";

import { safeNextPath } from "./safe-next-path";

describe("safeNextPath", () => {
  it("giữ đường dẫn trong site, kể cả query", () => {
    expect(safeNextPath("/products/aero-run-3?color=black")).toBe("/products/aero-run-3?color=black");
  });

  it.each([
    ["không có", null],
    ["rỗng", ""],
    ["URL tuyệt đối", "https://evil.example"],
    ["URL không scheme", "//evil.example"],
    ["dấu \\ trình duyệt hiểu như /", "/\\evil.example"],
    ["javascript:", "javascript:alert(1)"],
  ])("về trang chủ khi next là %s", (_, value) => {
    expect(safeNextPath(value)).toBe("/");
  });
});
