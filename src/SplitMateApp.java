import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;

import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;

/**
 * The main window, with four tabs: Members, Expenses, Settle Up and Summary.
 * This class only handles the screen. The rules and calculations are in Group and the
 * transaction classes, and any wrong input comes back here as an InvalidEntryException.
 *
 * @author Kshitij Taluja
 */
public class SplitMateApp extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final Color HEADER_BG = new Color(22, 62, 64);
    private static final String[] SPLIT_TYPES = {"Equally", "By exact amounts", "By percentages"};

    private final Group group;
    private final FileManager fileManager;
    private final StatementPanel statements;

    // Header
    private JLabel headerTotal;

    // Members tab
    private DefaultListModel<String> memberListModel;
    private JList<String> memberList;
    private JLabel memberCountLabel;

    // Expenses tab
    private JTextField dateField;
    private JTextField descField;
    private JComboBox<Category> categoryBox;
    private JTextField amountField;
    private JComboBox<String> paidByBox;
    private JComboBox<String> splitTypeBox;
    private JLabel splitHint;
    private JPanel participantsPanel;
    private ArrayList<JCheckBox> participantChecks = new ArrayList<>();
    private ArrayList<JTextField> participantValues = new ArrayList<>();
    private DefaultTableModel transactionTableModel;
    private JTable transactionTable;

    // Settle Up tab
    private DefaultTableModel balanceTableModel;
    private DefaultListModel<Settlement> settlementListModel;
    private JList<Settlement> settlementList;
    private JLabel settleStatus;

    // Summary tab
    private JLabel totalCard;
    private JLabel countCard;
    private JLabel averageCard;
    private JLabel largestCard;
    private CategoryChart chart;
    private final BalanceChart balanceChart = new BalanceChart();

    public SplitMateApp(Group group, FileManager fileManager) {
        this.group = group;
        this.fileManager = fileManager;

        setTitle("SplitMate | " + group.getName());
        setSize(1000, 660);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Members", buildMembersTab());
        tabs.addTab("Expenses", buildExpensesTab());
        tabs.addTab("Settle Up", buildSettleTab());
        tabs.addTab("Summary", buildSummaryTab());
        statements = new StatementPanel(group);
        tabs.addTab("Statements", statements);

    if (!group.getTransactions().isEmpty()) tabs.setSelectedIndex(3);
    setLayout(new BorderLayout());
    add(buildHeader(), BorderLayout.NORTH);
    add(tabs, BorderLayout.CENTER);

    refreshAll();
    setVisible(true);
}

// ================= Header =================

private JPanel buildHeader() {
    JPanel header = new JPanel(new BorderLayout());
    header.setBackground(HEADER_BG);
    header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

    JLabel title = new JLabel("SplitMate | " + group.getName());
    title.setForeground(Color.WHITE);
    title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
    header.add(title, BorderLayout.WEST);

    headerTotal = new JLabel();
    headerTotal.setForeground(new Color(210, 225, 245));
    headerTotal.setFont(headerTotal.getFont().deriveFont(Font.PLAIN, 14f));
    header.add(headerTotal, BorderLayout.EAST);
    return header;
}

// ================= Members tab =================

private JPanel buildMembersTab() {
    JPanel panel = padded(new BorderLayout(10, 10));

    memberCountLabel = new JLabel();
    memberCountLabel.setFont(memberCountLabel.getFont().deriveFont(Font.BOLD, 15f));
    panel.add(memberCountLabel, BorderLayout.NORTH);

    memberListModel = new DefaultListModel<>();
    memberList = new JList<>(memberListModel);
    memberList.setFont(memberList.getFont().deriveFont(16f));
    memberList.setFixedCellHeight(30);
    memberList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    panel.add(new JScrollPane(memberList), BorderLayout.CENTER);

    JTextField nameField = new JTextField(18);
    JButton addButton = new JButton("Add Member");
    JButton removeButton = new JButton("Remove Selected");

    addButton.addActionListener(e -> {
        try {
            group.addMember(nameField.getText());
            nameField.setText("");
            saveAndRefresh();
        } catch (InvalidEntryException ex) {
            showError(ex.getMessage());
        }
        nameField.requestFocus();
    });
    nameField.addActionListener(e -> addButton.doClick());         // pressing Enter also adds

    removeButton.addActionListener(e -> {
        String selected = memberList.getSelectedValue();
        if (selected == null) {
            showError("Select a member to remove.");
            return;
        }
        try {
            group.removeMember(selected);
            saveAndRefresh();
        } catch (InvalidEntryException ex) {
            showError(ex.getMessage());
        }
    });

    JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
    controls.add(new JLabel("Name:"));
    controls.add(nameField);
    controls.add(addButton);
    controls.add(removeButton);
    panel.add(controls, BorderLayout.SOUTH);
    return panel;
}

