package com.stridely.users.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class EmailTest {

    @Test
    @DisplayName("US-03: email khác hoa thường, thừa khoảng trắng là cùng một email")
    void normalizes_case_and_surrounding_spaces() {
        assertThat(new Email("  An.Nguyen@Example.COM ")).isEqualTo(new Email("an.nguyen@example.com"));
    }

    @ParameterizedTest
    @DisplayName("từ chối chuỗi rõ ràng không phải email")
    @ValueSource(strings = {"", "an", "an@", "@example.com", "an nguyen@example.com", "an@@example.com"})
    void rejects_obvious_garbage(String value) {
        assertThatIllegalArgumentException().isThrownBy(() -> new Email(value));
    }

    @Test
    @DisplayName("tối đa 254 ký tự")
    void rejects_more_than_254_characters() {
        var local = "a".repeat(64);
        var domain = "b".repeat(254 - 64 - 1 - 4) + ".com";

        assertThat(new Email(local + "@" + domain).value()).hasSize(254);
        assertThatIllegalArgumentException().isThrownBy(() -> new Email(local + "@b" + domain));
    }
}
