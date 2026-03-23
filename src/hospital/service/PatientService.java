package hospital.service;

import hospital.model.Patient;
import hospital.model.Visit;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service layer for managing patient operations.
 * Uses HashMap for O(1) lookup by ID and ArrayList for visit history.
 */
public class PatientService {
    // HashMap for quick O(1) lookup by patient ID
    private final HashMap<String, Patient> patientMap;
    // Separate list for ordered iteration
    private final ArrayList<Patient> patientList;
    private int idCounter;

    public PatientService() {
        patientMap = new HashMap<>();
        patientList = new ArrayList<>();
        idCounter = 1000;
        loadSampleData();
    }

    /**
     * Register a new patient.
     * @throws IllegalArgumentException if required fields are missing
     */
    public Patient registerPatient(String name, int age, String gender, String contact,
                                   String email, String address, String bloodType,
                                   String medicalHistory) {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Patient name is required.");
        if (age <= 0 || age > 150)
            throw new IllegalArgumentException("Invalid age: " + age);
        if (contact == null || contact.trim().isEmpty())
            throw new IllegalArgumentException("Contact number is required.");

        String id = "P" + (++idCounter);
        Patient patient = new Patient(id, name.trim(), age, gender, contact.trim(),
                                      email, address, bloodType, medicalHistory);
        patientMap.put(id, patient);
        patientList.add(patient);
        return patient;
    }

    /**
     * Find patient by ID - O(1) lookup using HashMap.
     */
    public Patient findById(String patientId) {
        Patient p = patientMap.get(patientId);
        if (p == null) throw new NoSuchElementException("Patient not found: " + patientId);
        return p;
    }

    /**
     * Search patients by name (case-insensitive partial match).
     */
    public List<Patient> searchByName(String name) {
        if (name == null || name.trim().isEmpty()) return new ArrayList<>(patientList);
        String lower = name.toLowerCase();
        return patientList.stream()
                .filter(p -> p.getName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    /**
     * Search patients by contact number.
     */
    public List<Patient> searchByContact(String contact) {
        return patientList.stream()
                .filter(p -> p.getContact().contains(contact))
                .collect(Collectors.toList());
    }

    /**
     * Search patients by blood type.
     */
    public List<Patient> searchByBloodType(String bloodType) {
        return patientList.stream()
                .filter(p -> bloodType.equalsIgnoreCase(p.getBloodType()))
                .collect(Collectors.toList());
    }

    /**
     * Update patient information.
     */
    public void updatePatient(String patientId, String name, int age, String contact,
                               String email, String address, String medicalHistory) {
        Patient p = findById(patientId);
        if (name != null && !name.trim().isEmpty()) p.setName(name.trim());
        if (age > 0) p.setAge(age);
        if (contact != null && !contact.trim().isEmpty()) p.setContact(contact.trim());
        if (email != null) p.setEmail(email);
        if (address != null) p.setAddress(address);
        if (medicalHistory != null) p.setMedicalHistory(medicalHistory);
    }

    /**
     * Delete patient record.
     */
    public boolean deletePatient(String patientId) {
        Patient p = patientMap.remove(patientId);
        if (p != null) {
            patientList.remove(p);
            return true;
        }
        return false;
    }

    /**
     * Add a visit record to patient history.
     */
    public void addVisitToHistory(String patientId, Visit visit) {
        Patient p = findById(patientId);
        p.addVisit(visit);
    }

    public List<Patient> getAllPatients() {
        return Collections.unmodifiableList(patientList);
    }

    public int getTotalPatients() {
        return patientList.size();
    }

    /**
     * Load sample data for demonstration.
     */
    private void loadSampleData() {
        registerPatient("Alice Wanjiku", 34, "Female", "0712345678", "alice@email.com",
                "Nairobi, Kenya", "O+", "Hypertension, managed with medication");
        registerPatient("Brian Otieno", 45, "Male", "0723456789", "brian@email.com",
                "Mombasa, Kenya", "A+", "Type 2 Diabetes");
        registerPatient("Carol Njeri", 28, "Female", "0734567890", "carol@email.com",
                "Kisumu, Kenya", "B+", "No known conditions");
        registerPatient("David Kamau", 52, "Male", "0745678901", "david@email.com",
                "Nakuru, Kenya", "AB-", "Asthma, seasonal allergies");
        registerPatient("Esther Akinyi", 19, "Female", "0756789012", "esther@email.com",
                "Eldoret, Kenya", "O-", "No known conditions");
    }
}
