package id.mangkal;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import jakarta.persistence.Entity;
import org.springframework.data.repository.Repository;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;

@AnalyzeClasses(packages = "id.mangkal", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule pureModulesHaveNoFrameworkOrIo = noClasses()
            .that()
            .resideInAnyPackage("id.mangkal.scoring..", "id.mangkal.planner..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(
                    "org.springframework..",
                    "jakarta.persistence..",
                    "java.io..",
                    "java.nio.file..",
                    "java.net..",
                    "java.sql..")
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule controllersDoNotTouchRepositories = noClasses()
            .that()
            .areAnnotatedWith(RestController.class)
            .should()
            .dependOnClassesThat()
            .areAssignableTo(Repository.class)
            .orShould()
            .dependOnClassesThat()
            .areAssignableTo(JdbcClient.class)
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule controllersDoNotExposeEntities = noClasses()
            .that()
            .areAnnotatedWith(RestController.class)
            .should()
            .dependOnClassesThat()
            .areAnnotatedWith(Entity.class)
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule transactionsOnlyInServices = methods()
            .that()
            .areAnnotatedWith(Transactional.class)
            .should()
            .beDeclaredInClassesThat()
            .areAnnotatedWith(Service.class)
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule transactionalClassesAreServices = classes()
            .that()
            .areAnnotatedWith(Transactional.class)
            .should()
            .beAnnotatedWith(Service.class)
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule modulesAreFreeOfCycles =
            slices().matching("id.mangkal.(*)..").should().beFreeOfCycles();

    @ArchTest
    static final ArchRule commonDependsOnNoModule = noClasses()
            .that()
            .resideInAPackage("id.mangkal.common..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(
                    "id.mangkal.auth..",
                    "id.mangkal.vendor..",
                    "id.mangkal.companion..",
                    "id.mangkal.admin..",
                    "id.mangkal.geo..",
                    "id.mangkal.scoring..",
                    "id.mangkal.planner..",
                    "id.mangkal.plan..",
                    "id.mangkal.map..",
                    "id.mangkal.report..",
                    "id.mangkal.conversation..",
                    "id.mangkal.channel..",
                    "id.mangkal.voice..",
                    "id.mangkal.weather..",
                    "id.mangkal.jobs..",
                    "id.mangkal.data..",
                    "id.mangkal.evaluation..");
}
