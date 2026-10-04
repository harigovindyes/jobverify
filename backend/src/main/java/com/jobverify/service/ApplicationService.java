package com.jobverify.service;

import com.jobverify.entity.*;
import com.jobverify.config.MongoIdGenerator;
import com.jobverify.exception.BadRequestException;
import com.jobverify.exception.ForbiddenException;
import com.jobverify.exception.ResourceNotFoundException;
import com.jobverify.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final VerificationItemRepository verificationItemRepository;
    private final CompanyRepository companyRepository;
    private final MongoIdGenerator mongoIdGenerator;
    private String uploadDir = "uploads";

    public ApplicationService(ApplicationRepository applicationRepository,
                              JobRepository jobRepository,
                              UserRepository userRepository,
                              VerificationItemRepository verificationItemRepository,
                              CompanyRepository companyRepository,
                              MongoIdGenerator mongoIdGenerator) {
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
        this.verificationItemRepository = verificationItemRepository;
        this.companyRepository = companyRepository;
        this.mongoIdGenerator = mongoIdGenerator;
    }

    public Application applyForJob(String username, Long jobId, String coverLetter) {
        User applicant = getUserByUsername(username);
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (job.getStatus() != Job.JobStatus.OPEN) {
            throw new BadRequestException("This job is no longer accepting applications");
        }

        if (applicationRepository.existsByJobAndApplicant(job, applicant)) {
            throw new BadRequestException("You have already applied for this job");
        }

        Application application = new Application();
        application.setJob(job);
        application.setApplicant(applicant);
        application.setCoverLetter(coverLetter);
        application.setStatus(Application.ApplicationStatus.PENDING);

        return applicationRepository.save(mongoIdGenerator.assignId(application));
    }

    public List<Application> getMyApplications(String username) {
        User applicant = getUserByUsername(username);
        return applicationRepository.findByApplicantOrderByAppliedAtDesc(applicant);
    }

    public Application updateApplication(String username, Long applicationId, String coverLetter) {
        User applicant = getUserByUsername(username);
        Application application = getEditableApplication(applicant, applicationId);
        application.setCoverLetter(coverLetter);
        if (application.getStatus() == Application.ApplicationStatus.FLAGGED) {
            application.setStatus(Application.ApplicationStatus.UNDER_REVIEW);
        }
        return applicationRepository.save(application);
    }

    public void deleteApplication(String username, Long applicationId) throws IOException {
        User applicant = getUserByUsername(username);
        Application application = getEditableApplication(applicant, applicationId);
        Path applicationUploadDir = Paths.get(uploadDir).resolve(String.valueOf(applicationId))
                .toAbsolutePath().normalize();
        Path uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        if (!applicationUploadDir.startsWith(uploadRoot)) {
            throw new IOException("Invalid application upload directory");
        }

        if (Files.exists(applicationUploadDir)) {
            try (var paths = Files.walk(applicationUploadDir)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
        verificationItemRepository.deleteByApplication(application);
        applicationRepository.delete(application);
    }

    public Application getApplicationById(Long id, String username) {
        Application app = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));

        User user = getUserByUsername(username);
        // Either the applicant or an HR user from the same company can view
        boolean isApplicant = app.getApplicant().getId().equals(user.getId());
        boolean isHR = user.getRole() == User.Role.HR;

        if (!isApplicant && !isHR) {
            throw new ForbiddenException("Access denied");
        }

        return app;
    }

    // HR: get all applications for HR's company jobs
    public List<Application> getApplicationsForHr(String username) {
        User hrUser = getUserByUsername(username);
        return companyRepository.findByUser(hrUser)
                .map(company -> jobRepository.findByCompanyOrderByCreatedAtDesc(company).stream()
                        .flatMap(job -> applicationRepository.findByJobOrderByAppliedAtDesc(job).stream())
                        .sorted(Comparator.comparing(Application::getAppliedAt,
                                Comparator.nullsLast(Comparator.reverseOrder())))
                        .toList())
                .orElseGet(List::of);
    }

    // HR: update application status and add comment
    public Application reviewApplication(String username, Long applicationId, String status, String comment) {
        User hrUser = getUserByUsername(username);
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));

        // Verify HR owns this job's company
        if (!application.getJob().getCompany().getUser().getId().equals(hrUser.getId())) {
            throw new ForbiddenException("You can only review applications for your company's jobs");
        }

        Application.ApplicationStatus newStatus;
        try {
            newStatus = Application.ApplicationStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid application status");
        }
        application.setStatus(newStatus);

        if (comment != null && !comment.isBlank()) {
            application.setHrComment(comment);
        }

        Application reviewedApplication = applicationRepository.save(application);
        if (newStatus == Application.ApplicationStatus.VERIFIED
                && application.getJob().getStatus() != Job.JobStatus.CLOSED) {
            application.getJob().setStatus(Job.JobStatus.CLOSED);
            jobRepository.save(application.getJob());
        }
        return reviewedApplication;
    }

    // Verification items
    public VerificationItem submitVerificationItem(String username, Long applicationId,
                                                    String itemType, String submittedInfo,
                                                    MultipartFile file) throws IOException {
        User applicant = getUserByUsername(username);
        Application application = getEditableApplication(applicant, applicationId);

        VerificationItem item = new VerificationItem();
        item.setApplication(application);
        item.setItemType(itemType);
        item.setSubmittedInfo(submittedInfo);
        item.setStatus(VerificationItem.VerificationStatus.PENDING);

        if (file != null && !file.isEmpty()) {
            String storedFileName = saveFile(file, applicationId);
            item.setDocumentFileName(storedFileName);
            item.setDocumentOriginalName(file.getOriginalFilename());
            item.setDocumentMimeType(file.getContentType());
        }

        // Move application to UNDER_REVIEW if it was PENDING
        if (application.getStatus() == Application.ApplicationStatus.PENDING
                || application.getStatus() == Application.ApplicationStatus.FLAGGED) {
            application.setStatus(Application.ApplicationStatus.UNDER_REVIEW);
            applicationRepository.save(application);
        }

        return verificationItemRepository.save(mongoIdGenerator.assignId(item));
    }

    public VerificationItem updateVerificationItem(String username, Long itemId,
                                                    String itemType, String submittedInfo,
                                                    MultipartFile file) throws IOException {
        User applicant = getUserByUsername(username);
        VerificationItem item = verificationItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Verification item not found"));
        Application application = getEditableApplication(applicant, item.getApplication().getId());

        if (itemType == null || itemType.isBlank()) {
            throw new BadRequestException("Item type is required");
        }
        if ((submittedInfo == null || submittedInfo.isBlank())
                && (file == null || file.isEmpty())
                && item.getDocumentFileName() == null) {
            throw new BadRequestException("Provide information or attach a document");
        }

        item.setItemType(itemType);
        item.setSubmittedInfo(submittedInfo);
        if (file != null && !file.isEmpty()) {
            String storedFileName = saveFile(file, application.getId());
            item.setDocumentFileName(storedFileName);
            item.setDocumentOriginalName(file.getOriginalFilename());
            item.setDocumentMimeType(file.getContentType());
        }
        item.setStatus(VerificationItem.VerificationStatus.PENDING);
        item.setHrNote(null);
        item.setReviewedAt(null);
        if (application.getStatus() == Application.ApplicationStatus.FLAGGED) {
            application.setStatus(Application.ApplicationStatus.UNDER_REVIEW);
            applicationRepository.save(application);
        }
        return verificationItemRepository.save(item);
    }

    public List<VerificationItem> getVerificationItems(Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        return verificationItemRepository.findByApplicationOrderByCreatedAtAsc(application);
    }

    // HR: review a single verification item
    public VerificationItem reviewVerificationItem(String username, Long itemId,
                                                    String status, String note) {
        User hrUser = getUserByUsername(username);
        VerificationItem item = verificationItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Verification item not found"));

        // Verify HR owns this job's company
        if (!item.getApplication().getJob().getCompany().getUser().getId().equals(hrUser.getId())) {
            throw new ForbiddenException("Access denied");
        }

        try {
            item.setStatus(VerificationItem.VerificationStatus.valueOf(status.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid status. Use VERIFIED or FLAGGED");
        }

        if (note != null && !note.isBlank()) {
            item.setHrNote(note);
        }

        item.setReviewedAt(LocalDateTime.now());
        return verificationItemRepository.save(item);
    }

    private String saveFile(MultipartFile file, Long applicationId) throws IOException {
        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename()
                .replaceAll("[^a-zA-Z0-9._-]", "_");

        Path uploadPath = Paths.get(uploadDir, String.valueOf(applicationId));
        Files.createDirectories(uploadPath);

        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return applicationId + "/" + fileName;
    }

    private Application getEditableApplication(User applicant, Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));

        if (!application.getApplicant().getId().equals(applicant.getId())) {
            throw new ForbiddenException("You can only edit your own applications");
        }
        if (application.getStatus() == Application.ApplicationStatus.VERIFIED
                || application.getStatus() == Application.ApplicationStatus.REJECTED) {
            throw new BadRequestException("This application can no longer be edited");
        }
        return application;
    }

    public Path getDocumentPath(String storedFileName) {
        return Paths.get(uploadDir, storedFileName);
    }

    private User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
