package hospital;

import hospital.gui.MainFrame;
import hospital.service.*;

import javax.swing.*;

/**
 * Main entry point for the Hospital Management System.
 * Sets up look & feel and launches the main window.
 */
public class HospitalApp {

    public static void main(String[] args) {
        // Set FlatLaf or Nimbus look and feel
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                // Fall back to default
            }
        }

        // Customize Nimbus colors for a medical theme
        UIManager.put("nimbusBase", new java.awt.Color(0, 102, 153));
        UIManager.put("nimbusBlueGrey", new java.awt.Color(220, 235, 245));
        UIManager.put("control", new java.awt.Color(240, 248, 255));

        SwingUtilities.invokeLater(() -> {
            // Initialize services
            MedicineService medicineService = new MedicineService();
            PatientService patientService = new PatientService();
            AppointmentService appointmentService = new AppointmentService();
            DoctorService doctorService = new DoctorService();
            PrescriptionService prescriptionService = new PrescriptionService(medicineService);
            ReportService reportService = new ReportService(patientService, appointmentService,
                    medicineService, prescriptionService);

            // Launch main frame
            MainFrame frame = new MainFrame(patientService, appointmentService,
                    medicineService, prescriptionService, doctorService, reportService);
            frame.setVisible(true);
        });
    }
}
