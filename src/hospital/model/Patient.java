package hospital.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a patient in the hospital management system.
 * Contains all personal and medical information for a patient.
 */
public class Patient {
    private String patientId;
    private String name;
    private int age;
    private String gender;
    private String contact;
    private String email;
    private String address;
    private String bloodType;
    private String medicalHistory;
    private LocalDate registrationDate;
    private List<Visit> visitHistory;
    private List<String> allergies;

    public Patient(String patientId, String name, int age, String gender,
                   String contact, String email, String address,
                   String bloodType, String medicalHistory) {
        this.patientId = patientId;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.contact = contact;
        this.email = email;
        this.address = address;
        this.bloodType = bloodType;
        this.medicalHistory = medicalHistory;
        this.registrationDate = LocalDate.now();
        this.visitHistory = new ArrayList<>();
        this.allergies = new ArrayList<>();
    }

    // Getters and setters
    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getBloodType() { return bloodType; }
    public void setBloodType(String bloodType) { this.bloodType = bloodType; }

    public String getMedicalHistory() { return medicalHistory; }
    public void setMedicalHistory(String medicalHistory) { this.medicalHistory = medicalHistory; }

    public LocalDate getRegistrationDate() { return registrationDate; }

    public List<Visit> getVisitHistory() { return visitHistory; }
    public void addVisit(Visit visit) { this.visitHistory.add(visit); }

    public List<String> getAllergies() { return allergies; }
    public void addAllergy(String allergy) { this.allergies.add(allergy); }

    @Override
    public String toString() {
        return "[" + patientId + "] " + name + " | Age: " + age + " | Contact: " + contact;
    }
}
