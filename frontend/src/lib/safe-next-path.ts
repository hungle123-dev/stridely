/**
 * Đường dẫn quay về sau khi đăng nhập (`/login?next=...`). Chỉ nhận đường dẫn trong site: không thì kẻ xấu gửi link
 * `/login?next=https://evil.example` để đưa người dùng sang trang giả ngay sau khi đăng nhập (open redirect).
 * `//evil.example` và `/\evil.example` cũng bị trình duyệt hiểu là domain khác.
 */
export function safeNextPath(value: string | null | undefined): string {
  if (!value || !value.startsWith("/") || value.startsWith("//") || value.startsWith("/\\")) {
    return "/";
  }
  return value;
}
