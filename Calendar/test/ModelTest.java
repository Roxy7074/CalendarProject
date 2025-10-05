import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import calendar.controller.EventProperties;
import calendar.controller.EventSeriesEdit;
import calendar.model.AbstractEvent;
import calendar.model.Calendar;
import calendar.model.Event;
import calendar.model.EventDays;
import calendar.model.EventLocation;
import calendar.model.EventPrivacy;
import calendar.model.EventSeries;
import calendar.model.ICalendarModel;

import org.junit.Before;
import org.junit.Test;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Represents the test for the model. */
public class ModelTest {

    private AbstractEvent abstractEventSetup;
    private ZonedDateTime start;
    private ZonedDateTime end;
    private ZonedDateTime seriesStart;
    private ZonedDateTime seriesEnd;
    private List<EventDays> defaultDaysForSeries;
    private ICalendarModel calendar;
    private ZonedDateTime calendarEventStart;
    private ZonedDateTime calendarEventEnd;
    private ZoneId estZone;

    @Before
    public void setUp() {
        estZone = ZoneId.of("America/New_York");

        start = ZonedDateTime.of(LocalDateTime.of(2025, 5, 5, 10, 0), estZone);
        end = ZonedDateTime.of(LocalDateTime.of(2025, 5, 5, 11, 0), estZone);
        abstractEventSetup =
                new Event(
                        1,
                        "Test Event",
                        "Test Description",
                        start,
                        end,
                        EventLocation.PHYSICAL,
                        EventPrivacy.PUBLIC);

        seriesStart = ZonedDateTime.of(LocalDateTime.of(2025, 6, 2, 10, 0), estZone);
        seriesEnd = ZonedDateTime.of(LocalDateTime.of(2025, 6, 2, 11, 0), estZone);
        defaultDaysForSeries = Arrays.asList(EventDays.MONDAY, EventDays.WEDNESDAY);

        calendar = new Calendar(estZone);
        calendarEventStart = ZonedDateTime.of(LocalDateTime.of(2025, 7, 1, 10, 0), estZone);
        calendarEventEnd = ZonedDateTime.of(LocalDateTime.of(2025, 7, 1, 11, 0), estZone);
    }

    @Test
    public void testGetId() {
        assertEquals(1, abstractEventSetup.getId());
    }

    @Test
    public void testGetDate() {
        assertEquals(start.toLocalDate(), abstractEventSetup.getDate());
    }

    @Test
    public void testGetStart() {
        assertEquals(start, abstractEventSetup.getStart());
    }

    @Test
    public void testGetEnd() {
        assertEquals(end, abstractEventSetup.getEnd());
    }

    @Test
    public void testGetSub() {
        assertEquals("Test Event", abstractEventSetup.getSubject());
    }

    @Test
    public void testGetDesc() {
        assertEquals("Test Description", abstractEventSetup.getDescription());
    }

    @Test
    public void testGetLoc() {
        assertEquals(EventLocation.PHYSICAL, abstractEventSetup.getLocation());
    }

    @Test
    public void testGetPriv() {
        assertEquals(EventPrivacy.PUBLIC, abstractEventSetup.getPrivacy());
    }

