import java.awt.*;
import java.util.LinkedHashMap;
import javax.swing.JPanel;

/** A diverging bar chart with a shared zero axis for all members. */
final class BalanceChart extends JPanel {
    private LinkedHashMap<String, Long> balances = new LinkedHashMap<>();

    BalanceChart() {
        setBackground(Color.WHITE);
    }

    void update(Group group) {
        balances = group.getBalances();
        setPreferredSize(new Dimension(380, 48 + balances.size() * 32));
        revalidate();
        repaint();
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int nameWidth = 110;
            int axis = (nameWidth + getWidth() - 110) / 2;
            int scale = Math.max(8, axis - nameWidth);
            long max = balances.values().stream().mapToLong(Math::abs).max().orElse(0);
            g.setColor(Color.DARK_GRAY);
            if (balances.isEmpty()) {
                g.drawString("Add members to see balances.", 14, 26);
                return;
            }
            g.drawString("Owes", axis - 42, 18);
            g.drawString("Gets back", axis + 8, 18);
            g.setColor(new Color(191, 205, 202));
            g.drawLine(axis, 24, axis, 30 + balances.size() * 32);
            int y = 34;
            for (var entry : balances.entrySet()) {
                long amount = entry.getValue();
                int width = max == 0 ? 0 : (int) Math.round(scale * (Math.abs((double) amount) / max));
                if (amount != 0) width = Math.max(width, 2);
                g.setColor(amount < 0 ? new Color(178, 92, 46) : new Color(21, 123, 104));
                g.fillRoundRect(amount < 0 ? axis - width : axis, y, width, 13, 6, 6);
                g.setColor(Color.DARK_GRAY);
                Graphics name = g.create(10, y - 3, nameWidth - 14, 24);
                name.drawString(entry.getKey(), 0, 15);
                name.dispose();
                String value = Money.table(amount);
                g.drawString(value, getWidth() - 12 - g.getFontMetrics().stringWidth(value), y + 12);
                y += 32;
            }
        } finally {
            g.dispose();
        }
    }
}
