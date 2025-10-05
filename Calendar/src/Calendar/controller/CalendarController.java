package calendar.controller;

import calendar.controller.commandmethods.Command;
import calendar.controller.commandmethods.CreateEventCommand;
import calendar.controller.commandmethods.EditCommand;
import calendar.controller.commandmethods.PrintEventsCommand;
import calendar.controller.commandmethods.ShowStatusCommand;
import calendar.model.ICalendarModel;

import java.util.HashMap;
import java.util.Map;

/** Represents handling of the command line. */
public class CalendarController {
    private final ICalendarModel model;
    private final Map<String, Command> commands;

    /**
     * Constructs a CalendarHandler object.
     *
     * @param model the calendar model
     */
    public CalendarController(ICalendarModel model) {
        this.model = model;
        this.commands = new HashMap<>();
        commands.put("create", new CreateEventCommand());
        commands.put("edit", new EditCommand());
        commands.put("print", new PrintEventsCommand());
        commands.put("show", new ShowStatusCommand());
    }

    /**
     * Handles the command to produce a desired output from that command.
     *
     * @param commandLine the given command line string that needs to be processed
     * @return the desired output of the command
     * @throws IllegalArgumentException when invalid command format
     */
    public String handleCommand(String commandLine) throws IllegalArgumentException {
        if (commandLine == null || commandLine.trim().isEmpty()) {
            throw new IllegalArgumentException("Command cannot be empty.");
        }

        String[] parts = commandLine.trim().split("\\s+", 2);
        String commandName = parts[0].toLowerCase();
        String arguments = parts.length > 1 ? parts[1] : "";

        Command command = commands.get(commandName);
        if (command == null) {
            throw new IllegalArgumentException("Unknown command: " + commandName);
        }

        return command.execute(model, arguments);
    }
}
