import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import calendar.controller.CalendarController;
import calendar.controller.EventProperties;
import calendar.controller.EventSeriesEdit;
import calendar.model.Event;
import calendar.model.EventDays;
import calendar.model.EventLocation;
import calendar.model.EventPrivacy;
import calendar.model.EventSeries;
import calendar.model.ICalendarModel;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Class that represents tests and mock examples of a controller. */
public class ControllerTest {

    private MockCalendarModel mockModel;
    private CalendarController controller;

    @Before
    public void setUp() {
        mockModel = new MockCalendarModel(ZoneId.systemDefault());
        controller = new CalendarController(mockModel);
    }

    void testCommand(String command, String expectedResult) {
        String actualResult = controller.handleCommand(command);
        assertEquals(expectedResult, actualResult);
    }

    void testModelInteraction(String command, String expectedLogEntry) {
        controller.handleCommand(command);
        String log = mockModel.getLog();
        assertTrue(
                "Expected log to contain: " + expectedLogEntry + "\nActual log: " + log,
                log.contains(expectedLogEntry));
    }

    @Test
    public void testCreateSingleEvent() {
        testCommand(
                "create event \"Test Event\" on 2025-12-25", "All-day event created: Test Event");
        assertEquals(1, mockModel.getAddEventCallCount());
        assertEquals("Test Event", mockModel.getLastSubject());
    }

    @Test
    public void testCreateEventSeries() {
        List<EventDays> expectedDays = Arrays.asList(EventDays.MONDAY, EventDays.WEDNESDAY);
        String command =
                "create event Meeting from 2025-12-25T10:00 to 2025-12-25T11:00"
                        + " repeats MW for 5 times";

        testCommand(command, "Event series created: Meeting for 5 times");

        assertEquals(1, mockModel.getAddEventSeriesCallCount());
        assertEquals("Meeting", mockModel.getLastSubject());
        assertEquals(expectedDays, mockModel.getLastDaysRepeatedOn());
    }

    @Test
    public void testUnknownCommand() {
        try {
            controller.handleCommand("unknown command");
            fail("Expected an exception for an unknown command.");
        } catch (IllegalArgumentException e) {
            assertEquals("Unknown command: unknown", e.getMessage());
        }
    }

    @Test
    public void testCreateEventModelInteraction() {
        controller.handleCommand("create event Test on 2025-12-25");
        String log = mockModel.getLog();
        String expectedLogEntry = "addEvent called: subject=Test";
        assertTrue(
                "Expected log to contain: " + expectedLogEntry + "\nActual log: " + log,
                log.contains(expectedLogEntry));
    }

