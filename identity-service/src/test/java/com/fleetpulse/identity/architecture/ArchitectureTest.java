package com.fleetpulse.identity.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Verifica as regras de dependência entre as camadas da Clean Architecture.
 *
 * <p>A análise é feita sobre o bytecode compilado de {@code src/main}, sem
 * inicializar o Spring.
 *
 * <p>Cada regra usa {@code allowEmptyShould(true)} porque as camadas ainda não
 * têm classes. Enquanto uma camada estiver vazia, a regra correspondente passa
 * sem verificar nada; ela começa a valer quando a primeira classe surgir.
 */
class ArchitectureTest {

    private static final String ROOT = "com.fleetpulse.identity";
    private static final String DOMAIN = ROOT + ".domain..";
    private static final String APPLICATION = ROOT + ".application..";
    private static final String INFRASTRUCTURE = ROOT + ".infrastructure..";
    private static final String INTERFACES = ROOT + ".interfaces..";

    private static JavaClasses productionClasses;

    @BeforeAll
    static void importProductionClasses() {
        productionClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(ROOT);
    }

    @Test
    void domainDependsOnlyOnJava() {
        classes().that().resideInAPackage(DOMAIN)
                .should().onlyDependOnClassesThat().resideInAnyPackage("java..", DOMAIN)
                .because("o domínio deve ser independente de frameworks e das outras camadas")
                .allowEmptyShould(true)
                .check(productionClasses);
    }

    @Test
    void applicationDependsOnlyOnDomainAndJava() {
        classes().that().resideInAPackage(APPLICATION)
                .should().onlyDependOnClassesThat().resideInAnyPackage("java..", DOMAIN, APPLICATION)
                .because("os casos de uso não usam frameworks e só conhecem o domínio")
                .allowEmptyShould(true)
                .check(productionClasses);
    }

    @Test
    void infrastructureDoesNotDependOnInterfaces() {
        noClasses().that().resideInAPackage(INFRASTRUCTURE)
                .should().dependOnClassesThat().resideInAPackage(INTERFACES)
                .because("os adaptadores de saída não conhecem os adaptadores de entrada")
                .allowEmptyShould(true)
                .check(productionClasses);
    }

    @Test
    void interfacesDoNotDependOnInfrastructure() {
        noClasses().that().resideInAPackage(INTERFACES)
                .should().dependOnClassesThat().resideInAPackage(INFRASTRUCTURE)
                .because("controllers acessam a aplicação pelos ports de entrada, nunca pela infraestrutura")
                .allowEmptyShould(true)
                .check(productionClasses);
    }
}
