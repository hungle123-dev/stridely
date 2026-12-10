package com.stridely.config;

import com.stridely.shared.adapter.in.web.FieldViolation;
import com.stridely.shared.adapter.in.web.InvalidRequestException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Tham số query lạ thì trả {@code 400}: gõ nhầm {@code ?sizes=42} phải lộ ra ngay, thay vì âm thầm trả danh sách không
 * lọc (Spring mặc định bỏ qua tham số lạ). Tham số hợp lệ là tên các {@code @RequestParam} và các trường của record
 * nhận tham số query.
 */
class StrictQueryParamsInterceptor implements HandlerInterceptor {

    private final Map<Method, Set<String>> allowedByHandler = new ConcurrentHashMap<>();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (handler instanceof HandlerMethod method) {
            var allowed = allowedByHandler.computeIfAbsent(method.getMethod(), m -> allowedParams(method));
            var unknown = request.getParameterMap().keySet().stream()
                    .filter(name -> !allowed.contains(name))
                    .sorted()
                    .map(name -> new FieldViolation(name, "unknown-parameter", "Tham số không được hỗ trợ."))
                    .toList();
            if (!unknown.isEmpty()) {
                throw new InvalidRequestException(unknown);
            }
        }
        return true;
    }

    private static Set<String> allowedParams(HandlerMethod method) {
        var names = new HashSet<String>();
        for (MethodParameter parameter : method.getMethodParameters()) {
            var requestParam = parameter.getParameterAnnotation(RequestParam.class);
            if (requestParam != null) {
                names.add(requestParam.name().isEmpty() ? parameter.getParameterName() : requestParam.name());
            } else if (parameter.getParameterType().isRecord()
                    && !parameter.hasParameterAnnotation(RequestBody.class)) {
                Arrays.stream(parameter.getParameterType().getRecordComponents())
                        .map(RecordComponent::getName)
                        .forEach(names::add);
            }
        }
        return Set.copyOf(names);
    }
}
