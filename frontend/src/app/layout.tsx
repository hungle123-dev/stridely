import type { Metadata } from "next";
import { Be_Vietnam_Pro } from "next/font/google";
import { Suspense } from "react";

import { SiteHeader } from "@/components/layout/site-header";
import { UserMenu, UserMenuPlaceholder } from "@/features/auth";

import "./globals.css";
import { Providers } from "./providers";

const beVietnamPro = Be_Vietnam_Pro({
  variable: "--font-be-vietnam-pro",
  subsets: ["vietnamese", "latin"],
  weight: ["400", "600", "700"],
});

export const metadata: Metadata = {
  title: "Stridely",
  description: "Cửa hàng giày và đồ thể thao (project portfolio)",
};

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html lang="vi" className={`${beVietnamPro.variable} h-full antialiased`}>
      <body className="flex min-h-full flex-col">
        <Providers>
          <SiteHeader
            userMenu={
              // usePathname trên route có tham số động (/products/[slug]) chỉ biết lúc có request (Cache Components)
              <Suspense fallback={<UserMenuPlaceholder />}>
                <UserMenu />
              </Suspense>
            }
          />
          {children}
        </Providers>
      </body>
    </html>
  );
}
