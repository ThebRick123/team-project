package use_case.edit_internship_profile;

import entity.InternshipProfile;
import entity.JobPosting;
import entity.Resume;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Interactor for loading and saving internship profiles.
 */
public class EditInternshipProfileInteractor
        implements EditInternshipProfileInputBoundary {

    private final EditInternshipProfileDataAccessInterface dataAccess;
    private final InternshipProfileResumeDataAccessInterface resumeDataAccess;
    private final EditInternshipProfileOutputBoundary outputBoundary;

    public EditInternshipProfileInteractor(
            EditInternshipProfileDataAccessInterface dataAccess,
            InternshipProfileResumeDataAccessInterface resumeDataAccess,
            EditInternshipProfileOutputBoundary outputBoundary) {

        this.dataAccess = Objects.requireNonNull(dataAccess);
        this.resumeDataAccess = Objects.requireNonNull(resumeDataAccess);
        this.outputBoundary = Objects.requireNonNull(outputBoundary);
    }

    @Override
    public void loadProfile(LoadInternshipProfileInputData inputData) {

        if (inputData == null
                || !validInput(inputData.getUserId(),
                inputData.getPosting())) {
            outputBoundary.prepareFailView("Invalid user or job posting.");
            return;
        }

        EditInternshipProfileOutputData outputData;

        try {
            Optional<InternshipProfile> existing =
                    dataAccess.findProfile(
                            inputData.getUserId(),
                            inputData.getPosting().getStableId());

            InternshipProfile profile;

            if (inputData.getMode() == InternshipProfileMode.CREATE) {

                if (existing.isPresent()) {
                    outputBoundary.prepareFailView(
                            "This job posting is already saved.");
                    return;
                }

                profile = new InternshipProfile.InternshipProfileBuilder(
                        inputData.getPosting()).build();

            } else {

                if (existing.isEmpty()) {
                    outputBoundary.prepareFailView(
                            "This job posting is no longer in your shortlist.");
                    return;
                }

                profile = existing.get();
            }

            List<Resume> availableResumes =
                    resumeDataAccess.findAllByOwner(inputData.getUserId());

            String attachmentId = profile.getAttachmentId();

            if (attachmentId != null
                    && availableResumes.stream().noneMatch(
                    resume -> resume.getId().equals(
                            profile.getAttachmentId()))) {
                attachmentId = null;
            }

            outputData = new EditInternshipProfileOutputData(
                    profile.getJob().getStableId(),
                    profile.getJob().getTitle(),
                    profile.isApplied(),
                    attachmentId,
                    profile.getDeadline(),
                    availableResumes);

        } catch (IllegalStateException exception) {
            outputBoundary.prepareFailView(
                    "The internship profile could not be loaded.");
            return;
        }

        outputBoundary.prepareLoadSuccessView(outputData);
    }

    @Override
    public void saveProfile(EditInternshipProfileInputData inputData) {

        if (inputData == null
                || !validInput(inputData.getUserId(),
                inputData.getPosting())) {
            outputBoundary.prepareFailView("Invalid user or job posting.");
            return;
        }

        InternshipProfile profile;

        try {
            if (!validAttachment(inputData.getUserId(),
                    inputData.getAttachmentId())) {
                outputBoundary.prepareFailView(
                        "The selected resume is unavailable.");
                return;
            }

            profile = new InternshipProfile.InternshipProfileBuilder(
                    inputData.getPosting())
                    .applied(inputData.isApplied())
                    .attachmentId(inputData.getAttachmentId())
                    .deadline(inputData.getDeadline())
                    .build();

            boolean saved;

            if (inputData.getMode() == InternshipProfileMode.CREATE) {

                saved = dataAccess.saveProfileIfAbsent(
                        inputData.getUserId(), profile);

                if (!saved) {
                    outputBoundary.prepareFailView(
                            "This job posting is already saved.");
                    return;
                }

            } else {

                saved = dataAccess.updateProfileIfPresent(
                        inputData.getUserId(), profile);

                if (!saved) {
                    outputBoundary.prepareFailView(
                            "This job posting is no longer in your shortlist.");
                    return;
                }
            }

        } catch (IllegalStateException exception) {
            outputBoundary.prepareFailView(
                    "The internship profile could not be saved.");
            return;
        }

        outputBoundary.prepareSaveSuccessView(toOutputData(profile));
    }

    private boolean validInput(String userId, JobPosting posting) {
        return userId != null
                && !userId.isBlank()
                && posting != null;
    }

    private boolean validAttachment(String userId, String attachmentId) {
        return attachmentId == null
                || resumeDataAccess.findById(attachmentId)
                .filter(resume -> resume.getOwner().getUserId().equals(userId))
                .isPresent();
    }

    private EditInternshipProfileOutputData toOutputData(
            InternshipProfile profile) {

        return new EditInternshipProfileOutputData(
                profile.getJob().getStableId(),
                profile.getJob().getTitle(),
                profile.isApplied(),
                profile.getAttachmentId(),
                profile.getDeadline(),
                List.of());
    }
}