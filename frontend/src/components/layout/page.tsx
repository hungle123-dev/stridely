import type { ReactNode } from "react";

const WIDTHS = {
  narrow: "max-w-sm",
  medium: "max-w-xl",
  wide: "max-w-6xl",
};

type PageProps = {
  /** Bỏ trống khi tiêu đề phụ thuộc dữ liệu (trang sản phẩm tự đặt `<h1>`). */
  title?: string;
  description?: string;
  width?: keyof typeof WIDTHS;
  children?: ReactNode;
};

/** Khung chung của mọi trang: cùng lề, cùng cỡ tiêu đề. */
export function Page({ title, description, width = "wide", children }: PageProps) {
  return (
    <main className={`mx-auto w-full flex-1 px-6 py-12 ${WIDTHS[width]}`}>
      {title && (
        <div className="mb-8">
          <h1 className="text-3xl font-bold tracking-tight">{title}</h1>
          {description && <p className="mt-2 text-neutral-600">{description}</p>}
        </div>
      )}
      {children}
    </main>
  );
}
