import { z } from "zod";

import type { ProductSearch } from "../types";

type RawSearchParams = Record<string, string | string[] | undefined>;

const DEFAULTS = { sort: "newest", page: 0 } as const satisfies Pick<ProductSearch, "sort" | "page">;

// Giá trị trống hoặc sai thì bỏ qua: URL người dùng tự sửa không được làm hỏng trang. Mọi giá trị giữ lại phải qua
// được kiểm tra của backend (ProductSearchRequest.java), nếu không backend trả 400 và trang chỉ còn thông báo lỗi.
const optionalText = (maxLength: number, pattern?: RegExp) => {
  const text = z.string().trim().min(1).max(maxLength);
  return (pattern ? text.regex(pattern) : text).optional().catch(undefined);
};

const SLUG = /^[a-z0-9]+(-[a-z0-9]+)*$/;
const COLOR = /^[a-z]+(-[a-z]+)*$/;
const MAX_JAVA_INT = 2_147_483_647;

// Không dùng z.coerce: Number("") là 0, ô giá để trống sẽ thành "giá đến 0đ" và lọc mất mọi sản phẩm
const optionalAmount = z
  .string()
  .trim()
  .min(1)
  .transform(Number)
  .pipe(z.number().int().nonnegative().max(Number.MAX_SAFE_INTEGER))
  .optional()
  .catch(undefined);

const productSearchSchema = z.object({
  category: optionalText(100, SLUG),
  gender: z.enum(["MEN", "WOMEN", "UNISEX", "KIDS"]).optional().catch(undefined),
  size: optionalText(10),
  color: optionalText(30, COLOR),
  minPrice: optionalAmount,
  maxPrice: optionalAmount,
  q: optionalText(100),
  sort: z.enum(["newest", "price_asc", "price_desc"]).catch(DEFAULTS.sort),
  page: z.coerce.number().int().nonnegative().max(MAX_JAVA_INT).catch(DEFAULTS.page),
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
