package calendar.model;

import calendar.controller.EventProperties;
import calendar.controller.EventSeriesEdit;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Represents the necessary methods needed to fill a Calendar up. */
public interface ICalendarModel {

    /**
     * Adds an event to the calendar.
     *
     * @param subject - the subject of the event
     * @param description - the description of the event
     * @param startDateTime - the start date & time (EST) of the event
     * @param endDateTime - the end date & time (EST) of the event
     * @param location - location of the event
     * @param privacy - if the event is private
     * @throws IllegalArgumentException if creates the same event.
     */
    void addEvent(
            String subject,
            String description,
            ZonedDateTime startDateTime,
            ZonedDateTime endDateTime,
            EventLocation location,
            EventPrivacy privacy)
            throws IllegalArgumentException;

    /**
     * Adds an event that repeats to the calendar.
     *
     * @param subject - the subject of the event
     * @param description - the description of the event
     * @param startDateTime - the start date & time (of given timezone) of the event
     * @param endDateTime - the end date & time (of given timezone) of the event
     * @param location - location of the event
     * @param privacy - if the event is private
     * @param daysRepeatedOn - the days the event is repeated on
     * @param repeatAmount - the amount of weeks the event is repeated
     */
    void addEventSeries(
            String subject,
            String description,
            ZonedDateTime startDateTime,
            ZonedDateTime endDateTime,
            EventLocation location,
            EventPrivacy privacy,
            List<EventDays> daysRepeatedOn,
            int repeatAmount);

    /**
     * Modifies the given event to desired preferences.
     *
     * @param id the id of event that is going to be edited
     * @param updates the updates the user wants to make
     * @throws IllegalArgumentException if there is not the field needed to be edited
     */
    void editEvent(int id, Map<EventProperties, Object> updates) throws IllegalArgumentException;

    /**
     * Edits an event series based on changes made to a specific event.
     *
     * @param eventId the event id number of the series that is going to be edited
     * @param changes the changes that will be made to the event/eventSeries
     * @param scope the scope of the edit being made
     * @throws IllegalArgumentException if the change cannot be made
     */
    void editEventSeries(int eventId, Map<EventProperties, Object> changes, EventSeriesEdit scope);

    /**
     * Prints the events on a given date.
     *
     * @param date - the day that the user wants the events from
     * @return the events on the given date
     */
    String printEventsOnDay(ZonedDateTime date);

    /**
     * Prints the events on a given date range.
     *
     * @param start - the start of the range
     * @param end - the end of the range
     * @return the events on the given date range.
     */
    String printEventsInRange(ZonedDateTime start, ZonedDateTime end);

    /**
     * Prints if the user is busy on a given day and time.
     *
     * @param date - the date the users wants to check if they are busy or not
     * @return busy if the user is not busy within the time frame
     */
    String busyOrNot(ZonedDateTime date);

    /**
     * Retrieves all events in the calendar.
     *
     * @return A set of all events.
     */
    Set<Event> getAllEvents();

    /**
     * Finds an event id from the parameters.
     *
     * @param subject - the given subject
     * @param startTime - the start time
     * @return the eventId
     */
    int findEventId(String subject, ZonedDateTime startTime);

    /**
     * Changes the time zone of the calendar to the given ID.
     *
     * @param givenId The new ZoneId to set for the calendar's time zone.
     */
    void changeTimeZone(ZoneId givenId);

    /**
     * Retrieves the current time zone of the calendar.
     *
     * @return The ZoneId representing the calendar's current time zone.
     */
    ZoneId getTimeZone();

    /**
     * Retrieves a list of all events that fall within a specified date range (inclusive).
     *
     * @param start The start date of the range.
     * @param end The end date of the range.
     * @return An ArrayList of Event objects that occur within the specified range.
     */
    ArrayList<Event> getEventsInRange(LocalDate start, LocalDate end);

    /**
     * Retrieves a list of all events that occur on a specific day.
     *
     * @param day The LocalDate representing the day for which to retrieve events.
     * @return An ArrayList of Event objects that occur on the specified day.
     */
    ArrayList<Event> getEventsInDay(LocalDate day);

    /**
     * Gets the map that links an event's ID to its series' ID.
     *
     * @return A map where the key is the event ID and the value is the series ID.
     */
    Map<Integer, Integer> getEventToSeriesMap();

    /**
     * Gets the map that links a series' ID to the EventSeries object.
     *
     * @return A map where the key is the series ID and the value is the EventSeries.
     */
    Map<Integer, EventSeries> getIdAttachedTEventSeries();

    /**
     * Gets an event by its ID.
     *
     * @param id the ID of the event
     * @return the event with the given ID
     * @throws IllegalArgumentException if the event does not exist
     */
    Event getEvent(int id) throws IllegalArgumentException;
}
