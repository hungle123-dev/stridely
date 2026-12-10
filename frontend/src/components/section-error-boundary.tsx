"use client";

import { catchError, type ErrorInfo } from "next/error";

type SectionErrorProps = {
  /** Câu báo lỗi cho người dùng, ví dụ "Không tải được danh mục." */
  message: string;
};

/**
 * Lỗi của một phần trang thì báo tại chỗ, phần còn lại vẫn dùng được. Dùng `catchError` thay vì try/catch để không
 * nuốt tín hiệu nội bộ của Next.js (prerender, notFound, redirect).
 */
function SectionError({ message }: SectionErrorProps, { retry }: ErrorInfo) {
  return (
    <div role="alert" className="text-sm text-red-600">
      {message}{" "}
      <button type="button" onClick={() => retry()} className="underline">
        Thử lại
      </button>
    </div>
  );
}

export const SectionErrorBoundary = catchError(SectionError);
