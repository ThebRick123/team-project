package interface_adapter.edit_internship_profile;

import entity.JobPosting;
import use_case.edit_internship_profile.EditInternshipProfileInputBoundary;
import use_case.edit_internship_profile.EditInternshipProfileInputData;
import use_case.edit_internship_profile.LoadInternshipProfileInputData;
import use_case.edit_internship_profile.InternshipProfileMode;

import java.util.Objects;
import java.time.LocalDateTime;

/**
 * Controller for the Edit Internship Profile use case.
 */
public class EditInternshipProfileController {

    private final EditInternshipProfileInputBoundary interactor;
    private final InternshipProfileMode mode;

    public EditInternshipProfileController(
            EditInternshipProfileInputBoundary interactor,
            InternshipProfileMode mode) {

        this.interactor = Objects.requireNonNull(interactor);
        this.mode = Objects.requireNonNull(mode);
    }

    /**
     * Requests to load an internship profile.
     *
     * @param userId the user's identifier
     * @param posting the selected job posting
     */
    public void loadProfile(String userId, JobPosting posting) {

        LoadInternshipProfileInputData inputData =
                new LoadInternshipProfileInputData(
                        userId, posting, mode);

        interactor.loadProfile(inputData);
    }

    /**
     * Requests to save an internship profile.
     *
     * @param userId the user's identifier
     * @param posting the selected job posting
     * @param applied whether the user has applied
     * @param attachmentId the attached resume's identifier
     * @param deadline the application deadline
     */
    public void saveProfile(
            String userId,
            JobPosting posting,
            boolean applied,
            String attachmentId,
            LocalDateTime deadline) {

        EditInternshipProfileInputData inputData =
                new EditInternshipProfileInputData(
                        userId,
                        posting,
                        applied,
                        attachmentId,
                        deadline,
                        mode);

        interactor.saveProfile(inputData);
    }
}