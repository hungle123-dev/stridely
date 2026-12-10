/** Kiểu giao diện, tách khỏi kiểu API: API đổi tên trường thì chỉ sửa ở `api/` (architecture.md mục 6.3). */
export type CategoryNode = {
  slug: string;
  name: string;
  children: CategoryNode[];
};
