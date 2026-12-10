package com.stridely.cart.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import com.stridely.BrowserSession;
import com.stridely.TestcontainersConfiguration;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/**
 * US-04 qua HTTP, với session đăng nhập thật và catalog thật trên PostgreSQL: cart hỏi tồn kho qua {@code CatalogApi}.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class CartApiIT {

    static final long PRICE = 1_890_000;
    static final String SLUG_PREFIX = "cart-it-";

    @Autowired
    MockMvcTester mvc;

    @Autowired
    JdbcClient jdbc;

    /** Context Spring dùng chung với test khác, có test cần catalog rỗng: xóa sản phẩm do test này tạo. */
    @AfterEach
    void deleteCatalogRows() {
        var products = "SELECT id FROM products WHERE slug LIKE '" + SLUG_PREFIX + "%'";
        var variants = "SELECT id FROM product_variants WHERE product_id IN (" + products + ")";
        jdbc.sql("DELETE FROM cart_items WHERE variant_id IN (" + variants + ")")
                .update();
        jdbc.sql("DELETE FROM stock_items WHERE variant_id IN (" + variants + ")")
                .update();
        jdbc.sql("DELETE FROM product_variants WHERE product_id IN (" + products + ")")
                .update();
        jdbc.sql("DELETE FROM products WHERE slug LIKE '" + SLUG_PREFIX + "%'").update();
        jdbc.sql("DELETE FROM categories WHERE slug LIKE '" + SLUG_PREFIX + "%'")
                .update();
    }

    @Test
    @DisplayName("US-04: thêm cùng một biến thể hai lần thì giỏ có một dòng với số lượng 2")
    void same_variant_twice_is_one_line_with_quantity_two() {
        var customer = customer();
        var variantId = variantInStock(5);

        customer.put(itemUri(variantId), quantity(1));
        var cart = customer.put(itemUri(variantId), quantity(2));

        assertThat(cart)
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.items.length()")
                .isEqualTo(1);
        assertThat(cart).bodyJson().extractingPath("$.items[0].quantity").isEqualTo(2);
        assertThat(cart)
                .bodyJson()
                .extractingPath("$.items[0].lineTotal.amount")
                .isEqualTo(Long.toString(2 * PRICE));
        assertThat(cart).bodyJson().extractingPath("$.subtotal.amount").isEqualTo(Long.toString(2 * PRICE));
    }

    @Test
    @DisplayName("US-04: tồn kho còn 3 mà đặt số lượng 5 thì báo out-of-stock và giữ số lượng cũ")
    void more_than_stock_is_refused_and_keeps_the_old_quantity() {
        var customer = customer();
        var variantId = variantInStock(3);
        customer.put(itemUri(variantId), quantity(2));

        assertThat(customer.put(itemUri(variantId), quantity(5)))
                .hasStatus(409)
                .bodyJson()
                .extractingPath("$.type")
                .asString()
                .endsWith("/out-of-stock");
        assertThat(customer.get("/api/v1/cart"))
                .bodyJson()
                .extractingPath("$.items[0].quantity")
                .isEqualTo(2);
    }

    @Test
    @DisplayName("US-04: giỏ tạm của trình duyệt được gộp vào giỏ tài khoản")
    void guest_cart_is_merged_into_the_account_cart() {
        var customer = customer();
        var inCart = variantInStock(10);
        var guestOnly = variantInStock(10);
        customer.put(itemUri(inCart), quantity(1));

        var merged = customer.post("/api/v1/cart/merge", """
                {"items":[{"variantId":"%s","quantity":2},{"variantId":"%s","quantity":1}]}""".formatted(inCart, guestOnly));

        assertThat(merged)
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.items[*].quantity")
                .isEqualTo(List.of(3, 1));
    }

    @Test
    @DisplayName("xóa một dòng thì trả giỏ không còn dòng đó")
    void delete_removes_the_line() {
        var customer = customer();
        var variantId = variantInStock(5);
        customer.put(itemUri(variantId), quantity(1));

        assertThat(customer.delete(itemUri(variantId)))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.items")
                .asArray()
                .isEmpty();
    }

    @Test
    @DisplayName("biến thể không tồn tại thì 404")
    void unknown_variant_is_not_found() {
        assertThat(customer().put(itemUri(UUID.randomUUID()), quantity(1)))
                .hasStatus(404)
                .bodyJson()
                .extractingPath("$.type")
                .asString()
                .endsWith("/not-found");
    }

    @Test
    @DisplayName("số lượng ngoài 1 đến 10 thì 422 kèm trường lỗi")
    void quantity_out_of_range_is_a_validation_error() {
        var customer = customer();
        var variantId = variantInStock(50);

        assertThat(customer.put(itemUri(variantId), quantity(11)))
                .hasStatus(422)
                .bodyJson()
                .extractingPath("$.errors[0].code")
                .isEqualTo("too-large");
        assertThat(customer.put(itemUri(variantId), quantity(0))).hasStatus(422);
    }

    private BrowserSession customer() {
        var browser = new BrowserSession(mvc);
        browser.post("/api/v1/auth/register", """
                {"email":"u-%s@example.com","password":"mat-khau-du-dai","fullName":"Nguyễn An"}""".formatted(UUID.randomUUID()));
        return browser;
    }

    /** Một sản phẩm đang bán với một biến thể; slug, SKU ngẫu nhiên để các test không đụng nhau. */
    private UUID variantInStock(int onHand) {
        var slug = SLUG_PREFIX + UUID.randomUUID();
        var categoryId = jdbc.sql("INSERT INTO categories (slug, name) VALUES (?, ?) RETURNING id")
                .params(slug, slug)
                .query(UUID.class)
                .single();
        var productId = jdbc.sql("""
                        INSERT INTO products (category_id, name, slug, gender, status)
                        VALUES (?, ?, ?, 'UNISEX', 'ACTIVE')
                        RETURNING id
                        """)
                .params(categoryId, "Aero Run", slug)
                .query(UUID.class)
                .single();
        var variantId = jdbc.sql("""
                        INSERT INTO product_variants (product_id, sku, size, color, price)
                        VALUES (?, ?, '41', 'black', ?)
                        RETURNING id
                        """)
                .params(productId, UUID.randomUUID().toString(), PRICE)
                .query(UUID.class)
                .single();
        jdbc.sql("INSERT INTO stock_items (variant_id, on_hand) VALUES (?, ?)")
                .params(variantId, onHand)
                .update();
        return variantId;
    }

    private static String itemUri(UUID variantId) {
        return "/api/v1/cart/items/" + variantId;
    }

    private static String quantity(int quantity) {
        return "{\"quantity\":" + quantity + "}";
    }
}
