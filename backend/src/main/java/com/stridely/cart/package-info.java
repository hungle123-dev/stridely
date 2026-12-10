/**
 * Bounded context {@code cart}: giỏ hàng của người đã đăng nhập (US-04, docs/architecture.md mục 4.1–4.2). Giá và tồn
 * kho hỏi {@code catalog} qua {@code VariantCatalogPort}; giỏ không giữ hàng, chỉ đặt hàng mới trừ kho (US-05).
 */
package com.stridely.cart;
