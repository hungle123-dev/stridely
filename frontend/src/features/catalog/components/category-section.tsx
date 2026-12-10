import { Suspense } from "react";

import { CategoryMenu } from "./category-menu";
import { CategoryMenuErrorBoundary } from "./category-menu-error-boundary";

/**
 * Menu danh mục kèm trạng thái loading và lỗi.
 *
 * Dữ liệu lấy lúc có request (không `'use cache'`), nên `<Suspense>` là bắt buộc. Nhờ vậy `next build` không cần
 * backend chạy, và phần còn lại của trang được dựng sẵn. Chiến lược cache cho danh mục, sản phẩm sẽ chốt ở US-01.
 */
export function CategorySection() {
  return (
    <CategoryMenuErrorBoundary>
      <Suspense fallback={<p className="text-sm text-neutral-500">Đang tải danh mục...</p>}>
        <CategoryMenu />
      </Suspense>
    </CategoryMenuErrorBoundary>
  );
}
