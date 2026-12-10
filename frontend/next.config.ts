import type { NextConfig } from "next";

const isDev = process.env.NODE_ENV === "development";

/**
 * Content Security Policy (G8.01 mục 6.4): nếu lỡ có lỗ XSS, script lạ cũng không tải được từ domain khác và không gửi
 * dữ liệu đi đâu ngoài site của ta. API cùng origin qua Nginx (ADR-0005), nên `connect-src 'self'` là đủ.
 *
 * Đánh đổi: `script-src` còn `'unsafe-inline'` vì Next.js chèn script inline để nạp trang. Bỏ được bằng nonce, nhưng
 * nonce bắt mọi trang render lúc có request, mất phần dựng sẵn của Cache Components. Ta không chèn HTML từ người dùng
 * (không `dangerouslySetInnerHTML`), nên giữ dựng sẵn. `'unsafe-eval'` chỉ có lúc dev (React dùng để hiện lỗi).
 */
const contentSecurityPolicy = [
  "default-src 'self'",
  `script-src 'self' 'unsafe-inline'${isDev ? " 'unsafe-eval'" : ""}`,
  "style-src 'self' 'unsafe-inline'",
  "img-src 'self' blob: data:",
  "font-src 'self'",
  "connect-src 'self'",
  "object-src 'none'",
  "base-uri 'self'",
  "form-action 'self'",
  "frame-ancestors 'none'",
].join("; ");

const nextConfig: NextConfig = {
  cacheComponents: true,
  partialPrefetching: true,
  turbopack: {
    rules: {
      "*.css": {
        loaders: ["@tailwindcss/turbopack"],
        as: "*.css",
      },
    },
  },
  async headers() {
    return [
      {
        source: "/(.*)",
        headers: [
          { key: "Content-Security-Policy", value: contentSecurityPolicy },
          { key: "X-Content-Type-Options", value: "nosniff" },
          { key: "Referrer-Policy", value: "strict-origin-when-cross-origin" },
        ],
      },
    ];
  },
};

export default nextConfig;
