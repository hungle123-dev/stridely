import Link from "next/link";
import type { ReactNode } from "react";

type SiteHeaderProps = {
  /** Truyền từ `app/layout.tsx` vì `components/` không được import feature (architecture.md mục 6.3). */
  userMenu: ReactNode;
};

export function SiteHeader({ userMenu }: SiteHeaderProps) {
  return (
    <header className="border-b border-neutral-200">
      <div className="mx-auto flex w-full max-w-6xl items-center justify-between px-6 py-4">
        <Link href="/" className="text-lg font-bold tracking-tight">
          Stridely
        </Link>
        {userMenu}
      </div>
    </header>
  );
}
