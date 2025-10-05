/** Represents a user providing the program with an input. */
public class InputInteraction implements Interaction {
    private final String input;

    /**
     * Creates a new InputInteraction that will append the given input.
     *
     * @param input the input string to be provided to the program
     */
    public InputInteraction(String input) {
        this.input = input;
    }

    /**
     * Applies this input interaction by appending the input to the input StringBuilder.
     *
     * @param in the input StringBuilder to append the input to
     * @param out the output StringBuilder
     */
    @Override
    public void apply(StringBuilder in, StringBuilder out) {
        in.append(input);
    }
}
