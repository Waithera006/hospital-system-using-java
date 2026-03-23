package hospital.gui.panels;

import hospital.model.Appointment;
import hospital.service.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

/**
 * GUI panel for viewing reports, statistics, and exporting data.
 */
public class ReportPanel extends JPanel {
    private final ReportService reportService;
    private final AppointmentService appointmentService;
    private JTextArea reportArea;

    public ReportPanel(ReportService reportService, AppointmentService appointmentService) {
        this.reportService = reportService;
        this.appointmentService = appointmentService;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        initComponents();
    }

    private void initComponents() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        toolbar.setBackground(new Color(235, 235, 245));
        toolbar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(4, 4, 4, 4)
        ));

        JButton summaryBtn = createButton("📊 Daily Summary", new Color(0, 86, 148));
        JButton todayApptBtn = createButton("📅 Today's Appointments", new Color(0, 130, 0));
        JButton doctorStatsBtn = createButton("👩‍⚕️ Doctor Stats", new Color(100, 0, 150));
        JButton exportBtn = createButton("📤 Export CSV", new Color(180, 100, 0));
        JButton clearBtn = new JButton("🗑 Clear");

        summaryBtn.addActionListener(e -> showDailySummary());
        todayApptBtn.addActionListener(e -> showTodaysAppointments());
        doctorStatsBtn.addActionListener(e -> showDoctorStats());
        exportBtn.addActionListener(e -> exportAll());
        clearBtn.addActionListener(e -> reportArea.setText(""));

        toolbar.add(summaryBtn);
        toolbar.add(todayApptBtn);
        toolbar.add(doctorStatsBtn);
        toolbar.add(new JSeparator(JSeparator.VERTICAL));
        toolbar.add(exportBtn);
        toolbar.add(clearBtn);
        add(toolbar, BorderLayout.NORTH);

        reportArea = new JTextArea();
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        reportArea.setEditable(false);
        reportArea.setBackground(new Color(252, 252, 255));
        reportArea.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        reportArea.setText(reportService.generateStatsSummary());

        JScrollPane scroll = new JScrollPane(reportArea);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 210)));
        add(scroll, BorderLayout.CENTER);

        JLabel hint = new JLabel("  Click a report button above to generate detailed reports");
        hint.setFont(new Font("Arial", Font.ITALIC, 11));
        hint.setForeground(Color.GRAY);
        hint.setBorder(BorderFactory.createEmptyBorder(4, 5, 4, 5));
        add(hint, BorderLayout.SOUTH);
    }

    private void showDailySummary() {
        reportArea.setText(reportService.generateStatsSummary());
    }

    private void showTodaysAppointments() {
        java.util.List<Appointment> list = appointmentService.getTodaysAppointments();
        StringBuilder sb = new StringBuilder();
        sb.append("=== TODAY'S APPOINTMENTS ===\n");
        sb.append("Date: ").append(java.time.LocalDate.now()).append("\n\n");
        if (list.isEmpty()) {
            sb.append("No appointments scheduled for today.\n");
        } else {
            sb.append(String.format("%-10s %-20s %-20s %-6s %-20s%n",
                "ID", "Patient", "Doctor", "Time", "Reason"));
            sb.append("-".repeat(80)).append("\n");
            for (Appointment a : list) {
                sb.append(String.format("%-10s %-20s %-20s %-6s %-20s%n",
                    a.getAppointmentId(), truncate(a.getPatientName(), 18),
                    truncate(a.getDoctorName(), 18),
                    a.getDateTime().toLocalTime().toString().substring(0, 5),
                    truncate(a.getReason(), 18)));
            }
            sb.append("\nTotal: ").append(list.size()).append(" appointment(s)\n");
        }
        reportArea.setText(sb.toString());
    }

    private void showDoctorStats() {
        Map<String, Integer> stats = reportService.getVisitStatsByDoctor();
        StringBuilder sb = new StringBuilder();
        sb.append("=== APPOINTMENT STATISTICS BY DOCTOR ===\n\n");
        sb.append(String.format("%-30s %10s%n", "Doctor", "Appointments"));
        sb.append("-".repeat(45)).append("\n");
        stats.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .forEach(e -> sb.append(String.format("%-30s %10d%n", e.getKey(), e.getValue())));
        sb.append("\nTotal doctors with appointments: ").append(stats.size()).append("\n");
        sb.append("Total appointments recorded: ").append(stats.values().stream().mapToInt(i -> i).sum()).append("\n");
        reportArea.setText(sb.toString());
    }

    private void exportAll() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("Select Export Directory");
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String dir = chooser.getSelectedFile().getAbsolutePath();
            try {
                String f1 = reportService.exportPatientsToCSV(dir);
                String f2 = reportService.exportAppointmentsToCSV(dir);
                String f3 = reportService.exportMedicinesToCSV(dir);
                reportArea.setText("=== EXPORT COMPLETED ===\n\n"
                    + "Files exported to: " + dir + "\n\n"
                    + "✅ " + java.nio.file.Paths.get(f1).getFileName() + "\n"
                    + "✅ " + java.nio.file.Paths.get(f2).getFileName() + "\n"
                    + "✅ " + java.nio.file.Paths.get(f3).getFileName() + "\n\n"
                    + "All CSV files are ready for import into Excel.\n");
                JOptionPane.showMessageDialog(this, "Export successful! 3 files created in:\n" + dir,
                    "Export Done", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max - 2) + ".." : s;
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
