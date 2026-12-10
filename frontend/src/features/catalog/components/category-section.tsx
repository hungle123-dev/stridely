import { Suspense } from "react";

import { Loading } from "@/components/ui/loading";
import { SectionErrorBoundary } from "@/components/ui/section-error-boundary";

import { CategoryMenu } from "./category-menu";

export function CategorySection() {
  return (
    <SectionErrorBoundary message="Không tải được danh mục.">
      <Suspense fallback={<Loading label="Đang tải danh mục..." />}>
        <CategoryMenu />
      </Suspense>
    </SectionErrorBoundary>
  );
}
