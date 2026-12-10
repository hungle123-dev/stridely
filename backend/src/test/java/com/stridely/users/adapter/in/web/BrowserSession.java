package com.stridely.users.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.servlet.http.Cookie;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MockMvcTester.MockMvcRequestBuilder;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

/**
 * Giả một tab trình duyệt: giữ cookie giữa các request và gửi token CSRF đúng như frontend sẽ làm (đọc cookie
 * {@code XSRF-TOKEN}, gửi lại qua header {@code X-XSRF-TOKEN}).
 */
final class BrowserSession {

    private final MockMvcTester mvc;
    private final Map<String, Cookie> cookies = new LinkedHashMap<>();

    BrowserSession(MockMvcTester mvc) {
        this.mvc = mvc;
    }

    MvcTestResult get(String uri) {
        return send(mvc.get().uri(uri));
    }

    /** POST kèm token CSRF; lấy token bằng một GET trước nếu chưa có, như lần tải trang đầu tiên. */
    MvcTestResult post(String uri, String json) {
        if (!cookies.containsKey("XSRF-TOKEN")) {
            get("/api/v1/categories");
        }
        assertThat(cookies).containsKey("XSRF-TOKEN");
        return postWithoutCsrf(uri, json, cookies.get("XSRF-TOKEN").getValue());
    }

    MvcTestResult postWithoutCsrf(String uri, String json) {
        return postWithoutCsrf(uri, json, null);
    }

    private MvcTestResult postWithoutCsrf(String uri, String json, String csrfToken) {
        var request = mvc.post().uri(uri).contentType(MediaType.APPLICATION_JSON);
        if (json != null) {
            request.content(json);
        }
        if (csrfToken != null) {
            request.header("X-XSRF-TOKEN", csrfToken);
        }
        return send(request);
    }

    Cookie cookie(String name) {
        return cookies.get(name);
    }

    private MvcTestResult send(MockMvcRequestBuilder request) {
        if (!cookies.isEmpty()) {
            request.cookie(cookies.values().toArray(Cookie[]::new));
        }
        var result = request.exchange();
        for (var cookie : result.getResponse().getCookies()) {
            if (cookie.getMaxAge() == 0) {
                cookies.remove(cookie.getName());
            } else {
                cookies.put(cookie.getName(), cookie);
            }
        }
        return result;
    }
}
