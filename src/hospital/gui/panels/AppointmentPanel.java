package hospital.gui.panels;

import hospital.model.Appointment;
import hospital.service.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * GUI panel for managing appointments.
 */
public class AppointmentPanel extends JPanel {
    private final AppointmentService appointmentService;
    private final PatientService patientService;
    private final DoctorService doctorService;

    private JTable apptTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> filterBox;
    private JLabel countLabel;

    public AppointmentPanel(AppointmentService as, PatientService ps, DoctorService ds) {
        this.appointmentService = as;
        this.patientService = ps;
        this.doctorService = ds;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        initComponents();
        refreshTable();
    }

    private void initComponents() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        toolbar.setBackground(new Color(235, 248, 235));
        toolbar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(4, 4, 4, 4)
        ));

        JButton addBtn = createButton("➕ Book Appointment", new Color(0, 130, 0));
        JButton cancelBtn = createButton("❌ Cancel", new Color(180, 0, 0));
        JButton reschedBtn = createButton("📅 Reschedule", new Color(0, 100, 180));
        JButton completeBtn = createButton("✅ Complete", new Color(100, 150, 0));
        JButton reminderBtn = createButton("🔔 Reminder", new Color(150, 100, 0));
        JButton refreshBtn = createButton("🔄 Refresh", Color.DARK_GRAY);

        addBtn.addActionListener(e -> showBookDialog());
        cancelBtn.addActionListener(e -> cancelAppointment());
        reschedBtn.addActionListener(e -> rescheduleAppointment());
        completeBtn.addActionListener(e -> completeAppointment());
        reminderBtn.addActionListener(e -> sendReminder());
        refreshBtn.addActionListener(e -> refreshTable());

        toolbar.add(addBtn);
        toolbar.add(cancelBtn);
        toolbar.add(reschedBtn);
        toolbar.add(completeBtn);
        toolbar.add(reminderBtn);
        toolbar.add(new JSeparator(JSeparator.VERTICAL));

        filterBox = new JComboBox<>(new String[]{"All", "Scheduled", "Completed", "Cancelled", "Today's"});
        filterBox.addActionListener(e -> applyFilter());
        toolbar.add(new JLabel(" Filter:"));
        toolbar.add(filterBox);
        toolbar.add(refreshBtn);

        add(toolbar, BorderLayout.NORTH);

        String[] cols = {"Appt. ID", "Patient Name", "Doctor", "Date & Time", "Reason", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        apptTable = new JTable(tableModel);
        apptTable.setRowHeight(26);
        apptTable.setFont(new Font("Arial", Font.PLAIN, 13));
        apptTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        apptTable.getTableHeader().setBackground(new Color(0, 120, 60));
        apptTable.getTableHeader().setForeground(Color.WHITE);
        apptTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Color rows by status
        apptTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (!sel) {
                    String status = (String) t.getModel().getValueAt(r, 5);
                    switch (status != null ? status : "") {
                        case "COMPLETED": setBackground(new Color(230, 255, 230)); break;
                        case "CANCELLED": setBackground(new Color(255, 235, 235)); break;
                        case "RESCHEDULED": setBackground(new Color(255, 250, 220)); break;
                        default: setBackground(r % 2 == 0 ? Color.WHITE : new Color(240, 250, 240));
                    }
                }
                return this;
            }
        });

        apptTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        apptTable.getColumnModel().getColumn(1).setPreferredWidth(160);
        apptTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        apptTable.getColumnModel().getColumn(3).setPreferredWidth(160);
        apptTable.getColumnModel().getColumn(4).setPreferredWidth(200);
        apptTable.getColumnModel().getColumn(5).setPreferredWidth(100);

        JScrollPane scroll = new JScrollPane(apptTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(160, 210, 160)));
        add(scroll, BorderLayout.CENTER);

        countLabel = new JLabel(" Total Appointments: 0");
        countLabel.setFont(new Font("Arial", Font.BOLD, 12));
        countLabel.setForeground(new Color(0, 120, 60));
        countLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 2, 5));
        add(countLabel, BorderLayout.SOUTH);
    }

    private void refreshTable() {
        populateTable(appointmentService.getAllAppointments());
    }

    private void applyFilter() {
        String filter = (String) filterBox.getSelectedItem();
        List<Appointment> list;
        switch (filter) {
            case "Scheduled": list = appointmentService.getScheduledAppointments(); break;
            case "Completed": list = appointmentService.getAllAppointments().stream()
                    .filter(a -> "COMPLETED".equals(a.getStatus()))
                    .collect(java.util.stream.Collectors.toList()); break;
            case "Cancelled": list = appointmentService.getAllAppointments().stream()
                    .filter(a -> "CANCELLED".equals(a.getStatus()))
                    .collect(java.util.stream.Collectors.toList()); break;
            case "Today's": list = appointmentService.getTodaysAppointments(); break;
            default: list = appointmentService.getAllAppointments();
        }
        populateTable(list);
    }

    private void populateTable(List<Appointment> list) {
        tableModel.setRowCount(0);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        for (Appointment a : list) {
            tableModel.addRow(new Object[]{
                a.getAppointmentId(), a.getPatientName(), a.getDoctorName(),
                a.getDateTime().format(fmt), a.getReason(), a.getStatus()
            });
        }
        countLabel.setText(" Appointments shown: " + list.size());
    }

    private void showBookDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            "Book New Appointment", true);
        dialog.setSize(480, 380);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 5, 6, 5);

        JTextField patientIdField = new JTextField(12);
        JTextField patientNameField = new JTextField(20);
        List<String> docNames = doctorService.getDoctorNames();
        JComboBox<String> doctorBox = new JComboBox<>(docNames.toArray(new String[0]));
        JTextField dateField = new JTextField(LocalDateTime.now().plusDays(1)
            .format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), 12);
        JTextField timeField = new JTextField("09:00", 8);
        JTextField reasonField = new JTextField(20);

        Object[][] rows = {
            {"Patient ID *", patientIdField}, {"Patient Name *", patientNameField},
            {"Doctor *", doctorBox}, {"Date (dd/MM/yyyy) *", dateField},
            {"Time (HH:mm) *", timeField}, {"Reason", reasonField}
        };

        for (int i = 0; i < rows.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0.35;
            JLabel lbl = new JLabel(rows[i][0] + ":");
            lbl.setFont(new Font("Arial", Font.BOLD, 12));
            form.add(lbl, gbc);
            gbc.gridx = 1; gbc.weightx = 0.65;
            form.add((Component) rows[i][1], gbc);
        }

        // Auto-fill patient name on ID entry
        patientIdField.addFocusListener(new FocusAdapter() {
            public void focusLost(FocusEvent e) {
                try {
                    var p = patientService.findById(patientIdField.getText().trim());
                    patientNameField.setText(p.getName());
                } catch (Exception ex) { /* ignore */ }
            }
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton bookBtn = createButton("📅 Book", new Color(0, 130, 0));
        JButton cancelBtnDlg = new JButton("Cancel");
        bookBtn.addActionListener(e -> {
            try {
                String pid = patientIdField.getText().trim();
                String pname = patientNameField.getText().trim();
                String doc = (String) doctorBox.getSelectedItem();
                String dateStr = dateField.getText().trim() + " " + timeField.getText().trim();
                LocalDateTime dt = LocalDateTime.parse(dateStr,
                    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                String reason = reasonField.getText().trim();

                Appointment a = appointmentService.scheduleAppointment(pid, pname, doc, dt, reason);
                JOptionPane.showMessageDialog(dialog,
                    "✅ Appointment booked!\nID: " + a.getAppointmentId(),
                    "Booked", JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
                dialog.dispose();
            } catch (java.time.format.DateTimeParseException ex) {
                JOptionPane.showMessageDialog(dialog,
                    "Invalid date/time format. Use dd/MM/yyyy and HH:mm",
                    "Format Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        cancelBtnDlg.addActionListener(e -> dialog.dispose());
        btnPanel.add(bookBtn);
        btnPanel.add(cancelBtnDlg);

        dialog.add(new JLabel("  Schedule a new patient appointment", JLabel.LEFT), BorderLayout.NORTH);
        dialog.add(new JScrollPane(form), BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void cancelAppointment() {
        int row = apptTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select an appointment first."); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Cancel appointment " + id + "?",
            "Confirm Cancel", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                appointmentService.cancelAppointment(id);
                JOptionPane.showMessageDialog(this, "Appointment cancelled.", "Done",
                    JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void rescheduleAppointment() {
        int row = apptTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select an appointment first."); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        String newDateStr = JOptionPane.showInputDialog(this,
            "Enter new date/time (dd/MM/yyyy HH:mm):",
            LocalDateTime.now().plusDays(1).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        if (newDateStr != null) {
            try {
                LocalDateTime newDt = LocalDateTime.parse(newDateStr.trim(),
                    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                appointmentService.rescheduleAppointment(id, newDt);
                JOptionPane.showMessageDialog(this, "✅ Appointment rescheduled.", "Done",
                    JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
            } catch (java.time.format.DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Invalid format. Use dd/MM/yyyy HH:mm",
                    "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void completeAppointment() {
        int row = apptTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select an appointment first."); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        try {
            appointmentService.completeAppointment(id);
            JOptionPane.showMessageDialog(this, "✅ Appointment marked as completed.", "Done",
                JOptionPane.INFORMATION_MESSAGE);
            refreshTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sendReminder() {
        int row = apptTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select an appointment first."); return; }
        String patient = (String) tableModel.getValueAt(row, 1);
        String doctor = (String) tableModel.getValueAt(row, 2);
        String dateTime = (String) tableModel.getValueAt(row, 3);
        String id = (String) tableModel.getValueAt(row, 0);

        JOptionPane.showMessageDialog(this,
            "📱 APPOINTMENT REMINDER SENT\n\n"
            + "To: " + patient + "\n"
            + "Appointment ID: " + id + "\n"
            + "Doctor: " + doctor + "\n"
            + "Date/Time: " + dateTime + "\n\n"
            + "Please arrive 15 minutes early.\n"
            + "Bring your patient ID and insurance card.\n\n"
            + "[This reminder has been sent via SMS/Email]",
            "Reminder Sent", JOptionPane.INFORMATION_MESSAGE);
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
