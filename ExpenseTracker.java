import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ExpenseTracker {
    private final List<Expense> expenses = new ArrayList<>();
    private final Path file;
    private int nextId = 1;

    public ExpenseTracker(String fileName) throws IOException {
        this.file = Paths.get(fileName);
        load();
    }

    // ---------- Core operations ----------

    public Expense addExpense(LocalDate date, BigDecimal amount, Category category, String description) {
        Expense expense = new Expense(nextId++, date, amount, category, description);
        expenses.add(expense);
        save();
        return expense;
    }

    public boolean deleteExpense(int id) {
        boolean removed = expenses.removeIf(e -> e.getId() == id);
        if (removed) {
            save();
        }
        return removed;
    }

    // ---------- Queries ----------

    public List<Expense> getExpensesForDate(LocalDate date) {
        return expenses.stream()
                .filter(e -> e.getDate().equals(date))
                .sorted(Comparator.comparing(Expense::getId))
                .collect(Collectors.toList());
    }

    public List<Expense> getExpensesForMonth(YearMonth month) {
        return expenses.stream()
                .filter(e -> YearMonth.from(e.getDate()).equals(month))
                .sorted(Comparator.comparing(Expense::getDate)
                        .thenComparing(Expense::getId))
                .collect(Collectors.toList());
    }

    // ---------- Calculations ----------

    public BigDecimal getTotal(List<Expense> list) {
        return list.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalAll() {
        return getTotal(expenses);
    }

    public Map<Category, BigDecimal> getCategoryTotals(YearMonth month) {
        Map<Category, BigDecimal> totals = new EnumMap<>(Category.class);
        for (Expense e : getExpensesForMonth(month)) {
            totals.merge(e.getCategory(), e.getAmount(), BigDecimal::add);
        }
        return totals;
    }

    public int getCount() {
        return expenses.size();
    }

    // ---------- File persistence (CSV) ----------

    private void load() throws IOException {
        if (!Files.exists(file)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                Expense e = Expense.fromCsv(line);
                expenses.add(e);
                nextId = Math.max(nextId, e.getId() + 1);
            }
        }
    }

    private void save() {
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            for (Expense e : expenses) {
                writer.write(e.toCsv());
                writer.newLine();
            }
        } catch (IOException ex) {
            System.out.println("Error saving data: " + ex.getMessage());
        }
    }
}