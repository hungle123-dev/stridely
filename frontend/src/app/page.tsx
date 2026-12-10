import { Page } from "@/components/layout/page";
import { CategorySection } from "@/features/catalog";

export default function HomePage() {
  return (
    <Page title="Stridely" description="Giày và đồ thể thao.">
      <CategorySection />
    </Page>
  );
}
