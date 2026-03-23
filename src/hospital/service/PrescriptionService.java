package hospital.service;

import hospital.model.Prescription;
import hospital.model.Prescription.PrescriptionItem;
import hospital.model.Medicine;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for creating and managing prescriptions.
 * Integrates with MedicineService for stock and interaction checks.
 */
public class PrescriptionService {
    private final HashMap<String, Prescription> prescriptionMap;
    private final ArrayList<Prescription> prescriptionList;
    private final MedicineService medicineService;
    private int idCounter = 300;

    public PrescriptionService(MedicineService medicineService) {
        this.medicineService = medicineService;
        prescriptionMap = new HashMap<>();
        prescriptionList = new ArrayList<>();
    }

    /**
     * Create a new prescription.
     */
    public Prescription createPrescription(String patientId, String patientName,
                                            String doctorName, String diagnosis) {
        if (patientId == null || patientId.isEmpty())
            throw new IllegalArgumentException("Patient ID required.");
        if (doctorName == null || doctorName.isEmpty())
            throw new IllegalArgumentException("Doctor name required.");

        String id = "RX" + (++idCounter);
        Prescription rx = new Prescription(id, patientId, patientName, doctorName, diagnosis);
        prescriptionMap.put(id, rx);
        prescriptionList.add(rx);
        return rx;
    }

    /**
     * Add a medicine to a prescription. Checks stock and drug interactions.
     * @return List of drug interaction warnings (empty if none)
     */
    public List<String> addMedicineToPrescription(String prescriptionId, String medicineId,
                                                    int quantity, String dosage,
                                                    String instructions) {
        Prescription rx = getById(prescriptionId);
        Medicine med = medicineService.findById(medicineId);

        if (med.getQuantity() < quantity)
            throw new IllegalStateException("Insufficient stock for " + med.getName()
                + ". Available: " + med.getQuantity());

        // Check interactions with already-prescribed medicines
        List<String> currentMeds = rx.getItems().stream()
                .map(PrescriptionItem::getMedicineName)
                .collect(Collectors.toList());
        currentMeds.add(med.getName());
        List<String> warnings = medicineService.checkInteractions(currentMeds);

        // Add item to prescription
        PrescriptionItem item = new PrescriptionItem(
            medicineId, med.getName(), quantity, dosage, instructions, med.getPrice()
        );
        rx.addItem(item);

        return warnings;
    }

    /**
     * Finalize prescription and dispense medicines from stock.
     */
    public void dispensePrescription(String prescriptionId) {
        Prescription rx = getById(prescriptionId);
        for (PrescriptionItem item : rx.getItems()) {
            medicineService.dispense(item.getMedicineId(), item.getQuantity());
        }
    }

    public Prescription getById(String id) {
        Prescription rx = prescriptionMap.get(id);
        if (rx == null) throw new NoSuchElementException("Prescription not found: " + id);
        return rx;
    }

    public List<Prescription> getByPatient(String patientId) {
        return prescriptionList.stream()
                .filter(rx -> rx.getPatientId().equals(patientId))
                .collect(Collectors.toList());
    }

    public List<Prescription> getAllPrescriptions() {
        return Collections.unmodifiableList(prescriptionList);
    }

    /**
     * Generate a formatted receipt string for a prescription.
     */
    public String generateReceipt(String prescriptionId) {
        Prescription rx = getById(prescriptionId);
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("       CLINIC PRESCRIPTION RECEIPT\n");
        sb.append("========================================\n");
        sb.append("Prescription ID : ").append(rx.getPrescriptionId()).append("\n");
        sb.append("Date            : ").append(rx.getIssueDate()).append("\n");
        sb.append("Patient         : ").append(rx.getPatientName()).append(" (").append(rx.getPatientId()).append(")\n");
        sb.append("Doctor          : Dr. ").append(rx.getDoctorName()).append("\n");
        sb.append("Diagnosis       : ").append(rx.getDiagnosis()).append("\n");
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-20s %5s %8s %10s%n", "Medicine", "Qty", "Unit", "Total"));
        sb.append("----------------------------------------\n");
        for (PrescriptionItem item : rx.getItems()) {
            sb.append(String.format("%-20s %5d  KES%6.2f  KES%8.2f%n",
                item.getMedicineName(), item.getQuantity(),
                item.getUnitPrice(), item.getTotalPrice()));
            sb.append("  Dosage: ").append(item.getDosage()).append("\n");
            sb.append("  Instructions: ").append(item.getInstructions()).append("\n");
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("TOTAL COST: KES %.2f%n", rx.getTotalCost()));
        sb.append("========================================\n");
        if (rx.getNotes() != null && !rx.getNotes().isEmpty()) {
            sb.append("Notes: ").append(rx.getNotes()).append("\n");
        }
        return sb.toString();
    }
}
