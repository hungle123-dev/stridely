package com.stridely.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.session.web.http.CookieSerializer;
import org.springframework.session.web.http.DefaultCookieSerializer;

/**
 * Cookie session (ADR-0003). Khai báo bằng code thay vì {@code server.servlet.session.cookie.*}: Spring Boot chỉ áp
 * các thuộc tính đó khi chạy server nhúng, nên test và production sẽ ra hai cookie khác nhau.
 */
@Configuration(proxyBeanMethods = false)
class SessionConfig {

    static final String COOKIE_NAME = "stridely_session";

    @Bean
    CookieSerializer sessionCookie(StridelyProperties properties) {
        var cookie = new DefaultCookieSerializer();
        cookie.setCookieName(COOKIE_NAME);
        cookie.setCookiePath("/");
        // JavaScript không đọc được: XSS không lấy được session
        cookie.setUseHttpOnlyCookie(true);
        // Trình duyệt không gửi kèm request POST từ trang khác: lớp chống CSRF thứ hai bên cạnh token
        cookie.setSameSite("Lax");
        cookie.setUseSecureCookie(properties.session().secureCookie());
        return cookie;
    }
}
