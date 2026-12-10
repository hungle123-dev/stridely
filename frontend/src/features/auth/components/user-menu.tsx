"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";

import { useMe } from "../api/get-me";
import { useLogOut } from "../api/log-out";

const AUTH_PATHS = ["/login", "/register"];

/** Góc phải header: khách thấy link đăng nhập, người đã đăng nhập thấy tên và nút đăng xuất. */
export function UserMenu() {
  const pathname = usePathname();
  const { data: user, isPending } = useMe();
  const logOut = useLogOut();

  if (isPending) {
    return <UserMenuPlaceholder />;
  }

  if (!user) {
    // Đăng nhập xong thì quay lại trang đang xem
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
        Xin chào, <span className="font-semibold">{user.fullName}</span>
      </span>
      <button
        type="button"
        onClick={() => logOut.mutate()}
        disabled={logOut.isPending}
        className="hover:underline disabled:opacity-60"
      >
        Đăng xuất
      </button>
      {logOut.isError && (
        <span role="alert" className="text-red-600">
          Đăng xuất không thành công, hãy thử lại.
        </span>
      )}
    </div>
  );
}

/** Giữ chỗ cùng chiều cao để header không nhảy khi biết người dùng là ai. */
export function UserMenuPlaceholder() {
  return <div aria-hidden className="h-5 w-32" />;
}
