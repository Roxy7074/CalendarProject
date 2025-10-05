package calendar.model;

import calendar.controller.EventProperties;
import calendar.controller.EventSeriesEdit;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Represents a standard calendar by keeping track of events. */
public class Calendar implements ICalendarModel {
    private final Map<LocalDate, ArrayList<Event>> mapOfEventsByDay;
    private final Set<Event> eventSet;
    private final HashMap<Integer, Event> idAttachedTEvent;
    private final HashMap<Integer, EventSeries> idAttachedTEventSeries;
    private final Map<Integer, Integer> eventToSeriesMap;
    private ZoneId timeZone;

    private int nextEventId = 1;

    /**
     * Constructs a Calendar object that initializes it to the given timezone.
     *
     * @param timeZone - the time zone the calendar is
     */
    public Calendar(ZoneId timeZone) {
        mapOfEventsByDay = new HashMap<>();
        eventSet = new HashSet<>();
        idAttachedTEvent = new HashMap<>();
        idAttachedTEventSeries = new HashMap<>();
        eventToSeriesMap = new HashMap<>();
        this.timeZone = timeZone;
    }

    @Override
    public ZoneId getTimeZone() {
        return this.timeZone;
    }

    /** Mutates the next event's id. */
    private void makeNextEventId() {
        nextEventId++;
    }

    @Override
    public void addEvent(
            String subject,
            String description,
            ZonedDateTime startDateTime,
            ZonedDateTime endDateTime,
            EventLocation location,
            EventPrivacy privacy)
            throws IllegalArgumentException {
        checkParameters(subject, startDateTime, endDateTime);

        if (startDateTime != null && !startDateTime.getZone().equals(timeZone)) {
            startDateTime = startDateTime.withZoneSameInstant(timeZone);
        }

        if (endDateTime != null && !endDateTime.getZone().equals(timeZone)) {
            endDateTime = endDateTime.withZoneSameInstant(timeZone);
        }

        Event givenEvent =
                new Event(
                        nextEventId,
                        subject,
                        description,
                        startDateTime,
                        endDateTime,
                        location,
                        privacy);
        if (eventSet.add(givenEvent)) {
            addToCalendar(givenEvent);
            idAttachedTEvent.put(nextEventId, givenEvent);
            makeNextEventId();
        } else {
            throw new IllegalArgumentException("Event is already in the calendar");
        }
    }

    @Override
    public void addEventSeries(
            String subject,
            String description,
            ZonedDateTime startDateTime,
            ZonedDateTime endDateTime,
            EventLocation location,
            EventPrivacy privacy,
            List<EventDays> daysRepeatedOn,
            int repeatAmount) {

        checkParameters(subject, startDateTime, endDateTime);

        if (daysRepeatedOn == null || daysRepeatedOn.isEmpty()) {
            throw new IllegalArgumentException("The days repeated on cannot be empty");
        }

        if (repeatAmount <= 0) {
            throw new IllegalArgumentException("The amount repeated must be positive");
        }
        if (!startDateTime.toLocalDate().equals(endDateTime.toLocalDate())) {
            throw new IllegalArgumentException("Event series events cannot span over several days");
        }

        int seriesId = nextEventId;
        EventSeries givenEventSeries =
                new EventSeries(
                        nextEventId,
                        subject,
                        description,
                        startDateTime,
                        endDateTime,
                        location,
                        privacy,
                        daysRepeatedOn,
                        repeatAmount);

        idAttachedTEventSeries.put(seriesId, givenEventSeries);
        makeNextEventId();
        List<Event> eventsInSeries = makeIndividualEvents(givenEventSeries);
        putEvSeriesOnCalender(eventsInSeries, seriesId);
    }

