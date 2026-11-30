import java.time.LocalDate;
import java.util.LinkedHashMap;

/**
 * Parent class for anything that moves money in the group: an Expense (a shared bill)
 * or a Payment (paying someone back). Every transaction has one payer and a list of
 * shares saying how much each person owes for it.
 *
 * It implements two interfaces: Storable (for saving) and Comparable (to sort by date).
 *
 * @author Kshitij Taluja
 */
public abstract class Transaction implements Storable, Comparable<Transaction> {

    private final LocalDate date;
    private final long amount;    // in paise
    private final String paidBy;

    // Checks that apply to every kind of transaction.
    public Transaction(LocalDate date, long amount, String paidBy) throws InvalidEntryException {
        if (date == null) {
            throw new InvalidEntryException("Enter a date.");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new InvalidEntryException("The date cannot be in the future.");
        }
        if (amount <= 0) {
            throw new InvalidEntryException("Amount must be more than 0.");
        }
        if (amount > Money.MAX_PAISE) {
            throw new InvalidEntryException("Amount cannot be more than "
                    + Money.format(Money.MAX_PAISE) + ".");
        }
        if (paidBy == null || paidBy.isEmpty()) {
            throw new InvalidEntryException("Choose who paid.");
        }
        this.date = date;
        this.amount = amount;
        this.paidBy = paidBy;
    }

    public LocalDate getDate() {

        return date;
    }

    // Amount in paise.
    public long getAmount() {
        return amount;
    }

    public String getPaidBy() {
        return paidBy;
    }

    // How much of this transaction each person is responsible for, in paise.
    // The shares always add up to exactly getAmount().
    public abstract LinkedHashMap<String, Long> getShares();

    // Text shown in the Description column of the table.
    public abstract String getDescription();

    // Short name of the split, shown in the Split column of the table.
    public abstract String getSplitLabel();

    // Returns true if the given member is the payer or has a share.
    public boolean involves(String memberName) {
        return paidBy.equals(memberName) || getShares().containsKey(memberName);
    }

    // Orders transactions by date, earliest first. Comes from the Comparable interface
    // and is used by Group to keep its list in date order.
    @Override
    public int compareTo(Transaction other) {
        return date.compareTo(other.date);
    }
}
