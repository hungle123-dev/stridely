import { render, screen, within } from "@testing-library/react";
import { describe, expect, it } from "vitest";

import { CategoryNav } from "./category-nav";

describe("CategoryNav", () => {
  it("hiện danh mục gốc kèm danh mục con nằm bên dưới", () => {
    render(
      <CategoryNav
        categories={[
          {
            slug: "shoes",
            name: "Giày",
            children: [{ slug: "running", name: "Giày chạy bộ", children: [] }],
          },
          { slug: "apparel", name: "Quần áo", children: [] },
        ]}
      />,
    );

    const nav = screen.getByRole("navigation", { name: "Danh mục sản phẩm" });
    expect(within(nav).getByRole("heading", { name: "Giày" })).toBeVisible();
    expect(within(nav).getByRole("heading", { name: "Quần áo" })).toBeVisible();
    expect(within(nav).getByText("Giày chạy bộ")).toBeVisible();
  });

  it("báo khi chưa có danh mục", () => {
    render(<CategoryNav categories={[]} />);

    expect(screen.getByText("Chưa có danh mục nào.")).toBeVisible();
    expect(screen.queryByRole("navigation")).not.toBeInTheDocument();
  });
});