// ================= Expenses tab =================

private JPanel buildExpensesTab() {
    JPanel panel = padded(new BorderLayout(12, 10));

    // ---- Form on the left ----
    JPanel form = new JPanel();
    form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
    form.setPreferredSize(new Dimension(350, 0));

    dateField = new JTextField(LocalDate.now().toString());
    descField = new JTextField();
    categoryBox = new JComboBox<>(Category.values());
    amountField = new JTextField();
    paidByBox = new JComboBox<>();
    splitTypeBox = new JComboBox<>(SPLIT_TYPES);
    splitTypeBox.addActionListener(e -> updateValueFields());

    form.add(formRow("Date:", dateField));
    form.add(formRow("Description:", descField));
    form.add(formRow("Category:", categoryBox));
    form.add(formRow("Amount (Rs.):", amountField));
    form.add(formRow("Paid by:", paidByBox));
    form.add(formRow("Split:", splitTypeBox));

    form.add(Box.createVerticalStrut(8));
    splitHint = new JLabel();
    splitHint.setAlignmentX(Component.LEFT_ALIGNMENT);
    form.add(splitHint);

    participantsPanel = new JPanel();
    participantsPanel.setLayout(new BoxLayout(participantsPanel, BoxLayout.Y_AXIS));
    JScrollPane participantsScroll = new JScrollPane(participantsPanel);
    participantsScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
    form.add(participantsScroll);

    JButton addButton = new JButton("Add Expense");
    addButton.setAlignmentX(Component.LEFT_ALIGNMENT);
    addButton.addActionListener(e -> addExpense());
    form.add(Box.createVerticalStrut(8));
    form.add(addButton);
    panel.add(form, BorderLayout.WEST);

    // ---- Table on the right ----
    String[] columns = {"Date", "Description", "Category", "Amount (Rs.)", "Paid by", "Split"};
    transactionTableModel = readOnlyModel(columns);
    transactionTable = new JTable(transactionTableModel);
    styleTable(transactionTable);
    int[] widths = {82, 150, 112, 92, 72, 78};
    for (int i = 0; i < widths.length; i++) {
        transactionTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
    }
    transactionTable.getColumnModel().getColumn(3).setCellRenderer(rightAligned());
    panel.add(new JScrollPane(transactionTable), BorderLayout.CENTER);

    JButton deleteButton = new JButton("Delete Selected");
    deleteButton.addActionListener(e -> deleteTransaction());
    JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    bottom.add(deleteButton);
    panel.add(bottom, BorderLayout.SOUTH);
    return panel;
}

// One checkbox and one value box for every member
private void rebuildParticipants() {
    participantsPanel.removeAll();
    participantChecks.clear();
    participantValues.clear();

    for (Member m : group.getMembers()) {
        JPanel line = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        JCheckBox check = new JCheckBox(m.getName(), true);
        check.setPreferredSize(new Dimension(170, 24));
        JTextField value = new JTextField(7);
        line.add(check);
        line.add(value);
        participantsPanel.add(line);
        participantChecks.add(check);
        participantValues.add(value);
    }
    updateValueFields();
    participantsPanel.revalidate();
    participantsPanel.repaint();
}

// Value boxes are only used for exact and percentage splits
private void updateValueFields() {
    int type = splitTypeBox.getSelectedIndex();
    if (type == 0) {
        splitHint.setText("Split between (tick everyone who shares it):");

    } else if (type == 1) {
        splitHint.setText("Split between (enter Rs. for each person):");
    } else {
        splitHint.setText("Split between (enter % for each person):");
    }
    for (JTextField f : participantValues) {
        f.setEnabled(type != 0);
    }
}

