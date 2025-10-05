package calendar.view;

import java.util.Scanner;

/** A command-line implementation of the ICalendarView. Handles input and output via the console. */
public class CommandLineView implements ICalendarView {
    private final Scanner scanner;

    /** Constructs a CommandLineView object. */
    public CommandLineView() {

        this.scanner = new Scanner(System.in);
    }

    @Override
    public void displayMessage(String message) {
        if (message != null && !message.isEmpty()) {
            System.out.println(message);
        }
    }

    @Override
    public void displayError(String errorMessage) {

        System.err.println(errorMessage);
    }

    @Override
    public void displayPrompt(String prompt) {
        System.out.print(prompt);
    }

    @Override
    public String getInput() {
        String rawInput = scanner.nextLine();
        String trimmedInput = rawInput.trim();
        if (!trimmedInput.isEmpty()) {
            System.out.println("> " + trimmedInput);
        }
        return trimmedInput;
    }

    @Override
    public void close() {

        scanner.close();
    }
}
