package calendar.controller.systemcommands;

import calendar.model.ICalendarManager;

/**
 * Command implementation for creating a new calendar in the system. Processes and validates the
 * create calendar command with specified name and timezone parameters.
 */
public class CreateCalendarCommand implements SystemCommand {
    /**
     * Creates a new calendar with the specified name and timezone.
     *
     * @param manager the calendar manager to create the new calendar
     * @param arguments command arguments in format.
     * @throws IllegalArgumentException if arguments are invalid, name is empty, or timezone is
     *     invalid
     */
    @Override
    public String execute(ICalendarManager manager, String arguments)
            throws IllegalArgumentException {
        String[] parts = arguments.trim().split("\\s+");
        if (parts.length != 4 || !parts[0].equals("--name") || !parts[2].equals("--timezone")) {
            throw new IllegalArgumentException(
                    "Invalid arguments for create calendar command. Usage: create calendar"
                            + " --name <calName> --timezone area/location");
        }

        String calendarName = parts[1];
        String timezoneStr = parts[3];

        if (calendarName == null || calendarName.trim().isEmpty()) {
            throw new IllegalArgumentException("Calendar name cannot be empty.");
        }

        try {
            java.time.ZoneId timezone = java.time.ZoneId.of(timezoneStr);
            manager.createCalendar(calendarName, timezone);
            return String.format("Calendar '%s' created successfully.", calendarName);
        } catch (java.time.zone.ZoneRulesException e) {
            throw new IllegalArgumentException(
                    String.format(
                            "Invalid timezone specified: %s. Please use the IANA "
                                    + "Time Zone Database format (e.g., America/New_York).",
                            timezoneStr));
        }
    }
}
