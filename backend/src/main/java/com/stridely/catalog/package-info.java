/**
 * Bounded context {@code catalog}: danh mục, sản phẩm, biến thể, tồn kho (docs/architecture.md mục 4.1–4.2).
 *
 * <p>Bản 0 mới có lát cắt đọc cây danh mục ({@code GET /api/v1/categories}) để chứng minh khung chạy xuyên các tầng.
 * Aggregate {@code Category}, {@code Product}, {@code StockItem} đến ở bản 1 (US-01, US-02, US-07).
 */
package com.stridely.catalog;
