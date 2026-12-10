package com.stridely;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.servlet.http.Cookie;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MockMvcTester.MockMvcRequestBuilder;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

/**
 * Giả một tab trình duyệt cho integration test của mọi module: giữ cookie giữa các request và gửi token CSRF đúng như
 * frontend sẽ làm (đọc cookie {@code XSRF-TOKEN}, gửi lại qua header {@code X-XSRF-TOKEN}).
 */
public final class BrowserSession {

    private final MockMvcTester mvc;
    private final Map<String, Cookie> cookies = new LinkedHashMap<>();

    public BrowserSession(MockMvcTester mvc) {
        this.mvc = mvc;
    }

    public MvcTestResult get(String uri) {
        return send(mvc.get().uri(uri));
    }

    /** POST kèm token CSRF; lấy token bằng một GET trước nếu chưa có, như lần tải trang đầu tiên. */
    public MvcTestResult post(String uri, String json) {
        return send(withJson(mvc.post().uri(uri), json, csrfToken()));
    }

    public MvcTestResult put(String uri, String json) {
        return send(withJson(mvc.put().uri(uri), json, csrfToken()));
    }

    public MvcTestResult delete(String uri) {
        return send(withJson(mvc.delete().uri(uri), null, csrfToken()));
    }

    public MvcTestResult postWithoutCsrf(String uri, String json) {
        return send(withJson(mvc.post().uri(uri), json, null));
    }

    public Cookie cookie(String name) {
        return cookies.get(name);
    }

    private String csrfToken() {
        if (!cookies.containsKey("XSRF-TOKEN")) {
            get("/api/v1/categories");
        }
        assertThat(cookies).containsKey("XSRF-TOKEN");
        return cookies.get("XSRF-TOKEN").getValue();
    }

    private static MockMvcRequestBuilder withJson(MockMvcRequestBuilder request, String json, String csrfToken) {
        if (json != null) {
            request.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        if (csrfToken != null) {
            request.header("X-XSRF-TOKEN", csrfToken);
        }
        return request;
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
