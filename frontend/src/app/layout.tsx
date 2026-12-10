import type { Metadata } from "next";
import { Be_Vietnam_Pro } from "next/font/google";

import { SiteHeader } from "@/components/layout/site-header";
import { UserMenu } from "@/features/auth";
import { CartLink } from "@/features/cart";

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
          <SiteHeader cartLink={<CartLink />} userMenu={<UserMenu />} />
          {children}
        </Providers>
      </body>
    </html>
  );
}
