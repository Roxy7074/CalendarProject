package calendar.model;

// package calendar.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Represents a manager that includes the methods to work across multiple calendars like creating,
 * editing, and copying.
 */
public class CalendarManager implements ICalendarManager {
    HashMap<String, ICalendarModel> calendarHashMap;
    private String activeCalendarName;

    /** Initializes a CalendarManager object to a calendarHashMap and an activeCalendarName. */
    public CalendarManager() {
        this.calendarHashMap = new HashMap<>();
        this.activeCalendarName = null;
    }

    @Override
    public void createCalendar(String name, ZoneId timezone) {
        if (calendarHashMap.containsKey(name)) {
            throw new IllegalArgumentException("Calendar already exists");
        }

        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or empty");
        }

        calendarHashMap.put(name, new Calendar(timezone));
        this.activeCalendarName = name;
    }

    @Override
    public ICalendarModel getCalendar(String name) {
        if (!calendarHashMap.containsKey(name)) {
            throw new IllegalArgumentException("Calendar does not exist");
        }
        return calendarHashMap.get(name);
    }

    @Override
    public void setCalendarInUse(String name) throws IllegalArgumentException {
        if (!calendarHashMap.containsKey(name)) {
            throw new IllegalArgumentException("Calendar does not exist");
        }

        this.activeCalendarName = name;
    }

    @Override
    public Set<String> getAllCalendarNames() {
        return calendarHashMap.keySet();
    }

    @Override
    public String getNameByCalendar(ICalendarModel calendarToFind) {
        for (Map.Entry<String, ICalendarModel> entry : calendarHashMap.entrySet()) {
            if (entry.getValue().equals(calendarToFind)) {
                return entry.getKey();
            }
        }
        return null;
    }

    @Override
    public ICalendarModel getActiveCalendar() throws IllegalStateException {
        if (activeCalendarName == null) {
            throw new IllegalStateException("No active calendar");
        }

        return calendarHashMap.get(this.activeCalendarName);
    }

    @Override
    public void editCalendarName(String calendarName, String newName)
            throws IllegalArgumentException {
        if (!calendarHashMap.containsKey(calendarName)) {
            throw new IllegalArgumentException("Calendar does not exist");
        }
        ICalendarModel calendar = calendarHashMap.remove(calendarName);
        calendarHashMap.put(newName, calendar);

        if (calendarName.equals(activeCalendarName)) {
            this.activeCalendarName = newName;
        }
    }

    @Override
    public void editCalendarTimezone(String calendarName, ZoneId desiredId)
            throws IllegalArgumentException {
        if (!calendarHashMap.containsKey(calendarName)) {
            throw new IllegalArgumentException("Calendar does not exist");
        }
        ICalendarModel oldTimezoneCalendar = calendarHashMap.get(calendarName);
        oldTimezoneCalendar.changeTimeZone(desiredId);
    }

    @Override
    public void copyEvent(
            Event event, ZonedDateTime startDate, ICalendarModel target, ZonedDateTime targetDate)
            throws IllegalArgumentException {
        ICalendarModel currentCalendar = getActiveCalendar();

        if (!currentCalendar.getAllEvents().contains(event)) {
            throw new IllegalArgumentException("Event does not exist");
        }

        ZonedDateTime originalEndTime = event.getEnd();

        Duration duration = Duration.between(startDate, originalEndTime);

        ZonedDateTime newEndTime = targetDate.plus(duration);

        target.addEvent(
                event.getSubject(),
                event.getDescription(),
                targetDate,
                newEndTime,
                event.getLocation(),
                event.getPrivacy());
    }

    @Override
    public void copyEventsToTimeZone(
            LocalDate dayOfCopy, ICalendarModel target, LocalDate targetDate)
            throws IllegalArgumentException {
        ICalendarModel currentCalendar = getActiveCalendar();

        if (currentCalendar.equals(target)) {
            throw new IllegalArgumentException("Can't copy to the same calendar");
        }

        ArrayList<Event> eventsOnDay = currentCalendar.getEventsInDay(dayOfCopy);
        for (Event event : eventsOnDay) {
            ZonedDateTime originalStart = event.getStart();
            ZonedDateTime originalEnd = event.getEnd();

            ZonedDateTime newStartTime = originalStart.withZoneSameInstant(target.getTimeZone());
            newStartTime = newStartTime.with(targetDate);

            Duration duration = Duration.between(originalStart, originalEnd);
            ZonedDateTime newEnd = newStartTime.plus(duration);

            target.addEvent(
                    event.getSubject(),
                    event.getDescription(),
                    newStartTime,
                    newEnd,
                    event.getLocation(),
                    event.getPrivacy());
        }
    }

    @Override
    public void copyEventsFrom(
            LocalDate startOfRange,
            LocalDate endOfRange,
            ICalendarModel target,
            LocalDate targetStart)
            throws IllegalArgumentException {
        if (startOfRange.isAfter(endOfRange)) {
            throw new IllegalArgumentException("Start of range cannot be after end of range.");
        }

        ICalendarModel currentCalendar = getActiveCalendar();
        Map<Integer, Integer> currentEventMap = currentCalendar.getEventToSeriesMap();
        ArrayList<Event> eventsInRange = currentCalendar.getEventsInRange(startOfRange, endOfRange);

        Map<Integer, ArrayList<Event>> eventBySeries = new HashMap<>();

        for (Event event : eventsInRange) {
            Integer seriesId = currentEventMap.get(event.getId());
            eventBySeries.computeIfAbsent(seriesId, k -> new ArrayList<>()).add(event);
        }

        for (Map.Entry<Integer, ArrayList<Event>> entry : eventBySeries.entrySet()) {
            Integer seriesId = entry.getKey();
            List<Event> events = entry.getValue();

            if (seriesId == null) {
                events.forEach(event -> copyEventHelp(event, startOfRange, target, targetStart));
            } else {
                copySeries(seriesId, events, currentCalendar, target, startOfRange, targetStart);
            }
        }
    }

    /**
     * Copies a single event, calculating its new date.
     *
     * @param event the event needed to be copied
     * @param currentRangeStart where the original event starts
     * @param target the calendar we want to copy it to
     * @param targetStart the start inside the target calendar we want to copy it to
     */
    private void copyEventHelp(
            Event event,
            LocalDate currentRangeStart,
            ICalendarModel target,
            LocalDate targetStart) {
        ZonedDateTime originalStart = event.getStart();
        long dayOffset = ChronoUnit.DAYS.between(currentRangeStart, originalStart.toLocalDate());
        ZonedDateTime newStartTime = originalStart.with(targetStart.plusDays(dayOffset));
        ZonedDateTime newEndTime =
                newStartTime.plus(Duration.between(originalStart, event.getEnd()));

        target.addEvent(
                event.getSubject(),
                event.getDescription(),
                newStartTime,
                newEndTime,
                event.getLocation(),
                event.getPrivacy());
    }

    /**
     * Copies a whole series up until the range it is within.
     *
     * @param seriesId the series id
     * @param instances every event that is in the series range
     * @param current the current calendar
     * @param target the calendar we want to copy to
     * @param currentStart the start of the day of the event series
     * @param targetStart the day we want to copy it to on the target
     */
    private void copySeries(
            int seriesId,
            List<Event> instances,
            ICalendarModel current,
            ICalendarModel target,
            LocalDate currentStart,
            LocalDate targetStart) {
        EventSeries originalSeries = current.getIdAttachedTEventSeries().get(seriesId);

        if (originalSeries == null) {
            return;
        }

        Event firstInstance = instances.getFirst();
        long dayOffset =
                ChronoUnit.DAYS.between(currentStart, firstInstance.getStart().toLocalDate());

        ZonedDateTime newStartTime =
                originalSeries.getStart().with(targetStart.plusDays(dayOffset));
        Duration duration = Duration.between(originalSeries.getStart(), originalSeries.getEnd());
        ZonedDateTime newEndTime = newStartTime.plus(duration);

        target.addEventSeries(
                originalSeries.getSubject(),
                originalSeries.getDescription(),
                newStartTime,
                newEndTime,
                originalSeries.getLocation(),
                originalSeries.getPrivacy(),
                originalSeries.getDaysRepeatedOn(),
                instances.size());
    }

    @Override
    public String getActiveCalendarName() {
        if (activeCalendarName == null) {
            throw new IllegalStateException("No active calendar is set.");
        }
        return this.activeCalendarName;
    }
}
