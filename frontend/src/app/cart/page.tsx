import type { Metadata } from "next";

import { Page } from "@/components/layout/page";
import { CartSection } from "@/features/cart";

export const metadata: Metadata = {
  title: "Giỏ hàng | Stridely",
};

export default function CartPage() {
  return (
    <Page title="Giỏ hàng" width="medium">
      <CartSection />
    </Page>
  );
}
