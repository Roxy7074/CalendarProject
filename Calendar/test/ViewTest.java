import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import calendar.view.CommandLineView;
import calendar.view.ICalendarView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.NoSuchElementException;

/** Tests for the commandline view and expected outputs. */
public class ViewTest {

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private final PrintStream originalErr = System.err;
    private final InputStream originalIn = System.in;
    private ICalendarView view;

    @Before
    public void setUpAndInitialize() {
        System.setOut(new PrintStream(outContent));
        System.setErr(new PrintStream(errContent));
        view = new CommandLineView();
    }

    @After
    public void restore() {
        System.setOut(originalOut);
        System.setErr(originalErr);
        System.setIn(originalIn);
        view.close();
    }

    @Test
    public void testDisplayMessage() {
        String test = "Welcome to the calendar";
        view.displayMessage(test);
        assertEquals(test + System.lineSeparator(), outContent.toString());
    }

    @Test
    public void testNullMessage() {
        view.displayMessage(null);
        assertEquals("", outContent.toString());
    }

    @Test
    public void testEmptyMessage() {
        view.displayMessage("");
        assertEquals("", outContent.toString());
    }

    @Test
    public void testMessageWhitespace() {
        String test = "   ";
        view.displayMessage(test);
        assertEquals(test + System.lineSeparator(), outContent.toString());
    }

    @Test
    public void testError() {
        String test = "Error Message";
        view.displayError(test);
        assertEquals(test + System.lineSeparator(), errContent.toString());
    }

    @Test
    public void testErrorNullMessage() {
        view.displayError(null);
        assertEquals("null" + System.lineSeparator(), errContent.toString());
    }

    @Test
    public void testErrorEmptyMessage() {
        view.displayError("");
        assertEquals(System.lineSeparator(), errContent.toString());
    }

    @Test
    public void testErrorWhitespace() {
        String test = "   ";
        view.displayError(test);
        assertEquals(test + System.lineSeparator(), errContent.toString());
    }

    @Test
    public void testPrompt() {
        String test = "Enter your input: ";
        view.displayPrompt(test);
        assertEquals(test, outContent.toString());
    }

    @Test
    public void testPromptNull() {
        view.displayPrompt(null);
        assertEquals("null", outContent.toString());
    }

    @Test
    public void testPromptEmpty() {
        view.displayPrompt("");
        assertEquals("", outContent.toString());
    }

    @Test
    public void testPromptWhitespace() {
        String test = "   ";
        view.displayPrompt(test);
        assertEquals(test, outContent.toString());
    }

    @Test
    public void testCommand() {
        String test = "Test input command";
        String expectedEcho = "> " + test + System.lineSeparator();
        ByteArrayInputStream in = new ByteArrayInputStream(test.getBytes());
        System.setIn(in);

        view = new CommandLineView();

        String actualInput = view.getInput();
        assertEquals(test, actualInput);
        assertEquals(expectedEcho, outContent.toString());
    }

    @Test
    public void testGetInput() {
        String test = "  Test input with spaces  ";
        String trimmedInput = "Test input with spaces";
        String expectedEcho = "> " + trimmedInput + System.lineSeparator();

        ByteArrayInputStream in = new ByteArrayInputStream(test.getBytes());
        System.setIn(in);
        view = new CommandLineView();

        String actualInput = view.getInput();
        assertEquals(trimmedInput, actualInput);
        assertEquals(expectedEcho, outContent.toString());
    }

    @Test
    public void testEnterEmpty() {
        String test = "\n";
        ByteArrayInputStream in = new ByteArrayInputStream(test.getBytes());
        System.setIn(in);
        view = new CommandLineView();

        String actualInput = view.getInput();
        assertEquals("", actualInput);
        assertEquals("", outContent.toString());
    }

    @Test
    public void testGetInputW() {
        String test = "asd    ";
        ByteArrayInputStream in = new ByteArrayInputStream(test.getBytes());
        System.setIn(in);
        view = new CommandLineView();

        String actualInput = view.getInput();
        assertEquals("asd", actualInput);
        assertEquals("> asd" + System.lineSeparator(), outContent.toString());
    }

    @Test(expected = NoSuchElementException.class)
    public void testInputEndFile() {
        ByteArrayInputStream in = new ByteArrayInputStream(new byte[0]);
        System.setIn(in);
        view = new CommandLineView();
        view.getInput();
    }

    @Test
    public void testClose() {
        String test = "test";
        ByteArrayInputStream in = new ByteArrayInputStream(test.getBytes());
        System.setIn(in);
        view = new CommandLineView();

        view.getInput();

        view.close();

        ByteArrayInputStream inAfterClose = new ByteArrayInputStream("another input".getBytes());
        System.setIn(inAfterClose);

        try {
            view.getInput();
            fail("Expected an IllegalStateException when trying to use a closed scanner.");
        } catch (IllegalStateException e) {
            assertTrue(
                    "Exception message should indicate that the scanner is closed.",
                    e.getMessage().toLowerCase().contains("scanner closed"));
        } catch (Exception e) {
            fail("Unexpected exception type when trying to use closed scanner: " + e.getMessage());
        }
    }

    @Test
    public void testCloseMultiple() {
        view.close();
        try {
            view.close();
        } catch (Exception e) {
            fail(
                    "Calling close() multiple times should not throw an exception. Got: "
                            + e.getMessage());
        }
    }

    @Test
    public void testCloseBeforeInput() {
        view.close();

        ByteArrayInputStream inAfterClose = new ByteArrayInputStream("another input".getBytes());
        System.setIn(inAfterClose);

        try {
            view.getInput();
            fail(
                    "Expected an IllegalStateException when trying to use a closed scanner after "
                            + "closing it without prior input.");
        } catch (IllegalStateException e) {
            assertTrue(
                    "Exception message should indicate that the scanner is closed.",
                    e.getMessage().toLowerCase().contains("scanner closed"));
        } catch (Exception e) {
            fail("Unexpected exception type when trying to use closed scanner: " + e.getMessage());
        }
    }
}
