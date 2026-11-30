/**
 * One suggested payment on the Settle Up tab: who pays whom and how much.
 *
 * @author Kshitij Taluja
 */
public class Settlement {

    private final String from;
    private final String to;
    private final long amount;    // in paise

    public Settlement(String from, String to, long amount) {
        this.from = from;
        this.to = to;
        this.amount = amount;
    }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
    }

    public long getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return from + " pays " + to + "     " + Money.format(amount);
    }
}
