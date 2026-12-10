package com.stridely.users.adapter.in.web;

import static com.stridely.users.adapter.in.web.AuthApiIT.registerJson;
import static com.stridely.users.adapter.in.web.AuthApiIT.uniqueEmail;
import static org.assertj.core.api.Assertions.assertThat;

import com.stridely.BrowserSession;
import com.stridely.TestcontainersConfiguration;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/**
 * Bảng ai gọi được gì (G8.03 mục 11.3). Endpoint mới phải thêm một dòng ở đây; quên thì mặc định đòi đăng nhập.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class AuthorizationMatrixIT {

    @Autowired
    MockMvcTester mvc;

    @Test
    @DisplayName("khách xem được hàng, không xem được tài khoản, giỏ trên server và admin")
    void anonymous_can_browse_but_not_see_account_or_admin() {
        var anonymous = new BrowserSession(mvc);

        assertThat(anonymous.get("/api/v1/categories")).hasStatusOk();
        assertThat(anonymous.get("/api/v1/products")).hasStatusOk();
        assertThat(anonymous.get("/api/v1/products/khong-co")).hasStatus(404);
        assertThat(anonymous.get("/api/v1/me")).hasStatus(401);
        // Giỏ của khách vãng lai nằm ở trình duyệt, không ở server (US-04)
        assertThat(anonymous.get("/api/v1/cart")).hasStatus(401);
        assertThat(anonymous.put("/api/v1/cart/items/" + UUID.randomUUID(), "{\"quantity\":1}"))
                .hasStatus(401);
        assertThat(anonymous.delete("/api/v1/cart/items/" + UUID.randomUUID())).hasStatus(401);
        assertThat(anonymous.post("/api/v1/cart/merge", "{\"items\":[]}")).hasStatus(401);
        assertThat(anonymous.get("/api/v1/admin/products")).hasStatus(401);
        // Không lộ đường dẫn nào tồn tại cho người chưa đăng nhập
        assertThat(anonymous.get("/api/v1/does-not-exist")).hasStatus(401);
    }

    @Test
    @DisplayName("khách hàng xem được tài khoản và giỏ của mình, không vào được admin")
    void customer_sees_own_account_but_not_admin() {
        var customer = new BrowserSession(mvc);
        customer.post("/api/v1/auth/register", registerJson(uniqueEmail(), "mat-khau-du-dai"));

        assertThat(customer.get("/api/v1/me")).hasStatusOk();
        assertThat(customer.get("/api/v1/cart")).hasStatusOk();
        assertThat(customer.delete("/api/v1/cart/items/" + UUID.randomUUID())).hasStatusOk();
        assertThat(customer.post("/api/v1/cart/merge", "{\"items\":[]}")).hasStatusOk();
        assertThat(customer.get("/api/v1/admin/products"))
                .hasStatus(403)
                .bodyJson()
                .extractingPath("$.type")
                .asString()
                .endsWith("/forbidden");
        assertThat(customer.get("/api/v1/does-not-exist")).hasStatus(404);
    }
}
