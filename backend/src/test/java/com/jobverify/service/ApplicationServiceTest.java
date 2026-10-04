package com.jobverify.service;

import com.jobverify.config.MongoIdGenerator;
import com.jobverify.entity.Application;
import com.jobverify.entity.Company;
import com.jobverify.entity.Job;
import com.jobverify.entity.User;
import com.jobverify.entity.VerificationItem;
import com.jobverify.exception.BadRequestException;
import com.jobverify.exception.ForbiddenException;
import com.jobverify.repository.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Proxy;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ApplicationServiceTest {

    private final User applicant = new User("applicant", "applicant@example.test",
            "password", User.Role.APPLICANT);
    private final User hr = new User("hr", "hr@example.test", "password", User.Role.HR);
    private final Company company = new Company();
    private final Job job = new Job();
    private final Application application = new Application();
    private final VerificationItem item = new VerificationItem();
    private ApplicationService service;
    private int deletedApplications;
    private int deletedVerificationItems;
    private int jobSaves;
    private Path temporaryUploadRoot;

    @BeforeEach
    void setUp() throws IOException {
        temporaryUploadRoot = Files.createTempDirectory("jobverify-application-test-");
        applicant.setId(1L);
        hr.setId(2L);
        company.setId(3L);
        company.setUser(hr);
        job.setId(4L);
        job.setCompany(company);
        job.setStatus(Job.JobStatus.OPEN);
        application.setId(10L);
        application.setApplicant(applicant);
        application.setJob(job);
        application.setStatus(Application.ApplicationStatus.FLAGGED);
        application.setCoverLetter("Original letter");
        deletedApplications = 0;
        deletedVerificationItems = 0;
        jobSaves = 0;
        item.setId(20L);
        item.setApplication(application);
        item.setItemType("EDUCATION");
        item.setSubmittedInfo("Original information");
        item.setDocumentFileName("10/document.pdf");
        item.setStatus(VerificationItem.VerificationStatus.FLAGGED);
        item.setHrNote("Please correct this");
        item.setReviewedAt(LocalDateTime.now());

        ApplicationRepository applications = proxy(ApplicationRepository.class, (method, args) -> {
            return switch (method) {
                case "findById" -> Optional.of(application);
                case "save" -> args[0];
                case "delete" -> {
                    deletedApplications++;
                    yield null;
                }
                default -> throw new UnsupportedOperationException(method);
            };
        });
        UserRepository users = proxy(UserRepository.class, (method, args) -> {
            if (method.equals("findByUsername")) {
                return "hr".equals(args[0]) ? Optional.of(hr) : Optional.of(applicant);
            }
            return throwUnsupported(method);
        });
        VerificationItemRepository items = proxy(VerificationItemRepository.class, (method, args) -> switch (method) {
            case "findById" -> Optional.of(item);
            case "save" -> args[0];
            case "deleteByApplication" -> {
                deletedVerificationItems++;
                yield 1L;
            }
            default -> throw new UnsupportedOperationException(method);
        });

        JobRepository jobs = proxy(JobRepository.class, (method, args) -> {
            if (method.equals("save")) {
                jobSaves++;
                return args[0];
            }
            return throwUnsupported(method);
        });
        service = new ApplicationService(applications, jobs, users, items, proxy(CompanyRepository.class, (method, args) ->
                throwUnsupported(method)), new MongoIdGenerator(null));
        ReflectionTestUtils.setField(service, "uploadDir", temporaryUploadRoot.toString());
    }

    @AfterEach
    void cleanUp() throws IOException {
        if (Files.exists(temporaryUploadRoot)) {
            try (var paths = Files.walk(temporaryUploadRoot)) {
                for (Path path : paths.sorted(java.util.Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }

    @Test
    void applicantCanUpdateCoverLetterAndFlaggedApplicationReturnsToReview() {
        Application updated = service.updateApplication("applicant", application.getId(), "Corrected letter");

        assertEquals("Corrected letter", updated.getCoverLetter());
        assertEquals(Application.ApplicationStatus.UNDER_REVIEW, updated.getStatus());
    }

    @Test
    void finalizedApplicationCannotBeEdited() {
        application.setStatus(Application.ApplicationStatus.REJECTED);

        assertThrows(BadRequestException.class,
                () -> service.updateApplication("applicant", application.getId(), "New letter"));
    }

    @Test
    void editingVerificationResetsHrReviewAndKeepsExistingDocument() throws Exception {
        VerificationItem updated = service.updateVerificationItem(
                "applicant", item.getId(), "EDUCATION", "Corrected information", null);

        assertEquals("Corrected information", updated.getSubmittedInfo());
        assertEquals("10/document.pdf", updated.getDocumentFileName());
        assertEquals(VerificationItem.VerificationStatus.PENDING, updated.getStatus());
        assertNull(updated.getHrNote());
        assertNull(updated.getReviewedAt());
        assertEquals(Application.ApplicationStatus.UNDER_REVIEW, application.getStatus());
    }

    @Test
    void applicantCannotEditAnotherUsersApplication() {
        User anotherApplicant = new User("other", "other@example.test", "password", User.Role.APPLICANT);
        anotherApplicant.setId(2L);
        application.setApplicant(anotherApplicant);

        assertThrows(ForbiddenException.class,
                () -> service.updateApplication("applicant", application.getId(), "New letter"));
    }

    @Test
    void applicantCanDeleteOwnUnfinalizedApplicationAndItsVerificationItems() throws Exception {
        Path applicationFiles = Files.createDirectories(temporaryUploadRoot.resolve("10"));
        Files.writeString(applicationFiles.resolve("document.pdf"), "test file");

        service.deleteApplication("applicant", application.getId());

        assertEquals(1, deletedVerificationItems);
        assertEquals(1, deletedApplications);
        assertFalse(Files.exists(applicationFiles));
    }

    @Test
    void applicantCannotDeleteFinalizedApplication() {
        application.setStatus(Application.ApplicationStatus.VERIFIED);

        assertThrows(BadRequestException.class,
                () -> service.deleteApplication("applicant", application.getId()));
        assertEquals(0, deletedVerificationItems);
        assertEquals(0, deletedApplications);
    }

    @Test
    void approvingApplicantAutomaticallyClosesTheirJob() {
        Application reviewed = service.reviewApplication("hr", application.getId(), "VERIFIED", "Offer accepted");

        assertEquals(Application.ApplicationStatus.VERIFIED, reviewed.getStatus());
        assertEquals("Offer accepted", reviewed.getHrComment());
        assertEquals(Job.JobStatus.CLOSED, job.getStatus());
        assertEquals(1, jobSaves);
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
