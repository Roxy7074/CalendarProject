import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import calendar.controller.EventProperties;
import calendar.controller.GUIController;
import calendar.model.Event;
import calendar.model.EventLocation;
import calendar.model.EventPrivacy;
import calendar.model.ICalendarManager;
import calendar.model.ICalendarModel;
import calendar.view.CalendarGUI;

import org.junit.Before;
import org.junit.Test;

import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.event.ListSelectionListener;

/**
 * tests for the GUIController, focusing on interactions with a mock manager and a mock view. The
 * mock view extends the real CalendarGUI to satisfy type requirements but overrides methods that
 * show UI dialogs to enable automated testing without user interaction.
 */
public class GUITest {

    private MockCalendarManager mockManager;
    private MockCalendarGUI mockView;
    private GUIController controller;
    private MockCalendarModel mockCalendarModel;

    @Before
    public void setUp() {
        mockCalendarModel = new MockCalendarModel(ZoneId.systemDefault());
        mockManager = new MockCalendarManager(mockCalendarModel);
        mockView = new MockCalendarGUI();
        controller = new GUIController(mockManager, mockView);
    }

    @Test
    public void testControllerAttachesListeners() {
        assertTrue(
                "Show Schedule listener should be attached",
                mockView.isShowScheduleListenerAttached());
        assertTrue(
                "Create Event listener should be attached",
                mockView.isCreateEventListenerAttached());
        assertTrue(
                "Create Calendar listener should be attached",
                mockView.isCreateCalendarListenerAttached());
        assertTrue(
                "Calendar Selection listener should be attached",
                mockView.isCalendarSelectionListenerAttached());
        assertTrue(
                "Event List Selection listener should be attached",
                mockView.isEventListSelectionListenerAttached());
        assertTrue(
                "Edit Event listener should be attached", mockView.isEditEventListenerAttached());
    }

    @Test
    public void testShowScheduleButtonTriggersControllerAndUpdatesView() {
        LocalDate testDate = LocalDate.of(2025, 12, 25);
        mockView.setSelectedDate(testDate);

        List<Event> mockEvents = new ArrayList<>();
        mockEvents.add(
                new Event(
                        1,
                        "Event 1",
                        "Desc 1",
                        ZonedDateTime.now(),
                        ZonedDateTime.now().plusHours(1),
                        null,
                        null));
        mockEvents.add(
                new Event(
                        2,
                        "Event 2",
                        "Desc 2",
                        ZonedDateTime.now().plusHours(2),
                        ZonedDateTime.now().plusHours(3),
                        null,
                        null));
        mockCalendarModel.setEventsInRangeResult(mockEvents);

        mockView.simulateShowScheduleButtonClick();

        assertEquals(
                "getEventsInRange should be called on the active calendar",
                1,
                mockCalendarModel.getEventsInRangeCallCount());
        assertEquals(
                "getEventsInRange should be called with the correct start date",
                testDate,
                mockCalendarModel.getLastEventsInRangeStart());
        assertEquals(
                "getEventsInRange should be called with the correct end date",
                testDate.plusYears(1),
                mockCalendarModel.getLastEventsInRangeEnd());

        assertTrue("displayEvents should be called on the view", mockView.isDisplayEventsCalled());
        assertEquals(
                "View should be updated with the list of events",
                mockEvents,
                mockView.getLastDisplayedEvents());
    }

