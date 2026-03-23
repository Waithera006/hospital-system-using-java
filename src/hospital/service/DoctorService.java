package hospital.service;

import hospital.model.Doctor;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for managing doctor records.
 */
public class DoctorService {
    private final HashMap<String, Doctor> doctorMap;
    private final ArrayList<Doctor> doctorList;
    private int idCounter = 50;

    public DoctorService() {
        doctorMap = new HashMap<>();
        doctorList = new ArrayList<>();
        loadSampleDoctors();
    }

    public Doctor addDoctor(String name, String specialization, String contact, String email) {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Doctor name is required.");
        String id = "D" + (++idCounter);
        Doctor doc = new Doctor(id, name.trim(), specialization, contact, email);
        doctorMap.put(id, doc);
        doctorList.add(doc);
        return doc;
    }

    public Doctor findById(String id) {
        Doctor d = doctorMap.get(id);
        if (d == null) throw new NoSuchElementException("Doctor not found: " + id);
        return d;
    }

    public List<Doctor> getAllDoctors() {
        return Collections.unmodifiableList(doctorList);
    }

    public List<Doctor> getAvailableDoctors() {
        return doctorList.stream().filter(Doctor::isAvailable).collect(Collectors.toList());
    }

    public List<String> getDoctorNames() {
        return doctorList.stream().map(Doctor::getName).collect(Collectors.toList());
    }

    private void loadSampleDoctors() {
        addDoctor("Dr. James Mwangi", "General Practice", "0700111111", "mwangi@clinic.ke");
        addDoctor("Dr. Sarah Ochieng", "Internal Medicine", "0700222222", "ochieng@clinic.ke");
        addDoctor("Dr. Peter Njoroge", "Pulmonology", "0700333333", "njoroge@clinic.ke");
        addDoctor("Dr. Faith Wambua", "Pediatrics", "0700444444", "wambua@clinic.ke");
        addDoctor("Dr. John Kipchoge", "Surgery", "0700555555", "kipchoge@clinic.ke");
    }
}
