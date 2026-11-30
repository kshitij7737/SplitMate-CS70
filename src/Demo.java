import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import javax.swing.JOptionPane;

/** Launches a disposable trip ledger. Each launch starts with identical amounts. */
public final class Demo {
    public static void main(String[] args) {
        Main.main(new String[]{"--demo"});
    }

    static Group trip(LocalDate today) throws InvalidEntryException {
        Group trip = new Group("Jaipur weekend");
        ArrayList<String> names = new ArrayList<>(List.of("Kshitij", "Aanya", "Dev"));
        for (String name : names) trip.addMember(name);
        trip.addTransaction(new EqualExpense(today.minusDays(2), "Guesthouse", Category.TRAVEL,
                540000, "Kshitij", names));
        LinkedHashMap<String, Long> fares = new LinkedHashMap<>();
        fares.put("Aanya", 22000L);
        fares.put("Dev", 38000L);
        trip.addTransaction(new ExactExpense(today.minusDays(1), "Station cab", Category.TRAVEL,
                60000, "Dev", fares));
        LinkedHashMap<String, Double> shares = new LinkedHashMap<>();
        shares.put("Kshitij", 25.0);
        shares.put("Aanya", 35.0);
        shares.put("Dev", 40.0);
        trip.addTransaction(new PercentExpense(today, "Dinner", Category.FOOD, 120000, "Aanya", shares));
        trip.addTransaction(new Payment(today, "Dev", "Kshitij", 50000));
        return trip;
    }

    static void open() {
        try {
            Path dir = Files.createTempDirectory("splitmate-demo-");
            dir.toFile().deleteOnExit();
            Path file = dir.resolve("trip.txt");
            file.toFile().deleteOnExit();
            FileManager store = new FileManager(file.toString());
            Group trip = trip(LocalDate.now());
            store.save(trip);
            new SplitMateApp(trip, store).setTitle("SplitMate | Jaipur weekend (practice session)");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage(), "Could not open demo", JOptionPane.ERROR_MESSAGE);
        }
    }
}
