package com.stridely;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

/** Ranh giới giữa các module (ADR-0001): không phụ thuộc vòng, không dùng package con của module khác. */
class ModularityTests {

    private final ApplicationModules modules = ApplicationModules.of(StridelyApplication.class);

    @Test
    void modules_respect_boundaries() {
        modules.verify();
    }

    /** Sinh sơ đồ module (PlantUML, AsciiDoc) vào target/spring-modulith-docs để đối chiếu với tài liệu. */
    @Test
    void writes_module_documentation() {
        new Documenter(modules).writeDocumentation();
    }
}
