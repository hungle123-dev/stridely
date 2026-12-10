/**
 * Bounded context {@code catalog}: danh mục, sản phẩm, biến thể, tồn kho (docs/architecture.md mục 4.1–4.2).
 *
 * <p>Hiện mới có phía đọc: cây danh mục ({@code GET /api/v1/categories}), danh sách sản phẩm
 * ({@code GET /api/v1/products}, US-01) và chi tiết sản phẩm ({@code GET /api/v1/products/{slug}}, US-02), đều đọc
 * thẳng view bằng SQL. Aggregate {@code Product}, {@code StockItem} đến
 * khi có luật ghi cần bảo vệ (US-05, US-07).
 *
 * <p>Module khác chỉ gọi {@link com.stridely.catalog.CatalogApi}: giỏ hàng hỏi giá và tồn kho của biến thể (US-04).
 */
package com.stridely.catalog;
