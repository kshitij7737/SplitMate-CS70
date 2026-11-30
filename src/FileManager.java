import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * Saves the group to a text file and loads it back, and exports a summary.
 *
 * Each line of the file is one entry, with the fields separated by |, for example:
 *   MEMBER|Aman
 *   EQUAL|2026-11-20|Groceries|GROCERIES|1200.00|Aman|Aman,Riya,Kabir,Neha
 *
 * @author Kshitij Taluja
 */
public class FileManager {

    private static final String HEADER = "SPLITMATE|1";

    private final File file;

    public FileManager(String fileName) {
        this.file = new File(fileName);
    }

    public File getFile() {
        return file;
    }

    // Saves to a temporary file first, then replaces the real file with it.
    // That way, if the app closes halfway through saving, the old file is still fine.
    public void save(Group group) throws IOException {
        File temp = Files.createTempFile(file.getAbsoluteFile().getParentFile().toPath(),
                "splitmate-", ".tmp").toFile();
        try {
        PrintWriter out = new PrintWriter(temp, "UTF-8");
        try {
            out.println(HEADER);
            out.println("GROUP" + Storable.SEPARATOR + group.getName());

            // Members and transactions both implement Storable, so they can go in one list
            // and be saved in one loop without checking what type each one is
            ArrayList<Storable> entries = new ArrayList<>();
            entries.addAll(group.getMembers());
            entries.addAll(group.getTransactions());
            for (Storable entry : entries) {
                out.println(entry.toFileLine());
            }
        } finally {
            out.close();
        }
        if (out.checkError()) throw new IOException("Could not write the complete group.");
        try {
            Files.move(temp.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (java.nio.file.AtomicMoveNotSupportedException ex) {
            Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        } finally {
            Files.deleteIfExists(temp.toPath());
        }
    }

    // Loads the group from the file.
    public Group load() throws IOException {
        if (!file.exists()) {
            return null;
        }

        Group group = null;
        int lineNumber = 0;
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8));
        try {
            String line = reader.readLine();
            if (line == null || !line.equals(HEADER)) {
                throw new IOException("This is not a SplitMate save file.");
            }
            lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] f = line.split("\\|", -1);
                if (f[0].equals("GROUP")) {
                    need(f, 2);
                    if (group != null) throw new IOException("Duplicate group header.");
                    group = new Group(f[1]);
                } else if (group == null) {
                    throw new IOException("The group name is missing.");
                } else {
                    readEntry(group, f);
                }
            }
            if (group == null) {
                throw new IOException("The group name is missing.");
            }
            return group;
        } catch (InvalidEntryException | IOException e) {
            if (lineNumber == 0) {
                // the first line was wrong, so it isn't a SplitMate file at all

            throw new IOException(e.getMessage());
        }
        // A wrong number, a wrong date or a broken rule all mean the file is damaged
        throw new IOException("The save file is damaged on line " + lineNumber + ": "
                + e.getMessage());
    } finally {
        // Runs whether loading worked or not, so the file is always closed
        reader.close();
    }
}

// Turns one line of the file back into a member or transaction
private void readEntry(Group group, String[] f) throws IOException, InvalidEntryException {
    switch (f[0]) {
        case "MEMBER":
            need(f, 2);
            group.addMember(f[1]);
            break;
        case "EQUAL": {
            need(f, 7);
            ArrayList<String> people = new ArrayList<>();
            for (String p : f[6].split(",")) {
                 people.add(p);
            }
            group.addTransaction(new EqualExpense(date(f[1]), f[2], category(f[3]),
                     money(f[4]), f[5], people));
            break;
        }
        case "EXACT": {
            need(f, 7);
            LinkedHashMap<String, Long> amounts = new LinkedHashMap<>();
            for (String[] pair : pairs(f[6])) {
                 amounts.put(pair[0], money(pair[1]));
            }
            group.addTransaction(new ExactExpense(date(f[1]), f[2], category(f[3]),
                     money(f[4]), f[5], amounts));
            break;
        }
        case "PERCENT": {
            need(f, 7);
            LinkedHashMap<String, Double> percents = new LinkedHashMap<>();
            for (String[] pair : pairs(f[6])) {
                 percents.put(pair[0], number(pair[1]));
            }
            group.addTransaction(new PercentExpense(date(f[1]), f[2], category(f[3]),
                     money(f[4]), f[5], percents));
            break;
        }
        case "PAYMENT":
            need(f, 5);
            group.addTransaction(new Payment(date(f[1]), f[2], f[3],
                     money(f[4])));
            break;
        default:
            throw new IOException("Unknown entry \"" + f[0] + "\".");
    }
}

