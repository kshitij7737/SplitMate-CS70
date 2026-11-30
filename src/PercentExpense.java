import java.time.LocalDate;
import java.util.LinkedHashMap;

/**
 * Each person owes a percentage of the bill. The percentages have to add up to 100.
 * Shares are rounded to the nearest paisa, and any difference goes to the biggest share.
 *
 * @author Kshitij Taluja
 */
public class PercentExpense extends Expense {

    private final LinkedHashMap<String, Double> percents;
    public PercentExpense(LocalDate date, String description, Category category, long amount,
            String paidBy, LinkedHashMap<String, Double> percents) throws InvalidEntryException {
        super(date, description, category, amount, paidBy);
        if (percents == null || percents.isEmpty()) {
            throw new InvalidEntryException("Select at least one person to split with.");
        }
        // Work in hundredths of a percent so the check for 100% is exact
        long totalHundredths = 0;
        for (String name : percents.keySet()) {
            double p = percents.get(name);
            if (Double.isNaN(p) || Double.isInfinite(p)) {
                throw new InvalidEntryException("The percentage for " + name + " is not a number.");
            }
            if (p < 0) {
                throw new InvalidEntryException("The percentage for " + name
                         + " cannot be negative.");
            }
            long hundredths = Math.round(p * 100);
            if (Math.abs(hundredths - p * 100) > 1e-6) {
                throw new InvalidEntryException("Percentages can have at most 2 decimal places.");
            }
            totalHundredths += hundredths;
        }
        if (totalHundredths != 10000) {
            String total = String.format("%.2f", totalHundredths / 100.0);
            throw new InvalidEntryException("The percentages add up to " + total
                    + "%. They must add up to 100%.");
        }
        this.percents = new LinkedHashMap<>(percents);
    }

    @Override

    public LinkedHashMap<String, Long> getShares() {
        LinkedHashMap<String, Long> shares = new LinkedHashMap<>();
        long assigned = 0;
        String largest = null;
        for (String name : percents.keySet()) {
            long share = Math.round(getAmount() * percents.get(name) / 100.0);
            shares.put(name, share);
            assigned += share;
            if (largest == null || share > shares.get(largest)) {
                largest = name;
            }
        }
        // Give the rounding difference (at most a few paise) to the person with the largest share,
        // so nobody can end up with a share below zero
        shares.put(largest, shares.get(largest) + (getAmount() - assigned));
        return shares;
    }

    @Override
    public String getSplitLabel() {
        return "Percent";
    }

    @Override
    public String toFileLine() {
        StringBuilder sb = new StringBuilder();
        for (String name : percents.keySet()) {
            if (sb.length() > 0) {
                sb.append(",");
            }
            sb.append(name).append(":").append(String.format("%.2f", percents.get(name)));
        }
        return fileLineStart("PERCENT") + SEPARATOR + sb;
    }
}