    @Test
    public void testInvalidStartAftEnd() {
        ZonedDateTime invalidStart = end.plusHours(1);
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        new Event(
                                2,
                                "Invalid Event",
                                "",
                                invalidStart,
                                end,
                                EventLocation.PHYSICAL,
                                EventPrivacy.PUBLIC));
    }

    @Test
    public void testInvalidStartEqEnd() {
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        new Event(
                                2,
                                "Invalid Event",
                                "",
                                end,
                                end,
                                EventLocation.PHYSICAL,
                                EventPrivacy.PUBLIC));
    }

    @Test
    public void testEventHashCode() {
        Event event1 =
                new Event(
                        1, "Event 1", "D", start, end, EventLocation.PHYSICAL, EventPrivacy.PUBLIC);
        Event event2 =
                new Event(
                        2, "Event 1", "D", start, end, EventLocation.ONLINE, EventPrivacy.PRIVATE);
        Event event3 =
                new Event(
                        3, "Event 2", "D", start, end, EventLocation.PHYSICAL, EventPrivacy.PUBLIC);
        assertEquals(event1.hashCode(), event2.hashCode());
        assertNotEquals(event1.hashCode(), event3.hashCode());
    }

    @Test
    public void testEventEquals() {
        Event event1 =
                new Event(
                        1,
                        "Test Event",
                        "D1",
                        start,
                        end,
                        EventLocation.PHYSICAL,
                        EventPrivacy.PUBLIC);
        Event event2 =
                new Event(
                        1,
                        "Test Event",
                        "D2",
                        start,
                        end,
                        EventLocation.ONLINE,
                        EventPrivacy.PRIVATE);
        Event event3 =
                new Event(
                        2,
                        "Different Event",
                        "D1",
                        start,
                        end,
                        EventLocation.PHYSICAL,
                        EventPrivacy.PUBLIC);
        assertEquals(event1, event2);
        assertNotEquals(event1, event3);
    }

    @Test
    public void testEventSerConstructor() {
        EventSeries series =
                new EventSeries(
                        10,
                        "Series Event",
                        "Series Desc",
                        seriesStart,
                        seriesEnd,
                        EventLocation.PHYSICAL,
                        EventPrivacy.PUBLIC,
                        defaultDaysForSeries,
                        3);
        assertNotNull(series);
        assertEquals("Series Event", series.getSubject());
        assertEquals(seriesStart, series.getStart());
        assertEquals(3, series.getRepeatAmount());
    }

    @Test
    public void testEventSerConstructNull() {
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        new EventSeries(
                                1,
                                "s",
                                "d",
                                seriesStart,
                                seriesEnd,
                                EventLocation.PHYSICAL,
                                EventPrivacy.PUBLIC,
                                null,
                                1));
    }

    @Test
    public void testEventSerConstructEmpty() {
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        new EventSeries(
                                1,
                                "s",
                                "d",
                                seriesStart,
                                seriesEnd,
                                EventLocation.PHYSICAL,
                                EventPrivacy.PUBLIC,
                                new ArrayList<>(),
                                1));
    }

    @Test
    public void testEvSeriesConstrNegativeRepeat() {
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        new EventSeries(
                                1,
                                "s",
                                "d",
                                seriesStart,
                                seriesEnd,
                                EventLocation.PHYSICAL,
                                EventPrivacy.PUBLIC,
                                defaultDaysForSeries,
                                -1));
    }

    @Test
    public void testEvSeriesConstrZeroRepeatAmnt() {
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        new EventSeries(
                                1,
                                "s",
                                "d",
                                seriesStart,
                                seriesEnd,
                                EventLocation.PHYSICAL,
                                EventPrivacy.PUBLIC,
                                defaultDaysForSeries,
                                0));
    }

    @Test
    public void testEvSeriesConstrSpansManyDay() {
        ZonedDateTime endSpanning = seriesStart.plusDays(1);
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        new EventSeries(
                                1,
                                "s",
                                "d",
                                seriesStart,
                                endSpanning,
                                EventLocation.PHYSICAL,
                                EventPrivacy.PUBLIC,
                                defaultDaysForSeries,
                                1));
    }

    @Test
    public void testGetDaysRepeatedOn() {
        EventSeries series =
                new EventSeries(
                        10,
                        "Series",
                        "Desc",
                        seriesStart,
                        seriesEnd,
                        null,
                        EventPrivacy.PUBLIC,
                        defaultDaysForSeries,
                        1);
        List<EventDays> days = series.getDaysRepeatedOn();
        assertEquals(defaultDaysForSeries, days);
        days.add(EventDays.FRIDAY);
        assertNotEquals(days, series.getDaysRepeatedOn());
    }

    @Test
    public void testGetRepeatAmount() {
        EventSeries series =
                new EventSeries(
                        10,
                        "Series",
                        "Desc",
                        seriesStart,
                        seriesEnd,
                        null,
                        EventPrivacy.PUBLIC,
                        defaultDaysForSeries,
                        3);
        assertEquals(3, series.getRepeatAmount());
    }

    @Test
    public void testEvSeriesEquals() {
        EventSeries series1 =
                new EventSeries(
                        10,
                        "Series Event",
                        "D1",
                        seriesStart,
                        seriesEnd,
                        EventLocation.PHYSICAL,
                        EventPrivacy.PUBLIC,
                        defaultDaysForSeries,
                        3);
        EventSeries series2 =
                new EventSeries(
                        11,
                        "Series Event",
                        "D2",
                        seriesStart,
                        seriesEnd,
                        EventLocation.ONLINE,
                        EventPrivacy.PRIVATE,
                        defaultDaysForSeries,
                        3);
        EventSeries series3 =
                new EventSeries(
                        10,
                        "Different",
                        "D1",
                        seriesStart,
                        seriesEnd,
                        EventLocation.PHYSICAL,
                        EventPrivacy.PUBLIC,
                        defaultDaysForSeries,
                        3);
        assertEquals(series1, series2);
        assertNotEquals(series1, series3);
    }

    @Test
    public void testEvSeriesHashCode() {
        EventSeries series1 =
                new EventSeries(
                        10,
                        "Series Event",
                        "D",
                        seriesStart,
                        seriesEnd,
                        EventLocation.PHYSICAL,
                        EventPrivacy.PUBLIC,
                        defaultDaysForSeries,
                        3);
        EventSeries series2 =
                new EventSeries(
                        11,
                        "Series Event",
                        "D",
                        seriesStart,
                        seriesEnd,
                        EventLocation.ONLINE,
                        EventPrivacy.PRIVATE,
                        defaultDaysForSeries,
                        3);
        EventSeries series3 =
                new EventSeries(
                        10,
                        "Different",
                        "D",
                        seriesStart,
                        seriesEnd,
                        EventLocation.PHYSICAL,
                        EventPrivacy.PUBLIC,
                        defaultDaysForSeries,
                        3);
        assertEquals(series1.hashCode(), series2.hashCode());
        assertNotEquals(series1.hashCode(), series3.hashCode());
    }

    @Test
    public void testEvDaysGetDayOfWeekChr() {
        assertEquals('M', EventDays.MONDAY.getDayOfWeekChar());
        assertEquals('T', EventDays.TUESDAY.getDayOfWeekChar());
    }

    @Test
    public void testEvDaysGetDayOfWeek() {
        assertEquals(DayOfWeek.MONDAY, EventDays.MONDAY.getDayOfWeek());
        assertEquals(DayOfWeek.TUESDAY, EventDays.TUESDAY.getDayOfWeek());
    }

    @Test
    public void testEvDaysFromChar() {
        assertEquals(EventDays.MONDAY, EventDays.fromChar('M'));
        assertEquals(EventDays.MONDAY, EventDays.fromChar('m'));
    }

    @Test
    public void testEvDaysFromCharInvalid() {
        assertThrows(IllegalArgumentException.class, () -> EventDays.fromChar('X'));
    }

    @Test
    public void testEvDaysStringValid() {
        List<EventDays> expected =
                Arrays.asList(EventDays.MONDAY, EventDays.WEDNESDAY, EventDays.FRIDAY);
        assertEquals(expected, EventDays.fromString("MWF"));
    }

    @Test
    public void testEvDaysStringNull() {
        assertThrows(IllegalArgumentException.class, () -> EventDays.fromString(null));
    }

    @Test
    public void testEvDaysStringEmpty() {
        assertThrows(IllegalArgumentException.class, () -> EventDays.fromString(""));
    }

    @Test
    public void testEvDaysStringInvalidChar() {
        assertThrows(IllegalArgumentException.class, () -> EventDays.fromString("MXF"));
    }

    @Test
    public void testAddEvSuccess() {
        calendar.addEvent(
                "Meeting",
                "Project meeting",
                calendarEventStart,
                calendarEventEnd,
                EventLocation.PHYSICAL,
                EventPrivacy.PRIVATE);
        assertEquals(1, calendar.getAllEvents().size());
    }

    @Test
    public void testAddEvDuplicate() {
        calendar.addEvent(
                "Meeting",
                "Project meeting",
                calendarEventStart,
                calendarEventEnd,
                EventLocation.PHYSICAL,
                EventPrivacy.PRIVATE);
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        calendar.addEvent(
                                "Meeting",
                                "Project meeting",
                                calendarEventStart,
                                calendarEventEnd,
                                EventLocation.PHYSICAL,
                                EventPrivacy.PRIVATE));
    }

    @Test
    public void testAddEvNullSubject() {
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        calendar.addEvent(
                                null,
                                "Description",
                                calendarEventStart,
                                calendarEventEnd,
                                EventLocation.PHYSICAL,
                                EventPrivacy.PUBLIC));
    }

    @Test
    public void testAddEvEmptySubject() {
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        calendar.addEvent(
                                "",
                                "Description",
                                calendarEventStart,
                                calendarEventEnd,
                                EventLocation.PHYSICAL,
                                EventPrivacy.PUBLIC));
    }

    @Test
    public void testAddEvNullStart() {
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        calendar.addEvent(
                                "Subject",
                                "Desc",
                                null,
                                calendarEventEnd,
                                EventLocation.PHYSICAL,
                                EventPrivacy.PUBLIC));
    }

    @Test
    public void testAddEvBadDateRange() {
        ZonedDateTime invalidStart = calendarEventEnd.plusHours(1);
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        calendar.addEvent(
                                "Invalid Event",
                                "",
                                invalidStart,
                                calendarEventEnd,
                                EventLocation.PHYSICAL,
                                EventPrivacy.PUBLIC));
    }

    @Test
    public void testAddEvSeriesSuccess() {
        List<EventDays> days = Arrays.asList(EventDays.TUESDAY, EventDays.THURSDAY);
        calendar.addEventSeries(
                "Weekly Sync",
                "Team sync",
                calendarEventStart,
                calendarEventEnd,
                EventLocation.ONLINE,
                EventPrivacy.PRIVATE,
                days,
                2);
        assertEquals(2, calendar.getAllEvents().size());
    }

    @Test
    public void testAddEvSeriesNullDaysRepeat() {
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        calendar.addEventSeries(
                                "Series",
                                "Desc",
                                calendarEventStart,
                                calendarEventEnd,
                                EventLocation.PHYSICAL,
                                EventPrivacy.PUBLIC,
                                null,
                                1));
    }

    @Test
    public void testAddEvSeriesEmptyDaysRepeat() {
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        calendar.addEventSeries(
                                "Series",
                                "Desc",
                                calendarEventStart,
                                calendarEventEnd,
                                EventLocation.PHYSICAL,
                                EventPrivacy.PUBLIC,
                                new ArrayList<>(),
                                1));
    }

    @Test
    public void testAddEvSeriesRepeatZero() {
        List<EventDays> days = Arrays.asList(EventDays.TUESDAY);
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        calendar.addEventSeries(
                                "Series",
                                "Desc",
                                calendarEventStart,
                                calendarEventEnd,
                                EventLocation.PHYSICAL,
                                EventPrivacy.PUBLIC,
                                days,
                                0));
    }

    @Test
    public void testAddEvSeriesRepeatNegative() {
        List<EventDays> days = Arrays.asList(EventDays.TUESDAY);
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        calendar.addEventSeries(
                                "Series",
                                "Desc",
                                calendarEventStart,
                                calendarEventEnd,
                                EventLocation.PHYSICAL,
                                EventPrivacy.PUBLIC,
                                days,
                                -1));
    }

    @Test
    public void testAddEvSeriesSpansMultDays() {
        List<EventDays> days = Arrays.asList(EventDays.TUESDAY);
        ZonedDateTime endMultiDay = calendarEventStart.plusDays(1);
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        calendar.addEventSeries(
                                "Series",
                                "Desc",
                                calendarEventStart,
                                endMultiDay,
                                EventLocation.PHYSICAL,
                                EventPrivacy.PUBLIC,
                                days,
                                1));
    }

    @Test
    public void testEditEvNotFound() {
        Map<EventProperties, Object> updates = new EnumMap<>(EventProperties.class);
        updates.put(EventProperties.SUBJECT, "New Subject");
        assertThrows(IllegalArgumentException.class, () -> calendar.editEvent(999, updates));
    }

    @Test
    public void testEditEvSeriesEmptyChange() {
        calendar.addEvent(
                "E", "D", calendarEventStart, calendarEventEnd, null, EventPrivacy.PUBLIC);
        int eventId = calendar.getAllEvents().iterator().next().getId();
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        calendar.editEventSeries(
                                eventId,
                                new EnumMap<>(EventProperties.class),
                                EventSeriesEdit.SOLO_EVENT));
    }

    @Test
    public void testEditEvSeriesNullCheck() {
        calendar.addEvent(
                "E", "D", calendarEventStart, calendarEventEnd, null, EventPrivacy.PUBLIC);
        int eventId = calendar.getAllEvents().iterator().next().getId();
        Map<EventProperties, Object> changes = new EnumMap<>(EventProperties.class);
        changes.put(EventProperties.SUBJECT, "New");
        assertThrows(
                IllegalArgumentException.class,
                () -> calendar.editEventSeries(eventId, changes, null));
    }

    @Test
    public void testEditEvSeriesEvDoesntExist() {
        Map<EventProperties, Object> changes = new EnumMap<>(EventProperties.class);
        changes.put(EventProperties.SUBJECT, "New");
        assertThrows(
                IllegalArgumentException.class,
                () -> calendar.editEventSeries(999, changes, EventSeriesEdit.SOLO_EVENT));
    }

    @Test
    public void testPrintEvsDayNoEvs() {
        assertEquals("", calendar.printEventsOnDay(calendarEventStart));
    }

    @Test
    public void testPrintEvsDayWithEvs() {
        ZonedDateTime start1 = ZonedDateTime.of(LocalDateTime.of(2025, 7, 1, 9, 0), estZone);
        ZonedDateTime end1 = ZonedDateTime.of(LocalDateTime.of(2025, 7, 1, 10, 0), estZone);
        calendar.addEvent(
                "Event Alpha", "Desc A", start1, end1, EventLocation.PHYSICAL, EventPrivacy.PUBLIC);

        ZonedDateTime start2 = ZonedDateTime.of(LocalDateTime.of(2025, 7, 1, 11, 0), estZone);
        ZonedDateTime end2 = ZonedDateTime.of(LocalDateTime.of(2025, 7, 1, 12, 0), estZone);
        calendar.addEvent(
                "Event Beta", "Desc B", start2, end2, EventLocation.ONLINE, EventPrivacy.PRIVATE);

        String expected =
                "-Event Alpha, "
                        + start1
                        + " to "
                        + end1
                        + ", PHYSICAL\n"
                        + "-Event Beta, "
                        + start2
                        + " to "
                        + end2
                        + ", ONLINE\n";
        ZonedDateTime queryTime = ZonedDateTime.of(LocalDateTime.of(2025, 7, 1, 8, 0), estZone);
        assertEquals(expected, calendar.printEventsOnDay(queryTime));
    }

    @Test
    public void testPrintEvsDayWithMultDayEv() {
        ZonedDateTime multiStart = ZonedDateTime.of(LocalDateTime.of(2025, 7, 1, 22, 0), estZone);
        ZonedDateTime multiEnd = ZonedDateTime.of(LocalDateTime.of(2025, 7, 2, 8, 0), estZone);
        calendar.addEvent("Multi-day", "Spans", multiStart, multiEnd, null, EventPrivacy.PUBLIC);
        String expected = "-Multi-day, " + multiStart + " to " + multiEnd + "\n";
        assertEquals(expected, calendar.printEventsOnDay(multiStart));
        assertEquals(expected, calendar.printEventsOnDay(multiEnd.minusHours(1)));
        assertEquals("", calendar.printEventsOnDay(multiStart.plusDays(2)));
    }

    @Test
    public void testPrintEvInRangeNoEvs() {
        assertEquals(
                "", calendar.printEventsInRange(calendarEventStart, calendarEventEnd.plusDays(1)));
    }

    @Test
    public void testPrintEvsInRangeWithEvs() {
        calendar.addEvent(
                "Event One",
                "D1",
                calendarEventStart,
                calendarEventEnd,
                EventLocation.PHYSICAL,
                EventPrivacy.PUBLIC);
        ZonedDateTime start2 = ZonedDateTime.of(LocalDateTime.of(2025, 7, 1, 12, 0), estZone);
        ZonedDateTime end2 = ZonedDateTime.of(LocalDateTime.of(2025, 7, 1, 13, 0), estZone);
        calendar.addEvent(
                "Event Two", "D2", start2, end2, EventLocation.ONLINE, EventPrivacy.PRIVATE);
        ZonedDateTime start3 = ZonedDateTime.of(LocalDateTime.of(2025, 7, 1, 8, 0), estZone);
        ZonedDateTime end3 = ZonedDateTime.of(LocalDateTime.of(2025, 7, 1, 9, 0), estZone);
        calendar.addEvent("Event Three", "D3", start3, end3, null, EventPrivacy.PUBLIC);

        ZonedDateTime queryStart = ZonedDateTime.of(LocalDateTime.of(2025, 7, 1, 9, 30), estZone);
        ZonedDateTime queryEnd = ZonedDateTime.of(LocalDateTime.of(2025, 7, 1, 12, 30), estZone);

        String expected =
                "-Event One, "
                        + calendarEventStart
                        + " to "
                        + calendarEventEnd
                        + ", PHYSICAL\n"
                        + "-Event Two, "
                        + start2
                        + " to "
                        + end2
                        + ", ONLINE\n";
        assertEquals(expected, calendar.printEventsInRange(queryStart, queryEnd));
    }

    @Test
    public void testBusyOrNotAvail() {
        calendar.addEvent(
                "Meeting",
                "Desc",
                calendarEventStart,
                calendarEventEnd,
                EventLocation.PHYSICAL,
                EventPrivacy.PUBLIC);
        assertEquals("available", calendar.busyOrNot(calendarEventStart.minusHours(1)));
        assertEquals("available", calendar.busyOrNot(calendarEventEnd));
    }

    @Test
    public void testBusyOrNot() {
        calendar.addEvent(
                "Meeting",
                "Desc",
                calendarEventStart,
                calendarEventEnd,
                EventLocation.PHYSICAL,
                EventPrivacy.PUBLIC);
        assertEquals("busy", calendar.busyOrNot(calendarEventStart));
        assertEquals("busy", calendar.busyOrNot(calendarEventStart.plusMinutes(30)));
    }

    @Test
    public void testBusyOrNotNoEvs() {
        assertEquals("available", calendar.busyOrNot(calendarEventStart));
    }

    @Test
    public void testGetAllEventsEmpty() {
        assertTrue(calendar.getAllEvents().isEmpty());
    }

    @Test
    public void testGetAllEvsReturnCopy() {
        calendar.addEvent(
                "Event 1",
                "Desc",
                calendarEventStart,
                calendarEventEnd,
                EventLocation.PHYSICAL,
                EventPrivacy.PUBLIC);
        Set<Event> events1 = calendar.getAllEvents();
        assertEquals(1, events1.size());
        events1.clear();
        assertEquals(1, calendar.getAllEvents().size());
    }
}