    @Override
    public void editEvent(int id, Map<EventProperties, Object> updates)
            throws IllegalArgumentException {
        Event event = idAttachedTEvent.get(id);
        if (event == null) {
            throw new IllegalArgumentException("Event does not exist");
        }

        for (EventProperties propertyToUpdate : updates.keySet()) {
            switch (propertyToUpdate) {
                case DESCRIPTION:
                    if (event.getDescription() == null || event.getDescription().isEmpty()) {
                        throw new IllegalArgumentException(
                                "Error: Cannot edit property 'DESCRIPTION' "
                                        + "because it does not exist.");
                    }
                    break;
                case LOCATION:
                    if (event.getLocation() == null) {
                        throw new IllegalArgumentException(
                                "Error: Cannot edit property 'LOCATION' "
                                        + "because it does not exist.");
                    }
                    break;
                case PRIVACY:
                    if (event.getPrivacy() == null) {
                        throw new IllegalArgumentException(
                                "Error: Cannot edit property 'PRIVACY' "
                                        + "because it does not exist.");
                    }
                    break;

                case SUBJECT:
                case START:
                case END:
                    break;

                default:
                    break;
            }
        }

        String newSubject =
                (String) updates.getOrDefault(EventProperties.SUBJECT, event.getSubject());
        String newDescription =
                (String) updates.getOrDefault(EventProperties.DESCRIPTION, event.getDescription());
        ZonedDateTime newStart =
                (ZonedDateTime) updates.getOrDefault(EventProperties.START, event.getStart());
        ZonedDateTime newEnd =
                (ZonedDateTime) updates.getOrDefault(EventProperties.END, event.getEnd());
        EventLocation newLocation =
                (EventLocation) updates.getOrDefault(EventProperties.LOCATION, event.getLocation());
        EventPrivacy newPrivacy =
                (EventPrivacy) updates.getOrDefault(EventProperties.PRIVACY, event.getPrivacy());

        Event updated =
                new Event(
                        id, newSubject, newDescription, newStart, newEnd, newLocation, newPrivacy);

        removeFromCalendar(event);
        addToCalendar(updated);
        idAttachedTEvent.put(id, updated);
    }

    @Override
    public void editEventSeries(
            int eventId, Map<EventProperties, Object> changes, EventSeriesEdit scope)
            throws IllegalArgumentException {
        if (changes == null || changes.isEmpty()) {
            throw new IllegalArgumentException("The changes being made must be present.");
        }
        if (scope == null) {
            throw new IllegalArgumentException("The edit scope cannot be null");
        }
        Event baseEvent = idAttachedTEvent.get(eventId);
        if (baseEvent == null) {
            throw new IllegalArgumentException("This event does not exist");
        }
        Integer idOfSeries = eventToSeriesMap.get(eventId);
        if (idOfSeries == null) {
            editEvent(eventId, changes);
        } else {
            editSeriesHelp(baseEvent, idOfSeries, changes, scope);
        }
    }

    /**
     * Helper method that gets all the events in a specified series.
     *
     * @param sId the ID of the series
     * @return a list of all the events
     */
    private List<Event> grabAllEvents(int sId) {
        List<Event> allEvents = new ArrayList<>();

        for (Map.Entry<Integer, Integer> entry : eventToSeriesMap.entrySet()) {
            if (entry.getValue().equals(sId)) {
                Event ev = idAttachedTEvent.get(entry.getKey());
                if (ev != null) {
                    allEvents.add(ev);
                }
            }
        }
        return allEvents;
    }

    /**
     * Helper method that makes individual events from an Event Series that goes based off of the
     * repeated pattern.
     *
     * @param evSeries the series to make events for
     * @return a list of the individual events
     */
    private List<Event> makeIndividualEvents(EventSeries evSeries) {
        List<Event> evs = new ArrayList<>();
        ZonedDateTime startTimeRn = evSeries.getStart();
        ZonedDateTime endTimeRn = evSeries.getEnd();
        int amountMade = 0;

        while (amountMade < evSeries.getRepeatAmount()) {
            DayOfWeek dayOfWeekRn = startTimeRn.getDayOfWeek();
            EventDays evDays = changeWeekDay(dayOfWeekRn);

            if (evSeries.getDaysRepeatedOn().contains(evDays)) {
                Event ev =
                        new Event(
                                nextEventId,
                                evSeries.getSubject(),
                                evSeries.getDescription(),
                                startTimeRn,
                                endTimeRn,
                                evSeries.getLocation(),
                                evSeries.getPrivacy());
                evs.add(ev);
                makeNextEventId();
                amountMade = amountMade + 1;
            }
            startTimeRn = startTimeRn.plusDays(1);
            endTimeRn = endTimeRn.plusDays(1);
        }
        return evs;
    }

    /**
     * Changes the enum DayOfWeek to the EventDays enum.
     *
     * @param dow the day of week from java to convert
     * @return the day as an EventDays
     */
    private EventDays changeWeekDay(DayOfWeek dow) {
        switch (dow) {
            case MONDAY:
                return EventDays.MONDAY;
            case TUESDAY:
                return EventDays.TUESDAY;
            case WEDNESDAY:
                return EventDays.WEDNESDAY;
            case THURSDAY:
                return EventDays.THURSDAY;
            case FRIDAY:
                return EventDays.FRIDAY;
            case SATURDAY:
                return EventDays.SATURDAY;
            case SUNDAY:
                return EventDays.SUNDAY;
            default:
                throw new IllegalStateException("Unexpected DayOfWeek: " + dow);
        }
    }

