package com.stridely.catalog.application.port.in;

import com.stridely.catalog.application.view.CategoryNodeView;
import java.util.List;

/** Port in (phía đọc): cây danh mục cho menu và bộ lọc của cửa hàng. */
public interface ListCategoriesQuery {

    /** Các danh mục gốc, mỗi danh mục kèm danh mục con; sắp theo tên. */
    List<CategoryNodeView> tree();
}
