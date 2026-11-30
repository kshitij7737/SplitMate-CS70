/**
 * My own exception for wrong input, like a negative amount or percentages that
 * don't add up to 100. The message is shown to the user, so it should read like a normal sentence.
 *
 * @author Kshitij Taluja
 */
public class InvalidEntryException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidEntryException(String message) {
        super(message);
    }
}
