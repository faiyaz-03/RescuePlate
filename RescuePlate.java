import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * RescuePlate - Food Waste Reduction System
 * Java Swing desktop application.
 */
public class RescuePlate extends JFrame {
    private final Inventory inventory = new Inventory();
    private final ExpiryTracker expiryTracker = new ExpiryTracker();
    private final WasteReport wasteReport = new WasteReport();
    private final List<Donation> donations = new ArrayList<Donation>();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Name", "Type", "Quantity", "Price/unit", "Expiry", "Days left", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JTextField nameField = new JTextField(10);
    private final JTextField quantityField = new JTextField(5);
    private final JTextField priceField = new JTextField(7);
    private final JTextField expiryField = new JTextField(10);
    private final JComboBox<String> typeBox =
            new JComboBox<String>(new String[]{"Fresh", "Packaged"});

    public RescuePlate() {
        super("RescuePlate - Food Waste Reduction System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 570);
        setMinimumSize(new Dimension(850, 500));
        setLocationRelativeTo(null);
        buildUI();
        loadData();
        refreshTable();
    }

    private void buildUI() {
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Food:"));
        form.add(nameField);
        form.add(new JLabel("Type:"));
        form.add(typeBox);
        form.add(new JLabel("Qty:"));
        form.add(quantityField);
        form.add(new JLabel("Price/unit:"));
        form.add(priceField);
        form.add(new JLabel("Expiry (YYYY-MM-DD):"));
        form.add(expiryField);

        JButton addButton = new JButton("Add Food");
        JButton useButton = new JButton("Use / Remove");
        JButton wasteButton = new JButton("Record Waste");
        JButton donateButton = new JButton("Donate");
        JButton useFirstButton = new JButton("Use First");
        JButton reportButton = new JButton("Report");

        addButton.addActionListener(e -> addFood());
        useButton.addActionListener(e -> useFood());
        wasteButton.addActionListener(e -> recordWaste());
        donateButton.addActionListener(e -> donateFood());
        useFirstButton.addActionListener(e -> showUseFirst());
        reportButton.addActionListener(e -> showReport());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addButton);
        buttons.add(useButton);
        buttons.add(wasteButton);
        buttons.add(donateButton);
        buttons.add(useFirstButton);
        buttons.add(reportButton);

        JPanel north = new JPanel(new BorderLayout());
        north.add(form, BorderLayout.NORTH);
        north.add(buttons, BorderLayout.SOUTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.setFillsViewportHeight(true);

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel note = new JLabel("Date warnings are estimates only. Always follow the food label and food-safety guidance.");
        note.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        add(note, BorderLayout.SOUTH);
    }

    private void addFood() {
        try {
            String name = nameField.getText().trim();
            int quantity = Integer.parseInt(quantityField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim());
            LocalDate expiry = LocalDate.parse(expiryField.getText().trim());

            if (name.isEmpty() || quantity <= 0 || price < 0) {
                throw new IllegalArgumentException();
            }

            FoodItem item = "Fresh".equals(typeBox.getSelectedItem())
                    ? new FreshFood(name, quantity, price, expiry)
                    : new PackagedFood(name, quantity, price, expiry);

            inventory.addItem(item);
            saveData();
            refreshTable();

            nameField.setText("");
            quantityField.setText("");
            priceField.setText("");
            expiryField.setText("");
            nameField.requestFocus();
        } catch (Exception ex) {
            showError("Please enter valid information. Date format: YYYY-MM-DD; quantity must be positive; price cannot be negative.");
        }
    }

    private FoodItem selectedFood() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Please select a food item from the table.");
            return null;
        }

