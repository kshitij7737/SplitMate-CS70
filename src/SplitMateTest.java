import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Test cases for SplitMate. Run with: java SplitMateTest
 * Each test prints PASS or FAIL. They test the classes directly, without the window.
 *
 * @author Kshitij Taluja
 */
public class SplitMateTest {

    private static int passed = 0;
    private static int failed = 0;
    private static final LocalDate TODAY = LocalDate.now();

    public static void main(String[] args) {
        System.out.println("SplitMate test run");
        System.out.println("------------------------------------------------------------");

        // splitting
        testEqualSplit();
        testEqualSplitLeftoverPaise();
        testExactSplit();
        testPercentSplit();
        testPercentRounding();

        // wrong input
        testNegativeAmount();
        testZeroAmount();
        testPercentNot100();
        testExactWrongTotal();
        testFutureDate();
        testEmptyDescription();
        testDuplicateMember();
        testReservedCharacter();
        testUnknownMember();
        testRemoveMember();
        testPayYourself();
        testReadingAmounts();

        // balances and settling up
        testBalancesAddToZero();
        testDemoBalances();
        testNumberOfPayments();
        testSettlingClearsDebts();
        testCategoryTotals();

        // files
        testSaveAndLoad();
        testDamagedFile();
        testWrongFileType();
        testExportSummary();

        // edge cases
        testNoNegativeShares();
        testPaybacksTracked();
        testDateOrder();

        System.out.println("------------------------------------------------------------");
        int total = passed + failed;
        System.out.println(passed + " passed, " + failed + " failed, " + total + " total");
        if (failed > 0) throw new AssertionError("One or more tests failed.");
    }

    // ---------------- Splitting ----------------

