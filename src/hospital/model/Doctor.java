package hospital.model;

/**
 * Represents a doctor in the hospital management system.
 */
public class Doctor {
    private String doctorId;
    private String name;
    private String specialization;
    private String contact;
    private String email;
    private boolean available;

    public Doctor(String doctorId, String name, String specialization,
                  String contact, String email) {
        this.doctorId = doctorId;
        this.name = name;
        this.specialization = specialization;
        this.contact = contact;
        this.email = email;
        this.available = true;
    }

    public String getDoctorId() { return doctorId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String s) { this.specialization = s; }
    public String getContact() { return contact; }
    public String getEmail() { return email; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return "Dr. " + name + " (" + specialization + ")";
    }
}
