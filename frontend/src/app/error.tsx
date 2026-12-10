"use client";

import { Page } from "@/components/layout/page";
import { Button } from "@/components/ui/button";

type ErrorPageProps = {
  error: Error & { digest?: string };
  retry: () => void;
};

/** Lỗi bất ngờ khi render trang (architecture.md mục 6.6). Không hiển thị chi tiết kỹ thuật cho người dùng. */
export default function ErrorPage({ error, retry }: ErrorPageProps) {
  return (
    <Page title="Có lỗi xảy ra" width="medium">
      <p className="text-neutral-600">Hãy thử lại. Nếu vẫn lỗi, gửi mã sau khi báo lỗi.</p>
      {error.digest && <p className="mt-2 font-mono text-sm text-neutral-500">Mã lỗi: {error.digest}</p>}
      <Button className="mt-6" onClick={() => retry()}>
        Thử lại
      </Button>
    </Page>
  );
}
