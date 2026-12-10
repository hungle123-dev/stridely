import { describe, expect, it } from "vitest";

import { parseProductSearch, toQueryString } from "./product-search";

describe("parseProductSearch", () => {
  it("reads every filter", () => {
    expect(
      parseProductSearch({
        category: "running",
        gender: "MEN",
        size: "42",
        color: "black",
        minPrice: "1000000",
        maxPrice: "2000000",
        q: "aero",
        sort: "price_asc",
        page: "2",
      }),
    ).toEqual({
      category: "running",
      gender: "MEN",
      size: "42",
      color: "black",
      minPrice: 1_000_000,
      maxPrice: 2_000_000,
      q: "aero",
      sort: "price_asc",
      page: 2,
    });
  });

  it("ignores empty and invalid values instead of failing", () => {
    expect(
      parseProductSearch({ size: "", gender: "men", sort: "cheapest", page: "-3", minPrice: "abc" }),
    ).toEqual({
      sort: "newest",
      page: 0,
    });
  });

  // Backend trả 400 cho các giá trị này; giữ lại thì trang chỉ còn thông báo lỗi, bấm thử lại cũng không hết
  it("ignores values the backend would reject", () => {
    expect(
      parseProductSearch({
        category: "Giày chạy",
        color: "Black",
        size: "x".repeat(11),
        q: "a".repeat(101),
        minPrice: "1e30",
        page: "99999999999",
      }),
    ).toEqual({ sort: "newest", page: 0 });
  });

  it("keeps values at the backend limits", () => {
    expect(
      parseProductSearch({
        category: "trail-running-2",
        color: "light-blue",
        size: "x".repeat(10),
        page: "2147483647",
      }),
    ).toEqual({
      category: "trail-running-2",
      color: "light-blue",
      size: "x".repeat(10),
      sort: "newest",
      page: 2_147_483_647,
    });
  });

  it("treats empty price boxes from the filter form as no price filter", () => {
    expect(parseProductSearch({ minPrice: "", maxPrice: "" })).toEqual({ sort: "newest", page: 0 });
  });

  it("drops a reversed price range", () => {
    expect(parseProductSearch({ minPrice: "5", maxPrice: "1" })).toEqual({ sort: "newest", page: 0 });
  });

  it("takes the first value of a repeated parameter", () => {
    expect(parseProductSearch({ size: ["42", "43"] }).size).toBe("42");
  });
});

describe("toQueryString", () => {
  it("leaves out defaults and empty filters", () => {
    expect(toQueryString({ sort: "newest", page: 0 })).toBe("");
  });

  it("keeps chosen filters, sort and page", () => {
    expect(toQueryString({ category: "running", size: "42", sort: "price_asc", page: 1 })).toBe(
      "category=running&size=42&sort=price_asc&page=1",
    );
  });
});
