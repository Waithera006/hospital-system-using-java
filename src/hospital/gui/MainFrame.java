package hospital.gui;

import hospital.gui.panels.*;
import hospital.service.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;

/**
 * Main application window using a tabbed MDI layout.
 * Each module (Patients, Appointments, Prescriptions, Medicines, Reports)
 * is hosted in its own tab with keyboard shortcuts.
 */
public class MainFrame extends JFrame {

    private final PatientService patientService;
    private final AppointmentService appointmentService;
    private final MedicineService medicineService;
    private final PrescriptionService prescriptionService;
    private final DoctorService doctorService;
    private final ReportService reportService;

    private JTabbedPane tabbedPane;
    private JLabel statusBar;

    public MainFrame(PatientService ps, AppointmentService as, MedicineService ms,
                     PrescriptionService rxs, DoctorService ds, ReportService rs) {
        this.patientService = ps;
        this.appointmentService = as;
        this.medicineService = ms;
        this.prescriptionService = rxs;
        this.doctorService = ds;
        this.reportService = rs;

        initComponents();
        setupMenuBar();
    }

    private void initComponents() {
        setTitle("Hospital Management System - Clinic Pro v1.0");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 750);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);

        // Set icon (placeholder)
        setLayout(new BorderLayout());

        // Header panel
        JPanel header = createHeader();
        add(header, BorderLayout.NORTH);

        // Tabbed pane
        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 13));

        // Add panels
        PatientPanel patientPanel = new PatientPanel(patientService);
        AppointmentPanel apptPanel = new AppointmentPanel(appointmentService, patientService, doctorService);
        PrescriptionPanel rxPanel = new PrescriptionPanel(prescriptionService, patientService, medicineService, doctorService);
        MedicinePanel medPanel = new MedicinePanel(medicineService);
        ReportPanel reportPanel = new ReportPanel(reportService, appointmentService);

        tabbedPane.addTab("👥 Patients", createIcon("P", Color.BLUE), patientPanel, "Manage Patients (Ctrl+1)");
        tabbedPane.addTab("📅 Appointments", createIcon("A", new Color(0, 150, 0)), apptPanel, "Manage Appointments (Ctrl+2)");
        tabbedPane.addTab("💊 Prescriptions", createIcon("R", new Color(150, 0, 150)), rxPanel, "Manage Prescriptions (Ctrl+3)");
        tabbedPane.addTab("🏥 Medicine", createIcon("M", new Color(200, 100, 0)), medPanel, "Medicine Inventory (Ctrl+4)");
        tabbedPane.addTab("📊 Reports", createIcon("R", Color.DARK_GRAY), reportPanel, "Reports & Analytics (Ctrl+5)");

        // Keyboard shortcuts for tabs
        tabbedPane.setMnemonicAt(0, KeyEvent.VK_1);
        tabbedPane.setMnemonicAt(1, KeyEvent.VK_2);
        tabbedPane.setMnemonicAt(2, KeyEvent.VK_3);
        tabbedPane.setMnemonicAt(3, KeyEvent.VK_4);
        tabbedPane.setMnemonicAt(4, KeyEvent.VK_5);

        add(tabbedPane, BorderLayout.CENTER);

        // Status bar
        statusBar = new JLabel(" Ready | Hospital Management System v1.0 | "
                + java.time.LocalDate.now());
        statusBar.setFont(new Font("Arial", Font.PLAIN, 11));
        statusBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(3, 8, 3, 8)
        ));
        statusBar.setBackground(new Color(245, 248, 252));
        statusBar.setOpaque(true);
        add(statusBar, BorderLayout.SOUTH);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(0, 86, 148));
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel title = new JLabel("🏥  CLINIC PRO - Hospital Management System");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        JLabel dateLabel = new JLabel(
            java.time.LocalDateTime.now().format(
                java.time.format.DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy  HH:mm")
            )
        );
        dateLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        dateLabel.setForeground(new Color(180, 220, 255));
        header.add(dateLabel, BorderLayout.EAST);

        return header;
    }

    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // File menu
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);
        JMenuItem exportItem = new JMenuItem("Export Data...");
        exportItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E, KeyEvent.CTRL_DOWN_MASK));
        exportItem.addActionListener(e -> showExportDialog());
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, KeyEvent.CTRL_DOWN_MASK));
        exitItem.addActionListener(e -> confirmExit());
        fileMenu.add(exportItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // View menu
        JMenu viewMenu = new JMenu("View");
        viewMenu.setMnemonic(KeyEvent.VK_V);
        String[] tabNames = {"Patients", "Appointments", "Prescriptions", "Medicines", "Reports"};
        for (int i = 0; i < tabNames.length; i++) {
            final int idx = i;
            JMenuItem item = new JMenuItem(tabNames[i]);
            item.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, KeyEvent.CTRL_DOWN_MASK));
            item.addActionListener(e -> tabbedPane.setSelectedIndex(idx));
            viewMenu.add(item);
        }

        // Help menu
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAbout());
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(viewMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);
    }

    private void showExportDialog() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("Select Export Directory");
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String dir = chooser.getSelectedFile().getAbsolutePath();
            try {
                String f1 = reportService.exportPatientsToCSV(dir);
                String f2 = reportService.exportAppointmentsToCSV(dir);
                String f3 = reportService.exportMedicinesToCSV(dir);
                JOptionPane.showMessageDialog(this,
                    "Export successful!\n" + f1 + "\n" + f2 + "\n" + f3,
                    "Export Complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "Export failed: " + ex.getMessage(),
                    "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void confirmExit() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to exit?", "Confirm Exit",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) System.exit(0);
    }

    private void showAbout() {
        JOptionPane.showMessageDialog(this,
            "Hospital Management System - Clinic Pro v1.0\n\n"
            + "A desktop application for managing patient records,\n"
            + "appointments, prescriptions, and medicine inventory.\n\n"
            + "Built with Java Swing (Nimbus L&F)\n"
            + "© 2026 - Computer Science, KYU",
            "About Clinic Pro", JOptionPane.INFORMATION_MESSAGE);
    }

    public void updateStatus(String message) {
        statusBar.setText(" " + message + " | " + java.time.LocalDateTime.now()
            .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    private Icon createIcon(String letter, Color color) {
        return new Icon() {
            public void paintIcon(Component c, java.awt.Graphics g, int x, int y) {
                g.setColor(color);
                g.fillOval(x, y, 16, 16);
                g.setColor(Color.WHITE);
                g.setFont(new Font("Arial", Font.BOLD, 10));
                g.drawString(letter, x + 5, y + 12);
            }
            public int getIconWidth() { return 16; }
            public int getIconHeight() { return 16; }
        };
    }
}
