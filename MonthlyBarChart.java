import java.awt.*;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.*;

public class MonthlyBarChart extends JPanel {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("MMM yy", Locale.US);

    private Map<YearMonth, BigDecimal> data = new LinkedHashMap<>();
    private YearMonth selected;

    public MonthlyBarChart() {
        setOpaque(false);
        setPreferredSize(new Dimension(400, 260));
    }

    public void setData(Map<YearMonth, BigDecimal> data, YearMonth selected) {
        this.data = data;
        this.selected = selected;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (data.isEmpty()) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        FontMetrics fm = g2.getFontMetrics();

        int top = 24;
        int bottom = getHeight() - 28;
        int plotH = bottom - top;
        int groupW = getWidth() / data.size();
        int barW = Math.min(42, groupW / 2);

        double max = data.values().stream()
                .mapToDouble(BigDecimal::doubleValue)
                .max().orElse(0);
        if (max <= 0) max = 1;

        int i = 0;
        for (Map.Entry<YearMonth, BigDecimal> entry : data.entrySet()) {
            int cx = groupW * i + groupW / 2;
            int x = cx - barW / 2;
            double value = entry.getValue().doubleValue();
            int h = (int) Math.round(plotH * value / max);

            // Background track
            g2.setColor(UiKit.GRID);
            g2.fillRoundRect(x, top, barW, plotH, 10, 10);

            // Value bar
            if (h > 0) {
                boolean isSelected = entry.getKey().equals(selected);
                g2.setColor(isSelected ? UiKit.ACCENT : new Color(165, 180, 252));
                g2.fillRoundRect(x, bottom - h, barW, h, 10, 10);
            }

            // Amount above the bar
            String amount = UiKit.rupees(value);
            g2.setColor(UiKit.TEXT);
            g2.drawString(amount, cx - fm.stringWidth(amount) / 2, bottom - h - 6);

            // Month below the chart
            String label = entry.getKey().format(FMT);
            g2.setColor(UiKit.MUTED);
            g2.drawString(label, cx - fm.stringWidth(label) / 2, getHeight() - 8);

            i++;
        }
        g2.dispose();
    }
}