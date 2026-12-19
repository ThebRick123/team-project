package view;

import interface_adapter.resume.SavedResumeRow;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

/**
 * Displays saved resumes for the user to select
 * as an attachment to an internship profile.
 */
public class ResumeAttachmentPanel extends JPanel {

    private final DefaultListModel<SavedResumeRow> resumeListModel =
            new DefaultListModel<>();

    private final JList<SavedResumeRow> resumeList =
            new JList<>(resumeListModel);

    private final JButton attachButton = new JButton("Attach");
    private final JButton cancelButton = new JButton("Cancel");

    private final Consumer<String> onAttach;
    private final Runnable onCancel;

    /**
     * Constructs the resume attachment selection panel.
     *
     * @param resumes the available resumes
     * @param onAttach action accepting the selected resume ID
     * @param onCancel action performed when selection is cancelled
     */
    public ResumeAttachmentPanel(
            List<SavedResumeRow> resumes,
            Consumer<String> onAttach,
            Runnable onCancel) {

        this.onAttach = Objects.requireNonNull(onAttach);
        this.onCancel = Objects.requireNonNull(onCancel);

        // Header.
        JLabel title = new JLabel("Select Resume");
        title.setFont(new Font("Arial", Font.BOLD, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.add(title, BorderLayout.WEST);

        // Resume card grid.
        resumeList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        resumeList.setLayoutOrientation(JList.HORIZONTAL_WRAP);
        resumeList.setVisibleRowCount(-1);

        resumeList.setFixedCellWidth(
                ResumeCardRenderer.CARD_WIDTH);

        resumeList.setFixedCellHeight(
                ResumeCardRenderer.CARD_HEIGHT);

        resumeList.setCellRenderer(new ResumeCardRenderer());

        resumeList.getAccessibleContext()
                .setAccessibleName("Available resumes");

        for (SavedResumeRow resume : resumes) {
            resumeListModel.addElement(resume);
        }

        // Footer.
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.LEADING, 8, 0));

        buttonPanel.add(attachButton);
        buttonPanel.add(cancelButton);

        // Panel layout.
        setLayout(new BorderLayout(10, 10));
        setBorder(
                BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(header, BorderLayout.NORTH);
        add(new JScrollPane(resumeList), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Listeners.
        resumeList.addListSelectionListener(
                event -> updateButtonStates());

        attachButton.addActionListener(
                event -> attachSelectedResume());

        cancelButton.addActionListener(
                event -> this.onCancel.run());

        updateButtonStates();
    }

    private void updateButtonStates() {
        attachButton.setEnabled(
                resumeList.getSelectedValue() != null);
    }

    private void attachSelectedResume() {
        SavedResumeRow selectedResume =
                resumeList.getSelectedValue();

        if (selectedResume != null) {
            onAttach.accept(selectedResume.getId());
        }
    }
}