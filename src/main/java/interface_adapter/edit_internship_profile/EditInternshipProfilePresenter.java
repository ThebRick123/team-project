package interface_adapter.edit_internship_profile;

import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

import use_case.edit_internship_profile.EditInternshipProfileOutputBoundary;
import use_case.edit_internship_profile.EditInternshipProfileOutputData;

import interface_adapter.resume.SavedResumeRow;

/**
 * Presenter for the Edit Internship Profile use case.
 */
public class EditInternshipProfilePresenter
        implements EditInternshipProfileOutputBoundary {

    private final EditInternshipProfileViewModel viewModel;
    private final Executor ui;

    public EditInternshipProfilePresenter(
            EditInternshipProfileViewModel viewModel) {
        this(viewModel, Runnable::run);
    }

    public EditInternshipProfilePresenter(
            EditInternshipProfileViewModel viewModel,
            Executor ui) {
        this.viewModel = Objects.requireNonNull(viewModel);
        this.ui = Objects.requireNonNull(ui);
    }

    @Override
    public void prepareLoadSuccessView(
            EditInternshipProfileOutputData outputData) {

        ui.execute(() -> {
            EditInternshipProfileState state =
                    toState(outputData);

            state.setLoaded(true);

            viewModel.setState(state);
        });
    }

    @Override
    public void prepareSaveSuccessView(
            EditInternshipProfileOutputData outputData) {

        ui.execute(() -> {
            EditInternshipProfileState state =
                    toState(outputData);

            state.setSaved(true);
            state.setSuccessMessage(
                    outputData.getPostingTitle()
                            + " profile saved successfully.");

            viewModel.setState(state);
        });
    }

    @Override
    public void prepareFailView(String errorMessage) {

        ui.execute(() -> {
            EditInternshipProfileState state =
                    new EditInternshipProfileState();

            state.setErrorMessage(errorMessage);

            viewModel.setState(state);
        });
    }

    private EditInternshipProfileState toState(
            EditInternshipProfileOutputData outputData) {

        EditInternshipProfileState state =
                new EditInternshipProfileState();

        state.setPostingId(outputData.getPostingId());
        state.setPostingTitle(outputData.getPostingTitle());
        state.setApplied(outputData.isApplied());
        state.setAttachmentId(outputData.getAttachmentId());
        state.setDeadline(outputData.getDeadline());

        state.setAvailableResumes(
                outputData.getAvailableResumes().stream()
                        .map(resume -> new SavedResumeRow(
                                resume.getId(),
                                resume.getName(),
                                resume.getDate().toString(),
                                resume.getPdf()))
                        .collect(Collectors.toList()));

        return state;
    }
}