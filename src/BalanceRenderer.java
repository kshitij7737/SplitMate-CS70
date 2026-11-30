import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;

/**
 * Colours the Balance and Status columns: green if the person gets money back,
 * red if they owe, grey if they are settled.
 *
 * @author Kshitij Taluja
 */
public class BalanceRenderer extends DefaultTableCellRenderer {

    private static final long serialVersionUID = 1L;

    private static final Color GREEN = new Color(30, 130, 60);
    private static final Color RED = new Color(190, 40, 40);

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row,
                column);
        setHorizontalAlignment(column == 5 ? JLabel.RIGHT : JLabel.LEFT);

        if (!isSelected) {
            String status = (String) table.getValueAt(row, 6);
            if (status.equals("gets back")) {
                c.setForeground(GREEN);
            } else if (status.equals("owes")) {
                c.setForeground(RED);
            } else {

                c.setForeground(Color.GRAY);
            }
        }
        return c;
    }
}
