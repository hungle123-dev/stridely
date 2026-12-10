/** Tiền như API trả về: `amount` là chuỗi số nguyên đơn vị nhỏ nhất (đồng), tránh sai số số thực (api.md mục 1). */
export type Money = {
  amount: string;
  currency: string;
};

/** Hiển thị theo kiểu Việt Nam: "1.890.000 ₫". Chỉ để hiển thị; giao diện không tự tính tiền. */
export function formatMoney(money: Money): string {
  return new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: money.currency,
    maximumFractionDigits: 0,
  }).format(Number(money.amount));
}
