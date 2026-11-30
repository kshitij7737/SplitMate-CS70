import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * A group of people who share costs (flatmates, a trip etc.) and all their transactions.
 * All the calculations are done here, the window only shows the results.
 *
 * @author Kshitij Taluja
 */
public class Group {

    // Longest group name allowed.
    public static final int MAX_NAME_LENGTH = 30;

    private final String name;
    private final ArrayList<Member> members = new ArrayList<>();
    private final ArrayList<Transaction> transactions = new ArrayList<>();

    public Group(String name) throws InvalidEntryException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidEntryException("Enter a group name.");
        }
        if (name.trim().length() > MAX_NAME_LENGTH) {
            throw new InvalidEntryException("Group name can be at most " + MAX_NAME_LENGTH
                    + " characters.");
        }
        if (name.contains("|")) {
            throw new InvalidEntryException("Group name cannot contain the | character.");
        }
        this.name = name.trim();
    }

    public String getName() {
        return name;
    }

    // Returns a copy, so members can only be changed through addMember and removeMember.

public ArrayList<Member> getMembers() {
    return new ArrayList<>(members);
}

// Returns a copy, in date order, so transactions can only be changed through the methods below.
public ArrayList<Transaction> getTransactions() {
    return new ArrayList<>(transactions);
}

public boolean hasMember(String memberName) {
    for (Member m : members) {
        if (m.getName().equalsIgnoreCase(memberName)) {
            return true;
        }
    }
    return false;
}

// ---------------- Changing the group ----------------

public void addMember(String memberName) throws InvalidEntryException {
    Member member = new Member(memberName);   // the Member constructor checks the name itself
    for (Member m : members) {
        if (m.getName().equalsIgnoreCase(member.getName())) {
            throw new InvalidEntryException(m.getName() + " is already in the group.");
        }
    }
    members.add(member);
}

// A member can only be removed if they are not in any transaction,
// otherwise everyone else's balances would be wrong.
public void removeMember(String memberName) throws InvalidEntryException {
    for (Transaction t : transactions) {
        if (t.involves(memberName)) {
            throw new InvalidEntryException(memberName
                    + " is part of an expense or payment, so they cannot be removed.");
        }
    }
    for (int i = 0; i < members.size(); i++) {
        if (members.get(i).getName().equals(memberName)) {
            members.remove(i);
            return;
        }
    }
    throw new InvalidEntryException(memberName + " is not in the group.");
}

public void addTransaction(Transaction t) throws InvalidEntryException {
    if (!isExactMember(t.getPaidBy())) {
        throw new InvalidEntryException(t.getPaidBy() + " is not in the group.");
    }
    for (String person : t.getShares().keySet()) {
        if (!isExactMember(person)) {
            throw new InvalidEntryException(person + " is not in the group.");
        }
    }
    transactions.add(t);
    // Sort by date (this uses compareTo() in Transaction). Entries with the same date
    // stay in the order they were added.
    Collections.sort(transactions);
}

// Records one of the suggested payments from getSettlements(), dated today.
// This is method overloading: same name as the method above but a different argument type.
public void addTransaction(Settlement s) throws InvalidEntryException {
    addTransaction(new Payment(LocalDate.now(), s.getFrom(), s.getTo(), s.getAmount()));
}

public void removeTransaction(int index) {
    if (index >= 0 && index < transactions.size()) {
        transactions.remove(index);
    }
}

// Same as hasMember, but the case must match too
private boolean isExactMember(String memberName) {
    for (Member m : members) {
        if (m.getName().equals(memberName)) {
            return true;
        }
    }
    return false;
}

// ---------------- Calculations ----------------

// Each member's balance in paise.
// Positive means the group owes them money, negative means they owe the group.
// All the balances together always add up to 0.
public LinkedHashMap<String, Long> getBalances() {
    LinkedHashMap<String, Long> balances = new LinkedHashMap<>();
    for (Member m : members) {
        balances.put(m.getName(), 0L);
    }
    for (Transaction t : transactions) {
        // The payer has given money to the group...
        balances.put(t.getPaidBy(), balances.get(t.getPaidBy()) + t.getAmount());

        // ...and each person with a share has used some of it.
        // getShares() is different for every type of transaction (polymorphism).
        LinkedHashMap<String, Long> shares = t.getShares();
        for (String person : shares.keySet()) {
            balances.put(person, balances.get(person) - shares.get(person));
        }
    }
    return balances;
}

