import { describe, expect, it } from "vitest";

import { formatMoney } from "./money";

describe("formatMoney", () => {
  it("formats VND with thousand separators and no decimals", () => {
    // Intl đặt khoảng trắng không ngắt dòng (U+00A0) trước ký hiệu tiền, để "₫" không rơi xuống dòng mới
    expect(formatMoney({ amount: "1890000", currency: "VND" })).toBe("1.890.000\u00a0₫");
  });
});