    static void testEqualSplit() {
        String name = "Equal split of Rs. 1200 between 4 people";
        try {
            EqualExpense e = new EqualExpense(TODAY, "Groceries", Category.GROCERIES, 120000,

                "Aman",
                names("Aman", "Riya", "Kabir", "Neha"));
        boolean ok = true;
        for (long share : e.getShares().values()) {
            if (share != 30000) {
                ok = false;
            }
        }
        result("TC01", name, ok, "each share should be Rs. 300.00");
    } catch (Exception e) {
        result("TC01", name, false, "unexpected error: " + e.getMessage());
    }
}

static void testEqualSplitLeftoverPaise() {
    String name = "Equal split of Rs. 100 between 3 loses no paise";
    try {
        EqualExpense e = new EqualExpense(TODAY, "Snacks", Category.FOOD, 10000, "Aman",
                names("Aman", "Riya", "Kabir"));
        LinkedHashMap<String, Long> s = e.getShares();
        boolean ok = s.get("Aman") == 3334 && s.get("Riya") == 3333 && s.get("Kabir") == 3333
                && sum(s) == 10000;
        result("TC02", name, ok, "shares should be 33.34, 33.33, 33.33");
    } catch (Exception e) {
        result("TC02", name, false, "unexpected error: " + e.getMessage());
    }
}

static void testExactSplit() {
    String name = "Exact split of Rs. 500 as 300 + 200";
    try {
        ExactExpense e = new ExactExpense(TODAY, "Pizza", Category.FOOD, 50000, "Neha",
                longs("Riya", 30000, "Kabir", 20000));
        boolean ok = e.getShares().get("Riya") == 30000 && e.getShares().get("Kabir") == 20000;
        result("TC03", name, ok, "wrong shares");
    } catch (Exception e) {
        result("TC03", name, false, "unexpected error: " + e.getMessage());
    }
}

static void testPercentSplit() {
    String name = "Percentage split of Rs. 800 as 25% and 75%";
    try {
        PercentExpense e = new PercentExpense(TODAY, "Wifi", Category.RENT_BILLS, 80000, "Riya",
                doubles("Aman", 25, "Kabir", 75));
        boolean ok = e.getShares().get("Aman") == 20000 && e.getShares().get("Kabir") == 60000;
        result("TC04", name, ok, "wrong shares");
    } catch (Exception e) {
        result("TC04", name, false, "unexpected error: " + e.getMessage());
    }
}

static void testPercentRounding() {
    String name = "33.33% + 33.33% + 33.34% of Rs. 10 adds up exactly";
    try {
        LinkedHashMap<String, Double> p = doubles("Aman", 33.33, "Riya", 33.33);
        p.put("Kabir", 33.34);
        PercentExpense e = new PercentExpense(TODAY, "Chai", Category.FOOD, 1000, "Aman", p);
        result("TC05", name, sum(e.getShares()) == 1000, "shares should add up to Rs. 10.00");
    } catch (Exception e) {
        result("TC05", name, false, "unexpected error: " + e.getMessage());
    }
}

// ---------------- Wrong input ----------------
// Each of these should throw an InvalidEntryException with the right message.

static void testNegativeAmount() {
    String name = "Negative amount is rejected";
    try {
        new EqualExpense(TODAY, "Snacks", Category.FOOD, -5000, "Aman", names("Aman", "Riya"));
        result("TC06", name, false, "no error was thrown");
    } catch (InvalidEntryException e) {
        result("TC06", name, e.getMessage().contains("more than 0"),
                "wrong message: " + e.getMessage());
    }
}

static void testZeroAmount() {
    String name = "Zero amount is rejected";
    try {
        new EqualExpense(TODAY, "Snacks", Category.FOOD, 0, "Aman", names("Aman", "Riya"));
        result("TC07", name, false, "no error was thrown");
    } catch (InvalidEntryException e) {
        result("TC07", name, e.getMessage().contains("more than 0"),
                "wrong message: " + e.getMessage());
    }

}

static void testPercentNot100() {
    String name = "Percentages adding up to 80% are rejected";
    try {
        new PercentExpense(TODAY, "Rent", Category.RENT_BILLS, 1000000, "Riya",
                doubles("Aman", 40, "Riya", 40));
        result("TC08", name, false, "no error was thrown");
    } catch (InvalidEntryException e) {
        result("TC08", name, e.getMessage().contains("must add up to 100%"),
                "wrong message: " + e.getMessage());
    }
}

static void testExactWrongTotal() {
    String name = "Exact amounts not matching the bill are rejected";
    try {
        new ExactExpense(TODAY, "Movie", Category.ENTERTAINMENT, 60000, "Neha",
                longs("Neha", 20000, "Kabir", 20000));
        result("TC09", name, false, "no error was thrown");
    } catch (InvalidEntryException e) {
        result("TC09", name, e.getMessage().contains("but the bill is"),
                "wrong message: " + e.getMessage());
    }
}

static void testFutureDate() {
    String name = "A date in the future is rejected";
    try {
        new EqualExpense(TODAY.plusDays(1), "Cab", Category.TRAVEL, 40000, "Aman",
                names("Aman", "Riya"));
        result("TC10", name, false, "no error was thrown");
    } catch (InvalidEntryException e) {
        result("TC10", name, e.getMessage().contains("future"),
                "wrong message: " + e.getMessage());
    }
}

static void testEmptyDescription() {
    String name = "An empty description is rejected";
    try {
        new EqualExpense(TODAY, "    ", Category.OTHER, 40000, "Aman", names("Aman", "Riya"));
        result("TC11", name, false, "no error was thrown");
    } catch (InvalidEntryException e) {
        result("TC11", name, e.getMessage().contains("description"),
                "wrong message: " + e.getMessage());
    }
}

static void testDuplicateMember() {
    String name = "Duplicate member name is rejected (any capitalisation)";
    Group g = sampleGroup();
    try {
        g.addMember("aman");
        result("TC12", name, false, "no error was thrown");
    } catch (InvalidEntryException e) {
        boolean ok = e.getMessage().contains("already in the group")
                && g.getMembers().size() == 4;
        result("TC12", name, ok, "group should still have 4 members");
    }
}

static void testReservedCharacter() {
    String name = "Member name with a reserved character is rejected";
    try {
        sampleGroup().addMember("Ravi|Kumar");
        result("TC13", name, false, "no error was thrown");
    } catch (InvalidEntryException e) {
        result("TC13", name, e.getMessage().contains("cannot contain"),
                "wrong message: " + e.getMessage());
    }
}

static void testUnknownMember() {
    String name = "Expense involving someone outside the group is rejected";
    Group g = sampleGroup();
    try {
        g.addTransaction(new EqualExpense(TODAY, "Lunch", Category.FOOD, 30000, "Aman",
                names("Aman", "Zoya")));
        result("TC14", name, false, "no error was thrown");
    } catch (InvalidEntryException e) {
        result("TC14", name, e.getMessage().contains("not in the group"),
                "wrong message: " + e.getMessage());
    }
}

static void testRemoveMember() {

    String name = "Only members with no expenses can be removed";
    Group g = sampleGroup();
    try {
        g.addTransaction(new EqualExpense(TODAY, "Tea", Category.FOOD, 8000, "Riya",
                names("Riya", "Neha")));
    } catch (InvalidEntryException e) {
        result("TC15", name, false, "unexpected error: " + e.getMessage());
        return;
    }
    boolean nehaBlocked = false;
    try {
        g.removeMember("Neha");
    } catch (InvalidEntryException e) {
        nehaBlocked = e.getMessage().contains("cannot be removed");
    }
    try {
        g.removeMember("Aman");
        result("TC15", name, nehaBlocked && g.getMembers().size() == 3,
                "Neha should be blocked and Aman removed");
    } catch (InvalidEntryException e) {
        result("TC15", name, false, "Aman should have been removed");
    }
}

static void testPayYourself() {
    String name = "A member cannot pay themselves";
    try {
        new Payment(TODAY, "Aman", "Aman", 10000);
        result("TC16", name, false, "no error was thrown");
    } catch (InvalidEntryException e) {
        result("TC16", name, e.getMessage().contains("cannot pay themselves"),
                "wrong message: " + e.getMessage());
    }
}

static void testReadingAmounts() {
    String name = "Amount input is read correctly";
    boolean ok;
    try {
        ok = Money.parse("1,250.50", "Amount") == 125050;
    } catch (InvalidEntryException e) {
        ok = false;
    }
    // these should all be rejected
    ok = ok && isRejected("12.345", "2 decimal places");
    ok = ok && isRejected("abc", "must be a number");
    ok = ok && isRejected("1e3", "must be a number");
    ok = ok && isRejected("NaN", "must be a number");
    result("TC17", name, ok, "1,250.50 should be accepted and the others rejected");
}

// ---------------- Balances and settling up ----------------

static void testBalancesAddToZero() {
    String name = "All balances always add up to zero";
    long total = 0;
    for (long b : demoGroup().getBalances().values()) {
        total += b;
    }
    result("TC18", name, total == 0, "balances add up to " + total + " paise instead of 0");
}

static void testDemoBalances() {
    String name = "Demo data gives the expected balances";
    LinkedHashMap<String, Long> b = demoGroup().getBalances();
    boolean ok = b.get("Aman") == 58000 && b.get("Riya") == 20000 && b.get("Kabir") == -98000
            && b.get("Neha") == 20000;
    result("TC19", name, ok, "got " + b);
}

static void testNumberOfPayments() {
    String name = "Settle Up needs at most (members - 1) payments";
    ArrayList<Settlement> s = demoGroup().getSettlements();
    boolean ok = s.size() <= 3 && s.get(0).getFrom().equals("Kabir")
            && s.get(0).getTo().equals("Aman") && s.get(0).getAmount() == 58000;
    result("TC20", name, ok,
            "expected 3 or fewer payments, starting with Kabir pays Aman Rs. 580");
}

static void testSettlingClearsDebts() {
    String name = "Recording every suggested payment settles the group";
    Group g = demoGroup();
    try {
        for (Settlement s : g.getSettlements()) {
            g.addTransaction(s);   // the overloaded addTransaction(Settlement)
        }
    } catch (InvalidEntryException e) {

        result("TC21", name, false, "unexpected error: " + e.getMessage());
        return;
    }
    boolean ok = g.getSettlements().isEmpty();
    for (long b : g.getBalances().values()) {
        if (b != 0) {
            ok = false;
        }
    }
    result("TC21", name, ok, "every balance should be 0");
}

static void testCategoryTotals() {
    String name = "Spending by category and total spent";
    Group g = demoGroup();
    HashMap<Category, Long> c = g.getSpendingByCategory();
    boolean ok = c.get(Category.GROCERIES) == 120000 && c.get(Category.FOOD) == 50000
            && c.get(Category.RENT_BILLS) == 80000 && g.getTotalSpent() == 250000;
    result("TC22", name, ok, "wrong totals " + c);
}

// ---------------- Files ----------------

static void testSaveAndLoad() {
    String name = "Saving and loading gives back the same data";
    try {
        File f = tempFile();
        Group g = demoGroup();
        g.addTransaction(new Payment(TODAY, "Kabir", "Aman", 58000));
        new FileManager(f.getPath()).save(g);
        List<String> first = Files.readAllLines(f.toPath());
        Group loaded = new FileManager(f.getPath()).load();
        new FileManager(f.getPath()).save(loaded);
        List<String> second = Files.readAllLines(f.toPath());
        f.delete();
        boolean ok = first.equals(second) && loaded.getBalances().equals(g.getBalances());
        result("TC23", name, ok, "the data changed after saving and loading");
    } catch (Exception e) {
        result("TC23", name, false, "unexpected error: " + e.getMessage());
    }
}

static void testDamagedFile() {
    String name = "A damaged save file is reported with its line number";
    try {
        File f = tempFile();
        writeFile(f, "SPLITMATE|1\nGROUP|Trip\nMEMBER|Aman\nMEMBER|Riya\n"
                + "EQUAL|2026-11-01|Fuel|TRAVEL|abc|Aman|Aman,Riya\n");
        try {
            new FileManager(f.getPath()).load();
            result("TC24", name, false, "no error was thrown");
        } catch (IOException e) {
            result("TC24", name, e.getMessage().contains("line 5"),
                    "wrong message: " + e.getMessage());
        }
        f.delete();
    } catch (IOException e) {
        result("TC24", name, false, "could not make the test file");
    }
}

static void testWrongFileType() {
    String name = "A file that is not a SplitMate file is rejected";
    try {
        File f = tempFile();
        writeFile(f, "hello world\n");
        try {
            new FileManager(f.getPath()).load();
            result("TC25", name, false, "no error was thrown");
        } catch (IOException e) {
            result("TC25", name, e.getMessage().contains("not a SplitMate save file"),
                    "wrong message: " + e.getMessage());
        }
        f.delete();
    } catch (IOException e) {
        result("TC25", name, false, "could not make the test file");
    }
}

static void testExportSummary() {
    String name = "Exported summary lists the payments to make";
    try {
        File f = tempFile();
        new FileManager("unused.txt").exportSummary(demoGroup(), f);
        String text = new String(Files.readAllBytes(f.toPath()), "UTF-8");
        f.delete();
        result("TC26", name, text.matches("(?s).*Kabir pays Aman\\s+Rs\\. 580\\.00.*"),

                "summary is missing the first payment");
    } catch (IOException e) {
        result("TC26", name, false, "unexpected error: " + e.getMessage());
    }
}

// ---------------- Edge cases ----------------

static void testNoNegativeShares() {
    String name = "Percentage rounding never gives a negative share";
    try {
        LinkedHashMap<String, Double> p = doubles("Aman", 50, "Riya", 50);
        p.put("Kabir", 0.0);
        PercentExpense e = new PercentExpense(TODAY, "Toffees", Category.FOOD, 101, "Aman", p);
        boolean ok = sum(e.getShares()) == 101;
        for (long share : e.getShares().values()) {
            if (share < 0) {
                ok = false;
            }
        }
        result("TC27", name, ok, "a share is below zero: " + e.getShares());
    } catch (Exception e) {
        result("TC27", name, false, "unexpected error: " + e.getMessage());
    }
}

static void testPaybacksTracked() {
    String name = "Paybacks sent and received are tracked separately";
    try {
        Group g = demoGroup();
        g.addTransaction(new Payment(TODAY, "Kabir", "Aman", 58000));
        boolean ok = g.getPaymentsSentBy("Kabir") == 58000
                && g.getPaymentsReceivedBy("Aman") == 58000
                && g.getPaymentsSentBy("Aman") == 0 && g.getBalances().get("Aman") == 0;
        result("TC28", name, ok, "wrong payback totals");
    } catch (Exception e) {
        result("TC28", name, false, "unexpected error: " + e.getMessage());
    }
}

static void testDateOrder() {
    String name = "Transactions are kept in date order";
    try {
        Group g = sampleGroup();
        g.addTransaction(new EqualExpense(TODAY, "Dinner", Category.FOOD, 90000, "Aman",
                names("Aman", "Riya", "Kabir")));
        g.addTransaction(new EqualExpense(TODAY.minusDays(3), "Movie", Category.ENTERTAINMENT,
                60000, "Riya", names("Riya", "Neha")));
        g.addTransaction(new EqualExpense(TODAY, "Dessert", Category.FOOD, 30000, "Neha",
                names("Neha", "Kabir")));
        ArrayList<Transaction> list = g.getTransactions();
        boolean ok = list.get(0).getDescription().equals("Movie")
                && list.get(1).getDescription().equals("Dinner")
                && list.get(2).getDescription().equals("Dessert");
        result("TC29", name, ok, "expected Movie, Dinner, Dessert");
    } catch (Exception e) {
        result("TC29", name, false, "unexpected error: " + e.getMessage());
    }
}

// ---------------- Test data ----------------

static Group sampleGroup() {
    try {
        Group g = new Group("Room 204");
        g.addMember("Aman");
        g.addMember("Riya");
        g.addMember("Kabir");
        g.addMember("Neha");
        return g;
    } catch (InvalidEntryException e) {
        throw new RuntimeException("test data is wrong: " + e.getMessage());
    }
}

// The same three expenses used in the report and the demo
static Group demoGroup() {
    try {
        Group g = sampleGroup();
        g.addTransaction(new EqualExpense(TODAY, "Groceries", Category.GROCERIES, 120000,
                "Aman",
                names("Aman", "Riya", "Kabir", "Neha")));
        g.addTransaction(new ExactExpense(TODAY, "Pizza night", Category.FOOD, 50000, "Neha",
                longs("Riya", 30000, "Kabir", 20000)));
        g.addTransaction(new PercentExpense(TODAY, "Wifi bill", Category.RENT_BILLS, 80000,
                "Riya",
                doubles("Aman", 40, "Kabir", 60)));

            return g;
        } catch (InvalidEntryException e) {
            throw new RuntimeException("test data is wrong: " + e.getMessage());
        }
    }

