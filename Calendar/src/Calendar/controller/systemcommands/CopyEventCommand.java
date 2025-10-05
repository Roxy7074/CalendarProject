package calendar.controller.systemcommands;

import calendar.model.Event;
import calendar.model.ICalendarManager;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * A system command that copies a single event from the active calendar to another specified
 * calendar. The event's original date and time can be shifted to a new target date and time in the
 * destination calendar. The command format is.
 */
public class CopyEventCommand implements SystemCommand {

    /**
     * Executes the copy event command.
     *
     * @param manager The calendar manager containing the source and target calendars.
     * @param arguments The command arguments specifying the event name, source date/time, target
     *     calendar name, and target date/time.
     * @return A success message indicating the event was copied successfully.
     * @throws IllegalArgumentException If the argument format is invalid, the event is not found in
     *     the active calendar, the target calendar does not exist, or date/time strings are in an
     *     invalid format.
     */
    @Override
    public String execute(ICalendarManager manager, String arguments)
            throws IllegalArgumentException {
        String[] parts = arguments.trim().split("\\s+");
        if (parts.length != 7
                || !parts[1].equals("on")
                || !parts[3].equals("--target")
                || !parts[5].equals("to")) {
            throw new IllegalArgumentException(
                    "Invalid arguments for copy event command. Usage: copy event <eventName>"
                            + " on <dateStringTtimeString> --target <calendarName> "
                            + "to <dateStringTtimeString>");
        }

        String eventName = parts[0];
        String sourceDateTimeStr = parts[2];
        String targetCalendarName = parts[4];
        String targetDateTimeStr = parts[6];

        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
            ZonedDateTime sourceDateTime =
                    ZonedDateTime.parse(
                            sourceDateTimeStr,
                            formatter.withZone(manager.getActiveCalendar().getTimeZone()));
            ZonedDateTime targetDateTime =
                    ZonedDateTime.parse(
                            targetDateTimeStr,
                            formatter.withZone(
                                    manager.getCalendar(targetCalendarName).getTimeZone()));

            int eventId = manager.getActiveCalendar().findEventId(eventName, sourceDateTime);
            if (eventId == -1) {
                throw new IllegalArgumentException("Event not found.");
            }

            Event eventToCopy = manager.getActiveCalendar().getEvent(eventId);
            manager.copyEvent(
                    eventToCopy,
                    sourceDateTime,
                    manager.getCalendar(targetCalendarName),
                    targetDateTime);

            return String.format(
                    "Event '%s' copied successfully to calendar '%s'.",
                    eventName, targetCalendarName);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Invalid date/time format. Please use yyyy-MM-dd'T'HH:mm.");
        }
    }
}
