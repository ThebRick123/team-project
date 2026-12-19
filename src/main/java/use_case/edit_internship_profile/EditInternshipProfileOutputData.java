package use_case.edit_internship_profile;

import entity.Resume;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Output data for the Edit Internship Profile use case.
 */
public class EditInternshipProfileOutputData {

    private final String postingId;
    private final String postingTitle;
    private final boolean applied;
    private final String attachmentId;
    private final LocalDateTime deadline;
    private final List<Resume> availableResumes;

    public EditInternshipProfileOutputData(
            String postingId,
            String postingTitle,
            boolean applied,
            String attachmentId,
            LocalDateTime deadline,
            List<Resume> availableResumes) {
        this.postingId = postingId;
        this.postingTitle = postingTitle;
        this.applied = applied;
        this.attachmentId = attachmentId;
        this.deadline = deadline;
        this.availableResumes = List.copyOf(availableResumes);
    }

    public String getPostingId() {
        return postingId;
    }

    public String getPostingTitle() {
        return postingTitle;
    }

    public boolean isApplied() {
        return applied;
    }

    public String getAttachmentId() {
        return attachmentId;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public List<Resume> getAvailableResumes() {
        return availableResumes;
    }
}