// Reads the form, makes the right type of expense and adds it to the group.
// The constructors check all the rules, so here I only need to catch
// InvalidEntryException and show the message.
private void addExpense() {
    if (group.getMembers().size() < 2) {
        showError("Add at least 2 members on the Members tab first.");
        return;
    }
    try {
        LocalDate date = readDate();
        String desc = descField.getText();
        Category category = (Category) categoryBox.getSelectedItem();
        long amount = Money.parse(amountField.getText(), "Amount");
        String paidBy = (String) paidByBox.getSelectedItem();
        int type = splitTypeBox.getSelectedIndex();

        Expense expense;
        if (type == 0) {
            ArrayList<String> people = new ArrayList<>();
            for (JCheckBox check : participantChecks) {
                 if (check.isSelected()) {
                     people.add(check.getText());
                 }
            }
            expense = new EqualExpense(date, desc, category, amount, paidBy, people);
        } else if (type == 1) {
            LinkedHashMap<String, Long> amounts = new LinkedHashMap<>();
            for (int i = 0; i < participantChecks.size(); i++) {
                 if (participantChecks.get(i).isSelected()) {
                     String name = participantChecks.get(i).getText();
                     amounts.put(name, Money.parse(participantValues.get(i).getText(),
                             "the amount for " + name));
                 }
            }
            expense = new ExactExpense(date, desc, category, amount, paidBy, amounts);
        } else {
            LinkedHashMap<String, Double> percents = new LinkedHashMap<>();
            for (int i = 0; i < participantChecks.size(); i++) {
                 if (participantChecks.get(i).isSelected()) {
                     String name = participantChecks.get(i).getText();
                     percents.put(name, readPercent(participantValues.get(i).getText(), name));
                 }
            }
            expense = new PercentExpense(date, desc, category, amount, paidBy, percents);
        }

        group.addTransaction(expense);
        saveAndRefresh();
        descField.setText("");
        amountField.setText("");
        for (JTextField f : participantValues) {
            f.setText("");
        }
        descField.requestFocus();
    } catch (InvalidEntryException ex) {
        showError(ex.getMessage());
    }
}

private LocalDate readDate() throws InvalidEntryException {
    try {
        return LocalDate.parse(dateField.getText().trim());
    } catch (DateTimeParseException ex) {
        throw new InvalidEntryException("Enter the date as YYYY-MM-DD, for example "
                + LocalDate.now() + ".");
    }
}

private double readPercent(String text, String name) throws InvalidEntryException {
    text = text.trim().replace("%", "");
    if (!Money.isPlainNumber(text)) {
        throw new InvalidEntryException("Enter a percentage for " + name + ".");
    }
    return Double.parseDouble(text);
}

private void deleteTransaction() {

    int row = transactionTable.getSelectedRow();
    if (row == -1) {
        showError("Select an entry in the table to delete.");
        return;
    }
    Transaction t = group.getTransactions().get(row);
    int choice = JOptionPane.showConfirmDialog(this,
            "Delete \"" + t.getDescription() + "\" (" + Money.format(t.getAmount()) + ")?",
            "Confirm delete", JOptionPane.YES_NO_OPTION);
    if (choice == JOptionPane.YES_OPTION) {
        group.removeTransaction(row);
        saveAndRefresh();
    }
}

// ================= Settle Up tab =================

