import { getCategories } from "../api/get-categories";
import { CategoryNav } from "./category-nav";

/** Không try/catch: lỗi đi tới error boundary ở `CategorySection` (coding-conventions mục 10). */
export async function CategoryMenu() {
  return <CategoryNav categories={await getCategories()} />;
}
