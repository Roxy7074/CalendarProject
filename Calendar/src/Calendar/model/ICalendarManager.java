package calendar.model;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Set;

/** Interface that represents multiple calendars. */
public interface ICalendarManager {
    /**
     * Creates a new calendar with the given name and timezone.
     *
     * @param name The name of the calendar to create.
     * @param timezone The timezone for the new calendar.
     * @throws IllegalArgumentException If a calendar with the given name already exists.
     */
    void createCalendar(String name, ZoneId timezone) throws IllegalArgumentException;

    /**
     * Retrieves a calendar by its name.
     *
     * @param name The name of the calendar to retrieve.
     * @return The ICalendarModel associated with the given name, or null if not found.
     */
    ICalendarModel getCalendar(String name);

    /**
     * Sets the calendar with the given name as the active calendar.
     *
     * @param name The name of the calendar to set as active.
     * @throws IllegalArgumentException If a calendar with the given name does not exist.
     */
    void setCalendarInUse(String name) throws IllegalArgumentException;

    /**
     * Gets the currently active calendar.
     *
     * @return The currently active ICalendarModel.
     * @throws IllegalStateException If no calendar is currently active.
     */
    ICalendarModel getActiveCalendar() throws IllegalStateException;

    /**
     * Edits the name of an existing calendar.
     *
     * @param calendarName The current name of the calendar to edit.
     * @param newName The new name for the calendar.
     * @throws IllegalArgumentException If calendarName does not exist, or if newName already exists
     *     as a calendar name.
     */
    void editCalendarName(String calendarName, String newName) throws IllegalArgumentException;

    /**
     * Edits the timezone of an existing calendar.
     *
     * @param calendarName The name of the calendar whose timezone is to be edited.
     * @param desiredId The new ZoneId for the calendar.
     * @throws IllegalArgumentException If calendarName does not exist.
     */
    void editCalendarTimezone(String calendarName, ZoneId desiredId)
            throws IllegalArgumentException;

    /**
     * Copies a single event to a target calendar, shifting its start date to a specified target
     * date. The event's duration and relative timing within the day are preserved.
     *
     * @param event The event to copy.
     * @param startDate The original start date and time of the event.
     * @param target The ICalendarModel to which the event will be copied.
     * @param targetDate The new start date and time for the copied event in the target calendar's
     *     timezone.
     * @throws IllegalArgumentException If any of the arguments are invalid, or if the event cannot
     *     be copied.
     */
    void copyEvent(
            Event event, ZonedDateTime startDate, ICalendarModel target, ZonedDateTime targetDate)
            throws IllegalArgumentException;

    /**
     * Copies all events from a specific day in the active calendar to a target calendar, shifting
     * them to a specified target date. The relative timing of events within the day is maintained.
     *
     * @param dayOfCopy The LocalDate representing the day from which events are to be copied.
     * @param target The ICalendarModel to which the events will be copied.
     * @param targetDate The LocalDate representing the new date for the copied events in the target
     *     calendar's timezone.
     * @throws IllegalArgumentException If any of the arguments are invalid, or if events cannot be
     *     copied.
     */
    void copyEventsToTimeZone(LocalDate dayOfCopy, ICalendarModel target, LocalDate targetDate)
            throws IllegalArgumentException;

    /**
     * Copies all events within a specified date range from the active calendar to a target
     * calendar, shifting them to start from a new target start date. The relative timing and
     * duration of events within the copied range are preserved.
     *
     * @param startOfRange The LocalDate representing the start of the date range to copy from.
     * @param endOfRange The LocalDate representing the end of the date range to copy from.
     * @param target The ICalendarModel to which the events will be copied.
     * @param targetStart The LocalDate representing the new start date for the copied events in the
     *     target calendar's timezone.
     * @throws IllegalArgumentException If startOfRange is after endOfRange, or if any other
     *     argument is invalid, or if events cannot be copied.
     */
    void copyEventsFrom(
            LocalDate startOfRange,
            LocalDate endOfRange,
            ICalendarModel target,
            LocalDate targetStart)
            throws IllegalArgumentException;

    /**
     * Retrieves the name of the calendar associated with a given ICalendarModel instance.
     *
     * @param calendarToFind The ICalendarModel instance whose name is to be found.
     * @return The name of the calendar as a String, or null if the calendar is not managed by this
     *     manager.
     */
    String getNameByCalendar(ICalendarModel calendarToFind);

    /**
     * Returns a set containing the names of all calendars managed by this manager.
     *
     * @return A Set of String objects, where each string is the name of a calendar.
     */
    Set<String> getAllCalendarNames();

    /**
     * Gets the name of the currently active calendar.
     *
     * @return The name of the active calendar as a String.
     * @throws IllegalStateException if no calendar is currently active.
     */
    String getActiveCalendarName();
}
