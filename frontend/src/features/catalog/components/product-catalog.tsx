import { Suspense } from "react";

import { SectionErrorBoundary } from "@/components/section-error-boundary";

import { getProducts } from "../api/get-products";
import { parseProductSearch } from "../lib/product-search";
import type { ProductSearch } from "../types";
import { ProductFilters } from "./product-filters";
import { ProductGrid } from "./product-grid";
import { ProductPagination } from "./product-pagination";

type ProductCatalogProps = {
  searchParams: Promise<Record<string, string | string[] | undefined>>;
};

/**
 * Bộ lọc và kết quả đều phụ thuộc URL nên chỉ có lúc có request; phần còn lại của trang được dựng sẵn. Kết quả có
 * Suspense riêng để bộ lọc hiện ngay, không chờ API.
 */
export function ProductCatalog({ searchParams }: ProductCatalogProps) {
  return (
    <Suspense fallback={<p className="text-sm text-neutral-500">Đang tải...</p>}>
      <ProductCatalogContent searchParams={searchParams} />
    </Suspense>
  );
}

async function ProductCatalogContent({ searchParams }: ProductCatalogProps) {
  const search = parseProductSearch(await searchParams);

  return (
    <div className="flex flex-col gap-8">
      <ProductFilters search={search} />
      <SectionErrorBoundary message="Không tải được danh sách sản phẩm.">
        <Suspense fallback={<p className="text-sm text-neutral-500">Đang tải sản phẩm...</p>}>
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
