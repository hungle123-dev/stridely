import { describe, expect, it } from "vitest";

import { toCategoryNode } from "./get-categories";

describe("toCategoryNode", () => {
  it("ánh xạ response của API sang kiểu giao diện, kể cả cấp con", () => {
    expect(
      toCategoryNode({
        slug: "shoes",
        name: "Giày",
        children: [{ slug: "running", name: "Giày chạy bộ", children: [] }],
      }),
    ).toEqual({
      slug: "shoes",
      name: "Giày",
      children: [{ slug: "running", name: "Giày chạy bộ", children: [] }],
    });
  });
});
