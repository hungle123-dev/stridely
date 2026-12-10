package com.stridely.shared.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PageTest {

    @ParameterizedTest(name = "{0} phần tử, {1} mỗi trang -> {2} trang")
    @CsvSource({"0, 20, 0", "1, 20, 1", "20, 20, 1", "21, 20, 2", "50, 20, 3"})
    void total_pages_rounds_up(long totalItems, int limit, int expectedPages) {
        var page = new Page<>(List.of(), new PageRequest(0, limit), totalItems);

        assertThat(page.totalPages()).isEqualTo(expectedPages);
    }
}
