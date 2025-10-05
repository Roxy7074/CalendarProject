package calendar.controller;

import calendar.controller.commandmethods.DateTimeParser;
import calendar.model.Event;
import calendar.model.EventLocation;
import calendar.model.EventPrivacy;
import calendar.model.ICalendarManager;
import calendar.model.ICalendarModel;
import calendar.view.CalendarGUI;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import java.time.zone.ZoneRulesException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The controller for the GUI view of the calendar application. Handles user interactions and
 * updates the view and model.
 */
public class GUIController {

    private final ICalendarManager manager;
    private final CalendarGUI view;
    private boolean isComboBoxUpdating = false;

    /**
     * Constructs a GUIController.
     *
     * @param manager The calendar manager (model).
     * @param view The calendar GUI view.
     */
    public GUIController(ICalendarManager manager, CalendarGUI view) {
        this.manager = manager;
        this.view = view;
        attachListeners();
        updateCalendarsInView();
        handleShowSchedule();
    }

    private void attachListeners() {
        this.view.addShowScheduleListener(e -> handleShowSchedule());
        this.view.addCreateEventListener(e -> handleCreateEvent());
        this.view.addCreateCalendarListener(e -> handleCreateCalendar());
        this.view.addCalendarSelectionListener(e -> handleCalendarSelection());
        this.view.addEventListSelectionListener(e -> handleEventSelection());
        this.view.addEditEventListener(e -> handleEditEvent());
    }

    private void updateCalendarsInView() {
        isComboBoxUpdating = true;
        List<String> names = new ArrayList<>(manager.getAllCalendarNames());
        String active = manager.getActiveCalendarName();
        view.updateCalendarList(names, active);
        isComboBoxUpdating = false;
    }

    private void handleCalendarSelection() {
        if (isComboBoxUpdating) {
            return;
        }
        String selected = view.getSelectedCalendar();
        if (selected != null) {
            manager.setCalendarInUse(selected);
            handleShowSchedule();
        }
    }

    private void handleCreateCalendar() {
        Map<String, String> details = view.getNewCalendarDetails();
        if (details != null) {
            try {
                String name = details.get("name");
                String timezoneStr = details.get("timezone");
                if (name == null || name.trim().isEmpty()) {
                    throw new IllegalArgumentException("Calendar name cannot be empty.");
                }
                ZoneId timezone = ZoneId.of(timezoneStr);
                manager.createCalendar(name, timezone);
                manager.setCalendarInUse(name);
                updateCalendarsInView();
                handleShowSchedule();
            } catch (ZoneRulesException e) {
                view.displayError("Invalid timezone: " + details.get("timezone"));
            } catch (IllegalArgumentException e) {
                view.displayError("Error creating calendar: " + e.getMessage());
            }
        }
    }

    private void handleShowSchedule() {
        LocalDate startDate = view.getSelectedDate();
        if (startDate == null) return;

        try {
            ICalendarModel activeCalendar = manager.getActiveCalendar();
            List<Event> events = activeCalendar.getEventsInRange(startDate, startDate.plusYears(1));
            events.sort(Comparator.comparing(Event::getStart));

            List<Event> firstTenEvents = events.subList(0, Math.min(10, events.size()));
            view.displayEvents(new ArrayList<>(firstTenEvents));
        } catch (IllegalStateException e) {
            view.displayError("Error: No active calendar found.");
        }
    }

