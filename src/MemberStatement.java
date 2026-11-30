import java.util.ArrayList;
import java.util.List;

/** Reconciles one member's ledger using the same shares as group settlement. */
public final class MemberStatement {
    public record Line(Transaction transaction, long paid, long allocated, long balance) {}

    public static List<Line> forMember(Group group, String name) {
        List<Line> result = new ArrayList<>();
        long running = 0;
        for (Transaction t : group.getTransactions()) {
            if (!t.involves(name)) continue;
            long paid = name.equals(t.getPaidBy()) ? t.getAmount() : 0;
            long allocated = t.getShares().getOrDefault(name, 0L);
            running += paid - allocated;
            result.add(new Line(t, paid, allocated, running));
        }
        return List.copyOf(result);
    }

    private MemberStatement() {}
}
