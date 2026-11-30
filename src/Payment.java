import java.time.LocalDate;
import java.util.LinkedHashMap;

/**
 * One member paying another member back.
 *
 * @author Kshitij Taluja
 */
public class Payment extends Transaction {

    private final String paidTo;

    public Payment(LocalDate date, String paidBy, String paidTo,
            long amount) throws InvalidEntryException {
        super(date, amount, paidBy);
        if (paidTo == null || paidTo.isEmpty()) {
            throw new InvalidEntryException("Choose who receives the payment.");
        }
        if (paidBy.equals(paidTo)) {
            throw new InvalidEntryException("A person cannot pay themselves.");
        }
        this.paidTo = paidTo;
    }

    public String getPaidTo() {
        return paidTo;
    }

    @Override
    public LinkedHashMap<String, Long> getShares() {
        LinkedHashMap<String, Long> shares = new LinkedHashMap<>();
        shares.put(paidTo, getAmount());
        return shares;
    }

    @Override
    public String getDescription() {
        return getPaidBy() + " paid " + paidTo;
    }

    @Override
    public String getSplitLabel() {
        return "Payment";
    }

    @Override
    public String toFileLine() {

        return "PAYMENT" + SEPARATOR + getDate() + SEPARATOR + getPaidBy() + SEPARATOR + paidTo
                + SEPARATOR + Money.plain(getAmount());
    }
}
