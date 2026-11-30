import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;

/**
 * Splits the bill equally between the people selected.
 * If it doesn't divide exactly (Rs. 100 between 3 people), the extra paise go one each
 * to the first people in the list, so the shares are 33.34, 33.33 and 33.33.
 *
 * @author Kshitij Taluja
 */
public class EqualExpense extends Expense {

    private final ArrayList<String> participants;

    public EqualExpense(LocalDate date, String description, Category category, long amount,
            String paidBy, ArrayList<String> participants) throws InvalidEntryException {
        super(date, description, category, amount, paidBy);
        if (participants == null || participants.isEmpty()) {
            throw new InvalidEntryException("Select at least one person to split with.");
        }
        for (int i = 0; i < participants.size(); i++) {
            if (participants.indexOf(participants.get(i)) != i) {
                throw new InvalidEntryException(participants.get(i) + " is selected twice.");
            }
        }
        this.participants = new ArrayList<>(participants);
    }

    @Override
    public LinkedHashMap<String, Long> getShares() {
        LinkedHashMap<String, Long> shares = new LinkedHashMap<>();
        long each = getAmount() / participants.size();
        long leftover = getAmount() % participants.size();
        for (int i = 0; i < participants.size(); i++) {
            long share = each;
            if (i < leftover) {
                share++;   // one extra paisa for the first few people
            }
            shares.put(participants.get(i), share);
        }
        return shares;
    }
    @Override
    public String getSplitLabel() {
        return "Equal (" + participants.size() + ")";
    }

    @Override
    public String toFileLine() {
        return fileLineStart("EQUAL") + SEPARATOR + String.join(",", participants);
    }
}