private JPanel buildSettleTab() {
    JPanel panel = padded(new BorderLayout(16, 16));

    // ---- Left: balances ----
    JPanel left = new JPanel(new BorderLayout(6, 6));
    left.add(heading("Balances (Rs.)"), BorderLayout.NORTH);
    String[] balanceColumns = {"Member", "Spent", "Share", "Paid back", "Received", "Balance",
        "Status"};
    balanceTableModel = readOnlyModel(balanceColumns);
    JTable balanceTable = new JTable(balanceTableModel);
    styleTable(balanceTable);
    // columns 1 to 4 are amounts
    for (int i = 1; i <= 4; i++) {
        balanceTable.getColumnModel().getColumn(i).setCellRenderer(rightAligned());
    }
    balanceTable.getColumnModel().getColumn(0).setPreferredWidth(110);
    BalanceRenderer colours = new BalanceRenderer();
    balanceTable.getColumnModel().getColumn(5).setCellRenderer(colours);
    balanceTable.getColumnModel().getColumn(6).setCellRenderer(colours);
    left.add(new JScrollPane(balanceTable), BorderLayout.CENTER);

    JLabel note = new JLabel("Balance = Spent - Share + Paid back - Received.   "
            + "Green gets money back, red owes.");
    note.setForeground(Color.GRAY);
    left.add(note, BorderLayout.SOUTH);

    // ---- Right: suggested payments ----
    JPanel right = new JPanel(new BorderLayout(6, 6));
    right.setPreferredSize(new Dimension(360, 0));
    right.add(heading("Suggested payments"), BorderLayout.NORTH);

    settlementListModel = new DefaultListModel<>();
    settlementList = new JList<>(settlementListModel);
    settlementList.setFont(settlementList.getFont().deriveFont(15f));
    settlementList.setFixedCellHeight(30);
    settlementList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    right.add(new JScrollPane(settlementList), BorderLayout.CENTER);

    settleStatus = new JLabel();
    JButton paidButton = new JButton("Record Selected Payment");
    paidButton.addActionListener(e -> recordPayment());
    JButton exportButton = new JButton("Export Summary");
    exportButton.addActionListener(e -> exportSummary());

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    buttons.add(paidButton);
    buttons.add(Box.createHorizontalStrut(8));
    buttons.add(exportButton);
    JPanel south = new JPanel(new BorderLayout(4, 4));
    south.add(settleStatus, BorderLayout.NORTH);
    south.add(buttons, BorderLayout.SOUTH);
    right.add(south, BorderLayout.SOUTH);

    panel.add(left, BorderLayout.CENTER);
    panel.add(right, BorderLayout.EAST);
    return panel;
}

private void recordPayment() {
    Settlement s = settlementList.getSelectedValue();
    if (s == null) {
        showError("Select a payment from the list first.");
        return;
    }
    int choice = JOptionPane.showConfirmDialog(this,
            "Record that " + s.getFrom() + " paid " + s.getTo() + " "
                     + Money.format(s.getAmount()) + "?",
            "Record payment", JOptionPane.YES_NO_OPTION);
    if (choice != JOptionPane.YES_OPTION) {
        return;

    }
    try {
        group.addTransaction(s);    // the overloaded version that takes a Settlement
        saveAndRefresh();
    } catch (InvalidEntryException ex) {
        showError(ex.getMessage());
    }
}

private void exportSummary() {
    JFileChooser chooser = new JFileChooser();
    chooser.setSelectedFile(new File("splitmate_summary.txt"));
    if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
        return;
    }
    File target = chooser.getSelectedFile();
    try {
        fileManager.exportSummary(group, target);
        JOptionPane.showMessageDialog(this, "Summary saved to:\n" + target.getAbsolutePath(),
                "SplitMate", JOptionPane.INFORMATION_MESSAGE);
    } catch (IOException ex) {
        showError("Could not save the summary: " + ex.getMessage());
    }
}

// ================= Summary tab =================

private JPanel buildSummaryTab() {
    JPanel panel = padded(new BorderLayout(12, 12));

    JPanel cards = new JPanel(new GridLayout(1, 4, 12, 12));
    totalCard = new JLabel();
    countCard = new JLabel();
    averageCard = new JLabel();
    largestCard = new JLabel();
    cards.add(card("Total spent", totalCard));
    cards.add(card("Expenses", countCard));
    cards.add(card("Average per member", averageCard));
    cards.add(card("Largest expense", largestCard));
    panel.add(cards, BorderLayout.NORTH);

    JPanel chartPanel = new JPanel(new BorderLayout(6, 6));
    chartPanel.add(heading("Spending by category"), BorderLayout.NORTH);
    chart = new CategoryChart();
    chartPanel.add(new JScrollPane(chart), BorderLayout.CENTER);
    JPanel charts = new JPanel(new GridLayout(1, 2, 14, 0));
    JPanel balances = new JPanel(new BorderLayout(6, 6));
    balances.add(heading("Member balances"), BorderLayout.NORTH);
    balances.add(new JScrollPane(balanceChart), BorderLayout.CENTER);
    charts.add(chartPanel);
    charts.add(balances);
    panel.add(charts, BorderLayout.CENTER);
    return panel;
}

private JPanel card(String title, JLabel value) {
    JPanel p = new JPanel(new BorderLayout(4, 4));
    p.setBackground(Color.WHITE);
    p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 208, 218)),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)));
    JLabel t = new JLabel(title);
    t.setForeground(Color.GRAY);
    value.setFont(value.getFont().deriveFont(Font.BOLD, 17f));
    value.setForeground(HEADER_BG);
    p.add(t, BorderLayout.NORTH);
    p.add(value, BorderLayout.CENTER);
    return p;
}

