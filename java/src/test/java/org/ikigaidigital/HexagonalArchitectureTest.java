package org.ikigaidigital;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.onionArchitecture;

/** Guards the hexagonal (ports and adapters) structure of the application. */
class HexagonalArchitectureTest {

    private final JavaClasses classes = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("org.ikigaidigital");

    @Test
    void dependenciesPointInwards() {
        onionArchitecture()
                .domainModels("org.ikigaidigital.domain..")
                .applicationServices("org.ikigaidigital.application..")
                .adapter("web", "org.ikigaidigital.adapter.in.web..")
                .adapter("persistence", "org.ikigaidigital.adapter.out.persistence..")
                // There are no separate domain services; the calculator is part of the domain model.
                .withOptionalLayers(true)
                // The configuration package is the composition root: it wires all layers together.
                .ignoreDependency(resideInAPackage("org.ikigaidigital.config.."), DescribedPredicate.alwaysTrue())
                .check(classes);
    }

    @Test
    void domainDoesNotDependOnFrameworks() {
        noClasses().that().resideInAPackage("org.ikigaidigital.domain..")
                .should().dependOnClassesThat().resideInAnyPackage("org.springframework..", "jakarta..")
                .check(classes);
    }
}
