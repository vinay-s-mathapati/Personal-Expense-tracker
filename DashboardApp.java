import java.awt.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class DashboardApp extends JFrame {
    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US);

    private final ExpenseTracker tracker;
    private YearMonth month = YearMonth.now();

    private final JLabel monthLabel = new JLabel();
    private final UiKit.StatCard spentCard = new UiKit.StatCard("Spending", UiKit.RED);
    private final UiKit.StatCard countCard = new UiKit.StatCard("Transactions", UiKit.TEXT);
    private final UiKit.StatCard averageCard = new UiKit.StatCard("Average per entry", UiKit.TEXT);
    private final UiKit.StatCard totalCard = new UiKit.StatCard("All-time total", UiKit.GREEN);

    private final MonthlyBarChart barChart = new MonthlyBarChart();
    private final CategoryChart categoryChart = new CategoryChart();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Date", "Category", "Description", "Amount"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public DashboardApp(ExpenseTracker tracker) {
        super("Expense Dashboard");
        this.tracker = tracker;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1120, 860);
        setMinimumSize(new Dimension(900, 680));
        setLocationRelativeTo(null);

        table.setRowHeight(28);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(110);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);

        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(UiKit.BG);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildBody(), BorderLayout.CENTER);
        setContentPane(root);

        refresh();
    }

    // ---------- Layout ----------

    private JComponent buildHeader() {
        JLabel title = new JLabel("Expense Dashboard");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(UiKit.TEXT);

        JPanel titles = new JPanel(new GridLayout(2, 1));
        titles.setOpaque(false);
        titles.add(title);
        titles.add(UiKit.muted("Track your spending at a glance"));

        JButton prev = UiKit.pillButton("<", Color.WHITE, UiKit.TEXT);
        JButton next = UiKit.pillButton(">", Color.WHITE, UiKit.TEXT);
        prev.addActionListener(e -> shiftMonth(-1));
        next.addActionListener(e -> shiftMonth(1));

        monthLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        monthLabel.setForeground(UiKit.TEXT);
        monthLabel.setHorizontalAlignment(SwingConstants.CENTER);
        monthLabel.setPreferredSize(new Dimension(160, 30));

        JButton add = UiKit.pillButton("+ Add expense", UiKit.ACCENT, Color.WHITE);
        add.addActionListener(e -> openAddDialog());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);
        controls.add(prev);
        controls.add(monthLabel);
        controls.add(next);
        controls.add(Box.createHorizontalStrut(12));
        controls.add(add);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(titles, BorderLayout.WEST);
        header.add(controls, BorderLayout.EAST);
        return header;
    }

    private JComponent buildBody() {
        JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
        stats.setOpaque(false);
        stats.add(spentCard);
        stats.add(countCard);
        stats.add(averageCard);
        stats.add(totalCard);

        JPanel charts = new JPanel(new GridLayout(1, 2, 16, 0));
        charts.setOpaque(false);
        charts.add(titled("Last 6 months", barChart));
        charts.add(titled("Spending by category", categoryChart));

        JButton delete = UiKit.pillButton("Delete selected", UiKit.RED, Color.WHITE);
        delete.addActionListener(e -> deleteSelected());

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        tableHeader.add(UiKit.heading("Transactions"), BorderLayout.WEST);
        tableHeader.add(delete, BorderLayout.EAST);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UiKit.CARD);

        UiKit.Card tableCard = new UiKit.Card(new BorderLayout(0, 12));
        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel middle = new JPanel(new BorderLayout(0, 16));
        middle.setOpaque(false);
        middle.add(charts, BorderLayout.NORTH);
        middle.add(tableCard, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(stats, BorderLayout.NORTH);
        body.add(middle, BorderLayout.CENTER);
        return body;
    }

    private static JComponent titled(String title, JComponent content) {
        UiKit.Card card = new UiKit.Card(new BorderLayout(0, 12));
        card.add(UiKit.heading(title), BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    // ---------- Behaviour ----------

    private void refresh() {
        monthLabel.setText(month.format(MONTH_FMT));

        // Summary cards for the selected month
        List<Expense> list = tracker.getExpensesForMonth(month);
        BigDecimal spent = tracker.getTotal(list);
        BigDecimal previous = tracker.getTotal(tracker.getExpensesForMonth(month.minusMonths(1)));

        spentCard.update(UiKit.money(spent), changeText(spent, previous));
        countCard.update(String.valueOf(list.size()), "Entries in selected month");

        BigDecimal average = list.isEmpty()
                ? BigDecimal.ZERO
                : spent.divide(BigDecimal.valueOf(list.size()), 2, RoundingMode.HALF_UP);
        averageCard.update(UiKit.money(average), "Per entry this month");

        totalCard.update(UiKit.money(tracker.getTotalAll()), tracker.getCount() + " entries saved");

        // Last six months, ending at the selected month
        Map<YearMonth, BigDecimal> history = new LinkedHashMap<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = month.minusMonths(i);
            history.put(ym, tracker.getTotal(tracker.getExpensesForMonth(ym)));
        }
        barChart.setData(history, month);

        // Category breakdown
        categoryChart.setData(tracker.getCategoryTotals(month));

        // Transaction table, newest first
        tableModel.setRowCount(0);
        for (int i = list.size() - 1; i >= 0; i--) {
            Expense e = list.get(i);
            tableModel.addRow(new Object[]{
                    e.getId(),
                    e.getDate(),
                    e.getCategory().getLabel(),
                    e.getDescription(),
                    UiKit.money(e.getAmount())
            });
        }
    }

    private void shiftMonth(int delta) {
        YearMonth target = month.plusMonths(delta);
        if (target.isAfter(YearMonth.now())) {
            return;   // do not go into the future
        }
        month = target;
        refresh();
    }

    private void openAddDialog() {
        AddExpenseDialog dialog = new AddExpenseDialog(this, tracker);
        dialog.setVisible(true);   // modal: waits until the dialog closes
        if (dialog.isSaved()) {
            refresh();
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a transaction in the table first.");
            return;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete this expense?", "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            tracker.deleteExpense(id);
            refresh();
        }
    }

    private static String changeText(BigDecimal current, BigDecimal previous) {
        if (previous.signum() == 0) {
            return "No data last month";
        }
        BigDecimal pct = current.subtract(previous)
                .multiply(BigDecimal.valueOf(100))
                .divide(previous, 1, RoundingMode.HALF_UP);
        String sign = pct.signum() > 0 ? "+" : "";
        return sign + pct.toPlainString() + "% vs last month";
    }

    // ---------- Entry point ----------

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Use the default look and feel
        }

        SwingUtilities.invokeLater(() -> {
            try {
                ExpenseTracker tracker = new ExpenseTracker("expenses.csv");
                new DashboardApp(tracker).setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null,
                        "Could not load data:\n" + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