    private void putEvSeriesOnCalender(List<Event> evs, int sId) {
        for (Event event : evs) {
            if (eventSet.add(event)) {
                addToCalendar(event);
                idAttachedTEvent.put(event.getId(), event);
                eventToSeriesMap.put(event.getId(), sId);
            }
        }
    }

    /**
     * This edits the event in a series based on one of three scopes.
     *
     * @param baseEvent the event being edited
     * @param idOfSeries the id of the series
     * @param changes the changes being made
     * @param scope the scope of the edit to the series
     */
    private void editSeriesHelp(
            Event baseEvent,
            int idOfSeries,
            Map<EventProperties, Object> changes,
            EventSeriesEdit scope) {
        List<Event> eventsHere = grabAllEvents(idOfSeries);
        sortByStart(eventsHere);

        if (scope == EventSeriesEdit.SOLO_EVENT) {
            editEvent(baseEvent.getId(), changes);
            if (changes.containsKey(EventProperties.START)) {
                eventToSeriesMap.remove(baseEvent.getId());
            }
        } else if (scope == EventSeriesEdit.AFTER_EVENTS) {
            boolean beginUpdate = false;
            for (Event ev : eventsHere) {
                if (ev.getId() == baseEvent.getId()) {
                    beginUpdate = true;
                }
                if (beginUpdate) {
                    editEvent(ev.getId(), changes);
                    if (changes.containsKey(EventProperties.START)) {
                        eventToSeriesMap.remove(ev.getId());
                    }
                }
            }
        } else if (scope == EventSeriesEdit.ALL_EVENTS) {
            for (Event ev : eventsHere) {
                editEvent(ev.getId(), changes);
                if (changes.containsKey(EventProperties.START)) {
                    eventToSeriesMap.remove(ev.getId());
                }
            }
        }
    }

    /**
     * Helper method to sort the events based on their start time.
     *
     * @param evs a list of events that are being sorted
     */
    private void sortByStart(List<Event> evs) {
        for (int i = 0; i < evs.size() - 1; i++) {
            for (int j = 0; j < evs.size() - 1 - i; j++) {
                if (evs.get(j).getStart().isAfter(evs.get(j + 1).getStart())) {
                    Event evt = evs.get(j);
                    evs.set(j, evs.get(j + 1));
                    evs.set(j + 1, evt);
                }
            }
        }
    }

    @Override
    public String printEventsOnDay(ZonedDateTime date) {
        LocalDate day = date.toLocalDate();
        ArrayList<Event> daysEvents = mapOfEventsByDay.get(day);

        if (daysEvents == null || daysEvents.isEmpty()) {
            return "";
        }

        daysEvents.sort(Comparator.comparing(Event::getStart));

        StringBuilder eventsOnDay = new StringBuilder();
        appender(eventsOnDay, daysEvents);
        return eventsOnDay.toString();
    }

    @Override
    public String printEventsInRange(ZonedDateTime start, ZonedDateTime end) {
        ArrayList<Event> overlappingEvents = new ArrayList<>();

        for (Event event : eventSet) {
            if (event.getStart().isBefore(end) && event.getEnd().isAfter(start)) {
                overlappingEvents.add(event);
            }
        }

        overlappingEvents.sort(Comparator.comparing(Event::getStart));

        StringBuilder eventsInRange = new StringBuilder();
        appender(eventsInRange, overlappingEvents);
        return eventsInRange.toString();
    }

    @Override
    public ArrayList<Event> getEventsInRange(LocalDate start, LocalDate end) {
        ArrayList<Event> overlappingEvents = new ArrayList<>();
        ZonedDateTime rangeStart = start.atStartOfDay(this.timeZone);
        ZonedDateTime rangeEnd = end.plusDays(1).atStartOfDay(this.timeZone);

        for (Event event : eventSet) {
            if (event.getStart().isBefore(rangeEnd) && event.getEnd().isAfter(rangeStart)) {
                overlappingEvents.add(event);
            }
        }
        overlappingEvents.sort(Comparator.comparing(Event::getStart));
        return overlappingEvents;
    }

    @Override
    public String busyOrNot(ZonedDateTime date) {
        LocalDate day = date.toLocalDate();
        ArrayList<Event> eventsOnDay = mapOfEventsByDay.get(day);

        if (eventsOnDay == null || eventsOnDay.isEmpty()) {
            return "available";
        }

        for (Event event : eventsOnDay) {
            if (!date.isBefore(event.getStart()) && date.isBefore(event.getEnd())) {
                return "busy";
            }
        }

        return "available";
    }

