import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/** End-to-end reconciliation of the sample trip, including a disk round trip. */
public final class DemoTest {
    public static void main(String[] args) throws Exception {
        var percentages = new java.util.LinkedHashMap<String, Double>();
        for (int i = 1; i <= 10; i++) percentages.put("Member " + i, 10.0);
        var tiny = new PercentExpense(LocalDate.now(), "Rounding", Category.OTHER, 5,
                "Member 1", percentages).getShares();
        require(tiny.values().stream().allMatch(v -> v == 0 || v == 1), "Nonnegative shares");
        require(tiny.values().stream().mapToLong(Long::longValue).sum() == 5, "Five paise conserved");
        Group group = Demo.trip(LocalDate.now());
        Path file = Files.createTempFile("splitmate-check-", ".txt");
        try {
            FileManager storage = new FileManager(file.toString());
            storage.save(group);
            group = storage.load();
            require(group.getTotalSpent() == 720000, "Total after reload");
            require(group.getBalances().get("Kshitij") == 280000, "Kshitij's closing balance");
            for (Member m : group.getMembers()) {
                var lines = MemberStatement.forMember(group, m.getName());
                long closing = lines.get(lines.size() - 1).balance();
                require(closing == group.getBalances().get(m.getName()), "Statement reconciliation");
            }
            var payments = group.getSettlements();
            require(payments.size() == 2, "Two payments");
            for (Settlement payment : payments) group.addTransaction(payment);
            require(group.getBalances().values().stream().allMatch(v -> v == 0), "Everyone settled");
            require(group.getTotalSpent() == 720000, "Repayments excluded from spending");
            System.out.println("PASS demo persistence, statements, and full settlement");
        } finally {
            Files.deleteIfExists(file);
        }
    }

    private static void require(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
    }
}
