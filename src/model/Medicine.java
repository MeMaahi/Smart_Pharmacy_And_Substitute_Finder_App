package model;

public class Medicine {

    private String medicineName;
    private String composition;
    private String category;

    // Default constructor
    public Medicine() {
    }

    // Parameterized constructor
    public Medicine(String medicineName, String composition, String category) {
        this.medicineName = medicineName;
        this.composition = composition;
        this.category = category;
    }

    // Getters
    public String getMedicineName() {
        return medicineName;
    }

    public String getComposition() {
        return composition;
    }

    public String getCategory() {
        return category;
    }

    // Setters
    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public void setComposition(String composition) {
        this.composition = composition;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    // Display medicine information
    public void displayMedicine() {
        System.out.println("\nMedicine Information");
        System.out.println("--------------------");
        System.out.println("Medicine    : " + medicineName);
        System.out.println("Composition : " + composition);
        System.out.println("Category    : " + category);
    }
}