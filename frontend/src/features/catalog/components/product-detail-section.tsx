import Link from "next/link";
import { notFound } from "next/navigation";
import { Suspense } from "react";

import { Loading } from "@/components/ui/loading";
import { SectionErrorBoundary } from "@/components/ui/section-error-boundary";

import { getProduct } from "../api/get-product";
import { ProductPurchase } from "./product-purchase";

type ProductDetailSectionProps = {
  params: Promise<{ slug: string }>;
};

/**
 * Trang chi tiết sản phẩm (US-02). Lấy lúc có request, không cache vì có cờ còn hàng (architecture.md mục 6.4).
 *
 * Không tìm thấy thì `notFound()`. Vì phần khung trang đã gửi trước (Cache Components), HTTP status vẫn là 200; Next.js
 * thêm `<meta name="robots" content="noindex">` nên công cụ tìm kiếm không lập chỉ mục trang đó.
 */
export function ProductDetailSection({ params }: ProductDetailSectionProps) {
  return (
    <SectionErrorBoundary message="Không tải được sản phẩm.">
      <Suspense fallback={<Loading label="Đang tải sản phẩm..." />}>
        <ProductDetailContent params={params} />
      </Suspense>
    </SectionErrorBoundary>
  );
}

async function ProductDetailContent({ params }: ProductDetailSectionProps) {
  const { slug } = await params;
  const product = await getProduct(slug);
  if (!product) {
    notFound();
  }

  return (
    <div className="flex flex-col gap-6">
      <nav aria-label="Breadcrumb" className="text-sm text-neutral-500">
        <Link href="/products" className="hover:underline">
          Sản phẩm
        </Link>
        {" / "}
        <Link
          href={`/products?category=${encodeURIComponent(product.categorySlug)}`}
          className="hover:underline"
        >
          {product.categoryName}
        </Link>
      </nav>
      <ProductPurchase product={product} />
    </div>
  );
}
