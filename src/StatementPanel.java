import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Itemised statement for the selected member, in transaction order. */
final class StatementPanel extends JPanel {
    private final Group group;
    private final JComboBox<String> members = new JComboBox<>();
    private final JLabel closing = new JLabel();
    private final DefaultTableModel rows = new DefaultTableModel(
            new String[]{"Date", "Transaction", "Credit (Rs.)", "Debit (Rs.)", "Balance (Rs.)"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    StatementPanel(Group group) {
        super(new BorderLayout(0, 14));
        this.group = group;
        setBorder(BorderFactory.createEmptyBorder(20, 20, 16, 20));
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        JLabel label = new JLabel("Statement for");
        label.setLabelFor(members);
        JPanel picker = new JPanel(new FlowLayout(FlowLayout.LEFT));
        picker.add(label);
        picker.add(members);
        bar.add(picker, BorderLayout.WEST);
        closing.setFont(closing.getFont().deriveFont(Font.BOLD, 18f));
        bar.add(closing, BorderLayout.EAST);
        add(bar, BorderLayout.NORTH);
        JTable table = new JTable(rows);
        table.setRowHeight(30);
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(1).setPreferredWidth(260);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(new JLabel("Credit: money paid out.   Debit: expense share or repayment received."), BorderLayout.SOUTH);
        members.addActionListener(event -> showStatement());
    }

    void refresh() {
        Object selected = members.getSelectedItem();
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        for (Member member : group.getMembers()) model.addElement(member.getName());
        if (model.getIndexOf(selected) >= 0) model.setSelectedItem(selected);
        members.setModel(model);
        showStatement();
    }

    private void showStatement() {
        rows.setRowCount(0);
        String name = (String) members.getSelectedItem();
        if (name == null) {
            closing.setText("Add a member to begin");
            return;
        }
        List<MemberStatement.Line> lines = MemberStatement.forMember(group, name);
        long balance = 0;
        for (MemberStatement.Line line : lines) {
            Transaction t = line.transaction();
            balance = line.balance();
            rows.addRow(new Object[]{t.getDate(), t.getDescription(), Money.table(line.paid()),
                    Money.table(line.allocated()), Money.table(balance)});
        }
        closing.setText(lines.isEmpty() ? "No activity yet" : balance == 0 ? "Settled"
                : name + " " + Group.statusOf(balance) + " " + Money.format(Math.abs(balance)));
    }
}
