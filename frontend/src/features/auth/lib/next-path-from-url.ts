import { safeNextPath } from "@/lib/safe-next-path";

/**
 * Trang quay về sau khi đăng nhập hoặc đăng ký. Đọc `?next=` lúc bấm gửi thay vì `useSearchParams` lúc render: form
 * không phụ thuộc URL nên Next.js dựng sẵn được cả trang, không phải bọc `<Suspense>`.
 */
export function nextPathFromUrl(): string {
  return safeNextPath(new URLSearchParams(window.location.search).get("next"));
}
