package com.jobverify.entity;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import java.time.LocalDateTime;

@Document(collection = "verification_items")
public class VerificationItem implements LongIdDocument {

    @Id
    private Long id;

    @DocumentReference
    private Application application;

    private String itemType;  // e.g., "EDUCATION", "EXPERIENCE", "RESUME", "CERTIFICATE"

    private String submittedInfo;  // Text info submitted by applicant

    private String documentFileName;  // Uploaded file name
    private String documentOriginalName;  // Original file name
    private String documentMimeType;

    private VerificationStatus status;

    private String hrNote;  // HR's note on this item

    @CreatedDate
    private LocalDateTime createdAt;

    private LocalDateTime reviewedAt;

    public enum VerificationStatus {
        PENDING, VERIFIED, FLAGGED
    }

    // Constructors
    public VerificationItem() {}

    @Override
    public void initializeForInsert() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (status == null) status = VerificationStatus.PENDING;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Application getApplication() { return application; }
    public void setApplication(Application application) { this.application = application; }
    public String getItemType() { return itemType; }
    public void setItemType(String itemType) { this.itemType = itemType; }
    public String getSubmittedInfo() { return submittedInfo; }
    public void setSubmittedInfo(String submittedInfo) { this.submittedInfo = submittedInfo; }
    public String getDocumentFileName() { return documentFileName; }
    public void setDocumentFileName(String documentFileName) { this.documentFileName = documentFileName; }
    public String getDocumentOriginalName() { return documentOriginalName; }
    public void setDocumentOriginalName(String documentOriginalName) { this.documentOriginalName = documentOriginalName; }
    public String getDocumentMimeType() { return documentMimeType; }
    public void setDocumentMimeType(String documentMimeType) { this.documentMimeType = documentMimeType; }
    public VerificationStatus getStatus() { return status; }
    public void setStatus(VerificationStatus status) { this.status = status; }
    public String getHrNote() { return hrNote; }
    public void setHrNote(String hrNote) { this.hrNote = hrNote; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
}
