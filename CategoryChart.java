import java.awt.*;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;

public class CategoryChart extends JPanel {
    private Map<Category, BigDecimal> data = new LinkedHashMap<>();
    private BigDecimal total = BigDecimal.ZERO;

    public CategoryChart() {
        setOpaque(false);
        setPreferredSize(new Dimension(400, 260));
    }

    public void setData(Map<Category, BigDecimal> input) {
        // Sort largest first
        data = new LinkedHashMap<>();
        input.entrySet().stream()
                .sorted(Map.Entry.<Category, BigDecimal>comparingByValue().reversed())
                .forEach(e -> data.put(e.getKey(), e.getValue()));

        total = data.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
        FontMetrics fm = g2.getFontMetrics();

        if (total.signum() == 0) {
            g2.setColor(UiKit.MUTED);
            String msg = "No expenses this month";
            g2.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, getHeight() / 2);
            g2.dispose();
            return;
        }

        int rowH = 34;
        int labelW = 130;
        int amountW = 150;
        int barX = labelW + 10;
        int barW = Math.max(40, getWidth() - barX - amountW - 10);

        int y = 6;
        for (Map.Entry<Category, BigDecimal> e : data.entrySet()) {
            double fraction = e.getValue().doubleValue() / total.doubleValue();
            long percent = Math.round(fraction * 100);

            g2.setColor(UiKit.TEXT);
            g2.drawString(e.getKey().getLabel(), 0, y + 18);

            // Track and filled bar
            g2.setColor(UiKit.GRID);
            g2.fillRoundRect(barX, y + 8, barW, 12, 8, 8);
            g2.setColor(UiKit.categoryColor(e.getKey()));
            int filled = Math.max(8, (int) Math.round(barW * fraction));
            g2.fillRoundRect(barX, y + 8, filled, 12, 8, 8);

            // Amount and percentage on the right
            String info = UiKit.money(e.getValue()) + "  " + percent + "%";
            g2.setColor(UiKit.TEXT);
            g2.drawString(info, getWidth() - fm.stringWidth(info), y + 18);

            y += rowH;
        }
        g2.dispose();
    }
}
