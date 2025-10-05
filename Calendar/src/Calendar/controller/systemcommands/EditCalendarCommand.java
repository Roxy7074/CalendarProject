package calendar.controller.systemcommands;

import calendar.model.ICalendarManager;

import java.time.ZoneId;
import java.time.zone.ZoneRulesException;

/**
 * A system command that allows editing properties of an existing calendar, such as its name or
 * timezone.
 */
public class EditCalendarCommand implements SystemCommand {

    /**
     * Executes the edit calendar command.
     *
     * @param manager The calendar manager containing the calendars to be edited.
     * @param arguments The command arguments specifying the calendar name, property to edit, and
     *     the new value.
     * @return A success message indicating the calendar property was updated successfully.
     * @throws IllegalArgumentException If the argument format is invalid, the calendar does not
     *     exist, the property name is unsupported, or the new value is invalid (e.g., an invalid
     *     timezone).
     */
    @Override
    public String execute(ICalendarManager manager, String arguments)
            throws IllegalArgumentException {
        String[] parts = arguments.trim().split("\\s+");
        if (parts.length < 6 || !parts[0].equals("--name") || !parts[2].equals("--property")) {
            throw new IllegalArgumentException(
                    "Invalid arguments for edit calendar command. Usage: edit calendar --name"
                        + " <calName> --property <property-name> <new-property-value>");
        }

        String calendarName = parts[1];
        String propertyName = parts[3].toLowerCase();
        String newValue = parts[4];

        if (parts.length > 5) {
            StringBuilder multiWordValue = new StringBuilder(newValue);
            for (int i = 5; i < parts.length; i++) {
                multiWordValue.append(" ").append(parts[i]);
            }
            newValue = multiWordValue.toString();
        }

        switch (propertyName) {
            case "name":
                manager.editCalendarName(calendarName, newValue);
                return "Calendar name updated successfully.";
            case "timezone":
                try {
                    ZoneId newTimeZone = ZoneId.of(newValue);
                    manager.editCalendarTimezone(calendarName, newTimeZone);
                    return "Calendar timezone updated successfully.";
                } catch (ZoneRulesException e) {
                    throw new IllegalArgumentException("Invalid timezone specified: " + newValue);
                }
            default:
                throw new IllegalArgumentException(
                        "Invalid property name. Supported properties:" + " name, timezone");
        }
    }
}
