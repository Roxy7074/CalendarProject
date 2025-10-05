/** Represents the printing of a sequence of lines to output. */
public class PrintInteraction implements Interaction {
    private final String[] lines;

    /**
     * Creates a new PrintInteraction that will append the given lines to output.
     *
     * @param lines the lines to be printed
     */
    public PrintInteraction(String[] lines) {
        this.lines = lines;
    }

    /**
     * Applies this print interaction by appending lines to the output StringBuilder.
     *
     * @param in the input StringBuilder
     * @param out the output StringBuilder to append lines to
     */
    @Override
    public void apply(StringBuilder in, StringBuilder out) {
        for (String line : lines) {
            out.append(line).append("\n");
        }
    }
}
