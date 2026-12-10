import type { Money } from "@/lib/money";

// Kiểu giao diện, tách khỏi kiểu API: API đổi tên trường thì chỉ sửa ở api/
export type CategoryNode = {
  slug: string;
  name: string;
  children: CategoryNode[];
};

export type ProductSummary = {
  slug: string;
  name: string;
  categoryName: string;
  priceFrom: Money;
  inStock: boolean;
};

export type ProductPage = {
  items: ProductSummary[];
  page: number;
  totalItems: number;
  totalPages: number;
};

export type ProductVariant = {
  id: string;
  sku: string;
  size: string;
  color: string;
  price: Money;
  inStock: boolean;
};

export type ProductImage = {
  url: string;
  /** `null` là ảnh chung cho mọi màu. */
  color: string | null;
};

export type ProductDetail = {
  slug: string;
  name: string;
  description: string;
  categorySlug: string;
  categoryName: string;
  priceFrom: Money;
  images: ProductImage[];
  /** Luôn có ít nhất một biến thể (backend bảo đảm). */
  variants: ProductVariant[];
};

export type ProductSort = "newest" | "price_asc" | "price_desc";

/** Bộ lọc đang chọn, đọc từ URL. Trường không có nghĩa là không lọc. */
export type ProductSearch = {
  category?: string;
  gender?: string;
  size?: string;
  color?: string;
  minPrice?: number;
  maxPrice?: number;
  q?: string;
  sort: ProductSort;
  page: number;
};
