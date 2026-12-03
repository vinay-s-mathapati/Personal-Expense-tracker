import java.math.BigDecimal;
import java.time.LocalDate;

public class Expense {
    private final int id;
    private final LocalDate date;
    private final BigDecimal amount;
    private final Category category;
    private final String description;

    public Expense(int id, LocalDate date, BigDecimal amount, Category category, String description) {
        this.id = id;
        this.date = date;
        this.amount = amount;
        this.category = category;
        this.description = description;
    }

    public int getId() { return id; }
    public LocalDate getDate() { return date; }
    public BigDecimal getAmount() { return amount; }
    public Category getCategory() { return category; }
    public String getDescription() { return description; }

    // Convert to a CSV line for saving
    public String toCsv() {
        return id + "," + date + "," + amount + "," + category.name() + "," + description.replace(",", ";");
    }

    // Create an Expense from a CSV line
    public static Expense fromCsv(String line) {
        String[] parts = line.split(",", 5);
        return new Expense(
                Integer.parseInt(parts[0]),
                LocalDate.parse(parts[1]),
                new BigDecimal(parts[2]),
                Category.valueOf(parts[3]),
                parts[4]
        );
    }

    @Override
    public String toString() {
        return String.format("#%-4d %s  %-18s %10s  %s",
                id, date, category.getLabel(), amount, description);
    }
}