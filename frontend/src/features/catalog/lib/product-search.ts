import { z } from "zod";

import type { ProductSearch } from "../types";

type RawSearchParams = Record<string, string | string[] | undefined>;

const DEFAULTS = { sort: "newest", page: 0 } as const satisfies Pick<ProductSearch, "sort" | "page">;

// Giá trị trống hoặc sai thì bỏ qua: URL người dùng tự sửa không được làm hỏng trang
const optionalText = z.string().trim().min(1).max(100).optional().catch(undefined);

// Không dùng z.coerce: Number("") là 0, ô giá để trống sẽ thành "giá đến 0đ" và lọc mất mọi sản phẩm
const optionalAmount = z
  .string()
  .trim()
  .min(1)
  .transform(Number)
  .pipe(z.number().int().nonnegative())
  .optional()
  .catch(undefined);

const productSearchSchema = z.object({
  category: optionalText,
  gender: z.enum(["MEN", "WOMEN", "UNISEX", "KIDS"]).optional().catch(undefined),
  size: optionalText,
  color: optionalText,
  minPrice: optionalAmount,
  maxPrice: optionalAmount,
  q: optionalText,
  sort: z.enum(["newest", "price_asc", "price_desc"]).catch(DEFAULTS.sort),
  page: z.coerce.number().int().nonnegative().catch(DEFAULTS.page),
});

/** Đọc bộ lọc từ `searchParams` của trang `/products`. Tham số lặp lại (`?size=41&size=42`) thì lấy giá trị đầu. */
export function parseProductSearch(searchParams: RawSearchParams): ProductSearch {
  const firstValues = Object.fromEntries(
    Object.entries(searchParams).map(([key, value]) => [key, Array.isArray(value) ? value[0] : value]),
  );
  const search = productSearchSchema.parse(firstValues);

  // Khoảng giá ngược thì bỏ cả hai, thay vì để backend trả 400
  if (search.minPrice !== undefined && search.maxPrice !== undefined && search.minPrice > search.maxPrice) {
    return { ...search, minPrice: undefined, maxPrice: undefined };
  }
  return search;
}

/** Dùng cho cả URL của trang lẫn lời gọi API (tên tham số giống nhau). Bỏ giá trị trống và mặc định để URL gọn. */
export function toQueryString(search: ProductSearch): string {
  const params = new URLSearchParams();
  for (const [key, value] of Object.entries(search)) {
    const isDefault = DEFAULTS[key as keyof typeof DEFAULTS] === value;
    if (value !== undefined && !isDefault) {
      params.set(key, String(value));
    }
  }
  return params.toString();
}
