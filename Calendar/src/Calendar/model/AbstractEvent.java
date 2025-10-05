package calendar.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/** Represents an AbstractEvent, which includes all the EventProperties. */
public abstract class AbstractEvent {
    protected int id;
    protected final String subject;
    protected final String description;
    protected final ZonedDateTime startDateTime;
    protected final ZonedDateTime endDateTime;
    protected final EventLocation location;
    protected final EventPrivacy privacy;

    private static final LocalTime allDayStart = LocalTime.of(8, 0);
    private static final LocalTime allDayEnd = LocalTime.of(17, 0);

    /**
     * Constructs an AbstractEvent object and initializes it to the given subject, description,
     * start and end DateTime, location, and privacy.
     *
     * @param id - id of the event
     * @param subject - the subject of the event
     * @param description - the description of the event
     * @param startDateTime - the start date & time (Of Given TImeZone) of the event
     * @param endDateTime - the end date & time (Of Given TImeZone) of the event
     * @param location - location of the event
     * @param privacy - if the event is private
     * @throws IllegalArgumentException when constraints are violated
     */
    AbstractEvent(
            int id,
            String subject,
            String description,
            ZonedDateTime startDateTime,
            ZonedDateTime endDateTime,
            EventLocation location,
            EventPrivacy privacy)
            throws IllegalArgumentException {
        ZoneId zone = ZoneId.of(startDateTime.getZone().getId());
        ZonedDateTime tempStartDateTime = startDateTime;
        ZonedDateTime tempEndDateTime = endDateTime;
        LocalDate eventDate;

        if (tempStartDateTime == null && tempEndDateTime == null) {
            eventDate = LocalDate.now();
            tempStartDateTime = ZonedDateTime.of(eventDate, allDayStart, zone);
            tempEndDateTime = ZonedDateTime.of(eventDate, allDayEnd, zone);
        } else if (tempStartDateTime == null) {
            eventDate = tempEndDateTime.toLocalDate();
            tempStartDateTime = ZonedDateTime.of(eventDate, allDayStart, zone);
        } else if (tempEndDateTime == null) {
            eventDate = tempStartDateTime.toLocalDate();
            tempEndDateTime = ZonedDateTime.of(eventDate, allDayEnd, zone);
        }

        this.startDateTime = tempStartDateTime;
        this.endDateTime = tempEndDateTime;

        if (this.startDateTime == null) {
            throw new IllegalArgumentException(
                    "Internal error: startDateTime is null after defaulting");
        }

        if (this.startDateTime.isAfter(this.endDateTime)) {
            throw new IllegalArgumentException("Start date cannot be after end date.");
        }

        if (this.startDateTime.isEqual(this.endDateTime)) {
            throw new IllegalArgumentException("Start date cannot be equals to end date.");
        }

        if (subject == null || subject.isEmpty()) {
            throw new IllegalArgumentException("Subject cannot be blank");
        }

        this.subject = subject;
        this.description = description;
        this.location = location;
        this.privacy = privacy;
        this.id = id;
    }

    /**
     * Gets the ID of the event.
     *
     * @return the event ID.
     */
    public int getId() {
        return id;
    }

    /**
     * Gets the date of the event.
     *
     * @return the event date.
     */
    public LocalDate getDate() {
        return startDateTime.toLocalDate();
    }

    /**
     * Gets the start time of the event.
     *
     * @return the event start time.
     */
    public ZonedDateTime getStart() {
        return this.startDateTime;
    }

    /**
     * Gets the end time of the event.
     *
     * @return the event end time.
     */
    public ZonedDateTime getEnd() {
        return this.endDateTime;
    }

    /**
     * Gets the subject of the event.
     *
     * @return the event subject.
     */
    public String getSubject() {
        return this.subject;
    }

    /**
     * Gets the description of the event.
     *
     * @return the event description.
     */
    public String getDescription() {
        return this.description;
    }

    /**
     * Gets the location of the event.
     *
     * @return the event location.
     */
    public EventLocation getLocation() {
        return this.location;
    }

    /**
     * Gets the privacy setting of the event.
     *
     * @return the event privacy setting.
     */
    public EventPrivacy getPrivacy() {
        return this.privacy;
    }
}
