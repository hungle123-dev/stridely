import { Suspense } from "react";

import { SectionErrorBoundary } from "@/components/section-error-boundary";

import { CategoryMenu } from "./category-menu";

export function CategorySection() {
  return (
    <SectionErrorBoundary message="Không tải được danh mục.">
      <Suspense fallback={<p className="text-sm text-neutral-500">Đang tải danh mục...</p>}>
        <CategoryMenu />
      </Suspense>
    </SectionErrorBoundary>
  );
}
