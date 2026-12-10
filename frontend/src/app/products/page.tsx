import type { Metadata } from "next";

import { ProductCatalog } from "@/features/catalog";

export const metadata: Metadata = {
  title: "Sản phẩm | Stridely",
};

export default function ProductsPage({ searchParams }: PageProps<"/products">) {
  return (
    <main className="mx-auto w-full max-w-6xl flex-1 px-6 py-12">
      <h1 className="mb-8 text-3xl font-bold tracking-tight">Sản phẩm</h1>
      <ProductCatalog searchParams={searchParams} />
    </main>
  );
}