    /**
     * Helper to add an event to a calendar, makes it easier to add events that span over multiple
     * days.
     *
     * @param givenEvent the given event being added
     */
    private void addToCalendar(Event givenEvent) {
        LocalDate startDate = givenEvent.getStart().toLocalDate();
        LocalDate endDate = givenEvent.getEnd().toLocalDate();

        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            mapOfEventsByDay.computeIfAbsent(date, k -> new ArrayList<>()).add(givenEvent);
        }
        eventSet.add(givenEvent);
    }

    /**
     * Helper to remove an event to a calendar, makes it easier to remove events that span over
     * multiple days.
     *
     * @param givenEvent the given event being removed
     */
    private void removeFromCalendar(Event givenEvent) {
        LocalDate startDate = givenEvent.getStart().toLocalDate();
        LocalDate endDate = givenEvent.getEnd().toLocalDate();

        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            ArrayList<Event> events = mapOfEventsByDay.get(date);
            if (events != null) {
                events.remove(givenEvent);
                if (events.isEmpty()) {
                    mapOfEventsByDay.remove(date);
                }
            }
        }
        eventSet.remove(givenEvent);
    }

    /**
     * Helps make a string to list the events.
     *
     * @param eventsOnDay the StringBuilder that will have the events printed
     * @param givenList a list that the StringBuilder will break down
     */
    private void appender(StringBuilder eventsOnDay, List<Event> givenList) {
        for (Event event : givenList) {
            eventsOnDay
                    .append("-")
                    .append(event.getSubject())
                    .append(", ")
                    .append(event.getStart().toString())
                    .append(" to ")
                    .append(event.getEnd().toString());

            if (event.getLocation() != null && !event.getLocation().toString().isEmpty()) {
                String locationStr = event.getLocation().toString();
                if (!locationStr.isEmpty() && !locationStr.equalsIgnoreCase("NONE")) {
                    eventsOnDay.append(", ").append(locationStr);
                }
            }
            eventsOnDay.append("\n");
        }
    }

    /**
     * Gets all events in the calendar.
     *
     * @return a set of all events
     */
    @Override
    public Set<Event> getAllEvents() {
        return new HashSet<>(this.eventSet);
    }

    @Override
    public ArrayList<Event> getEventsInDay(LocalDate day) {
        return mapOfEventsByDay.get(day);
    }

    /**
     * Checks that the parameters are valid for an event.
     *
     * @param subject subject of the event
     * @param startTime the start date/time of the event
     * @param endTime the end date/time of the event
     */
    private void checkParameters(String subject, ZonedDateTime startTime, ZonedDateTime endTime) {
        if (startTime == null) {
            throw new IllegalArgumentException("Start time cannot be blank");
        }
    }

    @Override
    public int findEventId(String subject, ZonedDateTime startTime) {
        for (Event event : this.eventSet) {
            if (event.getSubject().equals(subject) && event.getStart().equals(startTime)) {
                return event.getId();
            }
        }
        return -1;
    }

    @Override
    public void changeTimeZone(ZoneId givenId) {
        this.timeZone = givenId;

        Set<Event> updatedEvents = new HashSet<>();

        for (Event oldEvent : this.getAllEvents()) {
            ZonedDateTime newStart = oldEvent.getStart().withZoneSameInstant(givenId);
            ZonedDateTime newEnd = oldEvent.getEnd().withZoneSameInstant(givenId);

            Event updatedEvent =
                    new Event(
                            oldEvent.getId(),
                            oldEvent.getSubject(),
                            oldEvent.getDescription(),
                            newStart,
                            newEnd,
                            oldEvent.getLocation(),
                            oldEvent.getPrivacy());

            updatedEvents.add(updatedEvent);
        }

        this.setAllEvents(updatedEvents);
    }

    @Override
    public Map<Integer, Integer> getEventToSeriesMap() {
        return new HashMap<>(this.eventToSeriesMap);
    }

    @Override
    public Map<Integer, EventSeries> getIdAttachedTEventSeries() {
        return new HashMap<>(this.idAttachedTEventSeries);
    }

    private void setAllEvents(Set<Event> newEvents) {
        this.eventSet.clear();
        this.eventSet.addAll(newEvents);
    }

    @Override
    public Event getEvent(int id) throws IllegalArgumentException {
        Event event = idAttachedTEvent.get(id);
        if (event == null) {
            throw new IllegalArgumentException("Event does not exist");
        }
        return event;
    }
}
