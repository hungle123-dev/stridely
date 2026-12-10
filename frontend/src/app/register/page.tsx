import type { Metadata } from "next";
import Link from "next/link";

import { RegisterForm } from "@/features/auth";

export const metadata: Metadata = {
  title: "Đăng ký | Stridely",
};

export default function RegisterPage() {
  return (
    <main className="mx-auto w-full max-w-sm flex-1 px-6 py-16">
      <h1 className="mb-8 text-3xl font-bold tracking-tight">Tạo tài khoản</h1>
      <RegisterForm />
      <p className="mt-6 text-sm text-neutral-600">
        Đã có tài khoản?{" "}
        <Link href="/login" className="font-semibold text-neutral-900 hover:underline">
          Đăng nhập
        </Link>
      </p>
    </main>
  );
}
