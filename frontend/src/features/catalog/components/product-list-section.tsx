import { Suspense } from "react";

import { Loading } from "@/components/ui/loading";
import { SectionErrorBoundary } from "@/components/ui/section-error-boundary";

import { getProducts } from "../api/get-products";
import { parseProductSearch } from "../lib/product-search";
import type { ProductSearch } from "../types";
import { ProductFilters } from "./product-filters";
import { ProductGrid } from "./product-grid";
import { ProductPagination } from "./product-pagination";

type ProductListSectionProps = {
  searchParams: Promise<Record<string, string | string[] | undefined>>;
};

/**
 * Bộ lọc và kết quả đều phụ thuộc URL nên chỉ có lúc có request; phần còn lại của trang được dựng sẵn. Kết quả có
 * Suspense riêng để bộ lọc hiện ngay, không chờ API.
 */
export function ProductListSection({ searchParams }: ProductListSectionProps) {
  return (
    <Suspense fallback={<Loading label="Đang tải..." />}>
      <ProductListContent searchParams={searchParams} />
    </Suspense>
  );
}

async function ProductListContent({ searchParams }: ProductListSectionProps) {
  const search = parseProductSearch(await searchParams);

  return (
    <div className="flex flex-col gap-8">
      <ProductFilters search={search} />
      <SectionErrorBoundary message="Không tải được danh sách sản phẩm.">
        <Suspense fallback={<Loading label="Đang tải sản phẩm..." />}>
          <ProductResults search={search} />
        </Suspense>
      </SectionErrorBoundary>
    </div>
  );
}

type ProductResultsProps = {
  search: ProductSearch;
};

async function ProductResults({ search }: ProductResultsProps) {
  const products = await getProducts(search);

  return (
    <div className="flex flex-col gap-8">
      <p className="text-sm text-neutral-500">{products.totalItems} sản phẩm</p>
      <ProductGrid products={products.items} />
      <ProductPagination search={search} totalPages={products.totalPages} />
    </div>
  );
}
