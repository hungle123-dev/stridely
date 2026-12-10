import type { Metadata } from "next";
import Link from "next/link";

import { LogInForm } from "@/features/auth";

export const metadata: Metadata = {
  title: "Đăng nhập | Stridely",
};

export default function LogInPage() {
  return (
    <main className="mx-auto w-full max-w-sm flex-1 px-6 py-16">
      <h1 className="mb-8 text-3xl font-bold tracking-tight">Đăng nhập</h1>
      <LogInForm />
      <p className="mt-6 text-sm text-neutral-600">
        Chưa có tài khoản?{" "}
        <Link href="/register" className="font-semibold text-neutral-900 hover:underline">
          Đăng ký
        </Link>
      </p>
    </main>
  );
}
