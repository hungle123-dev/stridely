import { getCategories } from "../api/get-categories";
import { CategoryNav } from "./category-nav";

/**
 * Component "nối dây" (Server Component): lấy dữ liệu rồi truyền cho component trình bày.
 * Không try/catch: lỗi đi tới error boundary ở `CategorySection` (coding-conventions mục 10, 11.3).
 */
export async function CategoryMenu() {
  return <CategoryNav categories={await getCategories()} />;
}