        String name = String.valueOf(tableModel.getValueAt(row, 0));
        LocalDate expiry = LocalDate.parse(String.valueOf(tableModel.getValueAt(row, 4)));
        FoodItem item = inventory.findItem(name, expiry);
        if (item == null) showError("Could not find the selected food item.");
        return item;
    }

    private void useFood() {
        FoodItem item = selectedFood();
        if (item == null) return;

        String input = JOptionPane.showInputDialog(this, "Quantity to use/remove:", "1");
        if (input == null) return;

        try {
            int amount = Integer.parseInt(input.trim());
            if (amount <= 0 || amount > item.getQuantity()) throw new IllegalArgumentException();

            wasteReport.recordUsedFoodValue(item, amount);
            inventory.removeQuantity(item, amount);
            saveData();
            refreshTable();
        } catch (Exception ex) {
            showError("Enter a quantity from 1 to the available amount.");
        }
    }

    private void recordWaste() {
        FoodItem item = selectedFood();
        if (item == null) return;

        String input = JOptionPane.showInputDialog(this, "Quantity wasted:", "1");
        if (input == null) return;

        try {
            int amount = Integer.parseInt(input.trim());
            if (amount <= 0 || amount > item.getQuantity()) throw new IllegalArgumentException();

            String reason = JOptionPane.showInputDialog(this, "Reason for waste:");
            if (reason == null) return;

            wasteReport.record(item, amount, reason);
            inventory.removeQuantity(item, amount);
            saveData();
            refreshTable();
        } catch (Exception ex) {
            showError("Enter a valid quantity.");
        }
    }

    private void donateFood() {
        FoodItem item = selectedFood();
        if (item == null) return;

        String input = JOptionPane.showInputDialog(this, "Quantity to donate:", "1");
        if (input == null) return;

        try {
            int amount = Integer.parseInt(input.trim());
            if (amount <= 0 || amount > item.getQuantity()) throw new IllegalArgumentException();

            String recipient = JOptionPane.showInputDialog(this, "Donation recipient:");
            if (recipient == null || recipient.trim().isEmpty()) return;

            donations.add(new Donation(item.getName(), amount, recipient.trim(), LocalDate.now()));
            inventory.removeQuantity(item, amount);
            saveData();
            refreshTable();
            JOptionPane.showMessageDialog(this, "Donation recorded.");
        } catch (Exception ex) {
            showError("Enter a valid quantity.");
        }
    }

    private void showUseFirst() {
        List<FoodItem> sorted = expiryTracker.getUseFirstItems(inventory.getItems());
        if (sorted.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your inventory is empty.");
            return;
        }

        StringBuilder message = new StringBuilder("Use these items first:\\n\\n");
        for (FoodItem item : sorted) {
            message.append(item.getName()).append(" - ")
                    .append(item.predictExpiry()).append(" (")
                    .append(expiryTracker.getStatus(item)).append(")\\n");
        }
        JOptionPane.showMessageDialog(this, message.toString(), "Use First", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showReport() {
        StringBuilder message = new StringBuilder();
        message.append("Food items in inventory: ").append(inventory.getItems().size()).append("\\n");
        message.append("Waste records: ").append(wasteReport.getRecords().size()).append("\\n");
        message.append(String.format("Estimated value of recorded waste: %.2f\\n",
                wasteReport.getTotalWasteValue()));
        message.append(String.format("Estimated value of food used before predicted expiry: %.2f\\n",
                wasteReport.getEstimatedMoneySaved()));
        message.append("Donations recorded this session: ").append(donations.size());

        JOptionPane.showMessageDialog(this, message.toString(),
                "RescuePlate Report", JOptionPane.INFORMATION_MESSAGE);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (FoodItem item : inventory.getItems()) {
            long days = ChronoUnit.DAYS.between(LocalDate.now(), item.predictExpiry());
            tableModel.addRow(new Object[]{
                    item.getName(), item.getType(), item.getQuantity(),
                    String.format("%.2f", item.getPrice()), item.getExpiryDate(),
                    days, expiryTracker.getStatus(item)
            });
        }
    }

    private void loadData() {
        File file = new File("rescueplate_inventory.csv");
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length != 5) continue;

                String name = parts[0];
                String type = parts[1];
                int quantity = Integer.parseInt(parts[2]);
                double price = Double.parseDouble(parts[3]);
                LocalDate expiry = LocalDate.parse(parts[4]);

                FoodItem item = "Fresh".equals(type)
                        ? new FreshFood(name, quantity, price, expiry)
                        : new PackagedFood(name, quantity, price, expiry);
                inventory.addItem(item);
            }
        } catch (Exception ex) {
            showError("Could not load saved inventory. Check rescueplate_inventory.csv.");
        }
    }

    private void saveData() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("rescueplate_inventory.csv"))) {
            for (FoodItem item : inventory.getItems()) {
                // Commas in food names are replaced so the simple CSV format stays readable.
                String safeName = item.getName().replace(",", " ");
                writer.println(safeName + "," + item.getType() + ","
                        + item.getQuantity() + "," + item.getPrice() + ","
                        + item.getExpiryDate());
            }
        } catch (IOException ex) {
            showError("Could not save inventory. Check folder permissions.");
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "RescuePlate", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RescuePlate().setVisible(true));
    }
}
