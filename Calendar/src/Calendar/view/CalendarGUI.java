package calendar.view;

import calendar.model.Event;
import calendar.model.EventLocation;
import calendar.model.EventPrivacy;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.*;
import javax.swing.event.ListSelectionListener;
import javax.swing.text.NumberFormatter;

/**
 * A Java Swing implementation of the calendar view. Handles the graphical user interface for
 * interacting with the calendar.
 */
public class CalendarGUI extends JFrame implements ICalendarView {

    private final JList<Event> eventList;
    private final DefaultListModel<Event> eventListModel;
    private final JSpinner yearSpinner;
    private final JSpinner monthSpinner;
    private final JSpinner daySpinner;
    private final JButton showScheduleButton;
    private final JButton createEventButton;
    private final JButton editEventButton;
    private final JButton createCalendarButton;
    private final JComboBox<String> calendarComboBox;
    private final DefaultComboBoxModel<String> calendarComboBoxModel;

    /** Constructs the main GUI window for the calendar application. */
    public CalendarGUI() {
        super("Calendar Application");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(700, 500);
        this.setLayout(new BorderLayout(10, 10));

        // Top Panel for Controls
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createTitledBorder("Controls"));

        // Calendar selection and creation panel
        JPanel calendarControlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        calendarComboBoxModel = new DefaultComboBoxModel<>();
        calendarComboBox = new JComboBox<>(calendarComboBoxModel);
        createCalendarButton = new JButton("Create Calendar");
        calendarControlPanel.add(new JLabel("Active Calendar:"));
        calendarControlPanel.add(calendarComboBox);
        calendarControlPanel.add(createCalendarButton);

        // Date selection and schedule panel
        JPanel scheduleControlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        LocalDate today = LocalDate.now();
        yearSpinner = new JSpinner(new SpinnerNumberModel(today.getYear(), 2000, 2100, 1));
        monthSpinner = new JSpinner(new SpinnerNumberModel(today.getMonthValue(), 1, 12, 1));
        daySpinner = new JSpinner(new SpinnerNumberModel(today.getDayOfMonth(), 1, 31, 1));
        JFormattedTextField yearTextField =
                ((JSpinner.NumberEditor) yearSpinner.getEditor()).getTextField();
        ((NumberFormatter) yearTextField.getFormatter()).setAllowsInvalid(false);
        yearTextField.setFormatterFactory(
                new JFormattedTextField.AbstractFormatterFactory() {
                    @Override
                    public JFormattedTextField.AbstractFormatter getFormatter(
                            JFormattedTextField tf) {
                        return new NumberFormatter(new java.text.DecimalFormat("0000"));
                    }
                });

        scheduleControlPanel.add(new JLabel("Start Date:"));
        scheduleControlPanel.add(yearSpinner);
        scheduleControlPanel.add(monthSpinner);
        scheduleControlPanel.add(daySpinner);

        showScheduleButton = new JButton("Show Schedule");
        scheduleControlPanel.add(showScheduleButton);
        createEventButton = new JButton("Create Event");
        scheduleControlPanel.add(createEventButton);

        topPanel.add(calendarControlPanel, BorderLayout.NORTH);
        topPanel.add(scheduleControlPanel, BorderLayout.CENTER);
        this.add(topPanel, BorderLayout.NORTH);

        // Center Panel for Schedule View
        JPanel schedulePanel = new JPanel(new BorderLayout());
        schedulePanel.setBorder(
                BorderFactory.createTitledBorder("Schedule View (Up to 10 Events)"));

        eventListModel = new DefaultListModel<>();
        eventList = new JList<>(eventListModel);
        eventList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        eventList.setCellRenderer(new EventCellRenderer());
        JScrollPane scrollPane = new JScrollPane(eventList);
        schedulePanel.add(scrollPane, BorderLayout.CENTER);

        // Bottom panel for editing
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        editEventButton = new JButton("Edit Selected Event");
        editEventButton.setEnabled(false); // Disabled until an event is selected
        bottomPanel.add(editEventButton);
        schedulePanel.add(bottomPanel, BorderLayout.SOUTH);

