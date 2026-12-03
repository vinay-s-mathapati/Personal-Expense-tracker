import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.*;

public final class UiKit {
    private UiKit() {}

    // ---------- Colors ----------

    public static final Color BG     = new Color(243, 245, 249);
    public static final Color CARD   = Color.WHITE;
    public static final Color BORDER = new Color(229, 233, 240);
    public static final Color TEXT   = new Color(15, 23, 42);
    public static final Color MUTED  = new Color(120, 130, 150);
    public static final Color GRID   = new Color(226, 232, 240);
    public static final Color ACCENT = new Color(99, 102, 241);
    public static final Color GREEN  = new Color(16, 185, 129);
    public static final Color RED    = new Color(239, 68, 68);

    // ---------- Currency (Indian rupees) ----------

    // \u20B9 is the rupee sign, written as an escape so it works regardless of source file encoding
    public static final String RUPEE = "\u20B9";

    private static final Locale INDIA = Locale.forLanguageTag("en-IN");
    private static final NumberFormat MONEY = NumberFormat.getCurrencyInstance(INDIA);
    private static final NumberFormat WHOLE = NumberFormat.getIntegerInstance(INDIA);

    // Two decimals, e.g. ₹1,23,456.00
    public static String money(BigDecimal amount) {
        return MONEY.format(amount);
    }

    // Whole rupees, e.g. ₹1,23,456, used for chart labels
    public static String rupees(double value) {
        return RUPEE + WHOLE.format(Math.round(value));
    }

    // ---------- Category colors ----------

    public static Color categoryColor(Category category) {
        return switch (category) {
            case FOOD          -> new Color(168, 85, 247);
            case TRANSPORT     -> new Color(239, 68, 68);
            case SHOPPING      -> new Color(245, 158, 11);
            case BILLS         -> new Color(99, 102, 241);
            case ENTERTAINMENT -> new Color(132, 204, 22);
            case HEALTH        -> new Color(14, 165, 233);
            case OTHER         -> new Color(148, 163, 184);
        };
    }

    // ---------- Text helpers ----------

    public static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 15));
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel muted(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        label.setForeground(MUTED);
        return label;
    }

    // ---------- Buttons ----------

    public static JButton pillButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? background.darker() : background);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setForeground(foreground);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    // ---------- Card components ----------

    // White rounded panel used for every dashboard card
    public static class Card extends JPanel {
        public Card(LayoutManager layout) {
            super(layout);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(CARD);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.dispose();
        }
    }

    // Small card showing one big number
    public static class StatCard extends Card {
        private final JLabel value = new JLabel("-");
        private final JLabel sub = muted(" ");

        public StatCard(String title, Color valueColor) {
            super(new GridLayout(3, 1, 0, 4));

            JLabel titleLabel = new JLabel(title.toUpperCase());
            titleLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
            titleLabel.setForeground(MUTED);

            value.setFont(new Font("SansSerif", Font.BOLD, 24));
            value.setForeground(valueColor);

            add(titleLabel);
            add(value);
            add(sub);
            setPreferredSize(new Dimension(200, 110));
        }

        public void update(String valueText, String subText) {
            value.setText(valueText);
            sub.setText(subText);
        }
    }
}