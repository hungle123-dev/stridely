import Link from "next/link";

import type { CategoryNode } from "../types";

type CategoryNavProps = {
  categories: CategoryNode[];
};

/** Component trình bày: chỉ nhận props, không gọi API (coding-conventions mục 11.3). */
export function CategoryNav({ categories }: CategoryNavProps) {
  if (categories.length === 0) {
    return <p className="text-sm text-neutral-500">Chưa có danh mục nào.</p>;
  }

  return (
    <nav aria-label="Danh mục sản phẩm">
      <ul className="grid gap-6 sm:grid-cols-3">
        {categories.map((category) => (
          <li key={category.slug}>
            <h2 className="text-lg font-semibold">
              <Link href={categoryHref(category)}>{category.name}</Link>
            </h2>
            {category.children.length > 0 && (
              <ul className="mt-2 space-y-1 text-neutral-600">
                {category.children.map((child) => (
                  <li key={child.slug}>
                    <Link href={categoryHref(child)}>{child.name}</Link>
                  </li>
                ))}
              </ul>
            )}
          </li>
        ))}
      </ul>
    </nav>
  );
}

function categoryHref(category: CategoryNode): string {
  return `/products?category=${encodeURIComponent(category.slug)}`;
}
