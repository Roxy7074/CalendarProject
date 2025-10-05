import calendar.controller.AppController;
import calendar.controller.GUIController;
import calendar.model.CalendarManager;
import calendar.model.ICalendarManager;
import calendar.view.CalendarGUI;
import calendar.view.CommandLineView;
import calendar.view.ICalendarView;

import java.io.FileNotFoundException;
import java.time.ZoneId;

import javax.swing.SwingUtilities;

/** Class for the Calendar view. */
public class CalendarApp {

    /**
     * Handles which mode is going to be used which is interactive or headless.
     *
     * @param args an array of strings
     */
    public static void main(String[] args) {
        ICalendarManager manager = new CalendarManager();

        if (args.length == 0) {
            launchGui(manager);
            return;
        }

        if (args.length < 2 || !args[0].equalsIgnoreCase("--mode")) {
            System.err.println(
                    "Usage: java -jar Program.jar [--mode <interactive | headless | gui>] "
                            + "[filepath]");
            return;
        }

        String mode = args[1].toLowerCase();
        switch (mode) {
            case "interactive":
                ICalendarView cmdView = new CommandLineView();
                AppController appController = new AppController(manager, cmdView);
                appController.runInteractive();
                break;

            case "headless":
                ICalendarView fileView = new CommandLineView();
                AppController fileController = new AppController(manager, fileView);
                if (args.length < 3) {
                    fileView.displayError("Error: Missing file path for headless mode.");
                    return;
                }
                String filePath = args[2];
                try {
                    fileController.readFile(filePath);
                } catch (FileNotFoundException e) {
                    fileView.displayError("Error: File not found: " + filePath);
                }
                break;

            case "gui":
                launchGui(manager);
                break;

            default:
                System.err.println("Invalid mode. Use 'interactive', 'headless', or 'gui'.");
                break;
        }
    }

    /**
     * Helper method to initialize and launch the GUI.
     *
     * @param manager The calendar manager instance.
     */
    private static void launchGui(ICalendarManager manager) {
        if (manager.getAllCalendarNames().isEmpty()) {
            String defaultCalendarName = "My Calendar";
            manager.createCalendar(defaultCalendarName, ZoneId.systemDefault());
            manager.setCalendarInUse(defaultCalendarName);
        } else {
            manager.setCalendarInUse(manager.getAllCalendarNames().iterator().next());
        }

        SwingUtilities.invokeLater(
                () -> {
                    CalendarGUI guiView = new CalendarGUI();
                    new GUIController(manager, guiView);
                    guiView.setVisible(true);
                });
    }
}
