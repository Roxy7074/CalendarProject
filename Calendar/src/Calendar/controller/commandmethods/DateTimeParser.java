package calendar.controller.commandmethods;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * A utility class for parsing date and time strings into datetime objects. Supports both ISO
 * standard and custom formats for calendar operations.
 */
public class DateTimeParser {
    /** Standard formatter for parsing ISO format datetime strings (yyyy-MM-ddTHH:mm:ss). */
    private static final DateTimeFormatter isoDateTimeFormatter =
            DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    /** Standard formatter for parsing ISO format date strings (yyyy-MM-dd). */
    private static final DateTimeFormatter isoDateFormatter = DateTimeFormatter.ISO_LOCAL_DATE;

    /** Custom formatter for parsing shortened datetime strings (yyyy-MM-ddTHH:mm). */
    private static final DateTimeFormatter customDateTimeFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    /**
     * Parses a datetime string into a ZonedDateTime object.
     *
     * @param dateTimeStr the datetime string in yyyy-MM-ddTHH:mm or yyyy-MM-ddTHH:mm:ss format
     * @param zone the timezone to apply to the datetime
     * @return a ZonedDateTime object in the specified timezone
     * @throws IllegalArgumentException if the datetime string format is invalid
     */
    public static ZonedDateTime parseZonedDateTime(String dateTimeStr, ZoneId zone) {
        LocalDateTime localDateTime;
        try {
            localDateTime = LocalDateTime.parse(dateTimeStr, customDateTimeFormatter);
        } catch (DateTimeParseException e1) {
            try {
                localDateTime = LocalDateTime.parse(dateTimeStr, isoDateTimeFormatter);
            } catch (DateTimeParseException e2) {
                throw new IllegalArgumentException(
                        "Invalid date-time format. "
                                + "Needs to be yyyy-MM-ddTHH:mm or yyyy-MM-ddTHH:mm:ss. Got: "
                                + dateTimeStr);
            }
        }
        return ZonedDateTime.of(localDateTime, zone);
    }

    /**
     * Parses a date string into a LocalDate object.
     *
     * @param dateStr the date string in yyyy-MM-dd format
     * @return a LocalDate object representing the parsed date
     * @throws IllegalArgumentException if the date string format is invalid
     */
    public static LocalDate parseDate(String dateStr) {
        try {
            return LocalDate.parse(dateStr, isoDateFormatter);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Invalid date format. Needs to be yyyy-MM-dd. Got: " + dateStr);
        }
    }

    /**
     * Parses a datetime string into a ZonedDateTime using 8:00 as default time.
     *
     * @param dateTimeStr the datetime or date string to parse
     * @param zone the timezone to apply
     * @return a ZonedDateTime with either parsed time or default start time (08:00)
     */
    public static ZonedDateTime parseStartZonedDateTime(String dateTimeStr, ZoneId zone) {
        try {
            return parseZonedDateTime(dateTimeStr, zone);
        } catch (IllegalArgumentException e) {
            LocalDate date = parseDate(dateTimeStr);
            LocalTime startTime = LocalTime.of(8, 0);
            return ZonedDateTime.of(date, startTime, zone);
        }
    }

    /**
     * Parses a datetime string into a ZonedDateTime using 17:00 as default time.
     *
     * @param dateTimeStr the datetime or date string to parse
     * @param zone the timezone to apply
     * @return a ZonedDateTime with either parsed time or default end time (17:00)
     */
    public static ZonedDateTime parseEndZonedDateTime(String dateTimeStr, ZoneId zone) {
        try {
            return parseZonedDateTime(dateTimeStr, zone);
        } catch (IllegalArgumentException e) {
            LocalDate date = parseDate(dateTimeStr);
            LocalTime endTime = LocalTime.of(17, 0);
            return ZonedDateTime.of(date, endTime, zone);
        }
    }
}
