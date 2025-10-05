package calendar.model;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Class that represents a series of events for a calendar. */
public class EventSeries extends AbstractEvent {
    private final List<EventDays> daysRepeatedOn;
    private final int repeatAmount;

    /**
     * Constructs an AbstractEvent object and initializes it to the given subject, description,
     * start and end DateTime, location, and privacy.
     *
     * @param subject the subject of the event
     * @param description the description of the event
     * @param startDateTime the start date and time of the event
     * @param endDateTime the end date and time of the event
     * @param location location of the event
     * @param privacy if the event is private
     * @param daysRepeatedOn the days the event is repeated on
     * @param repeatAmount the amount of weeks the event is repeated
     * @throws IllegalArgumentException when constraints are violated
     */
    public EventSeries(
            int id,
            String subject,
            String description,
            ZonedDateTime startDateTime,
            ZonedDateTime endDateTime,
            EventLocation location,
            EventPrivacy privacy,
            List<EventDays> daysRepeatedOn,
            int repeatAmount)
            throws IllegalArgumentException {
        super(id, subject, description, startDateTime, endDateTime, location, privacy);

        if (daysRepeatedOn == null || daysRepeatedOn.isEmpty()) {
            throw new IllegalArgumentException("Days repeated on cannot be empty/null");
        }
        if (repeatAmount <= 0) {
            throw new IllegalArgumentException("Must have an amount of repeated days");
        }
        if (!startDateTime.toLocalDate().equals(endDateTime.toLocalDate())) {
            throw new IllegalArgumentException("Each event series event cannot span multiple days");
        }

        this.daysRepeatedOn = daysRepeatedOn;
        this.repeatAmount = repeatAmount;
    }

    /**
     * Checks if two event series are equal.
     *
     * @param obj the object to compare
     * @return true if the event series are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof EventSeries)) {
            return false;
        }

        EventSeries event = (EventSeries) obj;

        return subject.equals(event.subject)
                && startDateTime.equals(event.startDateTime)
                && endDateTime.equals(event.endDateTime);
    }

    /**
     * Generates a hash code for the event series.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(subject, startDateTime, endDateTime, daysRepeatedOn, repeatAmount);
    }

    /**
     * Gets the days of the week that the event repeats on.
     *
     * @return A copy list of the event days
     */
    public List<EventDays> getDaysRepeatedOn() {
        return new ArrayList<>(daysRepeatedOn);
    }

    /**
     * Gets the amount the event is repeated.
     *
     * @return an integer of the amount
     */
    public int getRepeatAmount() {
        return repeatAmount;
    }
}
