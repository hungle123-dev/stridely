"use client";

import { catchError, type ErrorInfo } from "next/error";

/**
 * Menu là một phần của trang: lỗi thì báo tại chỗ, không làm hỏng cả trang.
 * Dùng `catchError` thay vì try/catch để không nuốt tín hiệu nội bộ của Next.js (prerender, notFound, redirect).
 */
function CategoryMenuError(_props: object, { retry }: ErrorInfo) {
  return (
    <div role="alert" className="text-sm text-red-600">
      Không tải được danh mục.{" "}
      <button type="button" onClick={() => retry()} className="underline">
        Thử lại
      </button>
    </div>
  );
}

export const CategoryMenuErrorBoundary = catchError(CategoryMenuError);
