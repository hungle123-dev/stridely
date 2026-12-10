// Kiểu giao diện, tách khỏi kiểu API: API đổi tên trường thì chỉ sửa ở api/
export type User = {
  id: string;
  email: string;
  fullName: string;
  role: string;
};
