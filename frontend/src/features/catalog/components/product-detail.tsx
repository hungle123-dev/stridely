import Link from "next/link";
import { notFound } from "next/navigation";
import { Suspense } from "react";

import { SectionErrorBoundary } from "@/components/section-error-boundary";

import { getProduct } from "../api/get-product";
import { ProductPurchase } from "./product-purchase";

type ProductDetailProps = {
  params: Promise<{ slug: string }>;
};

/**
 * Trang chi tiết sản phẩm (US-02). Lấy lúc có request, không cache vì có cờ còn hàng (architecture.md mục 6.4).
 *
 * Không tìm thấy thì `notFound()`. Vì phần khung trang đã gửi trước (Cache Components), HTTP status vẫn là 200; Next.js
 * thêm `<meta name="robots" content="noindex">` nên công cụ tìm kiếm không lập chỉ mục trang đó.
 */
export function ProductDetail({ params }: ProductDetailProps) {
  return (
    <SectionErrorBoundary message="Không tải được sản phẩm.">
      <Suspense fallback={<p className="text-sm text-neutral-500">Đang tải sản phẩm...</p>}>
        <ProductDetailContent params={params} />
      </Suspense>
    </SectionErrorBoundary>
  );
}

async function ProductDetailContent({ params }: ProductDetailProps) {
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
        <Link href={`/products?category=${product.categorySlug}`} className="hover:underline">
          {product.categoryName}
        </Link>
      </nav>
      <ProductPurchase product={product} />
    </div>
  );
}
