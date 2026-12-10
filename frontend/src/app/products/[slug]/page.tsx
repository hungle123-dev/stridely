import type { Metadata } from "next";

import { getProductMetadata, ProductDetail } from "@/features/catalog";

export async function generateMetadata({ params }: PageProps<"/products/[slug]">): Promise<Metadata> {
  const { slug } = await params;
  return getProductMetadata(slug);
}

export default function ProductPage({ params }: PageProps<"/products/[slug]">) {
  return (
    <main className="mx-auto w-full max-w-6xl flex-1 px-6 py-12">
      <ProductDetail params={params} />
    </main>
  );
}
