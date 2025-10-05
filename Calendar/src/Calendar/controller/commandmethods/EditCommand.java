package calendar.controller.commandmethods;

import calendar.controller.EventProperties;
import calendar.controller.EventSeriesEdit;
import calendar.model.ICalendarModel;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.EnumMap;
import java.util.Map;

/**
 * Implements calendar event editing functionality with support for different scopes. Allows editing
 * of single events or event series with the following scopes: - 'event': Edit a single event -
 * 'events': Edit all events in a series after a specific date - 'series': Edit all events in a
 * series Supports editing of properties like subject, start/end times, description, location, and
 * status.
 */
public class EditCommand implements Command {

    /**
     * Executes the edit command by parsing and validating arguments.
     *
     * @param model The calendar model to perform edits on
     * @param arguments commands arguemnts
     * @return Success message after performing the edit
     * @throws IllegalArgumentException if arguments are invalid or empty
     */
    @Override
    public String execute(ICalendarModel model, String arguments) {
        String trimmedArgs = arguments.trim();
        if (trimmedArgs.isEmpty()) {
            throw new IllegalArgumentException("Edit command requires arguments.");
        }

        String[] parts = trimmedArgs.split("\\s+", 2);
        String scope = parts[0].toLowerCase();
        String details = parts.length > 1 ? parts[1] : "";

        switch (scope) {
            case "event":
                return editEvent(model, details, EventSeriesEdit.SOLO_EVENT);
            case "events":
                return editEvent(model, details, EventSeriesEdit.AFTER_EVENTS);
            case "series":
                return editEvent(model, details, EventSeriesEdit.ALL_EVENTS);
            default:
                throw new IllegalArgumentException(
                        "Invalid edit scope. Must be 'event'," + " 'events', or 'series'.");
        }
    }

    /**
     * Processes and applies event edits based on provided details and scope.
     *
     * @param model The calendar model to modify
     * @param details String containing property and value information to edit
     * @param scope The scope of edit operation (single/series/after-date)
     * @return Success message after edit operation
     * @throws IllegalArgumentException if details format is invalid or event not found
     */
    private String editEvent(ICalendarModel model, String details, EventSeriesEdit scope) {
        String usage =
                "Usage: edit <scope> <property> \"<Subject>\" from <datetime> with <newValue>";

        try {
            String[] propertyChange = details.split("\\s+", 2);
            if (propertyChange.length < 2) {
                throw new IllegalArgumentException(usage);
            }
            EventProperties property = EventProperties.valueOf(propertyChange[0].toUpperCase());
            String changes = propertyChange[1];

            int firstQuoteIndex = changes.indexOf("\"");
            int secondQuoteIndex = changes.indexOf("\"", firstQuoteIndex + 1);
            int fromIndex = changes.toLowerCase().indexOf(" from ");
            int withIndex = changes.toLowerCase().indexOf(" with ");

            if (firstQuoteIndex == -1
                    || secondQuoteIndex == -1
                    || fromIndex == -1
                    || withIndex == -1) {
                throw new IllegalArgumentException(usage);
            }

            String subject = changes.substring(firstQuoteIndex + 1, secondQuoteIndex);
            String startTimeStr =
                    changes.substring(fromIndex + " from ".length(), withIndex).trim();
            String newValueStr = changes.substring(withIndex + " with ".length()).trim();

            ZoneId zone = model.getTimeZone();
            ZonedDateTime startTime = DateTimeParser.parseZonedDateTime(startTimeStr, zone);
            Object newValue = getNewValue(property, newValueStr, zone);

            int eventId = model.findEventId(subject, startTime);
            if (eventId == -1) {
                throw new IllegalArgumentException("Error: Event not found.");
            }

            Map<EventProperties, Object> updates = new EnumMap<>(EventProperties.class);
            updates.put(property, newValue);

            if (scope == EventSeriesEdit.SOLO_EVENT) {
                model.editEvent(eventId, updates);
                return "Event edited successfully.";
            } else {
                model.editEventSeries(eventId, updates, scope);
                return "Event series edited successfully.";
            }
        } catch (Exception e) {
            throw new IllegalArgumentException(e.getMessage());
        }
    }

    /**
     * Converts string values to appropriate types based on property.
     *
     * @param property The event property to be modified
     * @param value The string value to convert
     * @param zone The timezone to use for datetime parsing
     * @return Converted value of appropriate type for the property
     */
    private Object getNewValue(EventProperties property, String value, ZoneId zone) {
        String cleanValue = value;
        if (value.startsWith("\"") && value.endsWith("\"")) {
            cleanValue = value.substring(1, value.length() - 1);
        }

        switch (property) {
            case START:
            case END:
                return DateTimeParser.parseZonedDateTime(cleanValue, zone);
            default:
                return cleanValue;
        }
    }
}