// Total paid by this member for group expenses (paybacks not included).
public long getAmountSpentBy(String memberName) {
    long total = 0;
    for (Transaction t : transactions) {
        if (t instanceof Expense && t.getPaidBy().equals(memberName)) {
            total += t.getAmount();
        }
    }
    return total;
}

// This member's share of all group expenses.
public long getShareOf(String memberName) {
    long total = 0;
    for (Transaction t : transactions) {
        if (t instanceof Expense) {
            total += t.getShares().getOrDefault(memberName, 0L);
        }
    }
    return total;
}

// Total this member has paid back to other members.
public long getPaymentsSentBy(String memberName) {
    long total = 0;
    for (Transaction t : transactions) {
        if (t instanceof Payment && t.getPaidBy().equals(memberName)) {
            total += t.getAmount();
        }
    }
    return total;
}

// Total this member has been paid back by other members.
public long getPaymentsReceivedBy(String memberName) {
    long total = 0;
    for (Transaction t : transactions) {
        if (t instanceof Payment && ((Payment) t).getPaidTo().equals(memberName)) {
            total += t.getAmount();
        }
    }
    return total;
}

// Total spent by the whole group. Paybacks are not spending, so they are left out.
public long getTotalSpent() {
    long total = 0;
    for (Transaction t : transactions) {
        if (t instanceof Expense) {
            total += t.getAmount();
        }
    }
    return total;
}

public int getExpenseCount() {
    int count = 0;
    for (Transaction t : transactions) {
        if (t instanceof Expense) {
            count++;
        }
    }
    return count;
}

    // Total spent in each category. Categories with no spending are not included.
    public HashMap<Category, Long> getSpendingByCategory() {
        HashMap<Category, Long> totals = new HashMap<>();
        for (Transaction t : transactions) {
            if (t instanceof Expense) {
                Category c = ((Expense) t).getCategory();
                totals.put(c, totals.getOrDefault(c, 0L) + t.getAmount());
            }
        }
        return totals;
    }

    // Word shown next to a balance
    public static String statusOf(long balance) {
        if (balance > 0) {
            return "gets back";
        } else if (balance < 0) {
            return "owes";
        } else {
            return "settled";
        }
    }

    // The single most expensive expense, or null if there are none.
    public Expense getLargestExpense() {
        Expense largest = null;
        for (Transaction t : transactions) {
            if (t instanceof Expense && (largest == null || t.getAmount() > largest.getAmount())) {
                largest = (Expense) t;
            }
        }
        return largest;
    }

    // Works out the payments needed to clear every debt in the group.
    // Each round, the person who owes the most pays the person who is owed the most.
    // After each payment at least one of them is at 0, so n people never need more
    // than n - 1 payments.
    public ArrayList<Settlement> getSettlements() {
        LinkedHashMap<String, Long> balances = getBalances();
        ArrayList<Settlement> result = new ArrayList<>();

        while (true) {
            String creditor = null;    // owed the most
            String debtor = null;      // owes the most
            for (String person : balances.keySet()) {
                long b = balances.get(person);
                if (creditor == null || b > balances.get(creditor)) {
                    creditor = person;
                }
                if (debtor == null || b < balances.get(debtor)) {
                    debtor = person;
                }
            }

            // Stop when nobody is owed anything (this also covers an empty group)
            if (creditor == null || balances.get(creditor) <= 0) {
                break;
            }

            long amount = Math.min(balances.get(creditor), -balances.get(debtor));
            result.add(new Settlement(debtor, creditor, amount));
            balances.put(creditor, balances.get(creditor) - amount);
            balances.put(debtor, balances.get(debtor) + amount);
        }
        return result;
    }
}
