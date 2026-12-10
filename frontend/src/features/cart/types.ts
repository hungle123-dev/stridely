import type { Money } from "@/lib/money";

// Kiểu giao diện, tách khỏi kiểu API: API đổi tên trường thì chỉ sửa ở api/

/** Biến thể đủ để hiện một dòng giỏ. Khi chưa đăng nhập, giỏ tạm lưu đúng các trường này ở trình duyệt. */
export type CartVariant = {
  variantId: string;
  productName: string;
  productSlug: string;
  size: string;
  color: string;
  unitPrice: Money;
};

export type GuestCartItem = CartVariant & {
  quantity: number;
};

export type CartItem = GuestCartItem & {
  /** Chỉ giỏ tài khoản có: giao diện không tự tính tiền (lib/money.ts). */
  lineTotal?: Money;
  /** Tồn kho đủ cho số lượng của dòng; giỏ tạm luôn là `true` vì chưa hỏi backend. */
  inStock: boolean;
};

export type Cart = {
  items: CartItem[];
  subtotal: Money;
};
