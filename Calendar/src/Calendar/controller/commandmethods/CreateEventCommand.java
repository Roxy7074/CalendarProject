package calendar.controller.commandmethods;

import calendar.model.EventDays;
import calendar.model.EventLocation;
import calendar.model.EventPrivacy;
import calendar.model.ICalendarModel;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * Command implementation for creating calendar events and event series. Handles parsing and
 * processing of event creation commands with support for single events, all-day events, and
 * repeating event series.
 */
public class CreateEventCommand implements Command {

    /** Helper class to store parsed event data during command processing. */
    private static class ParsedEventData {
        String subject;
        ZonedDateTime startDateTime;
        ZonedDateTime endDateTime;
        boolean isAllDay = false;
        boolean isSeries = false;
        List<EventDays> daysRepeatedOn = null;
        int nTimes = 0;
        LocalDate untilDate = null;
    }

    /**
     * Executes the create event command with the given model and arguments.
     *
     * @param model the calendar model to add events to
     * @param arguments the command string containing event details
     * @return a message indicating the result of event creation
     * @throws IllegalArgumentException if the arguments are invalid or improperly formatted
     */
    @Override
    public String execute(ICalendarModel model, String arguments) throws IllegalArgumentException {
        if (!arguments.toLowerCase().startsWith("event ")) {
            throw new IllegalArgumentException(
                    "Create command must start with 'event ' " + "followed by details.");
        }
        String eventDetails = arguments.substring("event ".length());

        String mainCommand;
        String repeatPart = null;
        int repeatsIndex = eventDetails.toLowerCase().indexOf(" repeats ");

        if (repeatsIndex != -1) {
            mainCommand = eventDetails.substring(0, repeatsIndex);
            repeatPart = eventDetails.substring(repeatsIndex + " repeats ".length());
        } else {
            mainCommand = eventDetails;
        }

        ZoneId zone = model.getTimeZone();
        ParsedEventData data = handleKeyWords(mainCommand, zone);

        if (repeatPart != null) {
            data.isSeries = true;
            handleRepeats(repeatPart, data);
        }

        return createResponses(model, data);
    }

    /**
     * Parses the main command string to extract event details.
     *
     * @param mainCommand the command string to parse
     * @param zone the timezone to use for datetime parsing
     * @return ParsedEventData containing the extracted event information
     * @throws IllegalArgumentException if the command format is invalid
     */
    private ParsedEventData handleKeyWords(String mainCommand, ZoneId zone) {
        ParsedEventData data = new ParsedEventData();

        int fromIndex = mainCommand.toLowerCase().indexOf(" from ");
        int toIndex = mainCommand.toLowerCase().indexOf(" to ");
        int onIndex = mainCommand.toLowerCase().indexOf(" on ");

        if (fromIndex != -1 && toIndex > fromIndex) {
            data.subject = mainCommand.substring(0, fromIndex).trim();
            String startStr = mainCommand.substring(fromIndex + " from ".length(), toIndex).trim();
            String endStr = mainCommand.substring(toIndex + " to ".length()).trim();
            data.startDateTime = DateTimeParser.parseStartZonedDateTime(startStr, zone);
            data.endDateTime = DateTimeParser.parseEndZonedDateTime(endStr, zone);
            data.isAllDay = (startStr.length() == 10 && endStr.length() == 10);
        } else if (onIndex != -1) {
            data.subject = mainCommand.substring(0, onIndex).trim();
            String onDateStr = mainCommand.substring(onIndex + " on ".length()).trim();
            data.startDateTime = DateTimeParser.parseStartZonedDateTime(onDateStr, zone);
            data.endDateTime = DateTimeParser.parseEndZonedDateTime(onDateStr, zone);
            data.isAllDay = true;
        } else {
            throw new IllegalArgumentException("Missing 'from...to..' or 'on...' part.");
        }

        if (data.subject.startsWith("\"") && data.subject.endsWith("\"")) {
            data.subject = data.subject.substring(1, data.subject.length() - 1);
        }
        if (data.subject.isEmpty()) {
            throw new IllegalArgumentException("Event subject cannot be empty.");
        }
        return data;
    }

