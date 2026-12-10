package com.stridely.shared.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PageRequestTest {

    @Test
    void offset_is_page_times_limit() {
        assertThat(new PageRequest(2, 20).offset()).isEqualTo(40);
    }

    @ParameterizedTest(name = "page={0}, limit={1}")
    @CsvSource({"-1, 20", "0, 0", "0, 101"})
    void rejects_values_outside_the_contract(int page, int limit) {
        assertThatIllegalArgumentException().isThrownBy(() -> new PageRequest(page, limit));
    }
}