// Reads a number from the file, with a clear message if it is not one
private double number(String text) throws IOException {
    try {
        return Double.parseDouble(text);
    } catch (NumberFormatException e) {
        throw new IOException("\"" + text + "\" is not a number.");
    }
}

private long money(String text) throws IOException {
    try {
        long paise = new java.math.BigDecimal(text).movePointRight(2).longValueExact();
        if (paise < 0 || paise > Money.MAX_PAISE) throw new ArithmeticException();
        return paise;
    } catch (NumberFormatException | ArithmeticException ex) {
        throw new IOException("Invalid monetary value: " + text);
    }
}

private LocalDate date(String text) throws IOException {
    try {
        return LocalDate.parse(text);
    } catch (DateTimeParseException e) {
        throw new IOException("\"" + text + "\" is not a valid date.");
    }
}

private Category category(String text) throws IOException {
    for (Category c : Category.values()) {
        if (c.name().equals(text)) {
            return c;
        }
    }
    throw new IOException("\"" + text + "\" is not a known category.");
}

    // Checks that a line has the right number of fields
    private void need(String[] fields, int count) throws IOException {
        if (fields.length != count) {
            throw new IOException("Expected " + count + " fields but found " + fields.length + ".");
        }
    }

    // Splits "Aman:300.00,Riya:200.00" into {"Aman","300.00"} and {"Riya","200.00"}
    private ArrayList<String[]> pairs(String text) throws IOException {
        ArrayList<String[]> result = new ArrayList<>();
        java.util.HashSet<String> names = new java.util.HashSet<>();
        for (String item : text.split(",", -1)) {
            String[] pair = item.split(":");
            if (pair.length != 2) {
                throw new IOException("\"" + item + "\" should look like Name:amount.");
            }
            if (!names.add(pair[0])) throw new IOException("Repeated participant: " + pair[0]);
            result.add(pair);
        }
        return result;
    }

    // Writes a summary (balances, payments to make, spending by category) that can be
    // shared with the group on WhatsApp.
    public void exportSummary(Group group, File target) throws IOException {
        DateTimeFormatter stamp = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
        PrintWriter out = new PrintWriter(target, "UTF-8");
        try {
            out.println("SPLITMATE SUMMARY: " + group.getName());
            out.println("Generated on " + LocalDateTime.now().format(stamp));
            out.println("==================================================");
            out.println();
            out.println("Total spent: " + Money.format(group.getTotalSpent())
                    + " across " + group.getExpenseCount() + " expenses");
            out.println();

            out.println("BALANCES");
            LinkedHashMap<String, Long> balances = group.getBalances();
            for (String name : balances.keySet()) {
                long b = balances.get(name);
                String amount = Money.format(Math.abs(b));
                out.printf(" %-20s %15s %s%n", name, amount, Group.statusOf(b));
            }
            out.println();

            out.println("TO SETTLE UP");
            ArrayList<Settlement> settlements = group.getSettlements();
            if (settlements.isEmpty()) {
                out.println(" Everyone is settled.");
            }
            for (int i = 0; i < settlements.size(); i++) {
                out.println(" " + (i + 1) + ". " + settlements.get(i));
            }
            out.println();

            out.println("SPENDING BY CATEGORY");
            HashMap<Category, Long> byCategory = group.getSpendingByCategory();
            for (Category c : Category.values()) {
                if (byCategory.containsKey(c)) {
                    out.printf(" %-20s %15s%n", c.getLabel(), Money.format(byCategory.get(c)));
                }
            }
        } finally {
            out.close();
        }
    }
}
