import { describe, expect, it } from "vitest";

import { compareSizes } from "./size-order";

const sorted = (sizes: string[]) => [...sizes].sort(compareSizes);

describe("compareSizes", () => {
  it("sorts shoe sizes by number, not as text", () => {
    expect(sorted(["44", "39", "40.5", "100", "40"])).toEqual(["39", "40", "40.5", "44", "100"]);
  });

  it("sorts apparel sizes along the size scale", () => {
    expect(sorted(["XL", "S", "L", "M", "XS"])).toEqual(["XS", "S", "M", "L", "XL"]);
  });

  it("puts numbers first, then the scale, then anything else alphabetically", () => {
    expect(sorted(["F", "M", "42", "ONE"])).toEqual(["42", "M", "F", "ONE"]);
  });
});
