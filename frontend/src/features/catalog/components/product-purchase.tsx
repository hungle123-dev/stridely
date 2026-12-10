"use client";

import { useState } from "react";

import { formatMoney } from "@/lib/money";

import { colorsOf, defaultColor, keepSizeAcrossColors, sizesOf } from "../lib/variant-selection";
import type { ProductDetail, ProductVariant } from "../types";
import { AddToCartButton } from "./add-to-cart-button";
import { ProductGallery } from "./product-gallery";
import { VariantPicker } from "./variant-picker";

const SIZE_ERROR_ID = "size-error";

type ProductPurchaseProps = {
  product: ProductDetail;
};

/** Phần cần tương tác của trang chi tiết: màu, size, giá, ảnh theo màu và nút thêm vào giỏ. */
export function ProductPurchase({ product }: ProductPurchaseProps) {
  const [color, setColor] = useState(() => defaultColor(product.variants));
  const [selected, setSelected] = useState<ProductVariant>();
  const [sizeMissing, setSizeMissing] = useState(false);

  const soldOut = product.variants.every((variant) => !variant.inStock);

  function changeColor(newColor: string) {
    setColor(newColor);
    setSelected(keepSizeAcrossColors(product.variants, selected, newColor));
  }

  function changeSize(variant: ProductVariant) {
    setSelected(variant);
    setSizeMissing(false);
  }

  return (
    <div className="grid gap-8 md:grid-cols-2">
      <ProductGallery productName={product.name} images={product.images} color={color} />

      <div className="flex flex-col gap-6">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">{product.name}</h1>
          <p className="mt-2 text-xl font-semibold">
            {selected ? formatMoney(selected.price) : `Từ ${formatMoney(product.priceFrom)}`}
          </p>
        </div>

        <VariantPicker
          colors={colorsOf(product.variants)}
          color={color}
          onColorChange={changeColor}
          sizes={sizesOf(product.variants, color)}
          selected={selected}
          onSizeChange={changeSize}
          sizeErrorId={sizeMissing ? SIZE_ERROR_ID : undefined}
        />

        {sizeMissing && (
          <p id={SIZE_ERROR_ID} role="alert" className="text-sm text-red-600">
            Vui lòng chọn size.
          </p>
        )}

        <AddToCartButton variant={selected} soldOut={soldOut} onMissingSize={() => setSizeMissing(true)} />

        {product.description && <p className="whitespace-pre-line text-neutral-700">{product.description}</p>}
      </div>
    </div>
  );
}
