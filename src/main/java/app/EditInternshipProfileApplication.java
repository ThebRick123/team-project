package app;

import entity.JobPosting;
import interface_adapter.UiTasks;
import interface_adapter.edit_internship_profile.EditInternshipProfileController;
import interface_adapter.edit_internship_profile.EditInternshipProfilePresenter;
import interface_adapter.edit_internship_profile.EditInternshipProfileViewModel;
import use_case.edit_internship_profile.EditInternshipProfileDataAccessInterface;
import use_case.edit_internship_profile.EditInternshipProfileInteractor;
import use_case.edit_internship_profile.InternshipProfileResumeDataAccessInterface;
import use_case.edit_internship_profile.InternshipProfileMode;
import view.InternshipProfileView;

import java.beans.PropertyChangeListener;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.concurrent.Executor;

/**
 * Assembles the components of UC14.
 */
public final class EditInternshipProfileApplication {

    private final EditInternshipProfileDataAccessInterface dataAccess;
    private final InternshipProfileResumeDataAccessInterface resumeDataAccess;
    private final Executor ui;
    private final UiTasks tasks;

    public EditInternshipProfileApplication(
            EditInternshipProfileDataAccessInterface dataAccess,
            InternshipProfileResumeDataAccessInterface resumeDataAccess,
            Executor worker,
            Executor ui) {

        this.dataAccess = Objects.requireNonNull(dataAccess);
        this.resumeDataAccess = Objects.requireNonNull(resumeDataAccess);
        this.ui = Objects.requireNonNull(ui);

        this.tasks = new UiTasks(
                Objects.requireNonNull(worker),
                ui);
    }

    public void loadEditor(
            String userId,
            JobPosting posting,
            InternshipProfileMode mode,
            Runnable onSaved,
            Runnable onClose,
            Consumer<InternshipProfileView> onLoaded,
            Consumer<String> onFailure) {

        EditInternshipProfileViewModel viewModel =
                new EditInternshipProfileViewModel();

        EditInternshipProfilePresenter presenter =
                new EditInternshipProfilePresenter(viewModel, ui);

        EditInternshipProfileInteractor interactor =
                new EditInternshipProfileInteractor(
                        dataAccess,
                        resumeDataAccess,
                        presenter);

        EditInternshipProfileController controller =
                new EditInternshipProfileController(
                        interactor, mode);

        PropertyChangeListener listener =
                new PropertyChangeListener() {

                    @Override
                    public void propertyChange(
                            java.beans.PropertyChangeEvent event) {

                        if (!EditInternshipProfileViewModel.STATE_PROPERTY
                                .equals(event.getPropertyName())) {
                            return;
                        }

                        viewModel.removePropertyChangeListener(this);

                        if (viewModel.getState().isLoaded()) {

                            InternshipProfileView view =
                                    new InternshipProfileView(
                                            controller,
                                            viewModel,
                                            userId,
                                            posting,
                                            tasks,
                                            onSaved,
                                            onClose);

                            onLoaded.accept(view);

                        } else {
                            onFailure.accept(
                                    viewModel.getState().getErrorMessage());
                        }
                    }
                };

        viewModel.addPropertyChangeListener(listener);

        tasks.run(
                () -> controller.loadProfile(userId, posting),
                () -> {
                    viewModel.removePropertyChangeListener(listener);
                    onFailure.accept(
                            "Could not load internship profile.");
                });
    }
}