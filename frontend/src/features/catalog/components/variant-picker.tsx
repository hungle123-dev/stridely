"use client";

import { colorLabel, colorSwatch } from "../lib/colors";
import type { ProductVariant } from "../types";

type VariantPickerProps = {
  colors: string[];
  color: string;
  onColorChange: (color: string) => void;
  /** Biến thể của màu đang chọn, đã sắp theo size. */
  sizes: ProductVariant[];
  selected: ProductVariant | undefined;
  onSizeChange: (variant: ProductVariant) => void;
  /** id của thông báo lỗi chọn size, để trình đọc màn hình đọc kèm nhóm size. */
  sizeErrorId?: string;
};

/**
 * Chọn màu rồi chọn size, bằng radio thật: bàn phím và trình đọc màn hình dùng được sẵn. Size hết hàng là radio
 * `disabled`: mờ, gạch ngang, không chọn được bằng chuột lẫn bàn phím (US-02).
 */
export function VariantPicker({
  colors,
  color,
  onColorChange,
  sizes,
  selected,
  onSizeChange,
  sizeErrorId,
}: VariantPickerProps) {
  return (
    <div className="flex flex-col gap-6">
      <fieldset>
        <legend className="mb-2 text-sm font-semibold">Màu: {colorLabel(color)}</legend>
        <div className="flex flex-wrap gap-2">
          {colors.map((value) => (
            <label key={value} className="cursor-pointer">
              <input
                type="radio"
                name="color"
                value={value}
                checked={value === color}
                onChange={() => onColorChange(value)}
                className="peer sr-only"
              />
              <span
                title={colorLabel(value)}
                className="block size-9 rounded-full border-2 border-neutral-200 peer-checked:border-neutral-900 peer-focus-visible:ring-2 peer-focus-visible:ring-neutral-900 peer-focus-visible:ring-offset-2"
                style={{ backgroundColor: colorSwatch(value) }}
              />
              <span className="sr-only">{colorLabel(value)}</span>
            </label>
          ))}
        </div>
      </fieldset>

      <fieldset aria-describedby={sizeErrorId}>
        <legend className="mb-2 text-sm font-semibold">Size</legend>
        <div className="grid grid-cols-4 gap-2 sm:grid-cols-6">
          {sizes.map((variant) => (
            <label key={variant.id} className={variant.inStock ? "cursor-pointer" : "cursor-not-allowed"}>
              <input
                type="radio"
                name="size"
                value={variant.size}
                checked={variant.id === selected?.id}
                disabled={!variant.inStock}
                aria-label={variant.inStock ? variant.size : `${variant.size}, hết hàng`}
                onChange={() => onSizeChange(variant)}
                className="peer sr-only"
              />
              <span className="block rounded border py-2 text-center text-sm peer-checked:border-neutral-900 peer-checked:bg-neutral-900 peer-checked:text-white peer-focus-visible:ring-2 peer-focus-visible:ring-neutral-900 peer-focus-visible:ring-offset-2 peer-disabled:bg-neutral-50 peer-disabled:text-neutral-300 peer-disabled:line-through">
                {variant.size}
              </span>
            </label>
          ))}
        </div>
      </fieldset>
    </div>
  );
}
