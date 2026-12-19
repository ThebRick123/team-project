package use_case.edit_internship_profile;

import entity.JobPosting;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Input data for saving an internship profile.
 */
public class EditInternshipProfileInputData {

    private final String userId;
    private final JobPosting posting;
    private final boolean applied;
    private final String attachmentId;
    private final LocalDateTime deadline;
    private final InternshipProfileMode mode;

    public EditInternshipProfileInputData(
            String userId,
            JobPosting posting,
            boolean applied,
            String attachmentId,
            LocalDateTime deadline,
            InternshipProfileMode mode) {

        this.userId = userId;
        this.posting = posting;
        this.applied = applied;
        this.attachmentId = attachmentId;
        this.deadline = deadline;
        this.mode = Objects.requireNonNull(mode);
    }

    String getUserId() {
        return userId;
    }

    JobPosting getPosting() {
        return posting;
    }

    boolean isApplied() {
        return applied;
    }

    String getAttachmentId() {
        return attachmentId;
    }

    LocalDateTime getDeadline() {
        return deadline;
    }

    InternshipProfileMode getMode() {
        return mode;
    }
}