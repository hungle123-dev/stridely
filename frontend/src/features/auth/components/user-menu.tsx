"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { Suspense } from "react";

import { Button } from "@/components/ui/button";

import { useMe } from "../api/get-me";
import { useLogOut } from "../api/log-out";

const AUTH_PATHS = ["/login", "/register"];

/**
 * Góc phải header. Bọc `<Suspense>` vì `usePathname` trên route có tham số động (`/products/[slug]`) chỉ biết lúc có
 * request (Cache Components).
 */
export function UserMenu() {
  return (
    <Suspense fallback={<UserMenuPlaceholder />}>
      <UserMenuContent />
    </Suspense>
  );
}

function UserMenuContent() {
  const pathname = usePathname();
  const me = useMe();
  const logOut = useLogOut();

  if (me.isPending) {
    return <UserMenuPlaceholder />;
  }

  if (!me.data) {
    const query =
      pathname === "/" || AUTH_PATHS.includes(pathname) ? "" : `?next=${encodeURIComponent(pathname)}`;
    return (
      <nav aria-label="Tài khoản" className="flex gap-4 text-sm">
        <Link href={`/login${query}`} className="hover:underline">
          Đăng nhập
        </Link>
        <Link href={`/register${query}`} className="font-semibold hover:underline">
          Đăng ký
        </Link>
      </nav>
    );
  }

  return (
    <div className="flex items-center gap-4 text-sm">
      <span>
        Xin chào, <span className="font-semibold">{me.data.fullName}</span>
      </span>
      <Button variant="link" onClick={() => logOut.mutate()} disabled={logOut.isPending}>
        Đăng xuất
      </Button>
      {logOut.isError && (
        <span role="alert" className="text-red-600">
          Đăng xuất không thành công, hãy thử lại.
        </span>
      )}
    </div>
  );
}

/** Giữ chỗ để header không nhảy khi chưa biết người dùng là ai. */
function UserMenuPlaceholder() {
  return <div aria-hidden className="h-5 w-32" />;
}