    @Test
    public void testCreateEventButtonTriggersControllerAndCallsModel() {
        Map<String, Object> eventDetails = new HashMap<>();
        eventDetails.put("subject", "New Meeting");
        eventDetails.put("start", "2025-12-26T10:00");
        eventDetails.put("end", "2025-12-26T11:00");
        eventDetails.put("description", "Project sync up");
        eventDetails.put("location", EventLocation.ONLINE);
        eventDetails.put("privacy", EventPrivacy.PRIVATE);
        mockView.setEventDetailsResult(eventDetails);

        mockView.simulateCreateEventButtonClick();

        assertEquals(
                "addEvent should be called on the active calendar",
                1,
                mockCalendarModel.getAddEventCallCount());
        assertEquals("New Meeting", mockCalendarModel.getLastAddedEventSubject());
        assertEquals(
                ZonedDateTime.of(
                        LocalDate.of(2025, 12, 26),
                        java.time.LocalTime.of(10, 0),
                        ZoneId.systemDefault()),
                mockCalendarModel.getLastAddedEventStart());
        assertEquals(
                ZonedDateTime.of(
                        LocalDate.of(2025, 12, 26),
                        java.time.LocalTime.of(11, 0),
                        ZoneId.systemDefault()),
                mockCalendarModel.getLastAddedEventEnd());
        assertEquals("Project sync up", mockCalendarModel.getLastAddedEventDescription());
        assertEquals(EventLocation.ONLINE, mockCalendarModel.getLastAddedEventLocation());
        assertEquals(EventPrivacy.PRIVATE, mockCalendarModel.getLastAddedEventPrivacy());
        assertTrue(
                "displayMessage should be called on the view", mockView.isDisplayMessageCalled());
    }

    @Test
    public void testEditEventButtonTriggersControllerAndCallsModel() {
        Event selectedEvent =
                new Event(
                        1,
                        "Old Subject",
                        "Old Desc",
                        ZonedDateTime.now(),
                        ZonedDateTime.now().plusHours(1),
                        EventLocation.PHYSICAL,
                        EventPrivacy.PUBLIC);
        mockView.setSelectedEvent(selectedEvent);
        Map<String, Object> updatedDetails = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
        updatedDetails.put("subject", "New Subject");
        updatedDetails.put("start", selectedEvent.getStart().plusHours(1).format(formatter));
        updatedDetails.put("end", selectedEvent.getEnd().plusHours(1).format(formatter));
        updatedDetails.put("description", "New Description");
        updatedDetails.put("location", EventLocation.ONLINE);
        updatedDetails.put("privacy", EventPrivacy.PRIVATE);
        mockView.setEventDetailsResult(updatedDetails);

        mockView.simulateEditEventButtonClick();

        assertEquals(
                "editEvent should be called on the active calendar",
                1,
                mockCalendarModel.getEditEventCallCount());
        assertEquals(selectedEvent.getId(), mockCalendarModel.getLastEditedEventId());

        Map<EventProperties, Object> lastUpdates = mockCalendarModel.getLastEditedEventUpdates();
        assertNotNull(lastUpdates);
        assertEquals("New Subject", lastUpdates.get(EventProperties.SUBJECT));
        assertEquals("New Description", lastUpdates.get(EventProperties.DESCRIPTION));
        assertEquals(EventLocation.ONLINE, lastUpdates.get(EventProperties.LOCATION));
        assertEquals(EventPrivacy.PRIVATE, lastUpdates.get(EventProperties.PRIVACY));

        assertTrue(
                "displayMessage should be called on the view", mockView.isDisplayMessageCalled());
    }

    /** Mock implementation of ICalendarManager for testing GUIController. */
    static class MockCalendarManager implements ICalendarManager {
        private final ICalendarModel activeCalendar;
        private final Set<String> calendarNames = new HashSet<>();
        private String activeCalendarName = "Default";
        private int createCalendarCallCount = 0;
        private String lastCreatedCalendarName;
        private ZoneId lastCreatedCalendarTimezone;
        private int setCalendarInUseCallCount = 0;

        public MockCalendarManager(ICalendarModel activeCalendar) {
            this.activeCalendar = activeCalendar;
            this.calendarNames.add(activeCalendarName);
        }

