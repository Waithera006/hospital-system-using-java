package hospital.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a prescription issued by a doctor to a patient.
 */
public class Prescription {
    private String prescriptionId;
    private String patientId;
    private String patientName;
    private String doctorName;
    private LocalDate issueDate;
    private List<PrescriptionItem> items;
    private String notes;
    private String diagnosis;

    public Prescription(String prescriptionId, String patientId, String patientName,
                        String doctorName, String diagnosis) {
        this.prescriptionId = prescriptionId;
        this.patientId = patientId;
        this.patientName = patientName;
        this.doctorName = doctorName;
        this.diagnosis = diagnosis;
        this.issueDate = LocalDate.now();
        this.items = new ArrayList<>();
        this.notes = "";
    }

    public void addItem(PrescriptionItem item) { items.add(item); }

    public String getPrescriptionId() { return prescriptionId; }
    public String getPatientId() { return patientId; }
    public String getPatientName() { return patientName; }
    public String getDoctorName() { return doctorName; }
    public LocalDate getIssueDate() { return issueDate; }
    public List<PrescriptionItem> getItems() { return items; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public double getTotalCost() {
        return items.stream().mapToDouble(PrescriptionItem::getTotalPrice).sum();
    }

    /**
     * Inner class representing a single medicine line in a prescription.
     */
    public static class PrescriptionItem {
        private String medicineName;
        private String medicineId;
        private int quantity;
        private String dosage;
        private String instructions;
        private double unitPrice;

        public PrescriptionItem(String medicineId, String medicineName, int quantity,
                                String dosage, String instructions, double unitPrice) {
            this.medicineId = medicineId;
            this.medicineName = medicineName;
            this.quantity = quantity;
            this.dosage = dosage;
            this.instructions = instructions;
            this.unitPrice = unitPrice;
        }

        public String getMedicineId() { return medicineId; }
        public String getMedicineName() { return medicineName; }
        public int getQuantity() { return quantity; }
        public String getDosage() { return dosage; }
        public String getInstructions() { return instructions; }
        public double getUnitPrice() { return unitPrice; }
        public double getTotalPrice() { return unitPrice * quantity; }
    }
}
