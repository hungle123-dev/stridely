import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";

import { renderWithProviders } from "@/test/render";

import type { ProductDetail, ProductVariant } from "../types";
import { ProductPurchase } from "./product-purchase";

function variant(color: string, size: string, inStock = true, amount = "1890000"): ProductVariant {
  return {
    id: `${color}-${size}`,
    sku: `AR-${color}-${size}`,
    size,
    color,
    price: { amount, currency: "VND" },
    inStock,
  };
}

function product(variants: ProductVariant[]): ProductDetail {
  return {
    slug: "aero-run-3",
    name: "Aero Run 3",
    description: "Nhẹ, êm.",
    categorySlug: "running",
    categoryName: "Giày chạy bộ",
    priceFrom: { amount: "1790000", currency: "VND" },
    images: [],
    variants,
  };
}

const aeroRun = product([
  variant("black", "39"),
  variant("black", "40", false),
  variant("black", "41", true, "1990000"),
  variant("white", "40"),
]);

describe("ProductPurchase", () => {
  it("US-02: an out-of-stock size is greyed out and cannot be chosen", async () => {
    const user = userEvent.setup();
    renderWithProviders(<ProductPurchase product={aeroRun} />);

    const size40 = screen.getByRole("radio", { name: "40, hết hàng" });
    expect(size40).toBeDisabled();

    await user.click(size40);
    expect(size40).not.toBeChecked();
  });

  it("US-02: the keyboard skips an out-of-stock size", async () => {
    const user = userEvent.setup();
    renderWithProviders(<ProductPurchase product={aeroRun} />);
    await user.click(screen.getByRole("radio", { name: "39" }));

    await user.keyboard("{ArrowRight}");

    expect(screen.getByRole("radio", { name: "41" })).toBeChecked();
  });

  it("US-02: adding to cart without a size asks for a size", async () => {
    const user = userEvent.setup();
    renderWithProviders(<ProductPurchase product={aeroRun} />);

    await user.click(screen.getByRole("button", { name: "Thêm vào giỏ" }));

    expect(screen.getByRole("alert")).toHaveTextContent("Vui lòng chọn size.");
    expect(screen.getByRole("group", { name: "Size" })).toHaveAccessibleDescription("Vui lòng chọn size.");
  });

  it("clears the size message once a size is chosen and adds to the cart", async () => {
    const user = userEvent.setup();
    renderWithProviders(<ProductPurchase product={aeroRun} />);
    await user.click(screen.getByRole("button", { name: "Thêm vào giỏ" }));

    await user.click(screen.getByRole("radio", { name: "39" }));
    await user.click(screen.getByRole("button", { name: "Thêm vào giỏ" }));

    expect(screen.queryByRole("alert")).not.toBeInTheDocument();
    expect(await screen.findByText("Đã thêm vào giỏ.", { exact: false })).toBeVisible();
  });

  it("shows the starting price until a size is chosen, then the price of that variant", async () => {
    const user = userEvent.setup();
    renderWithProviders(<ProductPurchase product={aeroRun} />);
    expect(screen.getByText("Từ 1.790.000 ₫")).toBeInTheDocument();

    await user.click(screen.getByRole("radio", { name: "41" }));

    expect(screen.getByText("1.990.000 ₫")).toBeInTheDocument();
  });

  it("shows the sizes of the chosen colour, in shelf order", async () => {
    const user = userEvent.setup();
    renderWithProviders(<ProductPurchase product={aeroRun} />);

    const sizes = within("Size").map((radio) => radio.getAttribute("value"));
    expect(sizes).toEqual(["39", "40", "41"]);

    await user.click(screen.getByRole("radio", { name: "Trắng" }));
    expect(within("Size").map((radio) => radio.getAttribute("value"))).toEqual(["40"]);
  });

  it("drops the chosen size when the new colour does not have it in stock", async () => {
    const user = userEvent.setup();
    renderWithProviders(<ProductPurchase product={aeroRun} />);
    await user.click(screen.getByRole("radio", { name: "39" }));

    await user.click(screen.getByRole("radio", { name: "Trắng" }));

    expect(screen.getByText("Từ 1.790.000 ₫")).toBeInTheDocument();
    expect(within("Size").some((radio) => (radio as HTMLInputElement).checked)).toBe(false);
  });

  it("disables the button when every variant is sold out", () => {
    renderWithProviders(
      <ProductPurchase product={product([variant("black", "40", false), variant("black", "41", false)])} />,
    );

    expect(screen.getByRole("button", { name: "Hết hàng" })).toBeDisabled();
  });
});

function within(groupName: string): HTMLElement[] {
  const group = screen.getByRole("group", { name: groupName });
  return Array.from(group.querySelectorAll<HTMLElement>("input[type=radio]"));
}
