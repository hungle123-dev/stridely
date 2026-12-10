import Link from "next/link";
import type { ReactNode } from "react";

type SiteHeaderProps = {
  // Truyền từ `app/layout.tsx` vì `components/` không được import feature (architecture.md mục 6.3)
  cartLink: ReactNode;
  userMenu: ReactNode;
};

export function SiteHeader({ cartLink, userMenu }: SiteHeaderProps) {
  return (
    <header className="border-b border-neutral-200">
      <div className="mx-auto flex w-full max-w-6xl items-center justify-between px-6 py-4">
        <Link href="/" className="text-lg font-bold tracking-tight">
          Stridely
        </Link>
        <div className="flex items-center gap-6">
          {cartLink}
          {userMenu}
        </div>
      </div>
    </header>
  );
}
