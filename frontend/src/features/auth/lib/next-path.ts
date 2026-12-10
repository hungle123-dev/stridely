/**
 * Trang quay về sau khi đăng nhập (`?next=`). Chỉ nhận đường dẫn trong site: không thì link
 * `/login?next=https://evil.example` đưa người dùng sang trang giả ngay sau khi đăng nhập (open redirect).
 * `//evil.example` và `/\evil.example` cũng bị trình duyệt hiểu là domain khác.
 */
export function safeNextPath(value: string | null | undefined): string {
  if (!value || !value.startsWith("/") || value.startsWith("//") || value.startsWith("/\\")) {
    return "/";
  }
  return value;
}

/**
 * Đọc `?next=` lúc bấm gửi, không dùng `useSearchParams` lúc render: form không phụ thuộc URL nên Next.js dựng sẵn
 * được cả trang mà không cần `<Suspense>`.
 */
export function nextPathFromUrl(): string {
  return safeNextPath(new URLSearchParams(window.location.search).get("next"));
}
