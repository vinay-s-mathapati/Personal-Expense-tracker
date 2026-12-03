import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static ExpenseTracker tracker;

    public static void main(String[] args) {
        try {
            tracker = new ExpenseTracker("expenses.csv");
        } catch (IOException e) {
            System.out.println("Could not load data: " + e.getMessage());
            return;
        }

        System.out.println("=============================");
        System.out.println("   PERSONAL EXPENSE TRACKER   ");
        System.out.println("=============================");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine("Choose an option: ");

            switch (choice) {
                case "1" -> addExpense();
                case "2" -> viewExpensesForDate();
                case "3" -> viewExpensesForMonth();
                case "4" -> showMonthlySummary();
                case "5" -> showTotalExpenses();
                case "6" -> deleteExpense();
                case "0" -> running = false;
                default -> System.out.println("Invalid option. Please try again.");
            }
            System.out.println();
        }

        System.out.println("Goodbye! Your data is saved in expenses.csv");
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n----- MAIN MENU -----");
        System.out.println("1. Add expense");
        System.out.println("2. View expenses for a date");
        System.out.println("3. View expenses for a month");
        System.out.println("4. Monthly summary (with categories)");
        System.out.println("5. Total expenses (all time)");
        System.out.println("6. Delete expense");
        System.out.println("0. Exit");
    }

    // ---------- Menu actions ----------

    private static void addExpense() {
        LocalDate date = readDate("Date (yyyy-MM-dd, press Enter for today): ");
        BigDecimal amount = readAmount("Amount: ");
        Category category = readCategory();
        String description = readLine("Description: ");

        Expense expense = tracker.addExpense(date, amount, category, description);
        System.out.println("Expense added successfully:");
        System.out.println(expense);
    }

    private static void viewExpensesForDate() {
        LocalDate date = readDate("Date (yyyy-MM-dd, press Enter for today): ");
        List<Expense> list = tracker.getExpensesForDate(date);

        System.out.println("\nExpenses on " + date + ":");
        printExpenseList(list);
        System.out.println("Daily total: " + tracker.getTotal(list));
    }

    private static void viewExpensesForMonth() {
        YearMonth month = readYearMonth("Month (yyyy-MM, press Enter for current month): ");
        List<Expense> list = tracker.getExpensesForMonth(month);

        System.out.println("\nExpenses for " + month + ":");
        printExpenseList(list);
        System.out.println("Monthly total: " + tracker.getTotal(list));
    }

    private static void showMonthlySummary() {
        YearMonth month = readYearMonth("Month (yyyy-MM, press Enter for current month): ");
        List<Expense> list = tracker.getExpensesForMonth(month);

        System.out.println("\n===== Monthly Summary for " + month + " =====");
        if (list.isEmpty()) {
            System.out.println("No expenses recorded for this month.");
            return;
        }

        BigDecimal total = tracker.getTotal(list);
        BigDecimal average = total.divide(BigDecimal.valueOf(list.size()), 2, RoundingMode.HALF_UP);

        System.out.println("Total spent        : " + total);
        System.out.println("Transactions       : " + list.size());
        System.out.println("Average per entry  : " + average);

        System.out.println("\nSpending by category:");
        Map<Category, BigDecimal> categoryTotals = tracker.getCategoryTotals(month);

        for (Map.Entry<Category, BigDecimal> entry : categoryTotals.entrySet()) {
            BigDecimal amount = entry.getValue();
            BigDecimal percent = amount.multiply(BigDecimal.valueOf(100))
                                       .divide(total, 1, RoundingMode.HALF_UP);
            int bars = percent.intValue() / 5;   // one '#' per 5%

            System.out.printf("%-20s %10s  %5s%%  %s%n",
                    entry.getKey().getLabel(), amount, percent, "#".repeat(bars));
        }
    }

    private static void showTotalExpenses() {
        System.out.println("Total expenses (all time): " + tracker.getTotalAll());
        System.out.println("Total number of expenses : " + tracker.getCount());
    }

    private static void deleteExpense() {
        System.out.println("Tip: Use option 2 or 3 to find the expense ID first.");
        String input = readLine("Enter expense ID to delete: ");
        try {
            int id = Integer.parseInt(input);
            if (tracker.deleteExpense(id)) {
                System.out.println("Expense #" + id + " deleted.");
            } else {
                System.out.println("No expense found with ID " + id + ".");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID.");
        }
    }

    // ---------- Helper methods ----------

    private static void printExpenseList(List<Expense> list) {
        if (list.isEmpty()) {
            System.out.println("No expenses found.");
            return;
        }
        for (Expense e : list) {
            System.out.println(e);
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static BigDecimal readAmount(String prompt) {
        while (true) {
            try {
                BigDecimal amount = new BigDecimal(readLine(prompt));
                if (amount.signum() > 0) {
                    return amount;
                }
                System.out.println("Amount must be greater than zero.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            String input = readLine(prompt);
            if (input.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use the format yyyy-MM-dd (e.g., 2025-01-31).");
            }
        }
    }

    private static YearMonth readYearMonth(String prompt) {
        while (true) {
            String input = readLine(prompt);
            if (input.isEmpty()) {
                return YearMonth.now();
            }
            try {
                return YearMonth.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid month. Use the format yyyy-MM (e.g., 2025-01).");
            }
        }
    }

    private static Category readCategory() {
        Category[] categories = Category.values();
        System.out.println("Select a category:");
        for (int i = 0; i < categories.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, categories[i].getLabel());
        }

        while (true) {
            try {
                int choice = Integer.parseInt(readLine("Category number: "));
                if (choice >= 1 && choice <= categories.length) {
                    return categories[choice - 1];
                }
            } catch (NumberFormatException ignored) {
                // fall through to the message below
            }
            System.out.println("Invalid choice. Please pick a number from the list.");
        }
    }
}