        @Override
        public void createCalendar(String name, ZoneId timezone) throws IllegalArgumentException {
            if (calendarNames.contains(name)) throw new IllegalArgumentException("Duplicate name");
            createCalendarCallCount++;
            lastCreatedCalendarName = name;
            lastCreatedCalendarTimezone = timezone;
            calendarNames.add(name);
        }

        @Override
        public ICalendarModel getCalendar(String name) {
            return activeCalendar;
        }

        @Override
        public void setCalendarInUse(String name) throws IllegalArgumentException {
            setCalendarInUseCallCount++;
            this.activeCalendarName = name;
        }

        @Override
        public ICalendarModel getActiveCalendar() throws IllegalStateException {
            if (activeCalendar == null) throw new IllegalStateException("No active calendar");
            return activeCalendar;
        }

        @Override
        public Set<String> getAllCalendarNames() {
            return new HashSet<>(calendarNames);
        }

        @Override
        public String getActiveCalendarName() {
            return this.activeCalendarName;
        }

        @Override
        public void editCalendarName(String calendarName, String newName) {}

        @Override
        public void editCalendarTimezone(String calendarName, ZoneId desiredId) {}

        @Override
        public void copyEvent(
                Event event,
                ZonedDateTime startDate,
                ICalendarModel target,
                ZonedDateTime targetDate) {}

        @Override
        public void copyEventsToTimeZone(
                LocalDate dayOfCopy, ICalendarModel target, LocalDate targetDate) {}

        @Override
        public void copyEventsFrom(
                LocalDate startOfRange,
                LocalDate endOfRange,
                ICalendarModel target,
                LocalDate targetStart) {}

        @Override
        public String getNameByCalendar(ICalendarModel calendarToFind) {
            return "";
        }

        public int getCreateCalendarCallCount() {
            return createCalendarCallCount;
        }

        public String getLastCreatedCalendarName() {
            return lastCreatedCalendarName;
        }

        public ZoneId getLastCreatedCalendarTimezone() {
            return lastCreatedCalendarTimezone;
        }

        public int getSetCalendarInUseCallCount() {
            return setCalendarInUseCallCount;
        }
    }

    /**
     * mock implementation of CalendarGUI. it extends the real class to satisfy the GUIController's
     * constructor, but overrides methods that show UI dialogs to prevent blocking the test
     * execution and to allow providing canned responses.
     */
    static class MockCalendarGUI extends CalendarGUI {
        private ActionListener showScheduleListener,
                createEventListener,
                editEventListener,
                createCalendarListener,
                calendarSelectionListener;
        private ListSelectionListener eventListSelectionListener;
        private boolean showScheduleListenerAttached,
                createEventListenerAttached,
                editEventListenerAttached,
                createCalendarListenerAttached,
                calendarSelectionListenerAttached,
                eventListSelectionListenerAttached;
        private LocalDate selectedDate;
        private Event selectedEvent;
        private Map<String, String> newCalendarDetailsResult;
        private Map<String, Object> eventDetailsResult;
        private boolean displayEventsCalled, displayMessageCalled, displayErrorCalled;
        private List<Event> lastDisplayedEvents;
        private String lastMessage, lastErrorMessage;

        public MockCalendarGUI() {
            super();
        }

        // override listener attachments to record them
        @Override
        public void addShowScheduleListener(ActionListener listener) {
            this.showScheduleListener = listener;
            this.showScheduleListenerAttached = true;
        }

        @Override
        public void addCreateEventListener(ActionListener listener) {
            this.createEventListener = listener;
            this.createEventListenerAttached = true;
        }

        @Override
        public void addEditEventListener(ActionListener listener) {
            this.editEventListener = listener;
            this.editEventListenerAttached = true;
        }

        @Override
        public void addCreateCalendarListener(ActionListener listener) {
            this.createCalendarListener = listener;
            this.createCalendarListenerAttached = true;
        }

        @Override
        public void addCalendarSelectionListener(ActionListener listener) {
            this.calendarSelectionListener = listener;
            this.calendarSelectionListenerAttached = true;
        }

