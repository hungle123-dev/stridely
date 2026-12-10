import { describe, expect, it } from "vitest";

import { registerSchema } from "./register.schema";

const valid = { email: "an@example.com", password: "12345678", fullName: "Nguyễn An" };

describe("registerSchema", () => {
  it("US-03: nhận mật khẩu từ 8 đến 128 ký tự", () => {
    expect(registerSchema.safeParse(valid).success).toBe(true);
    expect(registerSchema.safeParse({ ...valid, password: "x".repeat(128) }).success).toBe(true);
  });

  it.each([
    ["7 ký tự", "1234567"],
    ["129 ký tự", "x".repeat(129)],
  ])("US-03: từ chối mật khẩu %s", (_, password) => {
    expect(registerSchema.safeParse({ ...valid, password }).success).toBe(false);
  });

  it("cắt khoảng trắng ở email và họ tên", () => {
    const parsed = registerSchema.parse({ ...valid, email: "  an@example.com ", fullName: " An " });

    expect(parsed.email).toBe("an@example.com");
    expect(parsed.fullName).toBe("An");
  });

  it("từ chối họ tên chỉ có khoảng trắng", () => {
    expect(registerSchema.safeParse({ ...valid, fullName: "   " }).success).toBe(false);
  });
});
