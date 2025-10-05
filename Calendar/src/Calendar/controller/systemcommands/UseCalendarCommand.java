package calendar.controller.systemcommands;

import calendar.model.ICalendarManager;

/**
 * Command to set the currently active calendar for operations. Implements the SystemCommand
 * interface to handle calendar selection.
 */
public class UseCalendarCommand implements SystemCommand {

    /**
     * Executes the use calendar command to switch the active calendar.
     *
     * @param manager the calendar manager that maintains all calendars
     * @param arguments command arguments in format.
     * @return a message confirming the calendar switch
     * @throws IllegalArgumentException if arguments are invalid or calendar name is empty
     */
    @Override
    public String execute(ICalendarManager manager, String arguments)
            throws IllegalArgumentException {
        String[] parts = arguments.trim().split("\\s+");
        if (parts.length != 2 || !parts[0].equals("--name")) {
            throw new IllegalArgumentException(
                    "Invalid arguments for use calendar command. Usage: use calendar"
                            + " --name <name-of-calendar>");
        }

        String calendarName = parts[1];

        if (calendarName == null || calendarName.trim().isEmpty()) {
            throw new IllegalArgumentException("Calendar name cannot be empty.");
        }

        manager.setCalendarInUse(calendarName);
        return String.format("Switched to calendar '%s'.", calendarName);
    }
}
