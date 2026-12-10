import type { ReactNode } from "react";

import {
  COLOR_OPTIONS,
  GENDER_OPTIONS,
  SIZE_OPTIONS,
  SORT_OPTIONS,
  type Option,
} from "../lib/filter-options";
import type { ProductSearch } from "../types";

const INPUT_CLASS = "rounded border px-2 py-1";

type ProductFiltersProps = {
  search: ProductSearch;
};

/**
 * Form GET: bấm "Lọc" thì trình duyệt mở `/products?...`. Không cần JavaScript, URL chia sẻ được, và đổi bộ lọc thì
 * về trang đầu (form không gửi `page`).
 */
export function ProductFilters({ search }: ProductFiltersProps) {
  return (
    <form action="/products" className="grid grid-cols-2 gap-4 text-sm md:grid-cols-4 lg:grid-cols-8">
      {search.category && <input type="hidden" name="category" value={search.category} />}

      <Field label="Tìm theo tên" className="col-span-2">
        <input name="q" type="search" defaultValue={search.q} className={INPUT_CLASS} />
      </Field>
      <SelectField
        label="Giới tính"
        name="gender"
        value={search.gender}
        options={GENDER_OPTIONS}
        anyLabel="Tất cả"
      />
      <SelectField label="Size" name="size" value={search.size} options={SIZE_OPTIONS} anyLabel="Tất cả" />
      <SelectField label="Màu" name="color" value={search.color} options={COLOR_OPTIONS} anyLabel="Tất cả" />
      <PriceField label="Giá từ (đ)" name="minPrice" value={search.minPrice} />
      <PriceField label="Giá đến (đ)" name="maxPrice" value={search.maxPrice} />
      <SelectField label="Sắp xếp" name="sort" value={search.sort} options={SORT_OPTIONS} />

      <button type="submit" className="self-end rounded bg-black px-4 py-1.5 text-white">
        Lọc
      </button>
    </form>
  );
}

type FieldProps = {
  label: string;
  className?: string;
  children: ReactNode;
};

function Field({ label, className = "", children }: FieldProps) {
  return (
    <label className={`flex flex-col gap-1 ${className}`}>
      {label}
      {children}
    </label>
  );
}

type SelectFieldProps = {
  label: string;
  name: string;
  value: string | undefined;
  options: Option[];
  /** Nhãn của lựa chọn "không lọc" (giá trị rỗng); bỏ trống nếu bắt buộc chọn một giá trị. */
  anyLabel?: string;
};

function SelectField({ label, name, value, options, anyLabel }: SelectFieldProps) {
  return (
    <Field label={label}>
      <select name={name} defaultValue={value ?? ""} className={INPUT_CLASS}>
        {anyLabel && <option value="">{anyLabel}</option>}
        {options.map((option) => (
          <option key={option.value} value={option.value}>
            {option.label}
          </option>
        ))}
      </select>
    </Field>
  );
}

type PriceFieldProps = {
  label: string;
  name: string;
  value: number | undefined;
};

function PriceField({ label, name, value }: PriceFieldProps) {
  return (
    <Field label={label}>
      <input name={name} type="number" min={0} step={10_000} defaultValue={value} className={INPUT_CLASS} />
    </Field>
  );
}
