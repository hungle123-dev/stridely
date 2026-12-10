import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";

import { ProductPagination } from "./product-pagination";

describe("ProductPagination", () => {
  it("links to neighbour pages and keeps the filters", () => {
    render(
      <ProductPagination
        search={{ category: "running", size: "42", sort: "price_asc", page: 1 }}
        totalPages={3}
      />,
    );

    expect(screen.getByText("Trang 2/3")).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Trang trước" })).toHaveAttribute(
      "href",
      "/products?category=running&size=42&sort=price_asc",
    );
    expect(screen.getByRole("link", { name: "Trang sau" })).toHaveAttribute(
      "href",
      "/products?category=running&size=42&sort=price_asc&page=2",
    );
  });

  it("links back to the bare path when no filter is chosen", () => {
    render(<ProductPagination search={{ sort: "newest", page: 1 }} totalPages={2} />);

    expect(screen.getByRole("link", { name: "Trang trước" })).toHaveAttribute("href", "/products");
  });

  it("renders nothing for a single page", () => {
    const { container } = render(<ProductPagination search={{ sort: "newest", page: 0 }} totalPages={1} />);

    expect(container).toBeEmptyDOMElement();
  });
});
