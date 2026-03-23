package hospital.model;

import java.time.LocalDateTime;

/**
 * Represents an appointment in the hospital management system.
 */
public class Appointment {
    private String appointmentId;
    private String patientId;
    private String patientName;
    private String doctorName;
    private LocalDateTime dateTime;
    private String reason;
    private String status; // SCHEDULED, COMPLETED, CANCELLED, RESCHEDULED
    private String notes;

    public Appointment(String appointmentId, String patientId, String patientName,
                       String doctorName, LocalDateTime dateTime, String reason) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.patientName = patientName;
        this.doctorName = doctorName;
        this.dateTime = dateTime;
        this.reason = reason;
        this.status = "SCHEDULED";
        this.notes = "";
    }

    public String getAppointmentId() { return appointmentId; }
    public String getPatientId() { return patientId; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public String toString() {
        return appointmentId + " | " + patientName + " | Dr." + doctorName
               + " | " + dateTime + " | " + status;
    }
}