// ================= Refreshing =================

// Saves the group and redraws every tab. Called after every change.
private void saveAndRefresh() {
    try {
        fileManager.save(group);
    } catch (IOException ex) {
        showError("Your change was made but could not be saved: " + ex.getMessage());
    }
    refreshAll();
}

private void refreshAll() {
    statements.refresh();
    ArrayList<Member> members = group.getMembers();

    // Header
    headerTotal.setText(members.size() + " members        |    Total spent "
            + Money.format(group.getTotalSpent()));

    // Members tab
    memberListModel.clear();
    String selectedPayer = (String) paidByBox.getSelectedItem();
    paidByBox.removeAllItems();

    for (Member m : members) {
        memberListModel.addElement(m.getName());
        paidByBox.addItem(m.getName());
    }
    if (selectedPayer != null && group.hasMember(selectedPayer)) {
        paidByBox.setSelectedItem(selectedPayer);
    }
    if (members.size() == 1) {
        memberCountLabel.setText("1 member");
    } else {
        memberCountLabel.setText(members.size() + " members");
    }
    rebuildParticipants();

    // Expenses tab
    transactionTableModel.setRowCount(0);
    for (Transaction t : group.getTransactions()) {
        String category = "-";   // payments don't have a category
        if (t instanceof Expense) {
            category = ((Expense) t).getCategory().getLabel();
        }
        transactionTableModel.addRow(new Object[] {
                t.getDate(), t.getDescription(), category, Money.table(t.getAmount()),
                t.getPaidBy(), t.getSplitLabel()
        });
    }

    // Settle Up tab
    balanceTableModel.setRowCount(0);
    LinkedHashMap<String, Long> balances = group.getBalances();
    for (Member m : members) {
        String name = m.getName();
        long b = balances.get(name);
        String balanceText = Money.table(b);
        if (b > 0) {
             balanceText = "+" + balanceText;
        }
        balanceTableModel.addRow(new Object[] {
                 name,
                 Money.table(group.getAmountSpentBy(name)),
                 Money.table(group.getShareOf(name)),
                 Money.table(group.getPaymentsSentBy(name)),
                 Money.table(group.getPaymentsReceivedBy(name)),
                 balanceText,
                 Group.statusOf(b)
        });
    }
    settlementListModel.clear();
    ArrayList<Settlement> settlements = group.getSettlements();
    for (Settlement s : settlements) {
        settlementListModel.addElement(s);
    }
    if (group.getTransactions().isEmpty()) {
        settleStatus.setText("Add some expenses to see who owes whom.");
    } else if (settlements.isEmpty()) {
        settleStatus.setText("Everyone is settled.");
    } else {
        String word = " payments";
        if (settlements.size() == 1) {
             word = " payment";
        }
        settleStatus.setText(settlements.size() + word + " will settle the whole group.");
    }

    // Summary tab
    long total = group.getTotalSpent();
    int count = group.getExpenseCount();
    Expense largest = group.getLargestExpense();
    totalCard.setText(Money.format(total));
    countCard.setText(String.valueOf(count));
    if (members.isEmpty()) {
        averageCard.setText("-");
    } else {
        averageCard.setText(Money.format(Math.round((double) total / members.size())));
    }
    if (largest == null) {
        largestCard.setText("-");
    } else {
        largestCard.setText("<html>" + Money.format(largest.getAmount())
                + "<br><span style='font-size:10px;font-weight:normal'>"
                + largest.getDescription() + "</span></html>");
    }
    chart.setData(group.getSpendingByCategory(), total);
    balanceChart.update(group);
}

// ================= Small helpers =================

    private JPanel padded(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        return p;
    }

    private JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 15f));
        return l;
    }

    private JPanel formRow(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(6, 0));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        p.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel l = new JLabel(label);
        l.setPreferredSize(new Dimension(100, 26));
        p.add(l, BorderLayout.WEST);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    // Anonymous class: a DefaultTableModel where the user can't edit the cells
    private DefaultTableModel readOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void styleTable(JTable table) {
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.setFillsViewportHeight(true);
    }

    // Used to line up the amount columns on the right
    private DefaultTableCellRenderer rightAligned() {
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(JLabel.RIGHT);
        return right;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "SplitMate", JOptionPane.ERROR_MESSAGE);
    }
}
