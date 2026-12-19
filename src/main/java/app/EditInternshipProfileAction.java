package app;

import entity.JobPosting;
import interface_adapter.UiTasks;
import use_case.profile.ProfileRepository;
import use_case.edit_internship_profile.InternshipProfileMode;
import view.InternshipProfileView;

import javax.swing.*;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/**
 * Opens the internship profile editor for a selected posting.
 */
public final class EditInternshipProfileAction
        implements Consumer<JobPosting> {

    private final Component parent;
    private final ProfileRepository profiles;
    private final EditInternshipProfileApplication application;
    private final UiTasks tasks;
    private final Runnable onSaved;
    private final InternshipProfileMode mode;

    public EditInternshipProfileAction(
            Component parent,
            ProfileRepository profiles,
            EditInternshipProfileApplication application,
            Executor worker,
            Executor ui,
            Runnable onSaved,
            InternshipProfileMode mode) {

        this.parent = Objects.requireNonNull(parent);
        this.profiles = Objects.requireNonNull(profiles);
        this.application = Objects.requireNonNull(application);
        this.onSaved = Objects.requireNonNull(onSaved);
        this.mode = Objects.requireNonNull(mode);

        this.tasks = new UiTasks(
                Objects.requireNonNull(worker),
                Objects.requireNonNull(ui));
    }

    @Override
    public void accept(JobPosting posting) {

        tasks.read(
                profiles::loadSnapshot,
                saved -> {
                    if (saved.isEmpty()) {
                        reportError(
                                "Create a profile before editing internships.");
                        return;
                    }

                    String userId = saved.get()
                            .getProfile()
                            .getOwner()
                            .getUserId();

                    openWindow(userId, posting);
                },
                () -> reportError(
                        "Could not read your profile. Try again."));
    }

    void openWindow(
            String userId,
            JobPosting posting) {

        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(parent),
                mode == InternshipProfileMode.CREATE
                        ? "Save to Shortlist"
                        : "Edit Internship Profile",
                Dialog.ModalityType.APPLICATION_MODAL);

        application.loadEditor(
                userId,
                posting,
                mode,
                onSaved,
                dialog::dispose,

                view -> {
                    dialog.setContentPane(view);

                    dialog.setDefaultCloseOperation(
                            WindowConstants.DO_NOTHING_ON_CLOSE);

                    dialog.addWindowListener(new WindowAdapter() {
                        @Override
                        public void windowClosing(WindowEvent event) {
                            view.closeEditor();
                        }
                    });

                    dialog.pack();
                    dialog.setLocationRelativeTo(parent);
                    dialog.setVisible(true);
                },

                message -> {
                    dialog.dispose();
                    reportError(message);
                });
    }

    private void reportError(String message) {

        JOptionPane.showMessageDialog(
                parent,
                message,
                "Edit Internship Profile",
                JOptionPane.ERROR_MESSAGE);
    }
}