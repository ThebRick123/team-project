package view;

import entity.JobPosting;
import interface_adapter.edit_internship_profile.EditInternshipProfileController;
import interface_adapter.edit_internship_profile.EditInternshipProfileState;
import interface_adapter.edit_internship_profile.EditInternshipProfileViewModel;
import interface_adapter.resume.SavedResumeRow;
import interface_adapter.UiTasks;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.util.List;
import java.time.LocalDateTime;

/**
 * Displays the editor for an extended internship profile.
 */
public class InternshipProfileView extends JPanel
        implements PropertyChangeListener {

    private final EditInternshipProfileController controller;
    private final EditInternshipProfileViewModel viewModel;

    private final String userId;
    private final JobPosting posting;

    private final Runnable onClose;

    private final JLabel titleLabel = new JLabel();
    private final JCheckBox appliedCheckBox =
            new JCheckBox("Applied");

    private final DeadlineSelectionPanel deadlinePanel =
            new DeadlineSelectionPanel();

    private final JLabel attachmentLabel =
            new JLabel("No resume attached");

    private final JLabel errorLabel = new JLabel();

    private final JButton selectResumeButton =
            new JButton("Select Resume");

    private final JButton removeResumeButton =
            new JButton("Remove");

    private final JButton saveButton =
            new JButton("Save");

    private final JButton cancelButton =
            new JButton("Cancel");

    private final JButton viewPdfButton =
            new JButton("View PDF");

    private final UiTasks tasks;
    private final Runnable onSaved;

    private boolean saving = false;
    private boolean loaded = false;
    private boolean closed = false;

    private String attachmentId;

    private List<SavedResumeRow> availableResumes = List.of();

    private final PdfOpener pdfOpener =
            new DesktopPdfOpener();

    public InternshipProfileView(
            EditInternshipProfileController controller,
            EditInternshipProfileViewModel viewModel,
            String userId,
            JobPosting posting,
            UiTasks tasks,
            Runnable onSaved,
            Runnable onClose) {

        this.controller = controller;
        this.viewModel = viewModel;
        this.userId = userId;
        this.posting = posting;
        this.tasks = tasks;
        this.onSaved = onSaved;
        this.onClose = onClose;

        initializeLayout();
        initializeListeners();

        viewModel.addPropertyChangeListener(this);

        loaded = viewModel.getState().isLoaded();

        if (loaded) {
            displayProfile(viewModel.getState());
        } else {
            setEditorEnabled(false);
        }
    }

    private void setTitleText(String title) {

        String escapedTitle = title
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");

        titleLabel.setText(
                "<html><div style='width: 400px;'>"
                        + escapedTitle
                        + "</div></html>");
    }

    private void initializeLayout() {
        setLayout(new BorderLayout(0, 18));

        setBorder(BorderFactory.createEmptyBorder(
                24, 24, 24, 24));

        // Posting title
        titleLabel.setFont(
                titleLabel.getFont().deriveFont(Font.BOLD, 20f));

        setTitleText(posting.getTitle());
        add(titleLabel, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());

        GridBagConstraints constraints = new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1.0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.LINE_START;

        constraints.insets = new Insets(0, 0, 12, 0);
        form.add(appliedCheckBox, constraints);
        addSectionDivider(form, constraints);

        // Deadline section
        constraints.gridy++;
        constraints.insets = new Insets(0, 0, 6, 0);

        JLabel deadlineHeading = new JLabel("Application deadline");
        deadlineHeading.setFont(
                deadlineHeading.getFont().deriveFont(Font.BOLD));

        form.add(deadlineHeading, constraints);

        constraints.gridy++;
        constraints.insets = new Insets(0, 0, 20, 0);
        form.add(deadlinePanel, constraints);
        addSectionDivider(form, constraints);

        // Resume section
        constraints.gridy++;
        constraints.insets = new Insets(0, 0, 6, 0);

        JLabel resumeHeading = new JLabel("Attached resume");
        resumeHeading.setFont(
                resumeHeading.getFont().deriveFont(Font.BOLD));

        form.add(resumeHeading, constraints);

        constraints.gridy++;
        constraints.insets = new Insets(0, 0, 10, 0);
        form.add(attachmentLabel, constraints);

        JPanel attachmentButtons = new JPanel(
                new FlowLayout(FlowLayout.LEADING, 0, 0));

        attachmentButtons.add(viewPdfButton);
        attachmentButtons.add(Box.createHorizontalStrut(8));
        attachmentButtons.add(selectResumeButton);
        attachmentButtons.add(Box.createHorizontalStrut(8));
        attachmentButtons.add(removeResumeButton);

        constraints.gridy++;
        constraints.insets = new Insets(0, 0, 0, 0);
        form.add(attachmentButtons, constraints);

        // Keep the form at the top when the window expands.
        constraints.gridy++;
        constraints.weighty = 1.0;
        constraints.fill = GridBagConstraints.BOTH;
        form.add(Box.createGlue(), constraints);

        add(form, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new BorderLayout(0, 8));

        footer.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                1, 0, 0, 0,
                                new Color(0, 0, 0, 30)),
                        BorderFactory.createEmptyBorder(
                                12, 0, 0, 0)));

        errorLabel.setForeground(Color.RED);
        footer.add(errorLabel, BorderLayout.NORTH);

        JPanel buttons = new JPanel();

        buttons.setLayout(
                new BoxLayout(buttons, BoxLayout.X_AXIS));

        buttons.add(Box.createHorizontalGlue());
        buttons.add(cancelButton);
        buttons.add(Box.createHorizontalStrut(8));
        buttons.add(saveButton);

        footer.add(buttons, BorderLayout.SOUTH);

        add(footer, BorderLayout.SOUTH);
    }

    private void addSectionDivider(
            JPanel form,
            GridBagConstraints constraints) {

        JPanel divider = new JPanel();

        divider.setOpaque(false);

        divider.setBorder(
                BorderFactory.createMatteBorder(
                        1, 0, 0, 0,
                        new Color(0, 0, 0, 30)));

        divider.setPreferredSize(new Dimension(1, 1));

        constraints.gridy++;
        constraints.insets = new Insets(0, 0, 12, 0);

        form.add(divider, constraints);
    }

    private void initializeListeners() {
        selectResumeButton.addActionListener(
                event -> openResumeAttachmentPanel());

        removeResumeButton.addActionListener(event -> {
            attachmentId = null;
            updateAttachmentLabel();
        });

        saveButton.addActionListener(
                event -> saveProfile());

        cancelButton.addActionListener(
                event -> closeEditor());

        viewPdfButton.addActionListener(
                event -> viewAttachedResume());
    }

    private void setEditorEnabled(boolean enabled) {
        appliedCheckBox.setEnabled(enabled);
        deadlinePanel.setEnabled(enabled);
        selectResumeButton.setEnabled(enabled);
        removeResumeButton.setEnabled(
                enabled && attachmentId != null);
        saveButton.setEnabled(enabled);
        viewPdfButton.setEnabled(
                enabled && getAttachedResume() != null);
    }

    private void updateAttachmentLabel() {
        SavedResumeRow resume = getAttachedResume();

        attachmentLabel.setText(
                resume == null
                        ? "No resume attached"
                        : resume.getName());

        viewPdfButton.setEnabled(
                loaded && !saving && !closed && resume != null);

        removeResumeButton.setEnabled(attachmentId != null);
    }

    private void openResumeAttachmentPanel() {

        Window owner = SwingUtilities.getWindowAncestor(this);

        JDialog dialog = new JDialog(
                owner,
                "Select Resume",
                Dialog.ModalityType.APPLICATION_MODAL);

        ResumeAttachmentPanel panel =
                new ResumeAttachmentPanel(
                        availableResumes,
                        resumeId -> {
                            attachmentId = resumeId;
                            updateAttachmentLabel();
                            dialog.dispose();
                        },
                        dialog::dispose);

        dialog.setContentPane(panel);
        dialog.setDefaultCloseOperation(
                WindowConstants.DISPOSE_ON_CLOSE);

        dialog.setSize(650, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private SavedResumeRow getAttachedResume() {
        for (SavedResumeRow resume : availableResumes) {
            if (resume.getId().equals(attachmentId)) {
                return resume;
            }
        }

        return null;
    }

    private void viewAttachedResume() {
        SavedResumeRow resume = getAttachedResume();

        if (resume == null) {
            return;
        }

        try {
            if (!pdfOpener.open(resume.getPdf())) {
                errorLabel.setText(
                        "Opening PDFs is not supported on this computer.");
            }
        } catch (IOException exception) {
            errorLabel.setText(
                    "Could not open the selected PDF.");
        }
    }

    private void saveProfile() {

        if (!loaded || saving || closed) {
            return;
        }

        boolean applied = appliedCheckBox.isSelected();
        String selectedAttachmentId = attachmentId;
        LocalDateTime deadline = deadlinePanel.getDeadline();

        saving = true;

        setEditorEnabled(false);
        cancelButton.setEnabled(false);

        errorLabel.setText("Saving profile...");

        tasks.run(
                () -> controller.saveProfile(
                        userId,
                        posting,
                        applied,
                        selectedAttachmentId,
                        deadline),
                () -> handleFailure(
                        "Could not save internship profile."));
    }

    private void handleFailure(String message) {

        if (closed) {
            return;
        }

        saving = false;

        errorLabel.setText(message);

        setEditorEnabled(loaded);
        cancelButton.setEnabled(true);
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {

        if (closed ||
                !EditInternshipProfileViewModel.STATE_PROPERTY
                        .equals(event.getPropertyName())) {
            return;
        }

        EditInternshipProfileState state =
                (EditInternshipProfileState) event.getNewValue();

        if (state.isLoaded()) {

            loaded = true;
            displayProfile(state);

        } else if (state.isSaved()) {

            saving = false;

            JOptionPane.showMessageDialog(
                    this, state.getSuccessMessage());

            try {
                onSaved.run();
            } finally {
                closeEditor();
            }

        } else {

            handleFailure(state.getErrorMessage());
        }
    }

    private void displayProfile(
            EditInternshipProfileState state) {

        setTitleText(state.getPostingTitle());
        appliedCheckBox.setSelected(state.isApplied());
        deadlinePanel.setDeadline(state.getDeadline());
        availableResumes = state.getAvailableResumes();
        attachmentId = state.getAttachmentId();

        updateAttachmentLabel();
        errorLabel.setText("");
        setEditorEnabled(true);
    }

    public void closeEditor() {

        if (saving || closed) {
            return;
        }

        closed = true;

        viewModel.removePropertyChangeListener(this);

        onClose.run();
    }
}
