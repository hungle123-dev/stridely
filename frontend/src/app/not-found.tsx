import Link from "next/link";

export default function NotFound() {
  return (
    <main className="mx-auto max-w-xl flex-1 px-6 py-16">
      <h1 className="text-2xl font-semibold">Không tìm thấy trang</h1>
      <Link href="/" className="mt-6 inline-block underline">
        Về trang chủ
      </Link>
    </main>
  );
}
