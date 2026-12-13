package EquipmentManagementSystem.src.model;

public class Laptop extends Equipment {

    public Laptop() {
        super();
        setCategory("LAPTOP");
    }

    @Override
    public int getMaxBorrowDays() {
        return 7;
    }

    @Override
    public String getCategoryDisplayName() {
        return "Laptop";
    }
}

