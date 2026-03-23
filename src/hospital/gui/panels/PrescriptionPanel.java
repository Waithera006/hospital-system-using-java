package hospital.gui.panels;

import hospital.model.*;
import hospital.service.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

/**
 * GUI panel for managing prescriptions.
 */
public class PrescriptionPanel extends JPanel {
    private final PrescriptionService prescriptionService;
    private final PatientService patientService;
    private final MedicineService medicineService;
    private final DoctorService doctorService;

    private JTable rxTable;
    private DefaultTableModel tableModel;

    public PrescriptionPanel(PrescriptionService rxs, PatientService ps,
                              MedicineService ms, DoctorService ds) {
        this.prescriptionService = rxs;
        this.patientService = ps;
        this.medicineService = ms;
        this.doctorService = ds;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        initComponents();
        refreshTable();
    }

    private void initComponents() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        toolbar.setBackground(new Color(245, 235, 255));
        toolbar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(4, 4, 4, 4)
        ));

        JButton newBtn = createButton("➕ New Prescription", new Color(100, 0, 150));
        JButton viewBtn = createButton("📄 View Receipt", new Color(0, 100, 180));
        JButton dispenseBtn = createButton("💊 Dispense", new Color(0, 130, 0));
        JButton refreshBtn = createButton("🔄 Refresh", Color.DARK_GRAY);

        newBtn.addActionListener(e -> showNewPrescriptionDialog());
        viewBtn.addActionListener(e -> viewReceipt());
        dispenseBtn.addActionListener(e -> dispenseMedicines());
        refreshBtn.addActionListener(e -> refreshTable());

        toolbar.add(newBtn);
        toolbar.add(viewBtn);
        toolbar.add(dispenseBtn);
        toolbar.add(refreshBtn);
        add(toolbar, BorderLayout.NORTH);

        String[] cols = {"Prescription ID", "Patient", "Doctor", "Diagnosis", "Date", "Items", "Total (KES)"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        rxTable = new JTable(tableModel);
        rxTable.setRowHeight(26);
        rxTable.setFont(new Font("Arial", Font.PLAIN, 13));
        rxTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        rxTable.getTableHeader().setBackground(new Color(100, 0, 150));
        rxTable.getTableHeader().setForeground(Color.WHITE);

        rxTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (!sel) setBackground(r % 2 == 0 ? Color.WHITE : new Color(248, 240, 255));
                return this;
            }
        });

        rxTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) viewReceipt();
            }
        });

        add(new JScrollPane(rxTable), BorderLayout.CENTER);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Prescription rx : prescriptionService.getAllPrescriptions()) {
            tableModel.addRow(new Object[]{
                rx.getPrescriptionId(), rx.getPatientName(), "Dr. " + rx.getDoctorName(),
                rx.getDiagnosis(), rx.getIssueDate(), rx.getItems().size(),
                String.format("%.2f", rx.getTotalCost())
            });
        }
    }

    private void showNewPrescriptionDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            "New Prescription", true);
        dialog.setSize(700, 580);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(5, 5));

        // Top form
        JPanel topForm = new JPanel(new GridLayout(2, 4, 8, 8));
        topForm.setBorder(BorderFactory.createTitledBorder(" Patient & Doctor Info "));
        topForm.setBackground(new Color(250, 245, 255));

        JTextField patientIdField = new JTextField();
        JTextField patientNameField = new JTextField();
        List<String> docNames = doctorService.getDoctorNames();
        JComboBox<String> docBox = new JComboBox<>(docNames.toArray(new String[0]));
        JTextField diagnosisField = new JTextField();

        patientIdField.addFocusListener(new FocusAdapter() {
            public void focusLost(FocusEvent e) {
                try {
                    Patient p = patientService.findById(patientIdField.getText().trim());
                    patientNameField.setText(p.getName());
                } catch (Exception ex) { /* ignore */ }
            }
        });

        topForm.add(new JLabel("  Patient ID:")); topForm.add(patientIdField);
        topForm.add(new JLabel("  Patient Name:")); topForm.add(patientNameField);
        topForm.add(new JLabel("  Doctor:")); topForm.add(docBox);
        topForm.add(new JLabel("  Diagnosis:")); topForm.add(diagnosisField);

        // Medicine items table
        String[] cols = {"Medicine", "ID", "Quantity", "Dosage", "Instructions"};
        DefaultTableModel itemModel = new DefaultTableModel(cols, 0);
        JTable itemTable = new JTable(itemModel);
        itemTable.setRowHeight(24);
        itemTable.getTableHeader().setBackground(new Color(100, 0, 150));
        itemTable.getTableHeader().setForeground(Color.WHITE);

        JPanel medAddPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        medAddPanel.setBackground(new Color(248, 240, 255));
        List<Medicine> allMeds = medicineService.getAllMedicines();
        String[] medNames = allMeds.stream().map(m -> m.getMedicineId() + " - " + m.getName())
                .toArray(String[]::new);
        JComboBox<String> medBox = new JComboBox<>(medNames);
        JTextField qtyField = new JTextField("1", 4);
        JTextField dosageField = new JTextField("1 tablet twice daily", 18);
        JTextField instrField = new JTextField("Take after meals", 18);
        JButton addMedBtn = createButton("+ Add Medicine", new Color(100, 0, 150));

        medAddPanel.add(new JLabel("Medicine:")); medAddPanel.add(medBox);
        medAddPanel.add(new JLabel("Qty:")); medAddPanel.add(qtyField);
        medAddPanel.add(new JLabel("Dosage:")); medAddPanel.add(dosageField);
        medAddPanel.add(new JLabel("Instr:")); medAddPanel.add(instrField);
        medAddPanel.add(addMedBtn);

        List<String[]> prescribedMeds = new ArrayList<>();

        addMedBtn.addActionListener(e -> {
            String medEntry = (String) medBox.getSelectedItem();
            if (medEntry == null) return;
            String medId = medEntry.split(" - ")[0];
            String medName = medEntry.split(" - ")[1];
            try {
                int qty = Integer.parseInt(qtyField.getText().trim());
                String dosage = dosageField.getText().trim();
                String instr = instrField.getText().trim();
                itemModel.addRow(new Object[]{medName, medId, qty, dosage, instr});
                prescribedMeds.add(new String[]{medId, medName, String.valueOf(qty), dosage, instr});
                qtyField.setText("1");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid quantity.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel centerPanel = new JPanel(new BorderLayout(3, 3));
        centerPanel.add(medAddPanel, BorderLayout.NORTH);
        JScrollPane tableScroll = new JScrollPane(itemTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder(" Prescribed Medicines "));
        centerPanel.add(tableScroll, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = createButton("💾 Create Prescription", new Color(0, 130, 0));
        JButton cancelBtn = new JButton("Cancel");

        saveBtn.addActionListener(e -> {
            try {
                String pid = patientIdField.getText().trim();
                String pname = patientNameField.getText().trim();
                String doc = (String) docBox.getSelectedItem();
                String diag = diagnosisField.getText().trim();

                if (pid.isEmpty() || pname.isEmpty() || diag.isEmpty())
                    throw new IllegalArgumentException("Fill in all required fields.");
                if (prescribedMeds.isEmpty())
                    throw new IllegalArgumentException("Add at least one medicine.");

                Prescription rx = prescriptionService.createPrescription(pid, pname, doc, diag);
                List<String> allWarnings = new ArrayList<>();

                for (String[] med : prescribedMeds) {
                    List<String> warnings = prescriptionService.addMedicineToPrescription(
                        rx.getPrescriptionId(), med[0], Integer.parseInt(med[2]), med[3], med[4]);
                    allWarnings.addAll(warnings);
                }

                if (!allWarnings.isEmpty()) {
                    StringBuilder warnMsg = new StringBuilder("⚠ DRUG INTERACTION WARNINGS:\n\n");
                    allWarnings.forEach(w -> warnMsg.append(w).append("\n"));
                    warnMsg.append("\nPrescription created but please review interactions.");
                    JOptionPane.showMessageDialog(dialog, warnMsg.toString(),
                        "Drug Interaction Warning", JOptionPane.WARNING_MESSAGE);
                }

                JOptionPane.showMessageDialog(dialog,
                    "✅ Prescription created!\nID: " + rx.getPrescriptionId() +
                    "\nTotal: KES " + String.format("%.2f", rx.getTotalCost()),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        cancelBtn.addActionListener(e -> dialog.dispose());
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        dialog.add(topForm, BorderLayout.NORTH);
        dialog.add(centerPanel, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void viewReceipt() {
        int row = rxTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a prescription first."); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        try {
            String receipt = prescriptionService.generateReceipt(id);
            JTextArea area = new JTextArea(receipt);
            area.setEditable(false);
            area.setFont(new Font("Monospaced", Font.PLAIN, 13));
            JDialog d = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Prescription Receipt - " + id, true);
            d.setSize(500, 480);
            d.setLocationRelativeTo(this);
            d.add(new JScrollPane(area), BorderLayout.CENTER);
            JButton printBtn = createButton("🖨 Print Receipt", new Color(0, 100, 180));
            printBtn.addActionListener(e -> {
                try { area.print(); } catch (Exception ex) {
                    JOptionPane.showMessageDialog(d, "Print failed: " + ex.getMessage());
                }
            });
            d.add(printBtn, BorderLayout.SOUTH);
            d.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void dispenseMedicines() {
        int row = rxTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a prescription first."); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Dispense medicines for prescription " + id + "?\nThis will reduce stock levels.",
            "Confirm Dispense", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                prescriptionService.dispensePrescription(id);
                JOptionPane.showMessageDialog(this, "✅ Medicines dispensed successfully.",
                    "Dispensed", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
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
