import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class PharmacyInventoryTracker extends JFrame {
    private JTextField medNameField, qtyField, expiryField, priceField, searchField;
    private JTable table;
    private DefaultTableModel tableModel;

    // JDBC Config
    static final String DB_URL = "jdbc:mysql://localhost:3306/pharmacydb";
    static final String USER = "root";
    static final String PASS = "root";

    public PharmacyInventoryTracker() {
        setTitle("Pharmacy Inventory Tracker");
        setSize(900, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Input and Buttons
        JPanel controls = new JPanel(new FlowLayout());

        medNameField = new JTextField(8);
        qtyField = new JTextField(4);
        expiryField = new JTextField(8); // YYYY-MM-DD
        priceField = new JTextField(5);
        searchField = new JTextField(10);

        controls.add(new JLabel("Medicine:"));
        controls.add(medNameField);
        controls.add(new JLabel("Quantity:"));
        controls.add(qtyField);
        controls.add(new JLabel("Expiry (YYYY-MM-DD):"));
        controls.add(expiryField);
        controls.add(new JLabel("Price:"));
        controls.add(priceField);

        JButton addBtn = new JButton("Add New");
        JButton stockBtn = new JButton("Add Stock");
        JButton editBtn = new JButton("Edit");
        JButton deleteBtn = new JButton("Delete");
        JButton searchBtn = new JButton("Search");
        JButton refreshBtn = new JButton("Refresh"); // ✅ new refresh button

        controls.add(addBtn);
        controls.add(stockBtn);
        controls.add(editBtn);
        controls.add(deleteBtn);
        controls.add(new JLabel("Search:"));
        controls.add(searchField);
        controls.add(searchBtn);
        controls.add(refreshBtn); // ✅ add to panel

        add(controls, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Quantity", "Expiry", "Price"}, 0);
        table = new JTable(tableModel);
        JScrollPane sp = new JScrollPane(table);
        add(sp, BorderLayout.CENTER);

        // Button Actions
        addBtn.addActionListener(e -> {
            addMedicine();
            refreshTable();
        });

        stockBtn.addActionListener(e -> {
            updateMedicineQuantity();
            refreshTable();
        });

        editBtn.addActionListener(e -> {
            editMedicine();
            refreshTable();
        });

        deleteBtn.addActionListener(e -> {
            deleteMedicine();
            refreshTable();
        });

        searchBtn.addActionListener(e -> searchMedicine());

        // ✅ Refresh button clears fields and reloads table
        refreshBtn.addActionListener(e -> {
            clearFields();
            refreshTable();
        });

        // Load table on startup
        refreshTable();
        setVisible(true);
    }

    // --- Add Medicine ---
    void addMedicine() {
        String name = medNameField.getText().trim();
        String qtyStr = qtyField.getText().trim();
        String expiry = expiryField.getText().trim();
        String priceStr = priceField.getText().trim();

        if (name.isEmpty() || qtyStr.isEmpty() || expiry.isEmpty() || priceStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields required");
            return;
        }

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO medicines (med_name, quantity, expiry_date, price) VALUES (?, ?, ?, ?)")) {
            ps.setString(1, name);
            ps.setInt(2, Integer.parseInt(qtyStr));
            ps.setDate(3, Date.valueOf(expiry));
            ps.setBigDecimal(4, new java.math.BigDecimal(priceStr));
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Medicine added successfully!");
            clearFields(); // ✅ clear after success
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding medicine: " + ex.getMessage());
        }
    }

    // --- Update Stock ---
    void updateMedicineQuantity() {
        String name = medNameField.getText().trim();
        String qtyStr = qtyField.getText().trim();

        if (name.isEmpty() || qtyStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter medicine name and quantity");
            return;
        }

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE medicines SET quantity = quantity + ? WHERE med_name = ?")) {
            ps.setInt(1, Integer.parseInt(qtyStr));
            ps.setString(2, name);
            int rows = ps.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Stock updated!");
                clearFields(); // ✅ clear after success
            } else {
                JOptionPane.showMessageDialog(this, "Medicine not found. Please add new.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating stock: " + ex.getMessage());
        }
    }

    // --- Edit Medicine ---
    void editMedicine() {
        String name = medNameField.getText().trim();
        String expiry = expiryField.getText().trim();
        String priceStr = priceField.getText().trim();

        if (name.isEmpty() || expiry.isEmpty() || priceStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields required to edit");
            return;
        }

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE medicines SET expiry_date = ?, price = ? WHERE med_name = ?")) {
            ps.setDate(1, Date.valueOf(expiry));
            ps.setBigDecimal(2, new java.math.BigDecimal(priceStr));
            ps.setString(3, name);
            int rows = ps.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Medicine updated!");
                clearFields(); // ✅ clear after success
            } else {
                JOptionPane.showMessageDialog(this, "Medicine not found!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error editing: " + ex.getMessage());
        }
    }

    // --- Delete Medicine ---
    void deleteMedicine() {
        String name = medNameField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter medicine name to delete");
            return;
        }

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement("DELETE FROM medicines WHERE med_name = ?")) {
            ps.setString(1, name);
            int rows = ps.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Medicine deleted successfully!");
                clearFields(); // ✅ clear after success
            } else {
                JOptionPane.showMessageDialog(this, "Medicine not found!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error deleting: " + ex.getMessage());
        }
    }

    // --- Search Medicine ---
    void searchMedicine() {
        String name = searchField.getText().trim();
        tableModel.setRowCount(0);

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM medicines WHERE med_name LIKE ?")) {
            ps.setString(1, "%" + name + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("med_id"));
                row.add(rs.getString("med_name"));
                row.add(rs.getInt("quantity"));
                row.add(rs.getDate("expiry_date"));
                row.add(rs.getBigDecimal("price"));
                tableModel.addRow(row);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error searching: " + ex.getMessage());
        }
    }

    // --- Refresh Table ---
    void refreshTable() {
        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0);
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                 Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM medicines")) {
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                            rs.getInt("med_id"),
                            rs.getString("med_name"),
                            rs.getInt("quantity"),
                            rs.getDate("expiry_date"),
                            rs.getBigDecimal("price")
                    });
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error refreshing: " + ex.getMessage());
            }
        });
    }

    // --- Clear Input Fields ---
    void clearFields() {
        medNameField.setText("");
        qtyField.setText("");
        expiryField.setText("");
        priceField.setText("");
        searchField.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PharmacyInventoryTracker::new);
    }
}