package calendar.controller.commandmethods;

import calendar.model.ICalendarModel;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * A command that prints events from a calendar. It supports printing events on a specific day or
 * within a date range. The command format can be: "events on yyyy-MM-dd" or "events from
 * yyyy-MM-ddTHH:mm to yyyy-MM-ddTHH:mm".
 */
public class PrintEventsCommand implements Command {

    /**
     * Executes the print events command.
     *
     * @param model The calendar model from which to retrieve events.
     * @param arguments The command arguments specifying the date or date range for printing events.
     * @return A string representation of the events found, or a message indicating no events were
     *     found.
     * @throws IllegalArgumentException If the argument format is invalid, or if dates/times cannot
     *     be parsed.
     */
    @Override
    public String execute(ICalendarModel model, String arguments) throws IllegalArgumentException {
        String commandDetails = arguments.trim();
        String lowerCaseDetails = commandDetails.toLowerCase();

        final String events = "events ";
        final String on = "on ";
        final String from = "from ";
        final String to = " to ";

        if (!lowerCaseDetails.startsWith(events)) {
            throw new IllegalArgumentException("Must start with 'events '. Received: " + arguments);
        }

        String params = commandDetails.substring(events.length()).trim();
        String lowerCaseParams = params.toLowerCase();
        ZoneId zone = model.getTimeZone();

        if (lowerCaseParams.startsWith(on)) {
            String dateStr = params.substring(on.length()).trim();
            if (dateStr.isEmpty()) {
                throw new IllegalArgumentException(
                        "Missing date for 'print events on'. Command: " + arguments);
            }
            try {
                LocalDate date = DateTimeParser.parseDate(dateStr);
                ZonedDateTime zonedDateTime = date.atStartOfDay(zone);
                String result = model.printEventsOnDay(zonedDateTime);

                if (result.isEmpty()) {
                    return "No events scheduled on " + dateStr + ".";
                } else {
                    return result;
                }
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        "Invalid date format for 'print events on'. "
                                + "Expected yyyy-MM-dd. Error: "
                                + e.getMessage());
            }
        } else if (lowerCaseParams.startsWith(from)) {
            String fromAndToPart = params.substring(from.length()).trim();
            int toKeywordIndex = fromAndToPart.toLowerCase().indexOf(to);

            if (toKeywordIndex == -1) {
                throw new IllegalArgumentException(
                        "Missing 'to' keyword in " + "'print events from ... to ...' format.");
            }

            String startDateTimeStr = fromAndToPart.substring(0, toKeywordIndex).trim();
            String endDateTimeStr = fromAndToPart.substring(toKeywordIndex + to.length()).trim();

            if (startDateTimeStr.isEmpty() || endDateTimeStr.isEmpty()) {
                throw new IllegalArgumentException(
                        "Missing start or end date-time " + "for 'print events from'.");
            }

            try {
                ZonedDateTime zonedStart =
                        DateTimeParser.parseZonedDateTime(startDateTimeStr, zone);
                ZonedDateTime zonedEnd = DateTimeParser.parseZonedDateTime(endDateTimeStr, zone);

                if (zonedStart.isAfter(zonedEnd)) {
                    throw new IllegalArgumentException(
                            "Start date-time cannot be after end date-time.");
                }

                String result = model.printEventsInRange(zonedStart, zonedEnd);

                if (result.isEmpty()) {
                    return "No events scheduled in the range "
                            + startDateTimeStr
                            + " to "
                            + endDateTimeStr
                            + ".";
                } else {
                    return result;
                }
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        "Expected yyyy-MM-ddTHH:mm. Error: " + e.getMessage());
            }
        } else {
            throw new IllegalArgumentException(
                    "Expected 'on <date>' or " + "'from <datetime> to <datetime>'.");
        }
    }
}
