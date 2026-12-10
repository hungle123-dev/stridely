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
