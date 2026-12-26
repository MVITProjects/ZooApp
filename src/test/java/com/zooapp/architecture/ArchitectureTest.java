package com.zooapp.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_USE_FIELD_INJECTION;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Enforces the bytecode-visible rules of {@code .specify/memory/constitution.md}. Roman numerals name the principle.
 * Lombok imports are checked by {@link SourceImportTest}, because Lombok annotations don't survive compilation.
 */
@AnalyzeClasses(packages = "com.zooapp", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    // I: dependencies point inward.
    @ArchTest
    static final ArchRule domainDependsOnlyOnItselfAndTheJdk = classes()
            .that()
            .resideInAPackage("..domain..")
            .should()
            .onlyDependOnClassesThat()
            .resideInAnyPackage("..domain..", "java..");

    @ArchTest
    static final ArchRule applicationContractsAreFrameworkFree = classes()
            .that()
            .resideInAnyPackage("..application.command..", "..application.query..", "..application.port..")
            .should()
            .onlyDependOnClassesThat()
            .resideInAnyPackage("..application..", "..domain..", "java..");

    @ArchTest
    static final ArchRule applicationServicesUseOnlyServiceAndTransactionalFromSpring = classes()
            .that()
            .resideInAPackage("..application.service..")
            .should()
            .onlyDependOnClassesThat(JavaClass.Predicates.resideInAnyPackage("..application..", "..domain..", "java..")
                    .or(named(
                            "org.springframework.stereotype.Service",
                            "org.springframework.transaction.annotation.Transactional",
                            // Present in bytecode through @Transactional's defaults and Lombok's constructor.
                            "org.springframework.transaction.annotation.Isolation",
                            "org.springframework.transaction.annotation.Propagation",
                            "lombok.Generated")));

    // II: the inbound and outbound adapters only meet through the application layer.
    @ArchTest
    static final ArchRule inboundAdaptersDoNotUseOutboundAdapters = noClasses()
            .that()
            .resideInAPackage("..adapter.in..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("..adapter.out..");

    @ArchTest
    static final ArchRule outboundAdaptersDoNotUseInboundAdapters = noClasses()
            .that()
            .resideInAPackage("..adapter.out..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("..adapter.in..");

    // III: ports, commands, queries and injection style.
    @ArchTest
    static final ArchRule portsAreInterfaces =
            classes().that().resideInAPackage("..application.port..").should().beInterfaces();

    @ArchTest
    static final ArchRule commandsAndQueriesAreRecords = classes()
            .that()
            .resideInAnyPackage("..application.command..", "..application.query..")
            .should()
            .beRecords();

    @ArchTest
    static final ArchRule oneApplicationServicePerFeature = classes()
            .that()
            .resideInAPackage("..application.service..")
            .and()
            .areTopLevelClasses()
            .should(beTheOnlyServiceOfTheirFeature());

    @ArchTest
    static final ArchRule noFieldInjection = NO_CLASSES_SHOULD_USE_FIELD_INJECTION;

    // VII: no shadow entities.
    @ArchTest
    static final ArchRule oneEntityPerTable =
            classes().that().areAnnotatedWith(Entity.class).should(mapDistinctTables());

    // IX: versioned REST paths.
    @ArchTest
    static final ArchRule featureControllersAreVersioned =
            classes().that().areAnnotatedWith(RestController.class).should(haveAVersionedRequestMapping());

    // X: audit timestamps come from JPA callbacks only.
    @ArchTest
    static final ArchRule noAuditingAnnotations = noClasses()
            .should()
            .dependOnClassesThat()
            .haveNameMatching(".*\\.(CreationTimestamp|UpdateTimestamp|CreatedDate|LastModifiedDate"
                    + "|AuditingEntityListener|EnableJpaAuditing)");

    private static DescribedPredicate<JavaClass> named(String... names) {
        Set<String> allowed = Set.of(names);
        return DescribedPredicate.describe("are one of " + allowed, c -> allowed.contains(c.getName()));
    }

    private static ArchCondition<JavaClass> beTheOnlyServiceOfTheirFeature() {
        Set<String> seen = new HashSet<>();
        return new ArchCondition<>("be the only application service of their feature") {
            @Override
            public void check(JavaClass item, ConditionEvents events) {
                if (!seen.add(item.getPackageName())) {
                    events.add(SimpleConditionEvent.violated(item, item.getName() + " is a second service"));
                }
            }

            @Override
            public void init(java.util.Collection<JavaClass> all) {
                seen.clear();
            }
        };
    }

    private static ArchCondition<JavaClass> mapDistinctTables() {
        Set<String> tables = new HashSet<>();
        return new ArchCondition<>("map distinct tables") {
            @Override
            public void init(java.util.Collection<JavaClass> all) {
                tables.clear();
            }

            @Override
            public void check(JavaClass item, ConditionEvents events) {
                String table = item.isAnnotatedWith(Table.class)
                        ? item.getAnnotationOfType(Table.class).name()
                        : item.getSimpleName();
                if (!tables.add(table.toLowerCase())) {
                    events.add(SimpleConditionEvent.violated(item, item.getName() + " re-maps table " + table));
                }
            }
        };
    }

    private static ArchCondition<JavaClass> haveAVersionedRequestMapping() {
        return new ArchCondition<>("have a @RequestMapping path starting with /api/v<major>/") {
            @Override
            public void check(JavaClass item, ConditionEvents events) {
                boolean versioned = item.isAnnotatedWith(RequestMapping.class)
                        && Arrays.stream(paths(item.getAnnotationOfType(RequestMapping.class)))
                                .allMatch(path -> path.matches("/api/v\\d+/[a-z0-9-]+.*"));
                if (!versioned) {
                    events.add(SimpleConditionEvent.violated(item, item.getName() + " has no versioned path"));
                }
            }
        };
    }

    private static String[] paths(RequestMapping mapping) {
        String[] paths = mapping.value().length > 0 ? mapping.value() : mapping.path();
        return paths.length > 0 ? paths : new String[] {""};
    }
}
