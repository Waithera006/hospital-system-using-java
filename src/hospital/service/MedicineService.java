package hospital.service;

import hospital.model.Medicine;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for managing medicine inventory.
 * Tracks stock levels and alerts for low inventory.
 */
public class MedicineService {
    private final HashMap<String, Medicine> medicineMap;
    private final ArrayList<Medicine> medicineList;
    private int idCounter = 200;

    // Known drug interaction pairs (simulated)
    private static final Map<String, List<String>> INTERACTION_MAP = new HashMap<>();

    static {
        INTERACTION_MAP.put("WARFARIN", Arrays.asList("ASPIRIN", "IBUPROFEN", "PARACETAMOL"));
        INTERACTION_MAP.put("ASPIRIN", Arrays.asList("WARFARIN", "CLOPIDOGREL"));
        INTERACTION_MAP.put("METFORMIN", Arrays.asList("ALCOHOL", "CONTRAST DYE"));
        INTERACTION_MAP.put("AMOXICILLIN", Arrays.asList("WARFARIN", "METHOTREXATE"));
        INTERACTION_MAP.put("IBUPROFEN", Arrays.asList("WARFARIN", "ASPIRIN", "LITHIUM"));
    }

    public MedicineService() {
        medicineMap = new HashMap<>();
        medicineList = new ArrayList<>();
        loadSampleMedicines();
    }

    /**
     * Add a new medicine to inventory.
     */
    public Medicine addMedicine(String name, String category, double price,
                                 int quantity, int minStock, String unit, String manufacturer) {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Medicine name is required.");
        if (price < 0) throw new IllegalArgumentException("Price cannot be negative.");
        if (quantity < 0) throw new IllegalArgumentException("Quantity cannot be negative.");

        String id = "M" + (++idCounter);
        Medicine med = new Medicine(id, name.trim().toUpperCase(), category, price,
                                    quantity, minStock, unit, manufacturer);
        medicineMap.put(id, med);
        medicineList.add(med);
        return med;
    }

    public Medicine findById(String id) {
        Medicine m = medicineMap.get(id);
        if (m == null) throw new NoSuchElementException("Medicine not found: " + id);
        return m;
    }

    public List<Medicine> searchByName(String name) {
        if (name == null || name.trim().isEmpty()) return new ArrayList<>(medicineList);
        String upper = name.toUpperCase();
        return medicineList.stream()
                .filter(m -> m.getName().contains(upper))
                .collect(Collectors.toList());
    }

    public List<Medicine> getByCategory(String category) {
        return medicineList.stream()
                .filter(m -> m.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    /**
     * Get all medicines with stock at or below minimum level.
     */
    public List<Medicine> getLowStockMedicines() {
        return medicineList.stream()
                .filter(Medicine::isLowStock)
                .collect(Collectors.toList());
    }

    /**
     * Dispense medicine and reduce stock.
     */
    public void dispense(String medicineId, int quantity) {
        Medicine m = findById(medicineId);
        m.reduceStock(quantity);
    }

    /**
     * Restock medicine.
     */
    public void restock(String medicineId, int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Restock amount must be positive.");
        findById(medicineId).addStock(amount);
    }

    /**
     * Check for drug interactions between a list of medicine names.
     * Returns list of interaction warnings.
     */
    public List<String> checkInteractions(List<String> medicineNames) {
        List<String> warnings = new ArrayList<>();
        List<String> upper = medicineNames.stream()
                .map(String::toUpperCase).collect(Collectors.toList());

        for (int i = 0; i < upper.size(); i++) {
            List<String> interactions = INTERACTION_MAP.getOrDefault(upper.get(i), Collections.emptyList());
            for (String interacting : interactions) {
                if (upper.contains(interacting)) {
                    String warning = "⚠ WARNING: " + upper.get(i) + " may interact with " + interacting;
                    if (!warnings.contains(warning)) warnings.add(warning);
                }
            }
        }
        return warnings;
    }

    public void updateMedicine(String id, double price, int quantity, int minStock) {
        Medicine m = findById(id);
        if (price >= 0) m.setPrice(price);
        if (quantity >= 0) m.setQuantity(quantity);
        if (minStock >= 0) m.setMinimumStock(minStock);
    }

    public List<Medicine> getAllMedicines() {
        return Collections.unmodifiableList(medicineList);
    }

    private void loadSampleMedicines() {
        addMedicine("PARACETAMOL", "Analgesic", 5.0, 500, 50, "tablets", "Regal Pharmaceuticals");
        addMedicine("AMOXICILLIN", "Antibiotic", 25.0, 200, 30, "capsules", "Cosmos Pharma");
        addMedicine("METFORMIN", "Antidiabetic", 15.0, 150, 20, "tablets", "Universal Corporation");
        addMedicine("ASPIRIN", "Analgesic", 3.0, 10, 20, "tablets", "Regal Pharmaceuticals");
        addMedicine("IBUPROFEN", "Anti-inflammatory", 8.0, 180, 25, "tablets", "Cosmos Pharma");
        addMedicine("WARFARIN", "Anticoagulant", 45.0, 80, 15, "tablets", "Beta Healthcare");
        addMedicine("OMEPRAZOLE", "Antacid", 20.0, 120, 20, "capsules", "Universal Corporation");
        addMedicine("SALBUTAMOL", "Bronchodilator", 35.0, 5, 10, "inhaler", "GlaxoSmithKline");
        addMedicine("METRONIDAZOLE", "Antibiotic", 12.0, 90, 20, "tablets", "Regal Pharmaceuticals");
        addMedicine("LISINOPRIL", "Antihypertensive", 18.0, 200, 30, "tablets", "Cosmos Pharma");
    }
}
