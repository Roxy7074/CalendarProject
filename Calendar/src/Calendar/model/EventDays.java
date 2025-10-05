package calendar.model;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;

/** Represents what days an event has to be on. */
public enum EventDays {
    MONDAY('M', DayOfWeek.MONDAY),
    TUESDAY('T', DayOfWeek.TUESDAY),
    WEDNESDAY('W', DayOfWeek.WEDNESDAY),
    THURSDAY('R', DayOfWeek.THURSDAY),
    FRIDAY('F', DayOfWeek.FRIDAY),
    SATURDAY('S', DayOfWeek.SATURDAY),
    SUNDAY('U', DayOfWeek.SUNDAY);

    private final char dayOfWeek;
    private final DayOfWeek dayOfWeekEnum;

    /**
     * Constructs an EventDays enum.
     *
     * @param day the character representation of the day
     * @param dayOfWeek the DayOfWeek enum
     */
    EventDays(char day, DayOfWeek dayOfWeek) {
        this.dayOfWeek = day;
        this.dayOfWeekEnum = dayOfWeek;
    }

    /**
     * Gets the character representation of the day.
     *
     * @return the character representation of the day
     */
    public char getDayOfWeekChar() {
        return dayOfWeek;
    }

    /**
     * Gets the DayOfWeek enum.
     *
     * @return the DayOfWeek enum
     */
    public DayOfWeek getDayOfWeek() {
        return dayOfWeekEnum;
    }

    /**
     * Converts a character to an EventDays enum.
     *
     * @param c the character to convert
     * @return the EventDays enum
     */
    public static EventDays fromChar(char c) {
        for (EventDays day : values()) {
            if (day.getDayOfWeekChar() == Character.toUpperCase(c)) {
                return day;
            }
        }
        throw new IllegalArgumentException("Invalid character for EventDay: " + c);
    }

    /**
     * Turns the combined String into an array with elements as the characters.
     *
     * @param daysString the desired day string to parse
     * @return an ArrayList of elements with each character split up into each element
     */
    public static List<EventDays> fromString(String daysString) {
        if (daysString == null || daysString.isEmpty()) {
            throw new IllegalArgumentException("Days string cannot be null or empty.");
        }
        List<EventDays> daysList = new ArrayList<>();
        for (char c : daysString.toUpperCase().toCharArray()) {
            daysList.add(fromChar(c));
        }
        return daysList;
    }
}
