package com.tradingos.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tradingos.strategyapi.TradingStrategy;
import org.junit.jupiter.api.Test;

/**
 * Encodes the module dependency graph as an executable rule instead of relying on discipline.
 * A new module or a stray import that violates the intended hexagonal layering fails the build
 * here instead of surfacing as a subtle coupling problem later.
 */
class ModuleBoundaryTest {

    private static final JavaClasses ALL_CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("com.tradingos");

    @Test
    void modulesRespectTheHexagonalDependencyDirection() {
        layeredArchitecture()
                .consideringOnlyDependenciesInLayers()
                .layer("Common").definedBy("com.tradingos.common..")
                .layer("StrategyApi").definedBy("com.tradingos.strategyapi..")
                .layer("MarketData").definedBy("com.tradingos.marketdata..")
                .layer("BrokerApi").definedBy("com.tradingos.brokerapi..")
                .layer("BrokerImplementations").definedBy("com.tradingos.brokerintegrations..")
                .layer("StrategyEngine").definedBy("com.tradingos.strategyengine..")
                .layer("StrategyImplementations").definedBy("com.tradingos.strategyimplementations..")
                .layer("Api").definedBy("com.tradingos.api..")

                .whereLayer("StrategyApi").mayOnlyAccessLayers("Common")
                .whereLayer("StrategyApi").mayOnlyBeAccessedByLayers("StrategyEngine", "StrategyImplementations", "Api")
                .whereLayer("MarketData").mayOnlyAccessLayers("Common")
                .whereLayer("MarketData").mayOnlyBeAccessedByLayers("BrokerImplementations", "StrategyEngine", "Api")
                .whereLayer("BrokerApi").mayOnlyAccessLayers("Common")
                .whereLayer("BrokerApi").mayOnlyBeAccessedByLayers("BrokerImplementations", "StrategyEngine", "Api")
                .whereLayer("BrokerImplementations").mayOnlyAccessLayers("Common", "BrokerApi", "MarketData")
                .whereLayer("BrokerImplementations").mayOnlyBeAccessedByLayers("Api")
                .whereLayer("StrategyEngine").mayOnlyAccessLayers("Common", "StrategyApi", "MarketData", "BrokerApi")
                .whereLayer("StrategyEngine").mayOnlyBeAccessedByLayers("Api")
                .whereLayer("StrategyImplementations").mayOnlyAccessLayers("Common", "StrategyApi")
                .whereLayer("StrategyImplementations").mayOnlyBeAccessedByLayers("Api")

                .check(ALL_CLASSES);
    }

    @Test
    void commonModuleDependsOnNothingElseInThePlatform() {
        // layeredArchitecture()'s mayOnlyAccessLayers/mayOnlyBeAccessedByLayers both require at
        // least one layer name, so "depends on nothing" and "is depended on by nothing" (for
        // Common and Api respectively) are expressed as plain noClasses() rules instead.
        noClasses().that().resideInAPackage("com.tradingos.common..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "com.tradingos.strategyapi..", "com.tradingos.marketdata..", "com.tradingos.brokerapi..",
                        "com.tradingos.brokerintegrations..", "com.tradingos.strategyengine..",
                        "com.tradingos.strategyimplementations..", "com.tradingos.api..")
                .because("common is the innermost layer everything else builds on; it must not depend back on any of them")
                .check(ALL_CLASSES);
    }

    @Test
    void nothingDependsOnTheApiModule() {
        noClasses().that().resideOutsideOfPackage("com.tradingos.api..")
                .should().dependOnClassesThat().resideInAPackage("com.tradingos.api..")
                .because("api is the composition root; every other module must stay usable without it")
                .check(ALL_CLASSES);
    }

    @Test
    void commonModuleHasNoSpringDependency() {
        noClasses().that().resideInAPackage("com.tradingos.common..")
                .should().dependOnClassesThat().resideInAPackage("org.springframework..")
                .because("common is the framework-agnostic domain model every module depends on; it must not carry a Spring dependency onto them")
                .check(ALL_CLASSES);
    }

    @Test
    void strategyApiHasNoSpringDependency() {
        noClasses().that().resideInAPackage("com.tradingos.strategyapi..")
                .should().dependOnClassesThat().resideInAPackage("org.springframework..")
                .because("the TradingStrategy port must stay framework-agnostic so a strategy plugin never needs Spring")
                .check(ALL_CLASSES);
    }

    @Test
    void tradingStrategyImplementationsNeverDependOnTheBrokerPort() {
        noClasses().that().implement(TradingStrategy.class)
                .should().dependOnClassesThat().resideInAPackage("com.tradingos.brokerapi..")
                .because("strategies return decisions, they never place orders - only the strategy engine and execution engine may depend on the broker port")
                .check(ALL_CLASSES);
    }
}