        @Override
        public void addEventListSelectionListener(ListSelectionListener listener) {
            this.eventListSelectionListener = listener;
            this.eventListSelectionListenerAttached = true;
        }

        public void simulateShowScheduleButtonClick() {
            if (showScheduleListener != null) showScheduleListener.actionPerformed(null);
        }

        public void simulateCreateEventButtonClick() {
            if (createEventListener != null) createEventListener.actionPerformed(null);
        }

        public void simulateEditEventButtonClick() {
            if (editEventListener != null) editEventListener.actionPerformed(null);
        }

        public void simulateCreateCalendarButtonClick() {
            if (createCalendarListener != null) createCalendarListener.actionPerformed(null);
        }

        public void simulateEventSelection(Event event) {
            this.selectedEvent = event;
            if (eventListSelectionListener != null) eventListSelectionListener.valueChanged(null);
        }

        @Override
        public LocalDate getSelectedDate() {
            return selectedDate;
        }

        @Override
        public Event getSelectedEvent() {
            return selectedEvent;
        }

        @Override
        public java.util.Map<String, String> getNewCalendarDetails() {
            return newCalendarDetailsResult;
        }

        @Override
        public java.util.Map<String, Object> getEventDetails(String title, Event eventToEdit) {
            return eventDetailsResult;
        }

        public void setSelectedDate(LocalDate date) {
            this.selectedDate = date;
        }

        public void setSelectedEvent(Event event) {
            this.selectedEvent = event;
        }

        public void setNewCalendarDetailsResult(Map<String, String> result) {
            this.newCalendarDetailsResult = result;
        }

        public void setEventDetailsResult(Map<String, Object> result) {
            this.eventDetailsResult = result;
        }

        @Override
        public void displayEvents(List<Event> events) {
            this.displayEventsCalled = true;
            this.lastDisplayedEvents = events;
        }

        @Override
        public void displayMessage(String message) {
            this.displayMessageCalled = true;
            this.lastMessage = message;
        }

        @Override
        public void displayError(String errorMessage) {
            this.displayErrorCalled = true;
            this.lastErrorMessage = errorMessage;
        }

        public boolean isShowScheduleListenerAttached() {
            return showScheduleListenerAttached;
        }

        public boolean isCreateEventListenerAttached() {
            return createEventListenerAttached;
        }

        public boolean isEditEventListenerAttached() {
            return editEventListenerAttached;
        }

        public boolean isCreateCalendarListenerAttached() {
            return createCalendarListenerAttached;
        }

        public boolean isCalendarSelectionListenerAttached() {
            return calendarSelectionListenerAttached;
        }

        public boolean isEventListSelectionListenerAttached() {
            return eventListSelectionListenerAttached;
        }

        public boolean isDisplayEventsCalled() {
            return displayEventsCalled;
        }

        public List<Event> getLastDisplayedEvents() {
            return lastDisplayedEvents;
        }

        public boolean isDisplayMessageCalled() {
            return displayMessageCalled;
        }

        public boolean isDisplayErrorCalled() {
            return displayErrorCalled;
        }
    }

    /** Mock implementation of ICalendarModel for testing GUIController. */
    static class MockCalendarModel implements ICalendarModel {
        private final ZoneId timeZone;
        private int addEventCallCount, getEventsInRangeCallCount, editEventCallCount;
        private String lastAddedEventSubject, lastAddedEventDescription;
        private ZonedDateTime lastAddedEventStart, lastAddedEventEnd;
        private EventLocation lastAddedEventLocation;
        private EventPrivacy lastAddedEventPrivacy;
        private LocalDate lastEventsInRangeStart, lastEventsInRangeEnd;
        private List<Event> eventsInRangeResult = new ArrayList<>();
        private int lastEditedEventId;
        private Map<EventProperties, Object> lastEditedEventUpdates;

