"use client";

import { catchError, type ErrorInfo } from "next/error";

import { Button } from "./button";

type SectionErrorProps = {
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
      <Button variant="link" onClick={() => retry()}>
        Thử lại
      </Button>
    </div>
  );
}

export const SectionErrorBoundary = catchError(SectionError);
