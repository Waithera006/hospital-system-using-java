package hospital.model;

/**
 * Represents a medicine in the hospital inventory.
 */
public class Medicine {
    private String medicineId;
    private String name;
    private String category;
    private double price;
    private int quantity;
    private int minimumStock;
    private String unit;
    private String manufacturer;
    private String description;
    private String[] interactions; // Known drug interactions

    public Medicine(String medicineId, String name, String category,
                    double price, int quantity, int minimumStock,
                    String unit, String manufacturer) {
        this.medicineId = medicineId;
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.minimumStock = minimumStock;
        this.unit = unit;
        this.manufacturer = manufacturer;
        this.description = "";
        this.interactions = new String[0];
    }

    public String getMedicineId() { return medicineId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public int getMinimumStock() { return minimumStock; }
    public void setMinimumStock(int minimumStock) { this.minimumStock = minimumStock; }
    public String getUnit() { return unit; }
    public String getManufacturer() { return manufacturer; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String[] getInteractions() { return interactions; }
    public void setInteractions(String[] interactions) { this.interactions = interactions; }

    public boolean isLowStock() {
        return quantity <= minimumStock;
    }

    public void reduceStock(int amount) {
        if (amount > quantity) throw new IllegalArgumentException("Insufficient stock for " + name);
        this.quantity -= amount;
    }

    public void addStock(int amount) {
        this.quantity += amount;
    }

    @Override
    public String toString() {
        return "[" + medicineId + "] " + name + " | " + category
               + " | Qty: " + quantity + " " + unit + " | Price: KES " + price;
    }
}
