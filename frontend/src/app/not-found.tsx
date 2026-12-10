import Link from "next/link";

import { Page } from "@/components/layout/page";

export default function NotFound() {
  return (
    <Page title="Không tìm thấy trang" width="medium">
      <Link href="/" className="underline">
        Về trang chủ
      </Link>
    </Page>
  );
}
