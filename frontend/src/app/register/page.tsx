import type { Metadata } from "next";
import Link from "next/link";

import { Page } from "@/components/layout/page";
import { RegisterForm } from "@/features/auth";

export const metadata: Metadata = {
  title: "Đăng ký | Stridely",
};

export default function RegisterPage() {
  return (
    <Page title="Tạo tài khoản" width="narrow">
      <RegisterForm />
      <p className="mt-6 text-sm text-neutral-600">
        Đã có tài khoản?{" "}
        <Link href="/login" className="font-semibold text-neutral-900 hover:underline">
          Đăng nhập
        </Link>
      </p>
    </Page>
  );
}
