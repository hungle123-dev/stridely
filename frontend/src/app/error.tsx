"use client";

/** Lỗi bất ngờ khi render trang (architecture.md mục 6.6). Không hiển thị chi tiết kỹ thuật cho người dùng. */
export default function ErrorPage({
  error,
  retry,
}: {
  error: Error & { digest?: string };
  retry: () => void;
}) {
  return (
    <main className="mx-auto max-w-xl flex-1 px-6 py-16">
      <h1 className="text-2xl font-semibold">Có lỗi xảy ra</h1>
      <p className="mt-2 text-neutral-600">Hãy thử lại. Nếu vẫn lỗi, gửi mã sau khi báo lỗi.</p>
      {error.digest && <p className="mt-2 font-mono text-sm text-neutral-500">Mã lỗi: {error.digest}</p>}
      <button
        type="button"
        onClick={() => retry()}
        className="mt-6 rounded bg-neutral-900 px-4 py-2 text-white"
      >
        Thử lại
      </button>
    </main>
  );
}
