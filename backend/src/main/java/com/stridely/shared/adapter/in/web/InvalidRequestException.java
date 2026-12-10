package com.stridely.shared.adapter.in.web;

import java.util.List;

/** Request sai hình dạng mà Bean Validation không bắt được: tham số lạ, hai tham số mâu thuẫn. Trả {@code 400}. */
public class InvalidRequestException extends RuntimeException {

    private final transient List<FieldViolation> violations;

    public InvalidRequestException(List<FieldViolation> violations) {
        super("Request không hợp lệ: " + violations);
        this.violations = List.copyOf(violations);
    }

    public List<FieldViolation> violations() {
        return violations;
    }
}
