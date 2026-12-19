package interface_adapter.edit_internship_profile;

import java.util.List;
import java.time.LocalDateTime;

import interface_adapter.resume.SavedResumeRow;

/**
 * Holds the presentation state for the Edit Internship Profile use case.
 */
public class EditInternshipProfileState {

    private String postingId = "";
    private String postingTitle = "";

    private boolean applied;
    private String attachmentId;
    private LocalDateTime deadline;
    private List<SavedResumeRow> availableResumes = List.of();

    private boolean loaded;
    private boolean saved;

    private String successMessage = "";
    private String errorMessage = "";

    public String getPostingId() {
        return postingId;
    }

    public void setPostingId(String postingId) {
        this.postingId = postingId;
    }

    public String getPostingTitle() {
        return postingTitle;
    }

    public void setPostingTitle(String postingTitle) {
        this.postingTitle = postingTitle;
    }

    public boolean isApplied() {
        return applied;
    }

    public void setApplied(boolean applied) {
        this.applied = applied;
    }

    public String getAttachmentId() {
        return attachmentId;
    }

    public void setAttachmentId(String attachmentId) {
        this.attachmentId = attachmentId;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }

    public List<SavedResumeRow> getAvailableResumes() {
        return availableResumes;
    }

    public void setAvailableResumes(
            List<SavedResumeRow> availableResumes) {

        this.availableResumes = List.copyOf(availableResumes);
    }

    public boolean isLoaded() {
        return loaded;
    }

    public void setLoaded(boolean loaded) {
        this.loaded = loaded;
    }

    public boolean isSaved() {
        return saved;
    }

    public void setSaved(boolean saved) {
        this.saved = saved;
    }

    public String getSuccessMessage() {
        return successMessage;
    }

    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}