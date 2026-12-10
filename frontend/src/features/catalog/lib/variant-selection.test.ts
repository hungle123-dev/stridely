import { describe, expect, it } from "vitest";

import type { ProductVariant } from "../types";
import { colorsOf, defaultColor, keepSizeAcrossColors, sizesOf } from "./variant-selection";

function variant(color: string, size: string, inStock = true): ProductVariant {
  return {
    id: `${color}-${size}`,
    sku: `AR-${color}-${size}`,
    size,
    color,
    price: { amount: "1890000", currency: "VND" },
    inStock,
  };
}

describe("variant selection", () => {
  const variants = [
    variant("black", "42", false),
    variant("black", "40"),
    variant("white", "41"),
    variant("white", "40", false),
  ];

  it("lists colours once, in order", () => {
    expect(colorsOf(variants)).toEqual(["black", "white"]);
  });

  it("lists the sizes of one colour in shelf order", () => {
    expect(sizesOf(variants, "black").map((v) => v.size)).toEqual(["40", "42"]);
  });

  it("starts on the first colour that has stock", () => {
    expect(defaultColor([variant("red", "40", false), variant("blue", "40")])).toBe("blue");
    expect(defaultColor([variant("red", "40", false)])).toBe("red");
  });

  it("keeps the size when the new colour has it in stock, and drops it otherwise", () => {
    const black40 = variants[1];

    expect(keepSizeAcrossColors(variants, black40, "white")).toBeUndefined();
    expect(keepSizeAcrossColors(variants, variants[2], "black")).toBeUndefined();
    expect(
      keepSizeAcrossColors([...variants, variant("white", "42")], variant("black", "42"), "white")?.id,
    ).toBe("white-42");
    expect(keepSizeAcrossColors(variants, undefined, "white")).toBeUndefined();
  });
});
