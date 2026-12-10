import Image from "next/image";

import { colorLabel, colorSwatch } from "@/lib/colors";

import type { ProductImage } from "../types";

type ProductGalleryProps = {
  productName: string;
  images: ProductImage[];
  /** Màu đang chọn: chỉ hiện ảnh của màu này và ảnh chung. */
  color: string;
};

/**
 * Chưa có ảnh (tải ảnh lên làm ở US-07) thì hiện khung giữ chỗ tô theo màu đang chọn, để đổi màu vẫn thấy khác biệt.
 * Ảnh chưa qua tối ưu của Next.js (`unoptimized`): cấu hình nguồn ảnh khi chọn dịch vụ lưu ảnh ở US-07.
 */
export function ProductGallery({ productName, images, color }: ProductGalleryProps) {
  const shown = images.filter((image) => image.color === null || image.color === color);

  if (shown.length === 0) {
    return (
      <div
        role="img"
        aria-label={`${productName}, màu ${colorLabel(color)} (chưa có ảnh)`}
        className="aspect-square rounded-md border"
        style={{ backgroundColor: colorSwatch(color) }}
      />
    );
  }

  return (
    <div className="grid gap-2">
      {shown.map((image, index) => (
        <Image
          key={image.url}
          src={image.url}
          alt={`${productName}, màu ${colorLabel(color)}, ảnh ${index + 1}`}
          width={800}
          height={800}
          unoptimized
          className="aspect-square rounded-md object-cover"
        />
      ))}
    </div>
  );
}