    /**
     * Processes the repeat portion of an event series command.
     *
     * @param repeatPart the portion of the command string containing repeat information
     * @param data the ParsedEventData to update with repeat information
     * @throws IllegalArgumentException if the repeat format is invalid
     */
    private void handleRepeats(String repeatPart, ParsedEventData data) {
        int forIndex = repeatPart.toLowerCase().indexOf(" for ");
        int timesIndex = repeatPart.toLowerCase().indexOf(" times");

        if (forIndex != -1
                && timesIndex > forIndex
                && (timesIndex + " times".length() == repeatPart.length())) {
            String days = repeatPart.substring(0, forIndex).trim();
            data.daysRepeatedOn = EventDays.fromString(days);
            String nTimesStr = repeatPart.substring(forIndex + " for ".length(), timesIndex).trim();
            try {
                data.nTimes = Integer.parseInt(nTimesStr);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid number format for 'times' value.");
            }
        } else {
            int untilIndex = repeatPart.toLowerCase().indexOf(" until ");
            if (untilIndex != -1) {
                String days = repeatPart.substring(0, untilIndex).trim();
                data.daysRepeatedOn = EventDays.fromString(days);
                String untilDateStr = repeatPart.substring(untilIndex + " until ".length()).trim();
                data.untilDate = DateTimeParser.parseDate(untilDateStr);
                data.nTimes =
                        amtOfTimes(
                                data.startDateTime.toLocalDate(),
                                data.untilDate,
                                data.daysRepeatedOn);
            } else {
                throw new IllegalArgumentException(
                        "Invalid repeat format. Must be '... for X times' "
                                + "or '... until YYYY-MM-DD'.");
            }
        }

        if (data.daysRepeatedOn == null || data.daysRepeatedOn.isEmpty()) {
            throw new IllegalArgumentException("Must specify valid repetition days for a series.");
        }
        if (data.nTimes <= 0) {
            throw new IllegalArgumentException("Number of repetitions must be positive.");
        }
    }

    /**
     * Creates the event or event series in the model based on parsed data.
     *
     * @param model the calendar model to add events to
     * @param data the parsed event data
     * @return a message describing the created event(s)
     */
    private String createResponses(ICalendarModel model, ParsedEventData data) {
        if (data.isSeries) {
            String seriesType;
            if (data.isAllDay) {
                seriesType = "All-day event series";
            } else {
                seriesType = "Event series";
            }

            model.addEventSeries(
                    data.subject,
                    seriesType.toLowerCase(),
                    data.startDateTime,
                    data.endDateTime,
                    null,
                    null,
                    data.daysRepeatedOn,
                    data.nTimes);

            String repeatInfo;
            if (data.untilDate != null) {
                repeatInfo = " until " + data.untilDate;
            } else {
                repeatInfo = " for " + data.nTimes + " times";
            }
            return seriesType + " created: " + data.subject + repeatInfo;
        } else {
            String eventType;
            if (data.isAllDay) {
                eventType = "All-day event";
            } else {
                eventType = "Event";
            }

            model.addEvent(
                    data.subject,
                    eventType.toLowerCase(),
                    data.startDateTime,
                    data.endDateTime,
                    EventLocation.PHYSICAL,
                    EventPrivacy.PUBLIC);
            return eventType + " created: " + data.subject;
        }
    }

    /**
     * Calculates the number of occurrences between two dates for given repeat days.
     *
     * @param startDate the start date of the series
     * @param untilDate the end date of the series
     * @param daysRepeatedOn the days of the week on which events repeat
     * @return the number of occurrences
     */
    private int amtOfTimes(
            LocalDate startDate, LocalDate untilDate, List<EventDays> daysRepeatedOn) {
        if (untilDate.isBefore(startDate)) {
            return 0;
        }
        int occurrences = 0;
        LocalDate currentDate = startDate;

        while (!currentDate.isAfter(untilDate)) {
            for (EventDays ed : daysRepeatedOn) {
                if (currentDate.getDayOfWeek() == ed.getDayOfWeek()) {
                    occurrences++;
                    break;
                }
            }
            if (currentDate.equals(LocalDate.MAX)) {
                break;
            }
            currentDate = currentDate.plusDays(1);
        }
        return occurrences;
    }
}
