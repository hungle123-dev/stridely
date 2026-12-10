import { CategorySection } from "@/features/catalog";

export default function HomePage() {
  return (
    <main className="mx-auto w-full max-w-5xl flex-1 px-6 py-16">
      <h1 className="text-4xl font-bold tracking-tight">Stridely</h1>
      <p className="mt-3 text-neutral-600">Giày và đồ thể thao. Bản 0: walking skeleton.</p>

      <section className="mt-12">
        <CategorySection />
      </section>
    </main>
  );
}
