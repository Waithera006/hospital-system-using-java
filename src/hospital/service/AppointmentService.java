package hospital.service;

import hospital.model.Appointment;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for managing appointments.
 * Checks for scheduling conflicts before booking.
 */
public class AppointmentService {
    private final HashMap<String, Appointment> appointmentMap;
    private final ArrayList<Appointment> appointmentList;
    private int idCounter = 100;

    public AppointmentService() {
        appointmentMap = new HashMap<>();
        appointmentList = new ArrayList<>();
        loadSampleData();
    }

    /**
     * Schedule a new appointment after checking for conflicts.
     * @throws IllegalStateException if a conflict is detected
     */
    public Appointment scheduleAppointment(String patientId, String patientName,
                                            String doctorName, LocalDateTime dateTime,
                                            String reason) {
        if (patientId == null || patientId.isEmpty())
            throw new IllegalArgumentException("Patient ID required.");
        if (doctorName == null || doctorName.isEmpty())
            throw new IllegalArgumentException("Doctor name required.");
        if (dateTime == null)
            throw new IllegalArgumentException("Date and time required.");
        if (dateTime.isBefore(LocalDateTime.now()))
            throw new IllegalArgumentException("Appointment date must be in the future.");

        // Check for time conflicts (within 30 minutes)
        checkTimeConflict(doctorName, dateTime, null);

        String id = "APT" + (++idCounter);
        Appointment appt = new Appointment(id, patientId, patientName, doctorName, dateTime, reason);
        appointmentMap.put(id, appt);
        appointmentList.add(appt);
        return appt;
    }

    /**
     * Check if a doctor has a conflicting appointment within 30 minutes.
     */
    private void checkTimeConflict(String doctorName, LocalDateTime dateTime, String excludeId) {
        for (Appointment a : appointmentList) {
            if (!a.getStatus().equals("SCHEDULED")) continue;
            if (!a.getDoctorName().equals(doctorName)) continue;
            if (excludeId != null && a.getAppointmentId().equals(excludeId)) continue;

            long diffMinutes = Math.abs(
                java.time.Duration.between(a.getDateTime(), dateTime).toMinutes()
            );
            if (diffMinutes < 30) {
                throw new IllegalStateException(
                    "Conflict: Dr. " + doctorName + " has an appointment at " +
                    a.getDateTime().toLocalTime() + " on " + a.getDateTime().toLocalDate() +
                    ". Please choose a time at least 30 minutes apart."
                );
            }
        }
    }

    /**
     * Cancel an appointment.
     */
    public void cancelAppointment(String appointmentId) {
        Appointment a = getById(appointmentId);
        if ("COMPLETED".equals(a.getStatus()))
            throw new IllegalStateException("Cannot cancel a completed appointment.");
        a.setStatus("CANCELLED");
    }

    /**
     * Reschedule an appointment.
     */
    public void rescheduleAppointment(String appointmentId, LocalDateTime newDateTime) {
        Appointment a = getById(appointmentId);
        if (!"SCHEDULED".equals(a.getStatus()))
            throw new IllegalStateException("Only SCHEDULED appointments can be rescheduled.");
        if (newDateTime.isBefore(LocalDateTime.now()))
            throw new IllegalArgumentException("New date must be in the future.");
        checkTimeConflict(a.getDoctorName(), newDateTime, appointmentId);
        a.setDateTime(newDateTime);
        a.setStatus("RESCHEDULED");
    }

    /**
     * Mark appointment as completed.
     */
    public void completeAppointment(String appointmentId) {
        Appointment a = getById(appointmentId);
        a.setStatus("COMPLETED");
    }

    public Appointment getById(String id) {
        Appointment a = appointmentMap.get(id);
        if (a == null) throw new NoSuchElementException("Appointment not found: " + id);
        return a;
    }

    public List<Appointment> getByPatient(String patientId) {
        return appointmentList.stream()
                .filter(a -> a.getPatientId().equals(patientId))
                .collect(Collectors.toList());
    }

    public List<Appointment> getByDoctor(String doctorName) {
        return appointmentList.stream()
                .filter(a -> a.getDoctorName().equalsIgnoreCase(doctorName))
                .collect(Collectors.toList());
    }

    public List<Appointment> getTodaysAppointments() {
        java.time.LocalDate today = java.time.LocalDate.now();
        return appointmentList.stream()
                .filter(a -> a.getDateTime().toLocalDate().equals(today))
                .sorted(Comparator.comparing(Appointment::getDateTime))
                .collect(Collectors.toList());
    }

    public List<Appointment> getAllAppointments() {
        return Collections.unmodifiableList(appointmentList);
    }

    public List<Appointment> getScheduledAppointments() {
        return appointmentList.stream()
                .filter(a -> "SCHEDULED".equals(a.getStatus()) || "RESCHEDULED".equals(a.getStatus()))
                .sorted(Comparator.comparing(Appointment::getDateTime))
                .collect(Collectors.toList());
    }

    private void loadSampleData() {
        LocalDateTime base = LocalDateTime.now().plusDays(1).withHour(9).withMinute(0);
        try {
            scheduleAppointment("P1001", "Alice Wanjiku", "Dr. Mwangi", base, "General Checkup");
            scheduleAppointment("P1002", "Brian Otieno", "Dr. Ochieng", base.plusHours(1), "Diabetes Review");
            scheduleAppointment("P1003", "Carol Njeri", "Dr. Mwangi", base.plusHours(2), "Blood Test Results");
            scheduleAppointment("P1004", "David Kamau", "Dr. Njoroge", base.plusHours(3), "Asthma Follow-up");
        } catch (Exception e) {
            // Ignore sample data issues
        }
    }
}