    private void handleCreateEvent() {
        Map<String, Object> eventDetails = view.getEventDetails("Create New Event", null);
        if (eventDetails != null) {
            try {
                String subject = (String) eventDetails.get("subject");
                if (subject == null || subject.trim().isEmpty()) {
                    throw new IllegalArgumentException("Subject cannot be empty.");
                }

                // Get the start time string and validate it BEFORE parsing.
                String startStr = (String) eventDetails.get("start");
                if (startStr == null
                        || startStr.trim().isEmpty()
                        || startStr.equalsIgnoreCase("YYYY-MM-DDTHH:MM")) {
                    throw new IllegalArgumentException("A valid Start time is required.");
                }

                ICalendarModel activeCalendar = manager.getActiveCalendar();
                ZonedDateTime startTime =
                        DateTimeParser.parseZonedDateTime(startStr, activeCalendar.getTimeZone());

                // End time is optional. Check if the field is empty or has placeholder text.
                String endStr = (String) eventDetails.get("end");
                ZonedDateTime endTime = null; // Default to null
                if (endStr != null
                        && !endStr.trim().isEmpty()
                        && !endStr.equalsIgnoreCase("YYYY-MM-DDTHH:MM")) {
                    endTime =
                            DateTimeParser.parseZonedDateTime(endStr, activeCalendar.getTimeZone());
                }

                // Get optional fields
                String description = (String) eventDetails.get("description");
                EventLocation location = (EventLocation) eventDetails.get("location");
                EventPrivacy privacy = (EventPrivacy) eventDetails.get("privacy");

                activeCalendar.addEvent(
                        subject, description, startTime, endTime, location, privacy);
                view.displayMessage("Event created successfully!");
                handleShowSchedule();
            } catch (DateTimeParseException e) {
                view.displayError("Invalid date/time format. Please use yyyy-MM-dd'T'HH:mm.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                view.displayError("Error creating event: " + e.getMessage());
            }
        }
    }

    private void handleEventSelection() {
        view.setEditButtonEnabled(
                view.getSelectedEvent() != null && view.getSelectedEvent().getId() != -1);
    }

    private void handleEditEvent() {
        Event selectedEvent = view.getSelectedEvent();
        if (selectedEvent == null) {
            view.displayError("No event selected to edit.");
            return;
        }

        Map<String, Object> eventDetails = view.getEventDetails("Edit Event", selectedEvent);
        if (eventDetails != null) {
            try {
                Map<EventProperties, Object> updates = new EnumMap<>(EventProperties.class);
                ICalendarModel activeCalendar = manager.getActiveCalendar();

                // Get new values from dialog
                String newSubject = (String) eventDetails.get("subject");
                ZonedDateTime newStart =
                        DateTimeParser.parseZonedDateTime(
                                (String) eventDetails.get("start"), activeCalendar.getTimeZone());
                ZonedDateTime newEnd =
                        DateTimeParser.parseZonedDateTime(
                                (String) eventDetails.get("end"), activeCalendar.getTimeZone());
                String newDescription = (String) eventDetails.get("description");
                EventLocation newLocation = (EventLocation) eventDetails.get("location");
                EventPrivacy newPrivacy = (EventPrivacy) eventDetails.get("privacy");

                // Check for changes and add to updates map
                if (!Objects.equals(newSubject, selectedEvent.getSubject())) {
                    updates.put(EventProperties.SUBJECT, newSubject);
                }
                if (!Objects.equals(newStart, selectedEvent.getStart())) {
                    updates.put(EventProperties.START, newStart);
                }
                if (!Objects.equals(newEnd, selectedEvent.getEnd())) {
                    updates.put(EventProperties.END, newEnd);
                }
                if (!Objects.equals(newDescription, selectedEvent.getDescription())) {
                    updates.put(EventProperties.DESCRIPTION, newDescription);
                }
                if (!Objects.equals(newLocation, selectedEvent.getLocation())) {
                    updates.put(EventProperties.LOCATION, newLocation);
                }
                if (!Objects.equals(newPrivacy, selectedEvent.getPrivacy())) {
                    updates.put(EventProperties.PRIVACY, newPrivacy);
                }

                if (!updates.isEmpty()) {
                    activeCalendar.editEvent(selectedEvent.getId(), updates);
                    view.displayMessage("Event updated successfully!");
                    handleShowSchedule();
                }
            } catch (DateTimeParseException e) {
                view.displayError("Invalid date/time format. Please use YYYY-MM-DDTHH:MM.");
            } catch (IllegalArgumentException e) {
                view.displayError("Error editing event: " + e.getMessage());
            }
        }
    }
}
