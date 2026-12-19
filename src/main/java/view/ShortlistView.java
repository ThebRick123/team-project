package view;

import interface_adapter.resume.SavedResumeRow;
import interface_adapter.view_shortlist.ViewShortlistState;
import interface_adapter.view_shortlist.ViewShortlistViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/** Swing page for viewing saved internship postings. */
public final class ShortlistView extends JPanel {

  private final JLabel status = new JLabel();
  private final JTextField url = new JTextField();
  private final JButton refresh = new JButton("Refresh shortlist");
  private final JButton open = new JButton("Open application page");
  private final JButton remove = new JButton("Remove from Shortlist");
  private final JButton editProfile = new JButton("Edit Profile");
  private final Consumer<String> onEditProfile;
  private final JButton tailor = new JButton("Tailor Resume");
  private final JButton viewAttachment =
        new JButton("View Attachment");

  private final Consumer<String> onRemove;
  private final BiConsumer<String, String> onTailor;

  private final PdfOpener pdfOpener =
        new DesktopPdfOpener();

  private final DefaultTableModel tableModel =
        new DefaultTableModel(
                new String[] {
                    "Title", "Company", "Location", "Applied", "Deadline", "Resume"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 4) {
                    return DeadlineCell.class;
                }

                return String.class;
            }
        };

  private final JTable table = new JTable(tableModel);
  private List<ViewShortlistState.Row> displayed = List.of();
  private boolean loading;

  private static final DateTimeFormatter DEADLINE_FORMAT =
          DateTimeFormatter.ofPattern(
                  "MM/dd/yyyy, hh:mm a",
                  Locale.ENGLISH);

  private static final class DeadlineCell {
    private final LocalDateTime deadline;

    private DeadlineCell(LocalDateTime deadline) {
        this.deadline = deadline;
    }
  }

  /**
   * Constructs the Shortlist page without removal support.
   *
   * @param viewModel the View Shortlist view model
   * @param links the application link opener
   * @param reload action for requesting the latest saved postings
   */
  public ShortlistView(
      ViewShortlistViewModel viewModel,
      LinkOpener links,
      Runnable reload) {
    this(viewModel, links, reload, null);
  }

  /**
   * Constructs the Shortlist page with optional removal support.
   *
   * @param viewModel the View Shortlist view model
   * @param links the application link opener
   * @param reload action for requesting the latest saved postings
   * @param onRemove action for removing a posting by stable ID
   */
  public ShortlistView(
      ViewShortlistViewModel viewModel,
      LinkOpener links,
      Runnable reload,
      Consumer<String> onRemove) {
    this(viewModel, links, reload, onRemove, null);
  }

  /**
   * Constructs the Shortlist page with optional removal and tailoring.
   *
   * @param viewModel the View Shortlist view model
   * @param links the application link opener
   * @param reload action for requesting the latest saved postings
   * @param onRemove action for removing a posting by stable ID
   * @param onTailor action receiving the posting ID and title
   */

  public ShortlistView(
          ViewShortlistViewModel viewModel,
          LinkOpener links,
          Runnable reload,
          Consumer<String> onRemove,
          BiConsumer<String, String> onTailor) {

      this(viewModel, links, reload,
              onRemove, onTailor, null);
  }

  public ShortlistView(
          ViewShortlistViewModel viewModel,
          LinkOpener links,
          Runnable reload,
          Consumer<String> onRemove,
          BiConsumer<String, String> onTailor,
          Consumer<String> onEditProfile) {

    super(new BorderLayout(12, 12));

    Objects.requireNonNull(viewModel);
    Objects.requireNonNull(links);
    Objects.requireNonNull(reload);

    this.onRemove = onRemove;
    this.onTailor = onTailor;
    this.onEditProfile = onEditProfile;

    setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

    JPanel header = new JPanel(new BorderLayout(0, 8));

    JLabel title = new JLabel("My Shortlist");
    title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));

    header.add(title, BorderLayout.NORTH);
    header.add(status, BorderLayout.SOUTH);
    add(header, BorderLayout.NORTH);

    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    table.setRowSorter(createSorter());
    table.setDefaultRenderer(
        DeadlineCell.class,
        new DefaultTableCellRenderer() {

            @Override
            protected void setValue(Object value) {

                LocalDateTime deadline =
                        ((DeadlineCell) value).deadline;

                setText(deadline == null
                        ? ""
                        : deadline.format(DEADLINE_FORMAT));
            }
        });
    table.setRowHeight(30);
    table.setFillsViewportHeight(true);

    table.getAccessibleContext().setAccessibleName(
        "Saved internship postings");

    table.getSelectionModel().addListSelectionListener(
        event -> updateSelection());

    add(new JScrollPane(table), BorderLayout.CENTER);

    final JPanel footer = new JPanel(new BorderLayout(0, 8));

    final JPanel address = new JPanel(new BorderLayout(8, 0));
    JLabel urlLabel = new JLabel("Application URL");
    urlLabel.setLabelFor(url);

    url.setEditable(false);
    url.getAccessibleContext().setAccessibleName(
        "Selected application URL");

    address.add(urlLabel, BorderLayout.WEST);
    address.add(url, BorderLayout.CENTER);

    JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
    actions.add(refresh);
    actions.add(open);

    if (onRemove != null) {
      actions.add(remove);
    }

    if (onEditProfile != null) {
        actions.add(editProfile);
    }

    actions.add(viewAttachment);

    if (onTailor != null) {
        actions.add(tailor);
    }

    footer.add(address, BorderLayout.NORTH);
    footer.add(actions, BorderLayout.SOUTH);

    add(footer, BorderLayout.SOUTH);

    refresh.addActionListener(event -> reload.run());

    open.addActionListener(
        event -> {
          int selected = table.getSelectedRow();
          if (selected < 0 || loading) {
            return;
          }

          int index = table.convertRowIndexToModel(selected);
          if (index < 0 || index >= displayed.size()) {
            return;
          }

          String applicationUrl = displayed.get(index).getApplicationUrl();
          if (applicationUrl == null || applicationUrl.isBlank()) {
            return;
          }

          try {
            links.open(applicationUrl);

            // Clear any previous browser error after a successful open.
            int count = displayed.size();
            status.setText(
                count + " saved internship "
                    + (count == 1 ? "posting." : "postings."));
            status.setForeground(getForeground());

          } catch (IOException | RuntimeException exception) {
            status.setText(
                "Could not open the browser. Copy the application URL instead.");
            status.setForeground(new Color(160, 30, 30));
          }
        });

    remove.addActionListener(
        event -> {
          if (onRemove == null || loading) {
            return;
          }

          int selected = table.getSelectedRow();
          if (selected < 0) {
            return;
          }

          int index = table.convertRowIndexToModel(selected);
          if (index < 0 || index >= displayed.size()) {
            return;
          }

          String postingId = displayed.get(index).getId();
          if (postingId == null || postingId.isBlank()) {
            return;
          }

          remove.setEnabled(false);
          onRemove.accept(postingId);
        });

    editProfile.addActionListener(event -> {

        if (onEditProfile == null || loading) {
            return;
        }

        int selected = table.getSelectedRow();

        if (selected < 0) {
            return;
        }

        int index = table.convertRowIndexToModel(selected);

        if (index < 0 || index >= displayed.size()) {
            return;
        }

        String postingId = displayed.get(index).getId();

        if (postingId == null || postingId.isBlank()) {
            return;
        }

        onEditProfile.accept(postingId);
    });

    viewAttachment.addActionListener(
        event -> viewSelectedAttachment());

    tailor.addActionListener(
        event -> {
          if (onTailor == null || loading) {
            return;
          }

          int selected = table.getSelectedRow();
          if (selected < 0) {
            return;
          }

          int index = table.convertRowIndexToModel(selected);
          if (index < 0 || index >= displayed.size()) {
            return;
          }

          ViewShortlistState.Row row = displayed.get(index);

          if (row.getId() == null || row.getId().isBlank()) {
            return;
          }

          onTailor.accept(row.getId(), row.getTitle());
        });

    viewModel.addPropertyChangeListener(
        event -> {
          if (ViewShortlistViewModel.STATE_PROPERTY.equals(
              event.getPropertyName())) {
            render(viewModel.getState());
          }
        });

    render(viewModel.getState());
  }

    private TableRowSorter<DefaultTableModel> createSorter() {
        TableRowSorter<DefaultTableModel> sorter =
                new TableRowSorter<>(tableModel);

        sorter.setComparator(4, (left, right) -> {

            boolean descending =
                    sorter.getSortKeys().stream()
                            .anyMatch(key ->
                                    key.getColumn() == 4
                                            && key.getSortOrder()
                                            == SortOrder.DESCENDING);

            Comparator<LocalDateTime> comparator =
                    descending
                            ? Comparator.nullsFirst(Comparator.naturalOrder())
                            : Comparator.nullsLast(Comparator.naturalOrder());

            return comparator.compare(
                    ((DeadlineCell) left).deadline,
                    ((DeadlineCell) right).deadline);
        });
        return sorter;
    }

    private void render(ViewShortlistState state) {
    displayed = state.getRows();
    loading = state.isLoading();

    table.clearSelection();
    tableModel.setRowCount(0);

   for (ViewShortlistState.Row row : displayed) {
       tableModel.addRow(
               new Object[] {
                       row.getTitle(),
                       row.getCompany(),
                       row.getLocation(),
                       row.isApplied() ? "Yes" : "No",
                       new DeadlineCell(row.getDeadline()),
                       row.getAttachedResumeName()
               });
   }

    if (!state.getMessage().isEmpty()) {
      status.setText(state.getMessage());
    } else if (displayed.isEmpty()) {
      status.setText("Press Refresh shortlist to load saved postings.");
    } else {
      int count = displayed.size();
      status.setText(
          count + " saved internship "
              + (count == 1 ? "posting." : "postings."));
    }

    status.setForeground(
        state.isError() ? new Color(160, 30, 30) : getForeground());

    refresh.setEnabled(!loading);
    updateSelection();
  }

  private void updateSelection() {
    int selected = table.getSelectedRow();
    int index = selected < 0 ? -1 : table.convertRowIndexToModel(selected);

    boolean valid = index >= 0 && index < displayed.size();

    String applicationUrl =
        valid ? displayed.get(index).getApplicationUrl() : "";

    url.setText(applicationUrl == null ? "" : applicationUrl);

    open.setEnabled(
        valid && !loading && applicationUrl != null
            && !applicationUrl.isBlank());

    remove.setEnabled(
        onRemove != null && valid && !loading
            && displayed.get(index).getId() != null
            && !displayed.get(index).getId().isBlank());

    editProfile.setEnabled(
        onEditProfile != null && valid && !loading
                && displayed.get(index).getId() != null
                && !displayed.get(index).getId().isBlank());

    viewAttachment.setEnabled(
        valid && !loading
                && displayed.get(index).getAttachedResume() != null);

    tailor.setEnabled(
        onTailor != null && valid && !loading
            && displayed.get(index).getId() != null
            && !displayed.get(index).getId().isBlank());
  }

  private void viewSelectedAttachment() {
    int selected = table.getSelectedRow();

    if (selected < 0 || loading) {
        return;
    }

    int index = table.convertRowIndexToModel(selected);

    if (index < 0 || index >= displayed.size()) {
        return;
    }

    SavedResumeRow resume =
            displayed.get(index).getAttachedResume();

    if (resume == null) {
        return;
    }

    try {
        if (!pdfOpener.open(resume.getPdf())) {
            status.setText(
                    "Opening PDFs is not supported on this computer.");
            status.setForeground(new Color(160, 30, 30));
        }
    } catch (IOException exception) {
        status.setText("Could not open the attached PDF.");
        status.setForeground(new Color(160, 30, 30));
    }
  }
}