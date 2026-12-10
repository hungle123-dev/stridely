import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";

import type { ProductSummary } from "../types";
import { ProductGrid } from "./product-grid";

const aeroRun: ProductSummary = {
  slug: "aero-run-3",
  name: "Aero Run 3",
  categoryName: "Giày chạy bộ",
  priceFrom: { amount: "1890000", currency: "VND" },
  inStock: true,
};

describe("ProductGrid", () => {
  it("shows name and starting price of each product", () => {
    render(<ProductGrid products={[aeroRun]} />);

    expect(screen.getByRole("heading", { name: "Aero Run 3" })).toBeInTheDocument();
    expect(screen.getByText("Từ 1.890.000 ₫")).toBeInTheDocument();
    expect(screen.queryByText("Hết hàng")).not.toBeInTheDocument();
  });

  it("links each product to its detail page", () => {
    render(<ProductGrid products={[aeroRun]} />);

    expect(screen.getByRole("link", { name: /Aero Run 3/ })).toHaveAttribute("href", "/products/aero-run-3");
  });

  it("marks a sold-out product", () => {
    render(<ProductGrid products={[{ ...aeroRun, inStock: false }]} />);

    expect(screen.getByText("Hết hàng")).toBeInTheDocument();
  });

  it("says so when nothing matches", () => {
    render(<ProductGrid products={[]} />);

    expect(screen.getByText("Không có sản phẩm nào khớp bộ lọc.")).toBeInTheDocument();
  });
});