        this.add(schedulePanel, BorderLayout.CENTER);
    }

    // Listener attachment methods
    public void addShowScheduleListener(java.awt.event.ActionListener listener) {
        showScheduleButton.addActionListener(listener);
    }

    public void addCreateEventListener(java.awt.event.ActionListener listener) {
        createEventButton.addActionListener(listener);
    }

    public void addEditEventListener(java.awt.event.ActionListener listener) {
        editEventButton.addActionListener(listener);
    }

    public void addCreateCalendarListener(java.awt.event.ActionListener listener) {
        createCalendarButton.addActionListener(listener);
    }

    public void addCalendarSelectionListener(java.awt.event.ActionListener listener) {
        calendarComboBox.addActionListener(listener);
    }

    public void addEventListSelectionListener(ListSelectionListener listener) {
        eventList.addListSelectionListener(listener);
    }

    // Data retrieval methods
    public LocalDate getSelectedDate() {
        try {
            return LocalDate.of(
                    (int) yearSpinner.getValue(),
                    (int) monthSpinner.getValue(),
                    (int) daySpinner.getValue());
        } catch (Exception e) {
            displayError("Invalid date provided. Please check the values.");
            return null;
        }
    }

    public Event getSelectedEvent() {
        return eventList.getSelectedValue();
    }

    public String getSelectedCalendar() {
        return (String) calendarComboBox.getSelectedItem();
    }

    // UI update methods
    public void updateCalendarList(List<String> calendarNames, String selected) {
        calendarComboBoxModel.removeAllElements();
        for (String name : calendarNames) {
            calendarComboBoxModel.addElement(name);
        }
        calendarComboBoxModel.setSelectedItem(selected);
    }

    public void displayEvents(List<Event> events) {
        eventListModel.clear();
        if (events == null || events.isEmpty()) {
            eventListModel.addElement(
                    new Event(
                            -1,
                            "No events found from the selected date.",
                            null,
                            java.time.ZonedDateTime.now(),
                            java.time.ZonedDateTime.now().plusHours(1),
                            null,
                            null));
        } else {
            for (Event event : events) {
                eventListModel.addElement(event);
            }
        }
    }

    public void setEditButtonEnabled(boolean enabled) {
        editEventButton.setEnabled(enabled);
    }

    // Dialog methods
    public java.util.Map<String, String> getNewCalendarDetails() {
        JTextField nameField = new JTextField(20);
        JTextField timezoneField = new JTextField("America/New_York", 20);
        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("Calendar Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Timezone (e.g., Europe/London):"));
        panel.add(timezoneField);

        int result =
                JOptionPane.showConfirmDialog(
                        this,
                        panel,
                        "Create New Calendar",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            java.util.Map<String, String> details = new java.util.HashMap<>();
            details.put("name", nameField.getText());
            details.put("timezone", timezoneField.getText());
            return details;
        }
        return null;
    }

    public java.util.Map<String, Object> getEventDetails(String title, Event eventToEdit) {
        // --- Components for the dialog ---
        JTextField subjectField = new JTextField(20);
        JTextField startField = new JTextField("YYYY-MM-DDTHH:MM", 20);
        JTextField endField = new JTextField("YYYY-MM-DDTHH:MM", 20);
        JTextArea descriptionArea = new JTextArea(3, 20);
        JComboBox<Object> locationBox =
                new JComboBox<>(
                        new Object[] {"(None)", EventLocation.ONLINE, EventLocation.PHYSICAL});
        JComboBox<Object> privacyBox =
                new JComboBox<>(new Object[] {"(None)", EventPrivacy.PUBLIC, EventPrivacy.PRIVATE});

        // --- Pre-populate fields if editing an event ---
        if (eventToEdit != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
            subjectField.setText(eventToEdit.getSubject());
            startField.setText(eventToEdit.getStart().format(formatter));
            endField.setText(eventToEdit.getEnd().format(formatter));
            descriptionArea.setText(eventToEdit.getDescription());
            locationBox.setSelectedItem(
                    eventToEdit.getLocation() == null ? "(None)" : eventToEdit.getLocation());
            privacyBox.setSelectedItem(
                    eventToEdit.getPrivacy() == null ? "(None)" : eventToEdit.getPrivacy());
        }

        // --- Layout the panel for the dialog ---
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JPanel fieldsPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        fieldsPanel.add(new JLabel("Subject:"));
        fieldsPanel.add(subjectField);
        fieldsPanel.add(new JLabel("Start (YYYY-MM-DDTHH:MM):"));
        fieldsPanel.add(startField);
        fieldsPanel.add(new JLabel("End (YYYY-MM-DDTHH:MM):"));
        fieldsPanel.add(endField);
        fieldsPanel.add(new JLabel("Location:"));
        fieldsPanel.add(locationBox);
        fieldsPanel.add(new JLabel("Privacy:"));
        fieldsPanel.add(privacyBox);

        panel.add(fieldsPanel, BorderLayout.NORTH);
        panel.add(new JLabel("Description:"), BorderLayout.CENTER);
        JScrollPane descriptionScrollPane = new JScrollPane(descriptionArea);
        descriptionScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        panel.add(descriptionScrollPane, BorderLayout.SOUTH);
        panel.setPreferredSize(new Dimension(400, 250));

        int result =
                JOptionPane.showConfirmDialog(
                        this,
                        panel,
                        title,
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE);

        // --- Package up the results if user clicks OK ---
        if (result == JOptionPane.OK_OPTION) {
            java.util.Map<String, Object> eventDetails = new java.util.HashMap<>();
            eventDetails.put("subject", subjectField.getText());
            eventDetails.put("start", startField.getText());
            eventDetails.put("end", endField.getText());
            eventDetails.put("description", descriptionArea.getText());
            eventDetails.put(
                    "location",
                    locationBox.getSelectedItem() instanceof EventLocation
                            ? locationBox.getSelectedItem()
                            : null);
            eventDetails.put(
                    "privacy",
                    privacyBox.getSelectedItem() instanceof EventPrivacy
                            ? privacyBox.getSelectedItem()
                            : null);
            return eventDetails;
        }
        return null;
    }

    @Override
    public void displayMessage(String message) {
        JOptionPane.showMessageDialog(
                this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void displayError(String errorMessage) {
        JOptionPane.showMessageDialog(this, errorMessage, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // Unused ICalendarView methods for GUI
    @Override
    public void displayPrompt(String prompt) {}

    @Override
    public String getInput() {
        return "";
    }

    @Override
    public void close() {
        this.dispose();
    }

    /** Custom renderer to display Event objects in a JList. */
    private static class EventCellRenderer extends DefaultListCellRenderer {
        private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        @Override
        public Component getListCellRendererComponent(
                JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Event) {
                Event event = (Event) value;
                if (event.getId() == -1) { // Dummy event for messages
                    setText(event.getSubject());
                } else {
                    String start = event.getStart().format(formatter);
                    String end = event.getEnd().format(formatter);
                    setText(String.format("'%s' from %s to %s", event.getSubject(), start, end));
                }
            }
            return this;
        }
    }
}
