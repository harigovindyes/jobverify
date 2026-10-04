package com.jobverify.service;

import com.jobverify.config.MongoIdGenerator;
import com.jobverify.entity.Application;
import com.jobverify.entity.Company;
import com.jobverify.entity.Job;
import com.jobverify.entity.User;
import com.jobverify.repository.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JobServiceTest {

    private final User hr = new User("hr", "hr@example.test", "password", User.Role.HR);
    private final User otherHr = new User("other-hr", "other@example.test", "password", User.Role.HR);
    private final Company company = new Company();
    private final Job job = new Job();
    private final Application application = new Application();
    private JobService service;
    private Path uploadRoot;
    private int jobDeletes;
    private int applicationDeletes;
    private int verificationDeletes;

    @BeforeEach
    void setUp() throws IOException {
        uploadRoot = Files.createTempDirectory("jobverify-job-test-");
        hr.setId(1L);
        otherHr.setId(2L);
        company.setId(3L);
        company.setUser(hr);
        job.setId(4L);
        job.setCompany(company);
        application.setId(5L);
        application.setJob(job);

        jobDeletes = 0;
        applicationDeletes = 0;
        verificationDeletes = 0;
        JobRepository jobs = proxy(JobRepository.class, (method, args) -> switch (method) {
            case "findById" -> Optional.of(job);
            case "delete" -> {
                jobDeletes++;
                yield null;
            }
            default -> throw new UnsupportedOperationException(method);
        });
        CompanyRepository companies = proxy(CompanyRepository.class, (method, args) ->
                method.equals("findByUser")
                        ? Optional.of(args[0] == otherHr ? new Company() : company)
                        : throwUnsupported(method));
        UserRepository users = proxy(UserRepository.class, (method, args) -> {
            if (!method.equals("findByUsername")) return throwUnsupported(method);
            return "other-hr".equals(args[0]) ? Optional.of(otherHr) : Optional.of(hr);
        });
        ApplicationRepository applications = proxy(ApplicationRepository.class, (method, args) -> switch (method) {
            case "findByJobOrderByAppliedAtDesc" -> List.of(application);
            case "delete" -> {
                applicationDeletes++;
                yield null;
            }
            default -> throw new UnsupportedOperationException(method);
        });
        VerificationItemRepository items = proxy(VerificationItemRepository.class, (method, args) -> {
            if (method.equals("deleteByApplication")) {
                verificationDeletes++;
                return 1L;
            }
            return throwUnsupported(method);
        });

        service = new JobService(jobs, companies, users, applications, items, new MongoIdGenerator(null));
        ReflectionTestUtils.setField(service, "uploadDir", uploadRoot.toString());
    }

    @AfterEach
    void cleanUp() throws IOException {
        if (Files.exists(uploadRoot)) {
            try (var paths = Files.walk(uploadRoot)) {
                for (Path path : paths.sorted(java.util.Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }

    @Test
    void owningHrDeletesJobAndAssociatedApplicationsFilesAndVerificationItems() throws Exception {
        Path applicationFiles = Files.createDirectories(uploadRoot.resolve("5"));
        Files.writeString(applicationFiles.resolve("resume.pdf"), "test");

        service.deleteJob("hr", job.getId());

        assertEquals(1, jobDeletes);
        assertEquals(1, applicationDeletes);
        assertEquals(1, verificationDeletes);
        assertFalse(Files.exists(applicationFiles));
    }

    @Test
    void differentHrCannotDeleteAnotherCompanysJob() {
        assertThrows(com.jobverify.exception.ForbiddenException.class,
                () -> service.deleteJob("other-hr", job.getId()));

        assertEquals(0, jobDeletes);
        assertEquals(0, applicationDeletes);
        assertEquals(0, verificationDeletes);
    }

    private static <T> T proxy(Class<T> type, Invocation invocation) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                (proxy, method, args) -> {
                    if (method.getDeclaringClass() == Object.class) {
                        return switch (method.getName()) {
                            case "toString" -> type.getSimpleName() + " test double";
                            case "hashCode" -> System.identityHashCode(proxy);
                            case "equals" -> proxy == args[0];
                            default -> null;
                        };
                    }
                    return invocation.invoke(method.getName(), args);
                }));
    }

    private static Object throwUnsupported(String method) {
        throw new UnsupportedOperationException(method);
    }

    @FunctionalInterface
    private interface Invocation {
        Object invoke(String method, Object[] args);
    }
}
