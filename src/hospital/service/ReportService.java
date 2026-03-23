package hospital.service;

import hospital.model.*;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for generating reports and exporting data to CSV.
 */
public class ReportService {
    private final PatientService patientService;
    private final AppointmentService appointmentService;
    private final MedicineService medicineService;
    private final PrescriptionService prescriptionService;

    public ReportService(PatientService ps, AppointmentService as,
                          MedicineService ms, PrescriptionService rxs) {
        this.patientService = ps;
        this.appointmentService = as;
        this.medicineService = ms;
        this.prescriptionService = rxs;
    }

    /**
     * Export all patients to CSV file.
     * @return path of the exported file
     */
    public String exportPatientsToCSV(String directory) throws IOException {
        String filename = directory + File.separator + "patients_export_"
                + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".csv";
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.println("Patient ID,Name,Age,Gender,Contact,Email,Blood Type,Registration Date");
            for (Patient p : patientService.getAllPatients()) {
                pw.printf("%s,\"%s\",%d,%s,%s,%s,%s,%s%n",
                    p.getPatientId(), p.getName(), p.getAge(), p.getGender(),
                    p.getContact(), p.getEmail(), p.getBloodType(), p.getRegistrationDate());
            }
        }
        return filename;
    }

    /**
     * Export today's appointments to CSV.
     */
    public String exportAppointmentsToCSV(String directory) throws IOException {
        String filename = directory + File.separator + "appointments_"
                + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".csv";
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.println("Appointment ID,Patient Name,Doctor,Date/Time,Reason,Status");
            for (Appointment a : appointmentService.getAllAppointments()) {
                pw.printf("%s,\"%s\",\"%s\",%s,\"%s\",%s%n",
                    a.getAppointmentId(), a.getPatientName(), a.getDoctorName(),
                    a.getDateTime(), a.getReason(), a.getStatus());
            }
        }
        return filename;
    }

    /**
     * Export medicine inventory to CSV.
     */
    public String exportMedicinesToCSV(String directory) throws IOException {
        String filename = directory + File.separator + "medicine_inventory_"
                + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".csv";
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.println("Medicine ID,Name,Category,Price (KES),Quantity,Min Stock,Unit,Low Stock?");
            for (Medicine m : medicineService.getAllMedicines()) {
                pw.printf("%s,\"%s\",%s,%.2f,%d,%d,%s,%s%n",
                    m.getMedicineId(), m.getName(), m.getCategory(),
                    m.getPrice(), m.getQuantity(), m.getMinimumStock(),
                    m.getUnit(), m.isLowStock() ? "YES" : "no");
            }
        }
        return filename;
    }

    /**
     * Generate statistics summary string.
     */
    public String generateStatsSummary() {
        int totalPatients = patientService.getTotalPatients();
        long scheduled = appointmentService.getAllAppointments().stream()
                .filter(a -> "SCHEDULED".equals(a.getStatus())).count();
        long completed = appointmentService.getAllAppointments().stream()
                .filter(a -> "COMPLETED".equals(a.getStatus())).count();
        long cancelled = appointmentService.getAllAppointments().stream()
                .filter(a -> "CANCELLED".equals(a.getStatus())).count();
        List<Medicine> lowStock = medicineService.getLowStockMedicines();
        int totalMedicines = medicineService.getAllMedicines().size();
        int totalPrescriptions = prescriptionService.getAllPrescriptions().size();

        StringBuilder sb = new StringBuilder();
        sb.append("=== HOSPITAL MANAGEMENT SYSTEM - DAILY SUMMARY ===\n\n");
        sb.append("Date: ").append(LocalDate.now()).append("\n\n");
        sb.append("PATIENTS\n");
        sb.append("  Total Registered: ").append(totalPatients).append("\n\n");
        sb.append("APPOINTMENTS\n");
        sb.append("  Scheduled  : ").append(scheduled).append("\n");
        sb.append("  Completed  : ").append(completed).append("\n");
        sb.append("  Cancelled  : ").append(cancelled).append("\n\n");
        sb.append("PRESCRIPTIONS\n");
        sb.append("  Total Issued: ").append(totalPrescriptions).append("\n\n");
        sb.append("MEDICINE INVENTORY\n");
        sb.append("  Total Medicines: ").append(totalMedicines).append("\n");
        sb.append("  Low Stock Alerts: ").append(lowStock.size()).append("\n");
        if (!lowStock.isEmpty()) {
            sb.append("  Low Stock Items:\n");
            for (Medicine m : lowStock) {
                sb.append("    - ").append(m.getName())
                  .append(" (").append(m.getQuantity()).append(" ").append(m.getUnit()).append(")\n");
            }
        }
        return sb.toString();
    }

    /**
     * Get patient visit statistics as a map.
     */
    public Map<String, Integer> getVisitStatsByDoctor() {
        Map<String, Integer> stats = new HashMap<>();
        for (Appointment a : appointmentService.getAllAppointments()) {
            stats.merge(a.getDoctorName(), 1, Integer::sum);
        }
        return stats;
    }
}
