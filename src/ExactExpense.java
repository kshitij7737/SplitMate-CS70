import java.time.LocalDate;
import java.util.LinkedHashMap;

/**
 * Each person owes a fixed amount. The amounts have to add up to the bill.
 *
 * @author Kshitij Taluja
 */
public class ExactExpense extends Expense {

    private final LinkedHashMap<String, Long> amounts;        // name to paise

    public ExactExpense(LocalDate date, String description, Category category, long amount,
            String paidBy, LinkedHashMap<String, Long> amounts) throws InvalidEntryException {
        super(date, description, category, amount, paidBy);
        if (amounts == null || amounts.isEmpty()) {
            throw new InvalidEntryException("Select at least one person to split with.");
        }

        long total = 0;
        for (String name : amounts.keySet()) {
            if (amounts.get(name) < 0) {
                throw new InvalidEntryException("The amount for " + name + " cannot be negative.");
            }
            if (amounts.get(name) > amount) throw new InvalidEntryException("A share exceeds the bill.");
            total += amounts.get(name);
        }
        if (total != amount) {
            throw new InvalidEntryException("The amounts add up to " + Money.format(total)
                    + " but the bill is " + Money.format(amount) + ".");
        }
        this.amounts = new LinkedHashMap<>(amounts);
    }

    @Override
    public LinkedHashMap<String, Long> getShares() {
        // a copy, so the original cannot be changed from outside
        return new LinkedHashMap<>(amounts);
    }

    @Override
    public String getSplitLabel() {
        return "Exact";
    }

    @Override
    public String toFileLine() {
        StringBuilder sb = new StringBuilder();
        for (String name : amounts.keySet()) {
            if (sb.length() > 0) {
                sb.append(",");
            }
            sb.append(name).append(":").append(Money.plain(amounts.get(name)));
        }
        return fileLineStart("EXACT") + SEPARATOR + sb;
    }
}
