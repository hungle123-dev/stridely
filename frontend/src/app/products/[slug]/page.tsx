import type { Metadata } from "next";

import { Page } from "@/components/layout/page";
import { getProductMetadata, ProductDetailSection } from "@/features/catalog";

export async function generateMetadata({ params }: PageProps<"/products/[slug]">): Promise<Metadata> {
  const { slug } = await params;
  return getProductMetadata(slug);
}

export default function ProductPage({ params }: PageProps<"/products/[slug]">) {
  return (
    <Page>
      <ProductDetailSection params={params} />
    </Page>
  );
}
