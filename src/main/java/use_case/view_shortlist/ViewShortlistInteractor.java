package use_case.view_shortlist;

import entity.InternshipProfile;
import entity.Resume;
import use_case.resume.ResumeDataAccessException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Interactor for retrieving a user's saved internship postings. */
public final class ViewShortlistInteractor implements ViewShortlistInputBoundary {

  private final ViewShortlistDataAccessInterface dataAccess;
  private final ViewShortlistOutputBoundary outputBoundary;
  private final ViewShortlistResumeDataAccessInterface resumeDataAccess;

  /**
   * Constructs the interactor.
   *
   * @param dataAccess the shortlist data access interface
   * @param outputBoundary the output boundary
   */
  public ViewShortlistInteractor(
          ViewShortlistDataAccessInterface dataAccess,
          ViewShortlistResumeDataAccessInterface resumeDataAccess,
          ViewShortlistOutputBoundary outputBoundary) {

    this.dataAccess = Objects.requireNonNull(dataAccess);
    this.resumeDataAccess = Objects.requireNonNull(resumeDataAccess);
    this.outputBoundary = Objects.requireNonNull(outputBoundary);
  }

  @Override
  public void execute(ViewShortlistInputData inputData) {
    if (inputData == null
            || inputData.getUserId() == null
            || inputData.getUserId().isBlank()) {
      outputBoundary.prepareFailView("Create a profile before viewing your shortlist.");
      return;
    }

    try {
      String userId = inputData.getUserId();

      List<InternshipProfile> profiles =
              dataAccess.getSavedProfiles(userId);

      Map<String, Resume> resumesById = new HashMap<>();

      boolean hasAttachments = profiles.stream()
              .anyMatch(profile -> profile.getAttachmentId() != null);

      if (hasAttachments) {
        for (Resume resume : resumeDataAccess.findAllByOwner(userId)) {
          resumesById.put(resume.getId(), resume);
        }
      }

      ViewShortlistOutputData outputData =
              new ViewShortlistOutputData(profiles, resumesById);

      outputBoundary.prepareSuccessView(outputData);

    } catch (IllegalStateException | ResumeDataAccessException exception) {
      outputBoundary.prepareFailView(
              "Could not load your shortlist. Try again.");
    }
  }
}