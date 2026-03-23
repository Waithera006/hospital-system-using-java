package hospital.gui.panels;

import hospital.model.Medicine;
import hospital.service.MedicineService;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * GUI panel for medicine inventory management.
 */
public class MedicinePanel extends JPanel {
    private final MedicineService medicineService;
    private JTable medTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JLabel countLabel;
    private JLabel alertLabel;

    public MedicinePanel(MedicineService medicineService) {
        this.medicineService = medicineService;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        initComponents();
        refreshTable();
    }

    private void initComponents() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        toolbar.setBackground(new Color(255, 248, 230));
        toolbar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(4, 4, 4, 4)
        ));

        JButton addBtn = createButton("➕ Add Medicine", new Color(0, 130, 0));
        JButton editBtn = createButton("✏ Edit", new Color(0, 100, 180));
        JButton restockBtn = createButton("📦 Restock", new Color(150, 100, 0));
        JButton lowStockBtn = createButton("⚠ Low Stock", new Color(200, 80, 0));
        JButton refreshBtn = createButton("🔄 Refresh", Color.DARK_GRAY);

        addBtn.addActionListener(e -> showAddMedicineDialog());
        editBtn.addActionListener(e -> showEditDialog());
        restockBtn.addActionListener(e -> showRestockDialog());
        lowStockBtn.addActionListener(e -> showLowStockAlert());
        refreshBtn.addActionListener(e -> refreshTable());

        searchField = new JTextField(15);
        JButton searchBtn = createButton("🔍 Search", new Color(0, 100, 180));
        searchBtn.addActionListener(e -> searchMedicine());
        searchField.addActionListener(e -> searchMedicine());
        JButton clearBtn = new JButton("Clear");
        clearBtn.addActionListener(e -> { searchField.setText(""); refreshTable(); });

        toolbar.add(addBtn);
        toolbar.add(editBtn);
        toolbar.add(restockBtn);
        toolbar.add(lowStockBtn);
        toolbar.add(new JSeparator(JSeparator.VERTICAL));
        toolbar.add(new JLabel(" Search:"));
        toolbar.add(searchField);
        toolbar.add(searchBtn);
        toolbar.add(clearBtn);
        toolbar.add(refreshBtn);

        add(toolbar, BorderLayout.NORTH);

        String[] cols = {"Med ID", "Name", "Category", "Price (KES)", "Qty", "Min Stock", "Unit", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        medTable = new JTable(tableModel);
        medTable.setRowHeight(26);
        medTable.setFont(new Font("Arial", Font.PLAIN, 13));
        medTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        medTable.getTableHeader().setBackground(new Color(180, 100, 0));
        medTable.getTableHeader().setForeground(Color.WHITE);
        medTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        medTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (!sel) {
                    String status = (String) t.getModel().getValueAt(r, 7);
                    if ("⚠ LOW STOCK".equals(status)) setBackground(new Color(255, 240, 200));
                    else setBackground(r % 2 == 0 ? Color.WHITE : new Color(255, 252, 240));
                }
                return this;
            }
        });

        medTable.getColumnModel().getColumn(0).setPreferredWidth(70);
        medTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        medTable.getColumnModel().getColumn(2).setPreferredWidth(130);
        medTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        medTable.getColumnModel().getColumn(4).setPreferredWidth(70);
        medTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        medTable.getColumnModel().getColumn(6).setPreferredWidth(80);
        medTable.getColumnModel().getColumn(7).setPreferredWidth(100);

        add(new JScrollPane(medTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        countLabel = new JLabel(" Total Medicines: 0");
        countLabel.setFont(new Font("Arial", Font.BOLD, 12));
        alertLabel = new JLabel("");
        alertLabel.setFont(new Font("Arial", Font.BOLD, 12));
        alertLabel.setForeground(new Color(200, 80, 0));
        bottomPanel.add(countLabel, BorderLayout.WEST);
        bottomPanel.add(alertLabel, BorderLayout.EAST);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(3, 5, 3, 5));
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Medicine> list = medicineService.getAllMedicines();
        for (Medicine m : list) {
            tableModel.addRow(new Object[]{
                m.getMedicineId(), m.getName(), m.getCategory(),
                String.format("%.2f", m.getPrice()), m.getQuantity(),
                m.getMinimumStock(), m.getUnit(),
                m.isLowStock() ? "⚠ LOW STOCK" : "OK"
            });
        }
        countLabel.setText(" Total: " + list.size());
        long low = list.stream().filter(Medicine::isLowStock).count();
        if (low > 0) alertLabel.setText("⚠ " + low + " item(s) low on stock!  ");
        else alertLabel.setText("");
    }

    private void searchMedicine() {
        String q = searchField.getText().trim();
        List<Medicine> results = medicineService.searchByName(q);
        tableModel.setRowCount(0);
        for (Medicine m : results) {
            tableModel.addRow(new Object[]{
                m.getMedicineId(), m.getName(), m.getCategory(),
                String.format("%.2f", m.getPrice()), m.getQuantity(),
                m.getMinimumStock(), m.getUnit(),
                m.isLowStock() ? "⚠ LOW STOCK" : "OK"
            });
        }
        countLabel.setText(" Found: " + results.size());
    }

    private void showAddMedicineDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            "Add New Medicine", true);
        dialog.setSize(420, 380);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        JTextField nameField = new JTextField(18);
        JComboBox<String> catBox = new JComboBox<>(new String[]{
            "Analgesic", "Antibiotic", "Antidiabetic", "Antihypertensive",
            "Anti-inflammatory", "Anticoagulant", "Antacid", "Bronchodilator", "Other"
        });
        JTextField priceField = new JTextField("0.00", 8);
        JTextField qtyField = new JTextField("0", 6);
        JTextField minField = new JTextField("10", 6);
        JComboBox<String> unitBox = new JComboBox<>(new String[]{"tablets", "capsules", "ml", "inhaler", "vials", "sachets"});
        JTextField mfgField = new JTextField(18);

        Object[][] rows = {
            {"Name *", nameField}, {"Category", catBox}, {"Price (KES)", priceField},
            {"Quantity", qtyField}, {"Min Stock", minField}, {"Unit", unitBox}, {"Manufacturer", mfgField}
        };

        for (int i = 0; i < rows.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0.4;
            JLabel lbl = new JLabel(rows[i][0] + ":");
            lbl.setFont(new Font("Arial", Font.BOLD, 12));
            form.add(lbl, gbc);
            gbc.gridx = 1; gbc.weightx = 0.6;
            form.add((Component) rows[i][1], gbc);
        }

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = createButton("💾 Add Medicine", new Color(0, 130, 0));
        JButton cancelBtn = new JButton("Cancel");
        saveBtn.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                String cat = (String) catBox.getSelectedItem();
                double price = Double.parseDouble(priceField.getText().trim());
                int qty = Integer.parseInt(qtyField.getText().trim());
                int min = Integer.parseInt(minField.getText().trim());
                String unit = (String) unitBox.getSelectedItem();
                String mfg = mfgField.getText().trim();
                Medicine m = medicineService.addMedicine(name, cat, price, qty, min, unit, mfg);
                JOptionPane.showMessageDialog(dialog,
                    "✅ Medicine added!\nID: " + m.getMedicineId(), "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid number in price/quantity fields.",
                    "Validation", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        cancelBtn.addActionListener(e -> dialog.dispose());
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showEditDialog() {
        int row = medTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a medicine first."); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        try {
            Medicine m = medicineService.findById(id);
            String priceStr = JOptionPane.showInputDialog(this, "New price (KES):", m.getPrice());
            if (priceStr == null) return;
            String qtyStr = JOptionPane.showInputDialog(this, "New quantity:", m.getQuantity());
            if (qtyStr == null) return;
            medicineService.updateMedicine(id, Double.parseDouble(priceStr),
                Integer.parseInt(qtyStr), m.getMinimumStock());
            JOptionPane.showMessageDialog(this, "✅ Medicine updated.", "Done", JOptionPane.INFORMATION_MESSAGE);
            refreshTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showRestockDialog() {
        int row = medTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a medicine first."); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);
        String amtStr = JOptionPane.showInputDialog(this, "Restock amount for " + name + ":");
        if (amtStr != null) {
            try {
                int amount = Integer.parseInt(amtStr.trim());
                medicineService.restock(id, amount);
                JOptionPane.showMessageDialog(this, "✅ Restocked " + amount + " units of " + name,
                    "Restocked", JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid number.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showLowStockAlert() {
        List<Medicine> low = medicineService.getLowStockMedicines();
        if (low.isEmpty()) {
            JOptionPane.showMessageDialog(this, "✅ All medicines are adequately stocked.",
                "Stock Status", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder("⚠ LOW STOCK ALERT\n\n");
        sb.append(String.format("%-25s %8s %10s%n", "Medicine", "Current", "Min. Required"));
        sb.append("-".repeat(45)).append("\n");
        for (Medicine m : low) {
            sb.append(String.format("%-25s %8d %10d%n",
                m.getName(), m.getQuantity(), m.getMinimumStock()));
        }
        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
            "Low Stock - " + low.size() + " item(s)", JOptionPane.WARNING_MESSAGE);
    }

    private JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
