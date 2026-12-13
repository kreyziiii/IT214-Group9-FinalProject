package EquipmentManagementSystem.src.model;

public class LaboratoryDevice extends Equipment {

    public LaboratoryDevice() {
        super();
        setCategory("LABORATORY DEVICE");
    }

    @Override
    public int getMaxBorrowDays() {
        return 5;
    }

    @Override
    public String getCategoryDisplayName() {
        return "Laboratory Device";
    }
}
