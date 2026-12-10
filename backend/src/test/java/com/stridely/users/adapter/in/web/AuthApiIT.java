package com.stridely.users.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import com.stridely.BrowserSession;
import com.stridely.TestcontainersConfiguration;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/**
 * US-03 qua HTTP, với chuỗi filter bảo mật thật và session lưu trong PostgreSQL thật: đăng ký, đăng nhập, {@code /me},
 * đăng xuất, khóa đăng nhập, CSRF, thuộc tính cookie.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class AuthApiIT {

    static final String PASSWORD = "mat-khau-du-dai";

    @Autowired
    MockMvcTester mvc;

    @Test
    @DisplayName("US-03: đăng ký xong là đăng nhập luôn")
    void register_logs_in_and_me_returns_the_user() {
        var browser = new BrowserSession(mvc);
        var email = uniqueEmail();

        var registered = browser.post("/api/v1/auth/register", registerJson(email, PASSWORD));

        assertThat(registered)
                .hasStatus(201)
                .bodyJson()
                .extractingPath("$.role")
                .isEqualTo("CUSTOMER");
        assertThat(browser.get("/api/v1/me"))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.email")
                .isEqualTo(email);
    }

    @Test
    @DisplayName("cookie session có HttpOnly, SameSite=Lax, Secure")
    void session_cookie_is_http_only_and_same_site_lax() {
        var browser = new BrowserSession(mvc);

        var result = browser.post("/api/v1/auth/register", registerJson(uniqueEmail(), PASSWORD));

        var setCookie = result.getResponse().getHeaders(HttpHeaders.SET_COOKIE).stream()
                .filter(h -> h.startsWith("stridely_session="))
                .findFirst()
                .orElseThrow();
        assertThat(setCookie).contains("HttpOnly", "SameSite=Lax", "Secure", "Path=/");
    }

    @Test
    @DisplayName("đăng nhập đổi session ID (chống session fixation)")
    void login_changes_the_session_id() {
        var email = uniqueEmail();
        new BrowserSession(mvc).post("/api/v1/auth/register", registerJson(email, PASSWORD));
        var browser = new BrowserSession(mvc);
        browser.post("/api/v1/auth/login", loginJson(email, "sai-mat-khau"));
        var before = browser.cookie("stridely_session");

        browser.post("/api/v1/auth/login", loginJson(email, PASSWORD));

        var after = browser.cookie("stridely_session");
        assertThat(after).isNotNull();
        if (before != null) {
            assertThat(after.getValue()).isNotEqualTo(before.getValue());
        }
        assertThat(browser.get("/api/v1/me")).hasStatusOk();
    }

    @Test
    @DisplayName("US-03: đăng nhập bằng email khác hoa thường vẫn được")
    void login_with_email_in_another_case_works() {
        var email = uniqueEmail();
        new BrowserSession(mvc).post("/api/v1/auth/register", registerJson(email, PASSWORD));

        var result = new BrowserSession(mvc).post("/api/v1/auth/login", loginJson(email.toUpperCase(), PASSWORD));

        assertThat(result).hasStatusOk().bodyJson().extractingPath("$.email").isEqualTo(email);
    }

    @Test
    @DisplayName("US-03: đăng xuất thì phiên hết hiệu lực ngay")
    void logout_ends_the_session() {
        var browser = new BrowserSession(mvc);
        browser.post("/api/v1/auth/register", registerJson(uniqueEmail(), PASSWORD));

        assertThat(browser.post("/api/v1/auth/logout", null)).hasStatus(204);
        assertThat(browser.get("/api/v1/me"))
                .hasStatus(401)
                .bodyJson()
                .extractingPath("$.type")
                .asString()
                .endsWith("/unauthorized");
    }

    @Test
    @DisplayName("US-03: email đã tồn tại thì 409, không tạo tài khoản mới")
    void duplicate_email_is_409() {
        var email = uniqueEmail();
        new BrowserSession(mvc).post("/api/v1/auth/register", registerJson(email, PASSWORD));

        var result = new BrowserSession(mvc).post("/api/v1/auth/register", registerJson(email, "mat-khau-khac-nua"));

        assertThat(result)
                .hasStatus(409)
                .bodyJson()
                .extractingPath("$.type")
                .asString()
                .endsWith("/email-already-used");
    }

    @Test
    @DisplayName("sai mật khẩu và email không tồn tại trả cùng một lỗi 401")
    void wrong_password_and_unknown_email_give_the_same_401() {
        var email = uniqueEmail();
        new BrowserSession(mvc).post("/api/v1/auth/register", registerJson(email, PASSWORD));

        var wrongPassword = new BrowserSession(mvc).post("/api/v1/auth/login", loginJson(email, "sai-mat-khau"));
        var unknownEmail = new BrowserSession(mvc).post("/api/v1/auth/login", loginJson(uniqueEmail(), PASSWORD));

        for (var result : List.of(wrongPassword, unknownEmail)) {
            assertThat(result)
                    .hasStatus(401)
                    .bodyJson()
                    .extractingPath("$.detail")
                    .isEqualTo("Email hoặc mật khẩu không đúng.");
        }
    }

    /** Bộ đếm phải nằm lại trong database dù request trả lỗi: nếu bị rollback thì không bao giờ khóa được. */
    @Test
    @DisplayName("US-03: sai 5 lần thì 429 kèm Retry-After, mật khẩu đúng cũng bị chặn")
    void fifth_wrong_password_locks_with_retry_after_and_blocks_the_right_password() {
        var email = uniqueEmail();
        new BrowserSession(mvc).post("/api/v1/auth/register", registerJson(email, PASSWORD));
        var attacker = new BrowserSession(mvc);
        for (int i = 0; i < 4; i++) {
            assertThat(attacker.post("/api/v1/auth/login", loginJson(email, "sai-" + i)))
                    .hasStatus(401);
        }

        var fifth = attacker.post("/api/v1/auth/login", loginJson(email, "sai-5"));
        var rightPassword = attacker.post("/api/v1/auth/login", loginJson(email, PASSWORD));

        assertThat(fifth).hasStatus(429).hasHeader(HttpHeaders.RETRY_AFTER, "900");
        assertThat(rightPassword).hasStatus(429);
        assertThat(rightPassword).bodyJson().extractingPath("$.type").asString().endsWith("/login-locked");
    }

    /** Lần tải trang đầu, frontend gọi {@code /me} khi chưa đăng nhập: phải nhận được token CSRF ngay để đăng nhập. */
    @Test
    @DisplayName("khách gọi /me nhận 401 nhưng vẫn có token CSRF để đăng nhập")
    void anonymous_me_is_401_and_still_hands_out_the_csrf_cookie() {
        var browser = new BrowserSession(mvc);

        assertThat(browser.get("/api/v1/me")).hasStatus(401);
        assertThat(browser.cookie("XSRF-TOKEN")).isNotNull();
        assertThat(browser.post("/api/v1/auth/login", loginJson(uniqueEmail(), PASSWORD)))
                .hasStatus(401);
    }

    @Test
    @DisplayName("POST không có token CSRF thì 403")
    void post_without_csrf_token_is_403() {
        var browser = new BrowserSession(mvc);
        browser.get("/api/v1/categories");

        var result = browser.postWithoutCsrf("/api/v1/auth/login", loginJson(uniqueEmail(), PASSWORD));

        assertThat(result)
                .hasStatus(403)
                .bodyJson()
                .extractingPath("$.type")
                .asString()
                .endsWith("/csrf-token-invalid");
    }

    @Test
    @DisplayName("US-03: body sai thì 422 với lỗi của từng trường")
    void invalid_body_is_422_with_one_entry_per_field() {
        var result = new BrowserSession(mvc)
                .post(
                        "/api/v1/auth/register",
                        "{\"email\":\"khong-phai-email\",\"password\":\"ngan\",\"fullName\":\" \"}");

        assertThat(result).hasStatus(422);
        var json = assertThat(result).bodyJson();
        json.extractingPath("$.type").asString().endsWith("/validation-error");
        json.extractingPath("$.errors[?(@.field == 'password')].code").asArray().containsExactly("too-short");
        json.extractingPath("$.errors[?(@.field == 'email')].code").asArray().containsExactly("invalid");
        json.extractingPath("$.errors[?(@.field == 'fullName')].code").asArray().containsExactly("required");
    }

    @Test
    @DisplayName("mật khẩu quá 128 ký tự bị từ chối")
    void password_over_128_characters_is_rejected() {
        var result =
                new BrowserSession(mvc).post("/api/v1/auth/register", registerJson(uniqueEmail(), "a".repeat(129)));

        assertThat(result)
                .hasStatus(422)
                .bodyJson()
                .extractingPath("$.errors[0].code")
                .isEqualTo("too-long");
    }

    static String uniqueEmail() {
        return "u-" + UUID.randomUUID() + "@example.com";
    }

    static String registerJson(String email, String password) {
        return """
                {"email":"%s","password":"%s","fullName":"Nguyễn An"}""".formatted(email, password);
    }

    static String loginJson(String email, String password) {
        return """
                {"email":"%s","password":"%s"}""".formatted(email, password);
    }
}
