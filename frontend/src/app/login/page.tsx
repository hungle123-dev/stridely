import type { Metadata } from "next";
import Link from "next/link";

import { Page } from "@/components/layout/page";
import { LogInForm } from "@/features/auth";

export const metadata: Metadata = {
  title: "Đăng nhập | Stridely",
};

export default function LogInPage() {
  return (
    <Page title="Đăng nhập" width="narrow">
      <LogInForm />
      <p className="mt-6 text-sm text-neutral-600">
        Chưa có tài khoản?{" "}
        <Link href="/register" className="font-semibold text-neutral-900 hover:underline">
          Đăng ký
        </Link>
      </p>
    </Page>
  );
}
