import { useSyncExternalStore } from "react";
import { z } from "zod";

import type { GuestCartItem } from "../types";

const STORAGE_KEY = "stridely.guest-cart";
const EMPTY: GuestCartItem[] = [];

const guestCartSchema = z.array(
  z.object({
    variantId: z.string(),
    productName: z.string(),
    productSlug: z.string(),
    size: z.string(),
    color: z.string(),
    unitPrice: z.object({ amount: z.string(), currency: z.string() }),
    quantity: z.number().int().positive(),
  }),
);

/**
 * Giỏ tạm của khách chưa đăng nhập (US-04), lưu ở `localStorage` để còn sau khi tải lại trang; đăng nhập thì gộp vào
 * giỏ tài khoản (api/merge-cart.ts).
 *
 * Dùng `useSyncExternalStore` của React thay vì thêm thư viện store: chỉ có một store nhỏ, và React lo luôn việc server
 * render ra giỏ rỗng rồi trình duyệt mới đọc `localStorage` (không lệch hydration). Tab khác sửa giỏ thì sự kiện
 * `storage` báo về đây.
 */
export const guestCart = {
  setQuantity(item: GuestCartItem) {
    const items = read();
    const exists = items.some((current) => current.variantId === item.variantId);
    write(
      exists
        ? items.map((current) => (current.variantId === item.variantId ? item : current))
        : [...items, item],
    );
  },
  remove(variantId: string) {
    write(read().filter((item) => item.variantId !== variantId));
  },
  clear() {
    window.localStorage.removeItem(STORAGE_KEY);
    notify();
  },
};

export function useGuestCartItems(): GuestCartItem[] {
  return useSyncExternalStore(subscribe, read, () => EMPTY);
}

const listeners = new Set<() => void>();

// Cùng chuỗi thì trả cùng mảng: useSyncExternalStore so bằng ===, trả mảng mới mỗi lần là render vô hạn
let cache: { raw: string | null; items: GuestCartItem[] } = { raw: null, items: EMPTY };

function read(): GuestCartItem[] {
  const raw = window.localStorage.getItem(STORAGE_KEY);
  if (raw !== cache.raw) {
    cache = { raw, items: parse(raw) };
  }
  return cache.items;
}

// Dữ liệu ở trình duyệt có thể cũ hoặc bị sửa tay: sai dạng thì coi như giỏ rỗng
function parse(raw: string | null): GuestCartItem[] {
  if (raw === null) {
    return EMPTY;
  }
  try {
    const result = guestCartSchema.safeParse(JSON.parse(raw));
    return result.success ? result.data : EMPTY;
  } catch {
    return EMPTY;
  }
}

function write(items: GuestCartItem[]) {
  window.localStorage.setItem(STORAGE_KEY, JSON.stringify(items));
  notify();
}

function notify() {
  listeners.forEach((listener) => listener());
}

function subscribe(listener: () => void) {
  const onStorage = (event: StorageEvent) => {
    if (event.key === STORAGE_KEY) {
      listener();
    }
  };
  listeners.add(listener);
  window.addEventListener("storage", onStorage);
  return () => {
    listeners.delete(listener);
    window.removeEventListener("storage", onStorage);
  };
}
