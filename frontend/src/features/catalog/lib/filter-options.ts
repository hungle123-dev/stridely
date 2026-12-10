import type { ProductSort } from "../types";

export type Option<T extends string = string> = {
  value: T;
  label: string;
};

// Danh sách cố định cho bản 1. Khi catalog lớn hơn, lấy từ API để chỉ hiện size, màu đang có hàng.
export const SIZE_OPTIONS: Option[] = ["39", "40", "41", "42", "43", "44", "S", "M", "L", "XL"].map(
  (size) => ({
    value: size,
    label: size,
  }),
);

export const COLOR_OPTIONS: Option[] = [
  { value: "black", label: "Đen" },
  { value: "white", label: "Trắng" },
  { value: "grey", label: "Xám" },
  { value: "blue", label: "Xanh dương" },
  { value: "navy", label: "Xanh navy" },
  { value: "green", label: "Xanh lá" },
  { value: "red", label: "Đỏ" },
  { value: "pink", label: "Hồng" },
  { value: "orange", label: "Cam" },
  { value: "yellow", label: "Vàng" },
  { value: "purple", label: "Tím" },
  { value: "beige", label: "Be" },
];

export const GENDER_OPTIONS: Option[] = [
  { value: "MEN", label: "Nam" },
  { value: "WOMEN", label: "Nữ" },
  { value: "UNISEX", label: "Unisex" },
  { value: "KIDS", label: "Trẻ em" },
];

export const SORT_OPTIONS: Option<ProductSort>[] = [
  { value: "newest", label: "Mới nhất" },
  { value: "price_asc", label: "Giá tăng dần" },
  { value: "price_desc", label: "Giá giảm dần" },
];
