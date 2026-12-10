package com.stridely;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.onionArchitecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** Luật bên trong mỗi module (docs/architecture.md mục 4.5). */
@AnalyzeClasses(packages = "com.stridely", importOptions = ImportOption.DoNotIncludeTests.class)
class HexagonalArchitectureTests {

    @ArchTest
    static final ArchRule hexagonal = onionArchitecture()
            .domainModels("..domain.model..", "..domain.event..", "..domain.exception..")
            .domainServices("..domain.service..")
            .applicationServices("..application..")
            .adapter("web", "..adapter.in.web..")
            .adapter("events", "..adapter.in.event..")
            .adapter("persistence", "..adapter.out.persistence..")
            .adapter("acl", "..adapter.out.catalog..", "..adapter.out.cart..", "..adapter.out.users..")
            // Lớp/adapter chưa có ở bản 0 (domain của catalog, events, acl) vẫn hợp lệ
            .withOptionalLayers(true);

    @ArchTest
    static final ArchRule domain_is_pure = noClasses()
            .that()
            .resideInAPackage("..domain..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("org.springframework..", "jakarta..", "com.fasterxml..", "tools.jackson..", "lombok..");

    @ArchTest
    static final ArchRule application_does_not_know_web_or_jpa = noClasses()
            .that()
            .resideInAPackage("..application..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("org.springframework.web..", "jakarta.persistence..", "org.springframework.jdbc..");

    @ArchTest
    static final ArchRule services_are_hidden = classes()
            .that()
            .resideInAPackage("..application.service..")
            .should()
            .notBePublic();

    @ArchTest
    static final ArchRule adapters_are_hidden =
            classes().that().resideInAPackage("..adapter..").should().notBePublic();
}
