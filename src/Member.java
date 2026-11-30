/**

 * A person in the group.
 *
 * @author Kshitij Taluja
 */
public class Member implements Storable {

    // Longest name allowed, so tables stay readable.
    public static final int MAX_NAME_LENGTH = 20;

    private final String name;

    public Member(String name) throws InvalidEntryException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidEntryException("Enter a name.");
        }
        name = name.trim();
        if (name.length() > MAX_NAME_LENGTH) {
            throw new InvalidEntryException("Names can be at most " + MAX_NAME_LENGTH
                    + " characters.");
        }
        if (name.contains("|") || name.contains(",") || name.contains(":")) {
            throw new InvalidEntryException("Names cannot contain the characters | , or :");
        }
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toFileLine() {
        return "MEMBER" + SEPARATOR + name;
    }

    @Override
    public String toString() {
        return name;
    }
}
