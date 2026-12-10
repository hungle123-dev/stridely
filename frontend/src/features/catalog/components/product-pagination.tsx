import Link from "next/link";

import { toQueryString } from "../lib/product-search";
import type { ProductSearch } from "../types";

type ProductPaginationProps = {
  search: ProductSearch;
  totalPages: number;
};

/** Giữ nguyên bộ lọc đang chọn. Trang trong URL đếm từ 0, hiển thị đếm từ 1. */
export function ProductPagination({ search, totalPages }: ProductPaginationProps) {
  if (totalPages <= 1) {
    return null;
  }

  const hrefFor = (page: number) => {
    const query = toQueryString({ ...search, page });
    return query ? `/products?${query}` : "/products";
  };
  const hasPrevious = search.page > 0;
  const hasNext = search.page < totalPages - 1;

  return (
    <nav aria-label="Phân trang" className="flex items-center justify-center gap-6 text-sm">
      {hasPrevious ? <Link href={hrefFor(search.page - 1)}>Trang trước</Link> : <span aria-hidden />}
      <span>
        Trang {search.page + 1}/{totalPages}
      </span>
      {hasNext ? <Link href={hrefFor(search.page + 1)}>Trang sau</Link> : <span aria-hidden />}
    </nav>
  );
}