    // ---------------- Helpers ----------------

    static void result(String id, String name, boolean ok, String reasonIfFailed) {
        if (ok) {
            passed++;
            System.out.println("PASS " + id + " " + name);
        } else {
            failed++;
            System.out.println("FAIL " + id + " " + name);
            System.out.println("        -> " + reasonIfFailed);
        }
    }

    // True if Money.parse rejects the text with the expected message
    static boolean isRejected(String text, String expectedMessage) {
        try {
            Money.parse(text, "Amount");
            return false;
        } catch (InvalidEntryException e) {
            return e.getMessage().contains(expectedMessage);
        }
    }

    static ArrayList<String> names(String a, String b) {
        ArrayList<String> list = new ArrayList<>();
        list.add(a);
        list.add(b);
        return list;
    }

    static ArrayList<String> names(String a, String b, String c) {
        ArrayList<String> list = names(a, b);
        list.add(c);
        return list;
    }

    static ArrayList<String> names(String a, String b, String c, String d) {
        ArrayList<String> list = names(a, b, c);
        list.add(d);
        return list;
    }

    static LinkedHashMap<String, Long> longs(String a, long x, String b, long y) {
        LinkedHashMap<String, Long> m = new LinkedHashMap<>();
        m.put(a, x);
        m.put(b, y);
        return m;
    }

    static LinkedHashMap<String, Double> doubles(String a, double x, String b, double y) {
        LinkedHashMap<String, Double> m = new LinkedHashMap<>();
        m.put(a, x);
        m.put(b, y);
        return m;
    }

    static long sum(LinkedHashMap<String, Long> map) {
        long total = 0;
        for (long v : map.values()) {
            total += v;
        }
        return total;
    }

    static File tempFile() throws IOException {
        File f = File.createTempFile("splitmate_test", ".txt");
        f.deleteOnExit();
        return f;
    }

    static void writeFile(File f, String text) throws IOException {
        PrintWriter out = new PrintWriter(f, "UTF-8");
        out.print(text);
        out.close();
    }
}
