package app;

import interface_adapter.UiTasks;
import use_case.profile.ProfileRepository;
import use_case.view_shortlist.ViewShortlistDataAccessInterface;

import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import entity.InternshipProfile;

/**
 * Opens the internship profile editor for a saved posting.
 */
public final class EditSavedProfileAction
        implements Consumer<String> {

    private final ProfileRepository profiles;
    private final ViewShortlistDataAccessInterface shortlist;
    private final EditInternshipProfileAction editAction;
    private final Consumer<String> onFailure;
    private final UiTasks tasks;

    public EditSavedProfileAction(
            ProfileRepository profiles,
            ViewShortlistDataAccessInterface shortlist,
            EditInternshipProfileAction editAction,
            Consumer<String> onFailure,
            Executor worker,
            Executor ui) {

        this.profiles = Objects.requireNonNull(profiles);
        this.shortlist = Objects.requireNonNull(shortlist);
        this.editAction = Objects.requireNonNull(editAction);
        this.onFailure = Objects.requireNonNull(onFailure);

        this.tasks = new UiTasks(
                Objects.requireNonNull(worker),
                Objects.requireNonNull(ui));
    }

    @Override
    public void accept(String stableId) {

        tasks.read(
                profiles::loadSnapshot,

                saved -> {
                    if (saved.isEmpty()) {
                        onFailure.accept(
                                "Create a profile before editing internships.");
                        return;
                    }

                    String userId = saved.get()
                            .getProfile()
                            .getOwner()
                            .getUserId();

                    findPosting(userId, stableId);
                },

                () -> onFailure.accept(
                        "Could not read your profile. Try again."));
    }

    private void findPosting(String userId, String stableId) {

        tasks.read(
                () -> shortlist.getSavedProfiles(userId)
                        .stream()
                        .map(InternshipProfile::getJob)
                        .filter(posting -> posting.getStableId()
                                .equals(stableId))
                        .findFirst(),

                posting -> {
                    if (posting.isEmpty()) {
                        onFailure.accept(
                                "This job posting is no longer in your shortlist.");
                        return;
                    }

                    editAction.openWindow(userId, posting.get());
                },

                () -> onFailure.accept(
                        "Could not retrieve the saved posting."));
    }
}