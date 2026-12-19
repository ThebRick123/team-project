package view;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.YearMonth;

/**
 * Allows the user to select an optional application deadline.
 */
public class DeadlineSelectionPanel extends JPanel {

    private final JCheckBox deadlineCheckBox =
            new JCheckBox("Set application deadline");

    private final JCheckBox use24HourCheckBox =
            new JCheckBox("Use 24-hour time");

    private final JComboBox<Integer> yearBox =
            new JComboBox<>();

    private final JComboBox<Integer> monthBox =
            new JComboBox<>();

    private final JComboBox<Integer> dayBox =
            new JComboBox<>();

    private final JComboBox<Integer> hourBox =
            new JComboBox<>();

    private final JComboBox<Integer> minuteBox =
            new JComboBox<>();

    private final JComboBox<String> periodBox =
            new JComboBox<>(new String[] {"AM", "PM"});

    private final JLabel periodLabel =
            new JLabel("AM/PM");

    public DeadlineSelectionPanel() {

        LocalDateTime now = LocalDateTime.now();

        for (int year = now.getYear() - 10;
             year <= now.getYear() + 10; year++) {
            yearBox.addItem(year);
        }

        for (int month = 1; month <= 12; month++) {
            monthBox.addItem(month);
        }

        for (int hour = 1; hour <= 12; hour++) {
            hourBox.addItem(hour);
        }

        for (int minute = 0; minute < 60; minute++) {
            minuteBox.addItem(minute);
        }

        setLayout(new BorderLayout(0, 8));

        add(deadlineCheckBox, BorderLayout.NORTH);


        JPanel fields = new JPanel(new BorderLayout(0, 12));

        JPanel dateFields = new JPanel(new GridLayout(2, 3, 8, 4));

        dateFields.add(new JLabel("Year"));
        dateFields.add(new JLabel("Month"));
        dateFields.add(new JLabel("Day"));

        dateFields.add(yearBox);
        dateFields.add(monthBox);
        dateFields.add(dayBox);

        JPanel timeFields = new JPanel(new GridLayout(2, 3, 8, 4));

        timeFields.add(new JLabel("Hour"));
        timeFields.add(new JLabel("Minute"));
        timeFields.add(periodLabel);

        timeFields.add(hourBox);
        timeFields.add(minuteBox);
        timeFields.add(periodBox);

        fields.add(dateFields, BorderLayout.NORTH);
        fields.add(timeFields, BorderLayout.CENTER);

        add(fields, BorderLayout.CENTER);

        yearBox.addActionListener(event -> updateDays());
        monthBox.addActionListener(event -> updateDays());

        deadlineCheckBox.addActionListener(
                event -> updateSelectionEnabled());

        use24HourCheckBox.addActionListener(event -> {
            int hour24 = readHour24();
            displayHour(hour24);
        });

        setDeadline(null);
    }

    private void updateDays() {

        int year = (Integer) yearBox.getSelectedItem();
        int month = (Integer) monthBox.getSelectedItem();

        Integer previousDay =
                (Integer) dayBox.getSelectedItem();

        int maximumDay =
                YearMonth.of(year, month).lengthOfMonth();

        dayBox.removeAllItems();

        for (int day = 1; day <= maximumDay; day++) {
            dayBox.addItem(day);
        }

        if (previousDay != null) {
            dayBox.setSelectedItem(
                    Math.min(previousDay, maximumDay));
        }
    }

    private void updateSelectionEnabled() {

        boolean enabled =
                isEnabled() && deadlineCheckBox.isSelected();

        yearBox.setEnabled(enabled);
        monthBox.setEnabled(enabled);
        dayBox.setEnabled(enabled);
        hourBox.setEnabled(enabled);
        minuteBox.setEnabled(enabled);
        periodBox.setEnabled(enabled);
    }

    public LocalDateTime getDeadline() {

        if (!deadlineCheckBox.isSelected()) {
            return null;
        }

        return LocalDateTime.of(
                (Integer) yearBox.getSelectedItem(),
                (Integer) monthBox.getSelectedItem(),
                (Integer) dayBox.getSelectedItem(),
                readHour24(),
                (Integer) minuteBox.getSelectedItem());
    }

    public void setDeadline(LocalDateTime deadline) {

        deadlineCheckBox.setSelected(deadline != null);

        LocalDateTime value = deadline == null
                ? LocalDateTime.now()
                : deadline;

        if (((DefaultComboBoxModel<Integer>) yearBox.getModel())
                .getIndexOf(value.getYear()) == -1) {
            yearBox.addItem(value.getYear());
        }

        yearBox.setSelectedItem(value.getYear());
        monthBox.setSelectedItem(value.getMonthValue());

        updateDays();

        dayBox.setSelectedItem(value.getDayOfMonth());

        int hour24 = value.getHour();
        int hour12 = hour24 % 12;
        hourBox.setSelectedItem(
                hour12 == 0 ? 12 : hour12);
        periodBox.setSelectedItem(
                hour24 >= 12 ? "PM" : "AM");

        minuteBox.setSelectedItem(value.getMinute());

        updateSelectionEnabled();
    }

    private void displayHour(int hour24) {

        boolean use24Hour = use24HourCheckBox.isSelected();

        hourBox.removeAllItems();

        if (use24Hour) {

            for (int hour = 0; hour < 24; hour++) {
                hourBox.addItem(hour);
            }

            hourBox.setSelectedItem(hour24);

        } else {

            for (int hour = 1; hour <= 12; hour++) {
                hourBox.addItem(hour);
            }

            int hour12 = hour24 % 12;

            hourBox.setSelectedItem(
                    hour12 == 0 ? 12 : hour12);

            periodBox.setSelectedItem(
                    hour24 >= 12 ? "PM" : "AM");
        }

        periodLabel.setVisible(!use24Hour);
        periodBox.setVisible(!use24Hour);

        updateSelectionEnabled();

        revalidate();
        repaint();
    }

    private int readHour24() {

        int hour = (Integer) hourBox.getSelectedItem();

        return hour % 12
                + ("PM".equals(periodBox.getSelectedItem()) ? 12 : 0);
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        deadlineCheckBox.setEnabled(enabled);
        updateSelectionEnabled();
    }
}