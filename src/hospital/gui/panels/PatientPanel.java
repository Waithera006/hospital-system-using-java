package hospital.gui.panels;

import hospital.model.Patient;
import hospital.model.Visit;
import hospital.service.PatientService;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * GUI panel for managing patients.
 * Register, search, view, edit, and delete patient records.
 */
public class PatientPanel extends JPanel {

    private final PatientService patientService;

    private JTable patientTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> searchType;
    private JLabel countLabel;

    public PatientPanel(PatientService patientService) {
        this.patientService = patientService;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        initComponents();
        refreshTable();
    }

    private void initComponents() {
        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        toolbar.setBackground(new Color(235, 245, 255));
        toolbar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(4, 4, 4, 4)
        ));

        JButton addBtn = createButton("➕ Register Patient", new Color(0, 130, 0));
        JButton editBtn = createButton("✏ Edit", new Color(0, 100, 180));
        JButton deleteBtn = createButton("🗑 Delete", new Color(180, 0, 0));
        JButton historyBtn = createButton("📋 View History", new Color(100, 0, 150));
        JButton refreshBtn = createButton("🔄 Refresh", Color.DARK_GRAY);

        addBtn.setMnemonic(KeyEvent.VK_N);
        addBtn.addActionListener(e -> showAddPatientDialog());
        editBtn.addActionListener(e -> showEditPatientDialog());
        deleteBtn.addActionListener(e -> deleteSelectedPatient());
        historyBtn.addActionListener(e -> showVisitHistory());
        refreshBtn.addActionListener(e -> refreshTable());

        toolbar.add(addBtn);
        toolbar.add(editBtn);
        toolbar.add(deleteBtn);
        toolbar.add(new JSeparator(JSeparator.VERTICAL));
        toolbar.add(historyBtn);
        toolbar.add(Box.createHorizontalStrut(20));

        // Search bar
        searchType = new JComboBox<>(new String[]{"Name", "ID", "Contact", "Blood Type"});
        searchField = new JTextField(18);
        searchField.putClientProperty("JTextField.placeholderText", "Search patients...");
        JButton searchBtn = createButton("🔍 Search", new Color(0, 100, 180));
        searchBtn.addActionListener(e -> searchPatients());
        searchField.addActionListener(e -> searchPatients());
        JButton clearBtn = new JButton("Clear");
        clearBtn.addActionListener(e -> { searchField.setText(""); refreshTable(); });

        toolbar.add(new JLabel("Search by:"));
        toolbar.add(searchType);
        toolbar.add(searchField);
        toolbar.add(searchBtn);
        toolbar.add(clearBtn);
        toolbar.add(refreshBtn);

        add(toolbar, BorderLayout.NORTH);

        // Table
        String[] cols = {"Patient ID", "Name", "Age", "Gender", "Contact", "Blood Type", "Reg. Date"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        patientTable = new JTable(tableModel);
        patientTable.setRowHeight(26);
        patientTable.setFont(new Font("Arial", Font.PLAIN, 13));
        patientTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        patientTable.getTableHeader().setBackground(new Color(0, 86, 148));
        patientTable.getTableHeader().setForeground(Color.WHITE);
        patientTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        patientTable.setGridColor(new Color(220, 230, 245));
        patientTable.setShowGrid(true);

        // Alternating row colors
        patientTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (!sel) setBackground(r % 2 == 0 ? Color.WHITE : new Color(240, 247, 255));
                return this;
            }
        });

        patientTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) showEditPatientDialog();
            }
        });

        // Column widths
        patientTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        patientTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        patientTable.getColumnModel().getColumn(2).setPreferredWidth(50);
        patientTable.getColumnModel().getColumn(3).setPreferredWidth(70);
        patientTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        patientTable.getColumnModel().getColumn(5).setPreferredWidth(90);
        patientTable.getColumnModel().getColumn(6).setPreferredWidth(110);

        JScrollPane scroll = new JScrollPane(patientTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(180, 210, 240)));
        add(scroll, BorderLayout.CENTER);

        // Bottom stats bar
        countLabel = new JLabel(" Total Patients: 0");
        countLabel.setFont(new Font("Arial", Font.BOLD, 12));
        countLabel.setForeground(new Color(0, 86, 148));
        countLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 2, 5));
        add(countLabel, BorderLayout.SOUTH);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Patient> patients = patientService.getAllPatients();
        for (Patient p : patients) {
            tableModel.addRow(new Object[]{
                p.getPatientId(), p.getName(), p.getAge(), p.getGender(),
                p.getContact(), p.getBloodType(), p.getRegistrationDate()
            });
        }
        countLabel.setText(" Total Patients: " + patients.size());
    }

    private void searchPatients() {
        String query = searchField.getText().trim();
        String type = (String) searchType.getSelectedItem();
        List<Patient> results;
        try {
            switch (type) {
                case "ID":
                    try { results = List.of(patientService.findById(query)); }
                    catch (Exception e) { results = List.of(); }
                    break;
                case "Contact": results = patientService.searchByContact(query); break;
                case "Blood Type": results = patientService.searchByBloodType(query); break;
                default: results = patientService.searchByName(query);
            }
            tableModel.setRowCount(0);
            for (Patient p : results) {
                tableModel.addRow(new Object[]{
                    p.getPatientId(), p.getName(), p.getAge(), p.getGender(),
                    p.getContact(), p.getBloodType(), p.getRegistrationDate()
                });
            }
            countLabel.setText(" Found: " + results.size() + " patient(s)");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Search error: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAddPatientDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            "Register New Patient", true);
        dialog.setSize(500, 520);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        JTextField nameField = new JTextField(20);
        JTextField ageField = new JTextField(5);
        JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        JTextField contactField = new JTextField(15);
        JTextField emailField = new JTextField(20);
        JTextField addressField = new JTextField(20);
        JComboBox<String> bloodBox = new JComboBox<>(new String[]{"A+","A-","B+","B-","AB+","AB-","O+","O-","Unknown"});
        JTextArea historyArea = new JTextArea(3, 20);
        historyArea.setLineWrap(true);

        String[][] fields = {
            {"Full Name *", ""}, {"Age *", ""}, {"Gender *", ""}, {"Contact *", ""},
            {"Email", ""}, {"Address", ""}, {"Blood Type", ""}, {"Medical History", ""}
        };
        Component[] components = {nameField, ageField, genderBox, contactField,
                                   emailField, addressField, bloodBox, new JScrollPane(historyArea)};

        for (int i = 0; i < fields.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0.3;
            JLabel lbl = new JLabel(fields[i][0] + ":");
            lbl.setFont(new Font("Arial", Font.BOLD, 12));
            form.add(lbl, gbc);
            gbc.gridx = 1; gbc.weightx = 0.7;
            form.add(components[i], gbc);
        }

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = createButton("💾 Register", new Color(0, 130, 0));
        JButton cancelBtn = new JButton("Cancel");
        saveBtn.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                int age = Integer.parseInt(ageField.getText().trim());
                String gender = (String) genderBox.getSelectedItem();
                String contact = contactField.getText().trim();
                String email = emailField.getText().trim();
                String address = addressField.getText().trim();
                String blood = (String) bloodBox.getSelectedItem();
                String history = historyArea.getText().trim();

                Patient p = patientService.registerPatient(name, age, gender, contact,
                        email, address, blood, history);
                JOptionPane.showMessageDialog(dialog,
                    "✅ Patient registered successfully!\nID: " + p.getPatientId(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid age (number).",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        cancelBtn.addActionListener(e -> dialog.dispose());
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        dialog.add(new JLabel("  Fill in patient details (* required)", JLabel.LEFT), BorderLayout.NORTH);
        dialog.add(new JScrollPane(form), BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showEditPatientDialog() {
        int row = patientTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a patient to edit.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        try {
            Patient p = patientService.findById(id);
            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Edit Patient: " + p.getName(), true);
            dialog.setSize(480, 420);
            dialog.setLocationRelativeTo(this);
            dialog.setLayout(new BorderLayout());

            JPanel form = new JPanel(new GridBagLayout());
            form.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(5, 5, 5, 5);

            JTextField nameField = new JTextField(p.getName(), 20);
            JTextField ageField = new JTextField(String.valueOf(p.getAge()), 5);
            JTextField contactField = new JTextField(p.getContact(), 15);
            JTextField emailField = new JTextField(p.getEmail() != null ? p.getEmail() : "", 20);
            JTextField addressField = new JTextField(p.getAddress() != null ? p.getAddress() : "", 20);
            JTextArea historyArea = new JTextArea(p.getMedicalHistory() != null ? p.getMedicalHistory() : "", 3, 20);

            Object[][] rows = {
                {"Full Name", nameField}, {"Age", ageField}, {"Contact", contactField},
                {"Email", emailField}, {"Address", addressField}, {"Medical History", new JScrollPane(historyArea)}
            };

            for (int i = 0; i < rows.length; i++) {
                gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0.3;
                JLabel lbl = new JLabel(rows[i][0] + ":");
                lbl.setFont(new Font("Arial", Font.BOLD, 12));
                form.add(lbl, gbc);
                gbc.gridx = 1; gbc.weightx = 0.7;
                form.add((Component) rows[i][1], gbc);
            }

            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton saveBtn = createButton("💾 Save Changes", new Color(0, 130, 0));
            JButton cancelBtn = new JButton("Cancel");
            saveBtn.addActionListener(e -> {
                try {
                    int age = Integer.parseInt(ageField.getText().trim());
                    patientService.updatePatient(id, nameField.getText().trim(), age,
                        contactField.getText().trim(), emailField.getText().trim(),
                        addressField.getText().trim(), historyArea.getText().trim());
                    JOptionPane.showMessageDialog(dialog, "✅ Patient updated successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshTable();
                    dialog.dispose();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            cancelBtn.addActionListener(e -> dialog.dispose());
            btnPanel.add(saveBtn);
            btnPanel.add(cancelBtn);

            dialog.add(form, BorderLayout.CENTER);
            dialog.add(btnPanel, BorderLayout.SOUTH);
            dialog.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedPatient() {
        int row = patientTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a patient to delete.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete patient: " + name + " (" + id + ")?\nThis action cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean removed = patientService.deletePatient(id);
            if (removed) {
                JOptionPane.showMessageDialog(this, "Patient deleted.", "Deleted",
                    JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
            }
        }
    }

    private void showVisitHistory() {
        int row = patientTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a patient.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        try {
            Patient p = patientService.findById(id);
            List<Visit> history = p.getVisitHistory();

            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Visit History: " + p.getName(), true);
            dialog.setSize(650, 420);
            dialog.setLocationRelativeTo(this);

            String[] cols = {"Visit ID", "Date", "Doctor", "Diagnosis", "Status"};
            DefaultTableModel model = new DefaultTableModel(cols, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };
            for (Visit v : history) {
                model.addRow(new Object[]{
                    v.getVisitId(), v.getVisitDate().toLocalDate(),
                    v.getDoctorName(), v.getDiagnosis(), v.getStatus()
                });
            }

            JTable table = new JTable(model);
            table.setRowHeight(25);
            table.setFont(new Font("Arial", Font.PLAIN, 12));
            table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

            JPanel top = new JPanel(new BorderLayout());
            top.add(new JLabel("  Patient: " + p.getName() + " | ID: " + id
                + " | Total visits: " + history.size(), JLabel.LEFT), BorderLayout.WEST);

            // Add Visit button for demo
            JButton addVisitBtn = createButton("+ Add Visit Note", new Color(0, 100, 180));
            addVisitBtn.addActionListener(e -> {
                String doctor = JOptionPane.showInputDialog(dialog, "Enter doctor name:");
                String diag = JOptionPane.showInputDialog(dialog, "Enter diagnosis:");
                if (doctor != null && diag != null) {
                    Visit v = new Visit("V" + System.currentTimeMillis(), id, doctor,
                            LocalDateTime.now(), diag, "");
                    v.setStatus("COMPLETED");
                    patientService.addVisitToHistory(id, v);
                    model.addRow(new Object[]{v.getVisitId(), v.getVisitDate().toLocalDate(),
                        v.getDoctorName(), v.getDiagnosis(), v.getStatus()});
                }
            });
            top.add(addVisitBtn, BorderLayout.EAST);
            top.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

            dialog.setLayout(new BorderLayout());
            dialog.add(top, BorderLayout.NORTH);
            dialog.add(new JScrollPane(table), BorderLayout.CENTER);

            if (history.isEmpty()) {
                dialog.add(new JLabel("No visit history found for this patient.", JLabel.CENTER),
                    BorderLayout.CENTER);
            }
            dialog.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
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