    @Test
    public void testCreateInvalidCommand() {
        String invalidCommand = "create event \"Test Event\"";
        String expectedErrorMessage = "Missing 'from...to..' or 'on...' part.";

        try {
            controller.handleCommand(invalidCommand);
            fail("Expected an IllegalArgumentException to be thrown for the invalid command.");
        } catch (IllegalArgumentException e) {
            assertEquals(
                    "The error message did not match the expected output.",
                    expectedErrorMessage,
                    e.getMessage());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateEventModelFailure() {
        mockModel.setShouldThrowException(true, "Event already exists");
        controller.handleCommand("create event \"Test Event\" on 2025-12-25");
    }

    @Test
    public void testEditEventSeries() {
        String originalSubject = "Meeting";
        ZonedDateTime originalStartTime =
                ZonedDateTime.of(
                        LocalDateTime.parse("2025-12-25T10:00"), ZoneId.of("America/New_York"));

        int eventId = 123;

        mockModel.setFindEventIdResult(eventId);

        String command =
                "edit series subject \"Meeting\" from 2025-12-25T10:00 with \"New Subject\"";
        String result = controller.handleCommand(command);

        assertEquals("Event series edited successfully.", result);

        assertEquals(originalSubject, mockModel.getFindEventIdLastSubject());
        assertEquals(originalStartTime, mockModel.getFindEventIdLastStartTime());
    }

    @Test
    public void testPrintEventsOnDayWithEvents() {
        String expectedEvents = "- Test Event, 2025-12-25T10:00 to 2025-12-25T11:00\n";
        mockModel.setPrintEventsOnDayResult(expectedEvents);
        String actualResult = controller.handleCommand("print events on 2025-12-25");
        assertEquals(expectedEvents, actualResult);
        assertEquals(1, mockModel.getPrintEventsOnDayCallCount());
    }

    @Test
    public void testPrintEventsOnDayEmpty() {
        mockModel.setPrintEventsOnDayResult("");
        String actualResult = controller.handleCommand("print events on 2025-12-25");
        assertEquals("No events scheduled on 2025-12-25.", actualResult);
        assertEquals(1, mockModel.getPrintEventsOnDayCallCount());
    }

    @Test
    public void testPrintEventsInRange() {
        String expectedEvents = "- Test Event, 2025-12-25T10:00 to 2025-12-25T11:00\n";
        mockModel.setPrintEventsInRangeResult(expectedEvents);
        String actualResult =
                controller.handleCommand(
                        "print events from " + "2025-12-25T10:00 to 2025-12-25T15:00");
        assertEquals(expectedEvents, actualResult);
        assertEquals(1, mockModel.getPrintEventsInRangeCallCount());
    }

    @Test
    public void testPrintModelInteraction() {
        controller.handleCommand("print events on 2025-12-25");
        String log = mockModel.getLog();
        String expectedLogEntry = "printEventsOnDay called: date=2025-12-25";
        assertTrue(
                "Expected log to contain: " + expectedLogEntry + "\nActual log: " + log,
                log.contains(expectedLogEntry));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPrintInvalidCommand() {
        controller.handleCommand("print events");
    }

    @Test
    public void testShowStatusBusy() {
        mockModel.setBusyOrNotResult("busy");
        String actualResult = controller.handleCommand("show status on 2025-12-25T10:00");
        assertEquals("User is busy on 2025-12-25T10:00.", actualResult);
        assertEquals(1, mockModel.getBusyOrNotCallCount());
    }

    @Test
    public void testShowStatusAvailable() {
        mockModel.setBusyOrNotResult("available");
        String actualResult = controller.handleCommand("show status on 2025-12-25T10:00");
        assertEquals("User is available on 2025-12-25T10:00.", actualResult);
        assertEquals(1, mockModel.getBusyOrNotCallCount());
    }

    @Test
    public void testShowStatusModelInteraction() {
        controller.handleCommand("show status on 2025-12-25T10:00");
        String log = mockModel.getLog();
        String expectedLogEntry = "busyOrNot called: date=2025-12-25T10:00";
        assertTrue(
                "Expected log to contain: " + expectedLogEntry + "\nActual log: " + log,
                log.contains(expectedLogEntry));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testShowInvalidCommand() {
        controller.handleCommand("show status");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEmptyCommand() {
        controller.handleCommand("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNullCommand() {
        controller.handleCommand(null);
    }

    @Test
    public void testEditSingleEvent() {
        String originalSubject = "OldSubject";
        ZonedDateTime originalStartTime =
                ZonedDateTime.of(LocalDateTime.parse("2025-12-25T10:00"), ZoneId.systemDefault());
        int eventIdToEdit = 123;
        mockModel.setFindEventIdResult(eventIdToEdit);

        String command =
                "edit event subject \"OldSubject\" from 2025-12-25T10:00 with \"NewSubject\"";
        String result = controller.handleCommand(command);

        assertEquals("Event edited successfully.", result);

        assertEquals(originalSubject, mockModel.getFindEventIdLastSubject());
        assertEquals(originalStartTime, mockModel.getFindEventIdLastStartTime());

        assertEquals(1, mockModel.getEditEventCallCount());
        assertEquals(eventIdToEdit, mockModel.getEditEventLastId());

        Map<EventProperties, Object> updates = mockModel.getEditEventLastUpdates();
        assertEquals("NewSubject", updates.get(EventProperties.SUBJECT));
    }

    @Test
    public void testEditCommandFail() {
        mockModel.setFindEventIdResult(123);

        String modelErrorMessage =
                "Error: Cannot edit property " + "'DESCRIPTION' because it does not exist.";

        mockModel.setShouldThrowException(true, modelErrorMessage);

        String command =
                "edit event description \"OldSubject\" from 2025-12-25T10:00 with \"NewDesc\"";

        try {
            controller.handleCommand(command);
            fail("Expected the controller to throw the exception passed up from the model.");
        } catch (IllegalArgumentException e) {
            assertEquals(modelErrorMessage, e.getMessage());
        }
    }

    /** Class that represents a mock calendar for testing purposes. */
    public static class MockCalendarModel implements ICalendarModel {

        private final StringBuilder log;
        private final ZoneId timeZone;
        private boolean shouldThrowException;
        private String exceptionMessage;

        private int addEventCallCount;
        private int addEventSeriesCallCount;
        private int editEventCallCount;
        private int printEventsOnDayCallCount;
        private int printEventsInRangeCallCount;
        private int busyOrNotCallCount;
        private int lastRepeatAmount;
        private String lastSubject;
        private ZonedDateTime lastStartTime;
        private ZonedDateTime lastEndTime;
        private List<EventDays> lastDaysRepeatedOn;
        private int findEventIdResult;
        private String findEventIdLastSubject;
        private ZonedDateTime findEventIdLastStartTime;
        private int editEventLastId;
        private Map<EventProperties, Object> editEventLastUpdates;

        private String printEventsOnDayResult;
        private String printEventsInRangeResult;
        private String busyOrNotResult;

        /**
         * Constructs MockCalendarObject to its timezone.
         *
         * @param timeZone the desired timezone
         */
        public MockCalendarModel(ZoneId timeZone) {
            this.log = new StringBuilder();
            this.timeZone = timeZone;
            this.shouldThrowException = false;
            this.exceptionMessage = "Test exception";
            this.printEventsOnDayResult = "";
            this.printEventsInRangeResult = "";
            this.busyOrNotResult = "available";
            this.findEventIdResult = -1;
        }

        public String getLog() {
            return log.toString();
        }

        public int getAddEventCallCount() {
            return addEventCallCount;
        }

        public int getAddEventSeriesCallCount() {
            return addEventSeriesCallCount;
        }

        public int getEditEventCallCount() {
            return editEventCallCount;
        }

        public int getPrintEventsOnDayCallCount() {
            return printEventsOnDayCallCount;
        }

        public int getPrintEventsInRangeCallCount() {
            return printEventsInRangeCallCount;
        }

        public int getBusyOrNotCallCount() {
            return busyOrNotCallCount;
        }

        public int getLastRepeatAmount() {
            return lastRepeatAmount;
        }

        public String getLastSubject() {
            return lastSubject;
        }

        public ZonedDateTime getLastStartTime() {
            return lastStartTime;
        }

        public ZonedDateTime getLastEndTime() {
            return lastEndTime;
        }

        public List<EventDays> getLastDaysRepeatedOn() {
            return lastDaysRepeatedOn;
        }

        public String getFindEventIdLastSubject() {
            return findEventIdLastSubject;
        }

        public ZonedDateTime getFindEventIdLastStartTime() {
            return findEventIdLastStartTime;
        }

        public int getEditEventLastId() {
            return editEventLastId;
        }

        public Map<EventProperties, Object> getEditEventLastUpdates() {
            return editEventLastUpdates;
        }

        public void setShouldThrowException(boolean shouldThrow, String message) {
            this.shouldThrowException = shouldThrow;
            this.exceptionMessage = message;
        }

        public void setFindEventIdResult(int id) {
            this.findEventIdResult = id;
        }

        public void setPrintEventsOnDayResult(String result) {
            this.printEventsOnDayResult = result;
        }

        public void setPrintEventsInRangeResult(String result) {
            this.printEventsInRangeResult = result;
        }

        public void setBusyOrNotResult(String result) {
            this.busyOrNotResult = result;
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
            log.append(
                    String.format(
                            "addEvent called: subject=%s, start=%s\n", subject, startDateTime));
            if (shouldThrowException) {
                throw new IllegalArgumentException(exceptionMessage);
            }
            this.addEventCallCount++;
            this.lastSubject = subject;
            this.lastStartTime = startDateTime;
            this.lastEndTime = endDateTime;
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
            log.append(
                    String.format(
                            "addEventSeries called: subject=%s, repeatAmount=%d\n",
                            subject, repeatAmount));
            if (shouldThrowException) {
                throw new IllegalArgumentException(exceptionMessage);
            }
            this.addEventSeriesCallCount++;
            this.lastSubject = subject;
            this.lastStartTime = startDateTime;
            this.lastEndTime = endDateTime;
            this.lastDaysRepeatedOn = daysRepeatedOn;
            this.lastRepeatAmount = repeatAmount;
        }

        @Override
        public void editEvent(int id, Map<EventProperties, Object> updates)
                throws IllegalArgumentException {
            log.append(String.format("editEvent called: id=%d, updates=%s\n", id, updates));
            if (shouldThrowException) {
                throw new IllegalArgumentException(exceptionMessage);
            }
            this.editEventCallCount++;
            this.editEventLastId = id;
            this.editEventLastUpdates = updates;
        }

        @Override
        public void editEventSeries(
                int eventId, Map<EventProperties, Object> changes, EventSeriesEdit scope) {
            log.append(
                    String.format(
                            "editEventSeries called: eventId=%d, scope=%s\n", eventId, scope));
            if (shouldThrowException) {
                throw new IllegalArgumentException(exceptionMessage);
            }
        }

        @Override
        public String printEventsOnDay(ZonedDateTime date) {
            log.append(String.format("printEventsOnDay called: date=%s\n", date.toLocalDate()));
            if (shouldThrowException) {
                throw new IllegalArgumentException(exceptionMessage);
            }
            this.printEventsOnDayCallCount++;
            return this.printEventsOnDayResult;
        }

        @Override
        public String printEventsInRange(ZonedDateTime start, ZonedDateTime end) {
            log.append(String.format("printEventsInRange called: start=%s, end=%s\n", start, end));
            if (shouldThrowException) {
                throw new IllegalArgumentException(exceptionMessage);
            }
            this.printEventsInRangeCallCount++;
            return this.printEventsInRangeResult;
        }

        @Override
        public String busyOrNot(ZonedDateTime date) {
            log.append(String.format("busyOrNot called: date=%s\n", date));
            if (shouldThrowException) {
                throw new IllegalArgumentException(exceptionMessage);
            }
            this.busyOrNotCallCount++;
            return this.busyOrNotResult;
        }

        @Override
        public Set<Event> getAllEvents() {
            log.append("getAllEvents called\n");
            return new HashSet<>();
        }

        @Override
        public int findEventId(String subject, ZonedDateTime startTime) {
            log.append(
                    String.format(
                            "findEventId called: subject=%s, start=%s\n", subject, startTime));
            this.findEventIdLastSubject = subject;
            this.findEventIdLastStartTime = startTime;
            return this.findEventIdResult;
        }

        @Override
        public void changeTimeZone(ZoneId givenId) {
            log.append("changeTimeZone called\n");
        }

        @Override
        public ZoneId getTimeZone() {
            return this.timeZone;
        }

        @Override
        public ArrayList<Event> getEventsInRange(LocalDate start, LocalDate end) {
            log.append("getEventsInRange called\n");
            return new ArrayList<>();
        }

        @Override
        public ArrayList<Event> getEventsInDay(LocalDate day) {
            log.append("getEventsInDay called\n");
            return new ArrayList<>();
        }

        @Override
        public Map<Integer, Integer> getEventToSeriesMap() {
            log.append("getEventToSeriesMap called\n");
            return new HashMap<>();
        }

        @Override
        public Map<Integer, EventSeries> getIdAttachedTEventSeries() {
            log.append("getIdAttachedTEventSeries called\n");
            return new HashMap<>();
        }

        @Override
        public Event getEvent(int id) throws IllegalArgumentException {
            log.append(String.format("getEvent called: id=%d\n", id));
            if (shouldThrowException) {
                throw new IllegalArgumentException(exceptionMessage);
            }
            return null;
        }
    }
}
