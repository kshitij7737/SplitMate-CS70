import java.time.LocalDate;

/**
 * A shared bill. One person pays and the cost is split between some of the members.
 * EqualExpense, ExactExpense and PercentExpense each split it in a different way.
 *
 * @author Kshitij Taluja
 */
public abstract class Expense extends Transaction {

    // Longest description allowed.
    public static final int MAX_DESCRIPTION_LENGTH = 40;

    private final String description;
    private final Category category;
    // super() runs the checks from Transaction first, then this checks the description and category
    public Expense(LocalDate date, String description, Category category, long amount,
            String paidBy)
            throws InvalidEntryException {
        super(date, amount, paidBy);
        if (description == null || description.trim().isEmpty()) {
            throw new InvalidEntryException("Enter a description.");
        }
        if (description.trim().length() > MAX_DESCRIPTION_LENGTH) {
            throw new InvalidEntryException("Description can be at most " + MAX_DESCRIPTION_LENGTH
                    + " characters.");
        }
        if (description.contains("|")) {
            throw new InvalidEntryException("Description cannot contain the | character.");
        }
        if (category == null) {
            throw new InvalidEntryException("Choose a category.");
        }
        this.description = description.trim();
        this.category = category;
    }

    @Override
    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    // Start of the save-file line shared by all expense types:

    // TYPE|date|description|CATEGORY|amount|paidBy
    protected String fileLineStart(String type) {
        return type + SEPARATOR + getDate() + SEPARATOR + description + SEPARATOR + category.name()
                + SEPARATOR + Money.plain(getAmount()) + SEPARATOR + getPaidBy();
    }
}
