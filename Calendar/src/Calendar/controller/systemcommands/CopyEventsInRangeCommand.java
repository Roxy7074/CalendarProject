package calendar.controller.systemcommands;

import calendar.model.ICalendarManager;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * A system command that copies calendar events from one date range to another calendar. The events
 * maintain their relative timing differences but are shifted to start from the specified target
 * date in the destination calendar.
 */
public class CopyEventsInRangeCommand implements SystemCommand {

    /**
     * Executes the copy events command by copying events from a date range to another calendar. All
     * dates must be in yyyy-MM-dd format.
     *
     * @param manager the calendar manager containing the calendars and events
     * @param arguments the command arguments string specifying source dates, target calendar and
     *     date
     * @return a success message indicating events were copied successfully
     * @throws IllegalArgumentException if argument format is invalid or dates cannot be parsed
     */
    @Override
    public String execute(ICalendarManager manager, String arguments)
            throws IllegalArgumentException {
        String[] parts = arguments.trim().split("\\s+");
        if (parts.length != 8
                || !parts[0].equals("between")
                || !parts[2].equals("and")
                || !parts[4].equals("--target")
                || !parts[6].equals("to")) {
            throw new IllegalArgumentException(
                    "Invalid arguments for copy events in range command. "
                            + "Usage: copy events between <dateString> and <dateString> "
                            + "--target <calendarName> to <dateString>");
        }

        String startDateStr = parts[1];
        String endDateStr = parts[3];
        String targetCalendarName = parts[5];
        String targetDateStr = parts[7];

        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate startDate = LocalDate.parse(startDateStr, formatter);
            LocalDate endDate = LocalDate.parse(endDateStr, formatter);
            LocalDate targetDate = LocalDate.parse(targetDateStr, formatter);

            manager.copyEventsFrom(
                    startDate, endDate, manager.getCalendar(targetCalendarName), targetDate);

            return String.format(
                    "Events between %s and %s copied successfully to calendar '%s'.",
                    startDateStr, endDateStr, targetCalendarName);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format. Please use yyyy-MM-dd.");
        }
    }
}