        public MockCalendarModel(ZoneId timeZone) {
            this.timeZone = timeZone;
        }

        public void setEventsInRangeResult(List<Event> events) {
            this.eventsInRangeResult = events;
        }

        @Override
        public void addEvent(
                String subject,
                String description,
                ZonedDateTime start,
                ZonedDateTime end,
                EventLocation location,
                EventPrivacy privacy) {
            addEventCallCount++;
            lastAddedEventSubject = subject;
            lastAddedEventDescription = description;
            lastAddedEventStart = start;
            lastAddedEventEnd = end;
            lastAddedEventLocation = location;
            lastAddedEventPrivacy = privacy;
        }

        @Override
        public void editEvent(int id, Map<EventProperties, Object> updates) {
            editEventCallCount++;
            lastEditedEventId = id;
            lastEditedEventUpdates = updates;
        }

        @Override
        public ArrayList<Event> getEventsInRange(LocalDate start, LocalDate end) {
            getEventsInRangeCallCount++;
            lastEventsInRangeStart = start;
            lastEventsInRangeEnd = end;
            return new ArrayList<>(eventsInRangeResult);
        }

        @Override
        public ZoneId getTimeZone() {
            return this.timeZone;
        }

        @Override
        public void addEventSeries(
                String s,
                String d,
                ZonedDateTime st,
                ZonedDateTime et,
                EventLocation l,
                EventPrivacy p,
                List<calendar.model.EventDays> dr,
                int ra) {}

        @Override
        public void editEventSeries(
                int eventId,
                Map<EventProperties, Object> changes,
                calendar.controller.EventSeriesEdit scope) {}

        @Override
        public String printEventsOnDay(ZonedDateTime date) {
            return "";
        }

        @Override
        public String printEventsInRange(ZonedDateTime start, ZonedDateTime end) {
            return "";
        }

        @Override
        public String busyOrNot(ZonedDateTime date) {
            return "";
        }

        @Override
        public Set<Event> getAllEvents() {
            return new HashSet<>();
        }

        @Override
        public int findEventId(String subject, ZonedDateTime startTime) {
            return -1;
        }

        @Override
        public void changeTimeZone(ZoneId givenId) {}

        @Override
        public ArrayList<Event> getEventsInDay(LocalDate day) {
            return new ArrayList<>();
        }

        @Override
        public Map<Integer, Integer> getEventToSeriesMap() {
            return new HashMap<>();
        }

        @Override
        public Map<Integer, calendar.model.EventSeries> getIdAttachedTEventSeries() {
            return new HashMap<>();
        }

        @Override
        public Event getEvent(int id) {
            return null;
        }

        // Getters for verification
        public int getAddEventCallCount() {
            return addEventCallCount;
        }

        public String getLastAddedEventSubject() {
            return lastAddedEventSubject;
        }

        public String getLastAddedEventDescription() {
            return lastAddedEventDescription;
        }

        public ZonedDateTime getLastAddedEventStart() {
            return lastAddedEventStart;
        }

        public ZonedDateTime getLastAddedEventEnd() {
            return lastAddedEventEnd;
        }

        public EventLocation getLastAddedEventLocation() {
            return lastAddedEventLocation;
        }

        public EventPrivacy getLastAddedEventPrivacy() {
            return lastAddedEventPrivacy;
        }

        public int getEventsInRangeCallCount() {
            return getEventsInRangeCallCount;
        }

        public LocalDate getLastEventsInRangeStart() {
            return lastEventsInRangeStart;
        }

        public LocalDate getLastEventsInRangeEnd() {
            return lastEventsInRangeEnd;
        }

        public int getEditEventCallCount() {
            return editEventCallCount;
        }

        public int getLastEditedEventId() {
            return lastEditedEventId;
        }

        public Map<EventProperties, Object> getLastEditedEventUpdates() {
            return lastEditedEventUpdates;
        }
    }
}
