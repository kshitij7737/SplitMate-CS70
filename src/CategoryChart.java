import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.util.HashMap;

/**
 * Bar chart for the Summary tab. It extends JPanel and overrides paintComponent()
 * to draw the bars.
 *
 * @author Kshitij Taluja
 */
public class CategoryChart extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color BAR = new Color(52, 101, 164);
    private static final Color TRACK = new Color(232, 236, 241);
    private static final int ROW_HEIGHT = 34;

    private HashMap<Category, Long> data = new HashMap<>();
    private long total;

    public CategoryChart() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(400, 7 * ROW_HEIGHT + 20));
    }

    // Gives the chart new numbers and redraws it.
    public void setData(HashMap<Category, Long> data, long total) {
        this.data = data;
        this.total = total;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setFont(getFont().deriveFont(Font.PLAIN, 13f));
        FontMetrics fm = g.getFontMetrics();

        if (total == 0) {
            g.setColor(Color.GRAY);
            g.drawString("No expenses yet. Add some on the Expenses tab.", 20, 30);
            return;
        }

        int labelWidth = 130;
        int valueWidth = 170;
        int barX = 20 + labelWidth;
        int barWidth = Math.max(50, getWidth() - barX - valueWidth - 20);
        int y = 15;

        // one bar for each category that has spending
        for (Category c : Category.values()) {
            if (!data.containsKey(c)) {
                continue;
            }
            long amount = data.get(c);
            double fraction = (double) amount / total;

            g.setColor(Color.DARK_GRAY);
            g.drawString(c.getLabel(), 20, y + 17);

            g.setColor(TRACK);
            g.fillRoundRect(barX, y + 4, barWidth, 18, 8, 8);
            g.setColor(BAR);
            g.fillRoundRect(barX, y + 4, Math.max(4, (int) (barWidth * fraction)), 18, 8, 8);

            String value = Money.format(amount) + String.format(" (%.0f%%)", fraction * 100);
            g.setColor(Color.DARK_GRAY);
            g.drawString(value, getWidth() - 20 - fm.stringWidth(value), y + 17);

            y += ROW_HEIGHT;
        }
    }
}
