import Link from "next/link";

import { Button } from "@/components/ui/button";
import { Select } from "@/components/ui/input";
import { colorLabel } from "@/lib/colors";
import { formatMoney } from "@/lib/money";

import { CART_MAX_QUANTITY } from "../lib/limits";
import type { CartItem } from "../types";

const QUANTITIES = Array.from({ length: CART_MAX_QUANTITY }, (_, index) => index + 1);

type CartLineProps = {
  item: CartItem;
  onQuantityChange: (quantity: number) => void;
  onRemove: () => void;
  disabled: boolean;
};

export function CartLine({ item, onQuantityChange, onRemove, disabled }: CartLineProps) {
  const label = `${item.productName}, size ${item.size}, ${colorLabel(item.color)}`;

  return (
    <li className="flex flex-wrap items-center gap-4 border-b border-neutral-200 py-4">
      <div className="min-w-48 flex-1">
        <Link href={`/products/${item.productSlug}`} className="font-semibold hover:underline">
          {item.productName}
        </Link>
        <p className="text-sm text-neutral-600">
          Size {item.size} · {colorLabel(item.color)} · {formatMoney(item.unitPrice)}
        </p>
        {!item.inStock && (
          <p className="text-sm text-red-600">Không đủ hàng cho số lượng này. Hãy giảm số lượng.</p>
        )}
      </div>
      <Select
        aria-label={`Số lượng của ${label}`}
        value={item.quantity}
        onChange={(event) => onQuantityChange(Number(event.target.value))}
        disabled={disabled}
      >
        {QUANTITIES.map((quantity) => (
          <option key={quantity} value={quantity}>
            {quantity}
          </option>
        ))}
      </Select>
      {item.lineTotal && <p className="w-32 text-right font-semibold">{formatMoney(item.lineTotal)}</p>}
      <Button variant="link" aria-label={`Xóa ${label}`} onClick={onRemove} disabled={disabled}>
        Xóa
      </Button>
    </li>
  );
}
