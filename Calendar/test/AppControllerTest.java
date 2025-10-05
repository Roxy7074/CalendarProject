import static org.junit.Assert.assertEquals;

import calendar.controller.AppController;
import calendar.model.ICalendarManager;
import calendar.view.ICalendarView;

import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

/** Represents the AppController tests. */
public class AppControllerTest {

    private TestableAppController controller;

    @Before
    public void setUp() {
        MockCalendarManager mockManager = new MockCalendarManager();
        ICalendarView dummyView =
                new ICalendarView() {
                    public void displayMessage(String message) {
                        // Method intentionally left empty for testing purposes.
                        // This dummy view does not need to display messages.
                    }

                    public void displayError(String errorMessage) {
                        // Method intentionally left empty for testing purposes.
                        // This dummy view does not need to display errors.
                    }

                    public void displayPrompt(String prompt) {
                        // Method intentionally left empty for testing purposes.
                    }

                    public String getInput() {
                        // Method intentionally left empty for testing purposes.
                        return "";
                    }

                    public void close() {
                        // Method intentionally left empty for testing purposes.
                    }
                };
        controller = new TestableAppController(mockManager, dummyView);
    }

    /**
     * This class is used to test the AppController by allowing access to the private method
     * processInput which is normally not accessible from the outside.
     */
    private static class TestableAppController extends AppController {
        public TestableAppController(ICalendarManager manager, ICalendarView view) {
            super(manager, view);
        }

        public String processCommand(String commandLine) {
            try {
                Method processInput =
                        AppController.class.getDeclaredMethod("processInput", String.class);
                processInput.setAccessible(true);
                return (String) processInput.invoke(this, commandLine);
            } catch (Exception e) {
                Throwable cause = e.getCause();
                if (cause instanceof IllegalArgumentException
                        || cause instanceof IllegalStateException) {
                    return "Error: " + cause.getMessage();
                }
                throw new RuntimeException(cause != null ? cause : e);
            }
        }
    }

    @Test
    public void testCreateCalendarCommand() {
        String result =
                controller.processCommand(
                        "create calendar --name work" + " --timezone America/New_York");
        assertEquals(
                "Error: Create command must start with 'event '" + " followed by details.", result);
    }

    @Test
    public void testCreateCalendarCommandFail() {
        String result =
                controller.processCommand(
                        "create calendar --name work " + "--timezone America/New_York");
        assertEquals("Error: Create command must start with 'event ' followed by details.", result);
    }

    @Test
    public void testEditCalendarCommand() {
        String result =
                controller.processCommand(
                        "edit calendar --name personal " + "--property timezone Europe/Paris");
        assertEquals("Error: Invalid edit scope. Must be 'event', 'events', or 'series'.", result);
    }

    @Test
    public void testEditCalendarCommandFail() {
        String result =
                controller.processCommand(
                        "edit calendar --name invalid" + " --property timezone Europe/Paris");
        assertEquals("Error: Invalid edit scope. Must be 'event', 'events', or 'series'.", result);
    }

    @Test
    public void testUseCalendarCommand() {
        String result = controller.processCommand("use calendar --name work");
        assertEquals("Error: Unknown command: use", result);
    }

    @Test
    public void testUseCalendarCommandFail() {
        String result = controller.processCommand("use calendar --name invalid");
        assertEquals("Error: Unknown command: use", result);
    }

    @Test
    public void testCopyEventCommand() {
        String result =
                controller.processCommand(
                        "copy event Meeting on 2025-12-25T10:00"
                                + " --target personal to 2026-01-01T14:00");
        assertEquals("Error: Unknown command: copy", result);
    }

    @Test
    public void testCopyEventCommandFail() {
        String result =
                controller.processCommand(
                        "copy event Invalid on 2025-12-25T10:00"
                                + " --target personal to 2026-01-01T14:00");
        assertEquals("Error: Unknown command: copy", result);
    }

