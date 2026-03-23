package hospital.model;

import java.time.LocalDateTime;

/**
 * Represents a single visit/appointment record for a patient.
 */
public class Visit {
    private String visitId;
    private String patientId;
    private String doctorName;
    private LocalDateTime visitDate;
    private String diagnosis;
    private String notes;
    private String status; // SCHEDULED, COMPLETED, CANCELLED

    public Visit(String visitId, String patientId, String doctorName,
                 LocalDateTime visitDate, String diagnosis, String notes) {
        this.visitId = visitId;
        this.patientId = patientId;
        this.doctorName = doctorName;
        this.visitDate = visitDate;
        this.diagnosis = diagnosis;
        this.notes = notes;
        this.status = "SCHEDULED";
    }

    public String getVisitId() { return visitId; }
    public String getPatientId() { return patientId; }
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    public LocalDateTime getVisitDate() { return visitDate; }
    public void setVisitDate(LocalDateTime visitDate) { this.visitDate = visitDate; }
    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return visitId + " | " + visitDate.toLocalDate() + " | Dr. " + doctorName
               + " | " + diagnosis + " | " + status;
    }
}
