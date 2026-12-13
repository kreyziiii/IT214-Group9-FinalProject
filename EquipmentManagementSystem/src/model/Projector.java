package EquipmentManagementSystem.src.model;

public class Projector extends Equipment {

    public Projector() {
        super();
        setCategory("PROJECTOR");
    }

    @Override
    public int getMaxBorrowDays() {
        return 3;
    }

    @Override
    public String getCategoryDisplayName() {
        return "Projector";
    }
}