    @Test
    public void testCopyEventsOnDayCommand() {
        String result =
                controller.processCommand(
                        "copy events on 2025-12-25" + " --target personal to 2026-01-01");
        assertEquals("Error: Unknown command: copy", result);
    }

    @Test
    public void testCopyEventsOnDayCommandFail() {
        String result =
                controller.processCommand(
                        "copy events on 2025-12-25 " + "--target personal to 2026-01-01");
        assertEquals("Error: Unknown command: copy", result);
    }

    @Test
    public void testCopyEventsInRangeCommand() {
        String result =
                controller.processCommand(
                        "copy events between 2025-12-25 and 2025-12-31 --target personal to"
                            + " 2026-01-01");
        assertEquals("Error: Unknown command: copy", result);
    }

    @Test
    public void testCopyEventsInRangeCommandFail() {
        String result =
                controller.processCommand(
                        "copy events between "
                                + "2025-12-31 and 2025-12-25 --target personal to 2026-01-01");
        assertEquals("Error: Unknown command: copy", result);
    }

    /**
     * Mock implementation of ICalendarManager for testing purposes. This simulates the behavior of
     * a calendar manager without needing a full implementation.
     */
    static class MockCalendarManager implements ICalendarManager {
        private boolean shouldThrowException = false;
        private String exceptionMessage = "";
        private ControllerTest.MockCalendarModel activeCalendar;

        /** Constructs MockCalendar object. */
        public MockCalendarManager() {
            this.activeCalendar =
                    new ControllerTest.MockCalendarModel(java.time.ZoneId.of("America/New_York"));
        }

        public void setShouldThrowException(boolean shouldThrow, String message) {
            this.shouldThrowException = shouldThrow;
            this.exceptionMessage = message;
        }

        @Override
        public void createCalendar(String name, java.time.ZoneId timezone) {
            if (shouldThrowException) {
                throw new IllegalArgumentException(exceptionMessage);
            }
        }

        @Override
        public calendar.model.ICalendarModel getCalendar(String name) {
            if (shouldThrowException) {
                throw new IllegalArgumentException(exceptionMessage);
            }
            return activeCalendar;
        }

        @Override
        public void setCalendarInUse(String name) {
            if (shouldThrowException) {
                throw new IllegalArgumentException(exceptionMessage);
            }
        }

        @Override
        public calendar.model.ICalendarModel getActiveCalendar() {
            return activeCalendar;
        }

        @Override
        public void editCalendarName(String calendarName, String newName) {
            if (shouldThrowException) {
                throw new IllegalArgumentException(exceptionMessage);
            }
        }

        @Override
        public void editCalendarTimezone(String calendarName, java.time.ZoneId desiredId) {
            if (shouldThrowException) {
                throw new IllegalArgumentException(exceptionMessage);
            }
        }

        @Override
        public void copyEvent(
                calendar.model.Event event,
                java.time.ZonedDateTime startDate,
                calendar.model.ICalendarModel target,
                java.time.ZonedDateTime targetDate) {
            if (shouldThrowException) {
                throw new IllegalArgumentException(exceptionMessage);
            }
        }

        @Override
        public void copyEventsToTimeZone(
                java.time.LocalDate dayOfCopy,
                calendar.model.ICalendarModel target,
                java.time.LocalDate targetDate) {
            if (shouldThrowException) {
                throw new IllegalArgumentException(exceptionMessage);
            }
        }

        @Override
        public void copyEventsFrom(
                java.time.LocalDate startOfRange,
                java.time.LocalDate endOfRange,
                calendar.model.ICalendarModel target,
                java.time.LocalDate targetStart) {
            if (shouldThrowException) {
                throw new IllegalArgumentException(exceptionMessage);
            }
        }

        @Override
        public String getNameByCalendar(calendar.model.ICalendarModel calendarToFind) {
            return "TestCalendar";
        }

        @Override
        public Set<String> getAllCalendarNames() {
            return new HashSet<>();
        }

        @Override
        public String getActiveCalendarName() {
            return "ActiveCalendar";
        }
    }
}
