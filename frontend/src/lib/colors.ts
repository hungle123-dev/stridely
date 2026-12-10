/** Màu của biến thể (giá trị trong API) kèm tên tiếng Việt và mã màu để vẽ ô chọn màu. */
export const COLORS = [
  { value: "black", label: "Đen", swatch: "#171717" },
  { value: "white", label: "Trắng", swatch: "#fafafa" },
  { value: "grey", label: "Xám", swatch: "#a3a3a3" },
  { value: "blue", label: "Xanh dương", swatch: "#2563eb" },
  { value: "navy", label: "Xanh navy", swatch: "#1e3a8a" },
  { value: "green", label: "Xanh lá", swatch: "#16a34a" },
  { value: "red", label: "Đỏ", swatch: "#dc2626" },
  { value: "pink", label: "Hồng", swatch: "#f472b6" },
  { value: "orange", label: "Cam", swatch: "#f97316" },
  { value: "yellow", label: "Vàng", swatch: "#facc15" },
  { value: "purple", label: "Tím", swatch: "#9333ea" },
  { value: "beige", label: "Be", swatch: "#e7dcc8" },
] as const satisfies readonly { value: string; label: string; swatch: string }[];

const BY_VALUE = new Map<string, (typeof COLORS)[number]>(COLORS.map((color) => [color.value, color]));

// Màu mới thêm ở backend mà chưa có ở đây thì vẫn hiện được, chỉ kém đẹp hơn
export function colorLabel(color: string): string {
  return BY_VALUE.get(color)?.label ?? color;
}

export function colorSwatch(color: string): string {
  return BY_VALUE.get(color)?.swatch ?? "#d4d4d4";
}
