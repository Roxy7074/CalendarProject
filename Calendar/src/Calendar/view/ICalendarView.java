package calendar.view;

/**
 * Interface for the Calendar View and defines methods for showing information and getting user
 * input.
 */
public interface ICalendarView {
    /**
     * Displays a regular message to the user.
     *
     * @param message The message to display
     */
    void displayMessage(String message);

    /**
     * Displays an error message to the user.
     *
     * @param errorMessage the error message to display
     */
    void displayError(String errorMessage);

    /**
     * Displays a prompt for user input.
     *
     * @param prompt the prompt message
     */
    void displayPrompt(String prompt);

    /**
     * Gets input from the user.
     *
     * @return the user input as a String
     */
    String getInput();

    /** Closes the scanner. */
    void close();
}
