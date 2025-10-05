package calendar.controller;

import calendar.controller.systemcommands.CopyEventsInRangeCommand;
import calendar.controller.systemcommands.CreateCalendarCommand;
import calendar.controller.systemcommands.SystemCommand;
import calendar.controller.systemcommands.UseCalendarCommand;
import calendar.model.ICalendarManager;
import calendar.view.ICalendarView;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/** Represents the controller for managing multiple calendars. */
public class AppController {
    private final ICalendarManager manager;
    private final ICalendarView view;
    private final Map<String, SystemCommand> systemCommands;

    /**
     * Constructs an AppController with the given calendar manager and view.
     *
     * @param manager The calendar manager responsible for handling calendar data.
     * @param view The view responsible for displaying information to the user and getting input.
     */
    public AppController(ICalendarManager manager, ICalendarView view) {
        this.manager = manager;
        this.view = view;

        this.systemCommands = new HashMap<>();
        systemCommands.put("create-calendar", new CreateCalendarCommand());
        systemCommands.put("use-calendar", new UseCalendarCommand());
        systemCommands.put("copy-events-in-range", new CopyEventsInRangeCommand());
    }

    /**
     * Runs the application in interactive mode, allowing the user to type commands. The application
     * will continue to prompt for commands until the user types 'quit'.
     */
    public void runInteractive() {
        view.displayMessage("Welcome to the Calendar! Type a command or 'quit' to exit.");

        while (true) {
            view.displayPrompt(">");
            String commandLine = view.getInput();

            if (commandLine.equalsIgnoreCase("quit")) {
                view.displayMessage("Exiting...");
                break;
            }
            if (commandLine.isEmpty()) {
                continue;
            }

            try {
                String result = processInput(commandLine);
                view.displayMessage(result);
            } catch (Exception e) {
                view.displayError(e.getMessage());
            }
        }
    }

    /**
     * Reads and executes commands from the specified file. Each line in the file is treated as a
     * separate command.
     *
     * @param filePath The path to the file containing the commands.
     * @throws FileNotFoundException If the specified file does not exist.
     * @throws IllegalStateException If an I/O error occurs while reading the file.
     */
    public void readFile(String filePath) throws FileNotFoundException {
        view.displayMessage("Processing commands from " + filePath);
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String commandLine;
            while ((commandLine = reader.readLine()) != null) {
                if (commandLine.trim().isEmpty()) {
                    continue;
                }
                view.displayMessage(">" + commandLine);

                if (commandLine.equalsIgnoreCase("quit")) {
                    break;
                }

                try {
                    String result = processInput(commandLine);
                    view.displayMessage(result);
                } catch (Exception e) {
                    view.displayError(e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Error reading file: " + filePath, e);
        }
    }

    /**
     * Processes a single command line by parsing it and executing the corresponding system command
     * or delegating to the active calendar's controller.
     *
     * @param commandLine The full command string entered by the user.
     * @return A string result of the command execution.
     * @throws IllegalStateException If the command is unknown and no active calendar is selected,
     *     or if there is an issue executing the command.
     */
    private String processInput(String commandLine) {
        String[] parts = commandLine.trim().split("\\s+", 2);
        String commandName = parts[0].toLowerCase();
        String arguments;

        if (parts.length > 1) {
            arguments = parts[1];
        } else {
            arguments = "";
        }

        if (systemCommands.containsKey(commandName)) {
            return systemCommands.get(commandName).execute(manager, arguments);
        } else if (manager.getActiveCalendar() != null) {
            CalendarController calendarHandler =
                    new CalendarController(manager.getActiveCalendar());
            return calendarHandler.handleCommand(commandLine);
        } else {
            throw new IllegalStateException("Unknown command or no active calendar selected.");
        }
    }
}
