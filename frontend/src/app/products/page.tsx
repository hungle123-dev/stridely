import type { Metadata } from "next";

import { Page } from "@/components/layout/page";
import { ProductListSection } from "@/features/catalog";

export const metadata: Metadata = {
  title: "Sản phẩm | Stridely",
};

export default function ProductsPage({ searchParams }: PageProps<"/products">) {
  return (
    <Page title="Sản phẩm">
      <ProductListSection searchParams={searchParams} />
    </Page>
  );
}
