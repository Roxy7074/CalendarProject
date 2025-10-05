package calendar.controller.systemcommands;

import calendar.model.ICalendarManager;

/**
 * Represents a command that can be executed on a calendar management system. This interface defines
 * the contract for all system operations that can be performed on a calendar, such as creating
 * events, editing events, and querying calendar data.
 */
public interface SystemCommand {
    /**
     * Executes the specific calendar system command with given parameters.
     *
     * @param manager the calendar manager instance that provides access to calendar operations
     * @param arguments the string containing command-specific arguments in the required format
     * @return a string containing the result or confirmation of the command execution
     * @throws IllegalArgumentException if the arguments are invalid, improperly formatted, or do
     *     not meet command requirements
     */
    String execute(ICalendarManager manager, String arguments) throws IllegalArgumentException;
}
