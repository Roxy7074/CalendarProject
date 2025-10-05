package calendar.controller.commandmethods;

import calendar.model.ICalendarModel;

/** An interface that deals with command methods for the controller. */
public interface Command {
    /**
     * Executes the command.
     *
     * @param model the given calendar model
     * @param arguments the command arguments string
     * @return a string of the desired result from the arguments
     * @throws IllegalArgumentException if the arguments are invalid or not formatted correctly
     */
    String execute(ICalendarModel model, String arguments) throws IllegalArgumentException;
}
