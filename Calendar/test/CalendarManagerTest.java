import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;

import calendar.model.CalendarManager;
import calendar.model.Event;
import calendar.model.EventDays;
import calendar.model.EventLocation;
import calendar.model.EventPrivacy;
import calendar.model.ICalendarManager;
import calendar.model.ICalendarModel;

import org.junit.Before;
import org.junit.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/** Tests for CalendarManager. */
public class CalendarManagerTest {
    private ZoneId zoneNY;
    private ZoneId zoneLA;
    private ICalendarManager manager;

    @Before
    public void setUp() {
        manager = new CalendarManager();
        zoneNY = ZoneId.of("America/New_York");
        zoneLA = ZoneId.of("America/Los_Angeles");

        manager.createCalendar("Source", zoneNY);
        manager.createCalendar("Target", zoneLA);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEditNonexistentCalendar() {
        manager.editCalendarName("hi", "hello");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEditCalendarNameThrowDuplicateName() {
        manager.editCalendarName("source", "target");
    }

    @Test
    public void testCreateCalendar() {
        manager.createCalendar("Work", ZoneId.of("America/New_York"));
        assertNotNull(manager.getCalendar("Work"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateCalendarDuplicateThrows() {
        manager.createCalendar("Work", ZoneId.of("America/New_York"));
        manager.createCalendar("Work", ZoneId.of("America/New_York"));
    }

    @Test
    public void testEditCalendarNameCheck() {
        manager.setCalendarInUse("Source");
        manager.editCalendarName("Source", "New");
        assertEquals("New", manager.getActiveCalendarName());
    }

    @Test
    public void testSetCalendarInUseAndGetActive() {
        manager.createCalendar("Personal", ZoneId.of("UTC"));
        manager.setCalendarInUse("Personal");
        ICalendarModel active = manager.getActiveCalendar();
        assertEquals("UTC", active.getTimeZone().toString());
    }

    @Test(expected = IllegalStateException.class)
    public void testGetActiveCalendarThrowsIfNoneSet() {
        ICalendarManager noCalendar = new CalendarManager();
        noCalendar.getActiveCalendar();
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetCalendarInUseThrowsIfMissing() {
        manager.setCalendarInUse("Missing");
    }

    @Test
    public void testEditCalendarName() {
        manager.createCalendar("OldName", ZoneId.of("UTC"));
        manager.editCalendarName("OldName", "NewName");
        assertNotNull(manager.getCalendar("NewName"));
    }

    @Test
    public void testEditCalendarTimezone() {
        manager.createCalendar("Test", ZoneId.of("UTC"));
        manager.editCalendarTimezone("Test", ZoneId.of("America/Chicago"));
        assertEquals("America/Chicago", manager.getCalendar("Test").getTimeZone().toString());
    }

    @Test
    public void testCopyEvent() {
        manager.setCalendarInUse("Source");
        ICalendarModel source = manager.getActiveCalendar();
        ICalendarModel target = manager.getCalendar("Target");

        ZonedDateTime start = ZonedDateTime.of(2025, 6, 11, 10, 0, 0, 0, zoneNY);
        ZonedDateTime end = start.plusHours(1);

        source.addEvent(
                "Meeting", "Team Sync", start, end, EventLocation.PHYSICAL, EventPrivacy.PUBLIC);
        Event original = source.getEventsInDay(start.toLocalDate()).get(0);

        ZonedDateTime copyStart = ZonedDateTime.of(2025, 6, 12, 14, 0, 0, 0, zoneLA);

        manager.copyEvent(original, original.getStart(), target, copyStart);

        List<Event> copiedEvents = target.getEventsInDay(copyStart.toLocalDate());
        assertEquals(1, copiedEvents.size());

        Event copied = copiedEvents.get(0);
        assertEquals("Meeting", copied.getSubject());
        assertEquals(copyStart.toInstant(), copied.getStart().toInstant());
    }

    @Test
    public void testCopyEventsToTimeZone() {
        manager.setCalendarInUse("Source");
        ICalendarModel source = manager.getActiveCalendar();
        ICalendarModel target = manager.getCalendar("Target");

        ZonedDateTime start = ZonedDateTime.of(2025, 6, 11, 9, 0, 0, 0, zoneNY);
        ZonedDateTime end = start.plusHours(2);

        source.addEvent(
                "Call", "Client call", start, end, EventLocation.ONLINE, EventPrivacy.PRIVATE);

        manager.copyEventsToTimeZone(start.toLocalDate(), target, LocalDate.of(2025, 6, 12));

        List<Event> copied = target.getEventsInDay(LocalDate.of(2025, 6, 12));
        assertEquals(1, copied.size());
        assertEquals("Call", copied.get(0).getSubject());
    }

    @Test
    public void testCopyEventsFromWithSeries() {
        manager.setCalendarInUse("Source");
        ICalendarModel source = manager.getActiveCalendar();
        ICalendarModel target = manager.getCalendar("Target");

        ZonedDateTime start = ZonedDateTime.of(2025, 6, 2, 8, 0, 0, 0, zoneNY);
        ZonedDateTime end = start.plusHours(1);
        List<EventDays> daysRepeated = Collections.singletonList(EventDays.MONDAY);

        source.addEventSeries(
                "Lecture", "CS Lecture", start, end, null, EventPrivacy.PUBLIC, daysRepeated, 2);

        manager.copyEventsFrom(
                LocalDate.of(2025, 6, 2),
                LocalDate.of(2025, 6, 9),
                target,
                LocalDate.of(2025, 6, 10));

        assertEquals(2, target.getAllEvents().size());

        for (Event e : target.getAllEvents()) {
            assertEquals("Lecture", e.getSubject());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCopyEventThrowsWithNoActiveCalendar() {
        ICalendarManager managerWithNoActive = new CalendarManager();
        managerWithNoActive.createCalendar("A", zoneNY);
        managerWithNoActive.createCalendar("B", zoneLA);
        Event event =
                new Event(
                        0,
                        "s",
                        "d",
                        ZonedDateTime.now(),
                        ZonedDateTime.now().plusHours(1),
                        null,
                        null);
        managerWithNoActive.copyEvent(
                event, event.getStart(), managerWithNoActive.getCalendar("B"), ZonedDateTime.now());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCopyEventsToTimeZoneToSameCalendar() {
        manager.setCalendarInUse("Source");
        ICalendarModel sourceAndTarget = manager.getCalendar("Source");
        manager.copyEventsToTimeZone(LocalDate.now(), sourceAndTarget, LocalDate.now().plusDays(1));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateCalendarWithNullName() {
        manager.createCalendar(null, zoneNY);
    }

    @Test
    public void testEditCalendarNameToSameName() {
        manager.setCalendarInUse("Source");
        manager.editCalendarName("Source", "Source");
        assertEquals("Source", manager.getActiveCalendarName());
        assertNotNull(manager.getCalendar("Source"));
    }

    @Test
    public void testEditTimeZoneWithExistingEvents() {
        manager.setCalendarInUse("Source");
        ICalendarModel source = manager.getActiveCalendar();
        ZonedDateTime start = ZonedDateTime.of(2025, 10, 26, 2, 0, 0, 0, zoneNY);
        source.addEvent("Pre-change", "details", start, start.plusHours(1), null, null);

        Event event = source.getEventsInDay(start.toLocalDate()).get(0);
        java.time.Instant originalInstant = event.getStart().toInstant();

        ZoneId zoneChicago = ZoneId.of("America/Chicago");
        manager.editCalendarTimezone("Source", zoneChicago);

        ICalendarModel updatedSource = manager.getCalendar("Source");
        Event updatedEvent = updatedSource.getAllEvents().iterator().next();

        assertEquals(zoneChicago, updatedSource.getTimeZone());
        assertEquals(originalInstant, updatedEvent.getStart().toInstant());
        assertNotEquals(start.toLocalTime(), updatedEvent.getStart().toLocalTime());
        assertEquals(1, updatedEvent.getStart().getHour());
    }

    @Test(expected = NullPointerException.class)
    public void testCopyEventsFromDayWithNoEvents() {
        manager.setCalendarInUse("Source");
        ICalendarModel target = manager.getCalendar("Target");
        LocalDate dayWithNoEvents = LocalDate.of(2025, 1, 1);
        LocalDate targetDay = LocalDate.of(2025, 1, 2);

        manager.copyEventsToTimeZone(dayWithNoEvents, target, targetDay);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCopyEventsFromInvalidDateRange() {
        manager.setCalendarInUse("Source");
        ICalendarModel source = manager.getActiveCalendar();
        ICalendarModel target = manager.getCalendar("Target");

        ZonedDateTime start = ZonedDateTime.of(2025, 8, 1, 9, 0, 0, 0, zoneNY);
        source.addEvent("Event", "...", start, start.plusHours(1), null, null);

        LocalDate rangeStart = LocalDate.of(2025, 8, 5);
        LocalDate rangeEnd = LocalDate.of(2025, 8, 1);
        manager.copyEventsFrom(rangeStart, rangeEnd, target, LocalDate.of(2025, 9, 1));
    }

    @Test
    public void testCopyFromRangeIncludingPartialSeries() {
        manager.setCalendarInUse("Source");
        ICalendarModel source = manager.getActiveCalendar();
        ICalendarModel target = manager.getCalendar("Target");

        ZonedDateTime seriesStart = ZonedDateTime.of(2025, 6, 4, 10, 0, 0, 0, zoneNY);
        List<EventDays> days = Collections.singletonList(EventDays.WEDNESDAY);
        source.addEventSeries(
                "Weekly Sync", "...", seriesStart, seriesStart.plusHours(1), null, null, days, 4);

        assertEquals(4, source.getAllEvents().size());

        LocalDate rangeStart = LocalDate.of(2025, 6, 11);
        LocalDate rangeEnd = LocalDate.of(2025, 6, 18);
        LocalDate targetStartDate = LocalDate.of(2025, 7, 1);

        manager.copyEventsFrom(rangeStart, rangeEnd, target, targetStartDate);

        assertEquals(
                "Should only copy two events from the series", 2, target.getAllEvents().size());

        Iterator<Event> iterator = target.getAllEvents().iterator();
        Event copied1 = iterator.next();
        Event copied2 = iterator.next();

        assertEquals("Weekly Sync", copied1.getSubject());
        assertEquals("Weekly Sync", copied2.getSubject());
        long daysBetween =
                Math.abs(Duration.between(copied1.getStart(), copied2.getStart()).toDays());
        assertEquals(7, daysBetween);
    }
}
