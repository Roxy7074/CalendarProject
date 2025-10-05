package calendar.model;

import java.time.ZonedDateTime;
import java.util.Objects;

/** Represents an event shown on a calendar. */
public class Event extends AbstractEvent {

    /**
     * Constructs an Event object and initializes it to the given subject, description, start and
     * end DateTime, location, and privacy.
     *
     * @param subject the subject of the event
     * @param description the description of the event
     * @param startDateTime the start date and time of the event
     * @param endDateTime the end date and time of the event
     * @param location location of the event
     * @param privacy if the event is private
     */
    public Event(
            int id,
            String subject,
            String description,
            ZonedDateTime startDateTime,
            ZonedDateTime endDateTime,
            EventLocation location,
            EventPrivacy privacy) {

        super(id, subject, description, startDateTime, endDateTime, location, privacy);
    }

    @Override
    public int hashCode() {
        return Objects.hash(subject, startDateTime, endDateTime);
    }

    /**
     * Checks if two events are equal.
     *
     * @param obj the object to compare
     * @return true if the events are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Event)) {
            return false;
        }

        Event event = (Event) obj;

        return subject.equals(event.subject)
                && startDateTime.equals(event.startDateTime)
                && endDateTime.equals(event.endDateTime);
    }
}
