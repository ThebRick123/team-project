package interface_adapter.view_shortlist;

import entity.InternshipProfile;
import entity.JobPosting;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;

import entity.Resume;
import interface_adapter.resume.SavedResumeRow;
import use_case.view_shortlist.ViewShortlistOutputBoundary;
import use_case.view_shortlist.ViewShortlistOutputData;

/** Presenter for the View Shortlist use case. */
public final class ViewShortlistPresenter implements ViewShortlistOutputBoundary {

  private final ViewShortlistViewModel viewModel;
  private final Executor ui;

  /** Creates a presenter using synchronous state updates. */
  public ViewShortlistPresenter(ViewShortlistViewModel viewModel) {
    this(viewModel, Runnable::run);
  }

  /** Creates a presenter using the supplied UI executor. */
  public ViewShortlistPresenter(ViewShortlistViewModel viewModel, Executor ui) {
    this.viewModel = Objects.requireNonNull(viewModel);
    this.ui = Objects.requireNonNull(ui);
  }

  @Override
  public void prepareSuccessView(ViewShortlistOutputData outputData) {
    List<ViewShortlistState.Row> rows = new ArrayList<>();

    for (InternshipProfile profile : outputData.getProfiles()) {
      JobPosting posting = profile.getJob();
      String location = posting.getLocation();

      Resume resume =
              outputData.getAttachedResume(profile.getAttachmentId());

      SavedResumeRow attachedResume = resume == null
              ? null
              : new SavedResumeRow(
              resume.getId(),
              resume.getName(),
              resume.getDate().toString(),
              resume.getPdf());

      if (location.isBlank()) {
        location = "Not specified";
      }

      rows.add(
              new ViewShortlistState.Row(
                      posting.getStableId(),
                      posting.getTitle(),
                      posting.getCompany(),
                      location,
                      posting.getApplicationUrl(),
                      profile.isApplied(),
                      profile.getDeadline(),
                      attachedResume));
    } // Missing closing brace

    String message = "";
    if (rows.isEmpty()) {
      message = "No internship postings saved yet.";
    }

    ViewShortlistState state =
            new ViewShortlistState(rows, message, false, false);

    ui.execute(() -> viewModel.setState(state));
  }

  @Override
  public void prepareFailView(String errorMessage) {
    ViewShortlistState state =
        new ViewShortlistState(List.of(), errorMessage, false, true);

    ui.execute(() -> viewModel.setState(state));
  }
}
