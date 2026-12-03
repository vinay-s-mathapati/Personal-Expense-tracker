import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.*;

public class AddExpenseDialog extends JDialog {
    private final ExpenseTracker tracker;
    private final JTextField dateField = new JTextField(LocalDate.now().toString(), 15);
    private final JTextField amountField = new JTextField(15);
    private final JComboBox<Category> categoryBox = new JComboBox<>(Category.values());
    private final JTextField descriptionField = new JTextField(15);
    private boolean saved = false;

    public AddExpenseDialog(Frame owner, ExpenseTracker tracker) {
        super(owner, "Add Expense", true);
        this.tracker = tracker;

        // Show the readable label instead of the enum name (FOOD -> Food & Dining)
        categoryBox.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel label = new JLabel(value == null ? "" : value.getLabel());
            label.setOpaque(true);
            label.setBackground(isSelected ? list.getSelectionBackground() : list.getBackground());
            label.setForeground(isSelected ? list.getSelectionForeground() : list.getForeground());
            label.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            return label;
        });

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, c, 0, "Date (yyyy-MM-dd)", dateField);
        addRow(form, c, 1, "Amount", amountField);
        addRow(form, c, 2, "Category", categoryBox);
        addRow(form, c, 3, "Description", descriptionField);

        JButton cancel = new JButton("Cancel");
        JButton save = new JButton("Save");
        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> onSave());
        getRootPane().setDefaultButton(save);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(save);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    public boolean isSaved() {
        return saved;
    }

    private void onSave() {
        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            BigDecimal amount = new BigDecimal(amountField.getText().trim());
            if (amount.signum() <= 0) {
                throw new IllegalArgumentException("Amount must be greater than zero.");
            }
            String description = descriptionField.getText().trim();
            if (description.isEmpty()) {
                description = "(no description)";
            }

            tracker.addExpense(date, amount, (Category) categoryBox.getSelectedItem(), description);
            saved = true;
            dispose();
        } catch (DateTimeParseException ex) {
            showError("Date must be in the format yyyy-MM-dd.");
        } catch (NumberFormatException ex) {
            showError("Amount must be a valid number.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid input", JOptionPane.ERROR_MESSAGE);
    }

    private static void addRow(JPanel panel, GridBagConstraints c, int row, String text, JComponent field) {
        c.gridy = row;
        c.gridx = 0;
        c.weightx = 0;
        panel.add(new JLabel(text), c);

        c.gridx = 1;
        c.weightx = 1;
        panel.add(field, c);
    }
}
