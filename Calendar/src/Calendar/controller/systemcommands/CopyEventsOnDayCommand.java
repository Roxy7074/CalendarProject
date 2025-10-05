package calendar.controller.systemcommands;

import calendar.model.ICalendarManager;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * A command that copies events from one day to another day in a target calendar. This command
 * handles copying events between different dates while preserving event details and adjusting for
 * timezone differences between calendars.
 */
public class CopyEventsOnDayCommand implements SystemCommand {

    /**
     * Executes the copy events command by copying all events from a source date to a target date in
     * the specified calendar.
     *
     * @param manager the calendar manager that handles calendars and their events
     * @param arguments the command arguments in format.
     * @return a message confirming the events were successfully copied
     * @throws IllegalArgumentException if the arguments format is invalid or dates are not in
     *     yyyy-MM-dd format
     */
    @Override
    public String execute(ICalendarManager manager, String arguments)
            throws IllegalArgumentException {
        String[] parts = arguments.trim().split("\\s+");
        if (parts.length != 6
                || !parts[0].equals("on")
                || !parts[2].equals("--target")
                || !parts[4].equals("to")) {
            throw new IllegalArgumentException(
                    "Invalid arguments for copy events on day command."
                            + " Usage: copy events on <dateString> --target <calendarName> "
                            + "to <dateString>");
        }

        String sourceDateStr = parts[1];
        String targetCalendarName = parts[3];
        String targetDateStr = parts[5];

        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate sourceDate = LocalDate.parse(sourceDateStr, formatter);
            LocalDate targetDate = LocalDate.parse(targetDateStr, formatter);

            manager.copyEventsToTimeZone(
                    sourceDate, manager.getCalendar(targetCalendarName), targetDate);

            return String.format(
                    "Events on %s copied successfully to calendar '%s'.",
                    sourceDateStr, targetCalendarName);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format. Please use yyyy-MM-dd.");
        }
    }
}
