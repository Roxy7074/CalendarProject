package calendar.controller.commandmethods;

import calendar.model.ICalendarModel;

import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * A command that shows the busy/free status of the calendar at a specific date and time. The
 * command format is: "status on yyyy-MM-ddTHH:mm".
 */
public class ShowStatusCommand implements Command {

    /**
     * Executes the show status command.
     *
     * @param model The calendar model to check the status against.
     * @param arguments The command arguments specifying the date and time for status check.
     * @return A string indicating whether the user is "busy" or "free" at the specified date and
     *     time.
     * @throws IllegalArgumentException If the argument format is invalid, or if the date-time
     *     string cannot be parsed.
     */
    @Override
    public String execute(ICalendarModel model, String arguments) throws IllegalArgumentException {
        String commandDetails = arguments.trim();
        String lowerCaseDetails = commandDetails.toLowerCase();

        final String status = "status ";
        final String on = "on ";

        if (!lowerCaseDetails.startsWith(status)) {
            throw new IllegalArgumentException("Must start with 'status '. Received: " + arguments);
        }

        String params = commandDetails.substring(status.length()).trim();
        String lowerCaseParam = params.toLowerCase();

        if (lowerCaseParam.startsWith(on)) {
            String dateTimeStr = params.substring(on.length()).trim();
            if (dateTimeStr.isEmpty()) {
                throw new IllegalArgumentException(
                        "Missing date-time for 'show status on'." + " Command: " + arguments);
            }
            try {
                ZoneId zone = model.getTimeZone();
                ZonedDateTime zonedDateTime = DateTimeParser.parseZonedDateTime(dateTimeStr, zone);

                String currentStatus = model.busyOrNot(zonedDateTime);
                return "User is " + currentStatus + " on " + dateTimeStr + ".";
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        "Expected yyyy-MM-ddTHH:mm. Error: " + e.getMessage());
            }
        } else {
            throw new IllegalArgumentException("Expected 'on <datetime>'. Received: " + params);
        }
    }
}
