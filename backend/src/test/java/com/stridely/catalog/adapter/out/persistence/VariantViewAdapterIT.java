package com.stridely.catalog.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.stridely.TestcontainersConfiguration;
import com.stridely.catalog.application.view.VariantView;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;

/** Biến thể cho {@code CatalogApi} trên PostgreSQL thật; mỗi test rollback sau khi chạy. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, VariantViewAdapter.class})
class VariantViewAdapterIT {

    @Autowired
    VariantViewAdapter adapter;

    @Autowired
    JdbcClient jdbc;

    CatalogFixtures catalog;
    UUID running;

    @BeforeEach
    void createCategory() {
        catalog = new CatalogFixtures(jdbc);
        running = catalog.category("running", null);
    }

    @Test
    @DisplayName("trả biến thể kèm tên, slug sản phẩm, giá và tồn kho")
    void returns_variant_with_product_price_and_stock() {
        var aeroRun = catalog.product("aero-run", running).named("Aero Run").variant("41", "black", 3, 1_890_000);
        var id = aeroRun.variantId("41", "black");

        assertThat(adapter.findByIds(List.of(id)))
                .containsExactly(
                        new VariantView(id, "AERO-RUN-BLACK-41", "Aero Run", "aero-run", "41", "black", 1_890_000, 3));
    }

    @Test
    @DisplayName("biến thể của sản phẩm ẩn hoặc chưa bán, và ID không tồn tại, không có trong kết quả")
    void leaves_out_hidden_draft_and_unknown_variants() {
        var active =
                catalog.product("active", running).variant("41", "black", 0).variantId("41", "black");
        var hidden = catalog.product("hidden", running)
                .variant("41", "black", 5)
                .hidden()
                .variantId("41", "black");
        var draft = catalog.product("draft", running)
                .variant("41", "black", 5)
                .draft()
                .variantId("41", "black");

        assertThat(adapter.findByIds(List.of(active, hidden, draft, UUID.randomUUID())))
                .extracting(VariantView::id)
                .containsExactly(active);
    }
}
