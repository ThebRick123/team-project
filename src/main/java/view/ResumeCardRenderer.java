package view;

import interface_adapter.resume.SavedResumeRow;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;

/**
 * Draws one resume card with a thumbnail box,
 * name and date.
 */
final class ResumeCardRenderer extends JPanel
        implements ListCellRenderer<SavedResumeRow> {

    static final int CARD_WIDTH = 140;
    static final int CARD_HEIGHT = 190;

    private final JLabel thumbnail =
            new JLabel("PDF", SwingConstants.CENTER);

    private final JLabel nameLabel =
            new JLabel("", SwingConstants.CENTER);

    private final JLabel dateLabel =
            new JLabel("", SwingConstants.CENTER);

    ResumeCardRenderer() {
        super(new BorderLayout(0, 6));

        thumbnail.setOpaque(true);
        thumbnail.setBackground(Color.WHITE);
        thumbnail.setForeground(Color.GRAY);
        thumbnail.setBorder(
                BorderFactory.createLineBorder(Color.GRAY));
        thumbnail.setPreferredSize(
                new Dimension(CARD_WIDTH - 24, 110));

        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);
        text.add(nameLabel);
        text.add(dateLabel);

        add(thumbnail, BorderLayout.NORTH);
        add(text, BorderLayout.CENTER);

        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    }

    @Override
    public Component getListCellRendererComponent(
            JList<? extends SavedResumeRow> list,
            SavedResumeRow resume,
            int index,
            boolean isSelected,
            boolean cellHasFocus) {

        nameLabel.setText(resume.getName());
        dateLabel.setText(resume.getDate());

        Color background = isSelected
                ? list.getSelectionBackground()
                : list.getBackground();

        Color foreground = isSelected
                ? list.getSelectionForeground()
                : list.getForeground();

        setBackground(background);
        nameLabel.setForeground(foreground);
        dateLabel.setForeground(foreground);

        return this;
    }
}