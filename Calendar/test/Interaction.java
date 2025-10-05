/**
 * An interaction with the user consists of some input to send the program and some output to
 * expect.
 */
public interface Interaction {
    /**
     * Applies this interaction to the input and output streams.
     *
     * @param in the StringBuilder representing user input to the program
     * @param out the StringBuilder representing expected output from the program
     */
    void apply(StringBuilder in, StringBuilder out);
}
