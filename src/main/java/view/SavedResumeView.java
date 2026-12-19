package view;

import interface_adapter.resume.ResumeStateListener;
import interface_adapter.resume.SavedResumeRow;
import interface_adapter.resume.SavedResumeState;
import interface_adapter.resume.SavedResumeViewModel;
import interface_adapter.resume.delete_resume.DeleteResumeController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.List;
import java.util.function.Predicate;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

/**
 * Home screen of the resume feature: a grid of saved resume cards
 * (thumbnail, name, date) with a "Resume Builder" button in the top-right.
 */
public class SavedResumeView extends JPanel
    implements ActionListener, ResumeStateListener {

  private final String viewName = SavedResumeViewModel.VIEW_NAME;
  private final SavedResumeViewModel viewModel;

  private final DefaultListModel<SavedResumeRow> resumeListModel =
      new DefaultListModel<>();

  private final JList<SavedResumeRow> resumeList =
      new JList<>(resumeListModel);

  private final JLabel errorLabel = new JLabel();

  private final JButton builderButton;
  private final JButton viewButton;
  private final JButton deleteButton;

  private DeleteResumeController deleteResumeController;
  private Runnable onOpenBuilder;
  private PdfOpener pdfOpener = new DesktopPdfOpener();
  private Predicate<String> deleteConfirmation = this::askBeforeDeleting;

  /**
   * Constructs the view.
   *
   * @param viewModel the view model backing this screen
   */
  public SavedResumeView(SavedResumeViewModel viewModel) {
    this.viewModel = viewModel;
    this.viewModel.addListener(this);

    this.builderButton = new JButton(SavedResumeViewModel.BUILDER_BUTTON_LABEL);
    this.viewButton = new JButton(
        SavedResumeViewModel.VIEW_BUTTON_LABEL);
    this.deleteButton = new JButton(
        SavedResumeViewModel.DELETE_BUTTON_LABEL);

    // Header: title on the left, builder button on the right.
    JLabel title = new JLabel(SavedResumeViewModel.TITLE_LABEL);
    title.setFont(new Font("Arial", Font.BOLD, 24));

    JPanel header = new JPanel(new BorderLayout());
    header.add(title, BorderLayout.WEST);
    header.add(builderButton, BorderLayout.EAST);

    // Card grid: a wrapping JList so cards flow to the next row.
    resumeList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    resumeList.setLayoutOrientation(JList.HORIZONTAL_WRAP);
    resumeList.setVisibleRowCount(-1);
    resumeList.setFixedCellWidth(ResumeCardRenderer.CARD_WIDTH);
    resumeList.setFixedCellHeight(ResumeCardRenderer.CARD_HEIGHT);
    resumeList.setCellRenderer(new ResumeCardRenderer());
    resumeList.getAccessibleContext().setAccessibleName("Saved resumes");

    resumeList.addListSelectionListener(
        event -> updateButtonStates());
    resumeList.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent event) {
        if (event.getClickCount() == 2) {
          viewSelectedResume();
        }
      }
    });

    // Footer: actions for the selected card, then any error text.
    JPanel buttonPanel = new JPanel(
        new FlowLayout(FlowLayout.LEADING, 8, 0));
    buttonPanel.add(viewButton);
    buttonPanel.add(deleteButton);

    JPanel footer = new JPanel(new GridLayout(0, 1, 0, 6));
    footer.add(buttonPanel);
    footer.add(errorLabel);

    setLayout(new BorderLayout(10, 10));
    setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
    add(header, BorderLayout.NORTH);
    add(new JScrollPane(resumeList), BorderLayout.CENTER);
    add(footer, BorderLayout.SOUTH);

    builderButton.addActionListener(this);
    viewButton.addActionListener(this);
    deleteButton.addActionListener(this);

    errorLabel.setForeground(new Color(160, 30, 30));
    updateButtonStates();
  }

  public void setDeleteResumeController(
      DeleteResumeController deleteResumeController) {
    this.deleteResumeController = deleteResumeController;
  }

  /**
   * Called when the user clicks "Resume Builder". Wired by the app layer.
   */
  public void setOnOpenBuilder(Runnable onOpenBuilder) {
    this.onOpenBuilder = onOpenBuilder;
  }

  @Override
  public void actionPerformed(ActionEvent event) {
    Object source = event.getSource();

    if (source == builderButton) {
      if (onOpenBuilder != null) {
        onOpenBuilder.run();
      }
    } else if (source == viewButton) {
      viewSelectedResume();
    } else if (source == deleteButton) {
      deleteSelectedResume();
    }
  }

  private void updateButtonStates() {
    boolean hasSelection = resumeList.getSelectedValue() != null;
    viewButton.setEnabled(hasSelection);
    deleteButton.setEnabled(hasSelection);
  }

  private void viewSelectedResume() {
    SavedResumeRow selectedResume = resumeList.getSelectedValue();

    if (selectedResume == null) {
      errorLabel.setText("Please select a resume first.");
      return;
    }

    try {
      if (!pdfOpener.open(selectedResume.getPdf())) {
        errorLabel.setText("Opening PDFs is not supported on this computer.");
      }
    } catch (IOException exception) {
      errorLabel.setText("Could not open the selected PDF.");
    }
  }

  private void deleteSelectedResume() {
    SavedResumeRow selectedResume = resumeList.getSelectedValue();

    if (selectedResume == null) {
      errorLabel.setText("Please select a resume first.");
      return;
    }

    if (deleteResumeController == null) {
      errorLabel.setText("Delete resume controller is not set.");
      return;
    }

    if (deleteConfirmation.test("Are you sure you want to delete this resume?")) {
      deleteResumeController.deleteResume(selectedResume.getId());
    }
  }

  private boolean askBeforeDeleting(String question) {
    return JOptionPane.showConfirmDialog(this, question, "Delete Resume",
        JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
  }

  /** Replaces how PDFs are opened; tests use this instead of the desktop viewer. */
  void setPdfOpener(PdfOpener pdfOpener) {
    this.pdfOpener = pdfOpener;
  }

  /** Replaces the delete confirmation dialog; tests use this to answer Yes or No. */
  void setDeleteConfirmation(Predicate<String> deleteConfirmation) {
    this.deleteConfirmation = deleteConfirmation;
  }

  @Override
  public void stateChanged() {
    SavedResumeState state = viewModel.getState();

    resumeListModel.clear();

    List<SavedResumeRow> resumes = state.getResumes();

    for (SavedResumeRow resume : resumes) {
      resumeListModel.addElement(resume);
    }

    errorLabel.setText(state.getError());
    updateButtonStates();
  }

  public String getViewName() {
    return viewName;
  }

  /**
   * Draws one card: a thumbnail box with the name and date underneath.
   */
}