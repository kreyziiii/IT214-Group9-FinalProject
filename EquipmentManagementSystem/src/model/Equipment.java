package model;

import java.time.LocalDateTime;

public abstract class Equipment extends BaseEntity {

    private String assetTag;
    private String equipmentName;
    private String category;
    private String serialNumber;
    private String currentStatus;
    private String conditionStatus;
    private String notes;

    public Equipment() {
        super();
        this.currentStatus = "AVAILABLE";
        this.conditionStatus = "GOOD";
    }

    public Equipment(int id, String assetTag, String equipmentName,
            String category, String serialNumber, String currentStatus,
            String conditionStatus, String notes,
            LocalDateTime createdAt) {

        super(id, createdAt);
        setAssetTag(assetTag);
        setEquipmentName(equipmentName);
        setCategory(category);
        setSerialNumber(serialNumber);
        setCurrentStatus(currentStatus);
        setConditionStatus(conditionStatus);
        this.notes = notes;
    }

    public String getAssetTag() {
        return assetTag;
    }

    public void setAssetTag(String assetTag) {
        if (assetTag == null || assetTag.trim().isEmpty()) {
            throw new IllegalArgumentException("Asset tag is required.");
        }
        this.assetTag = assetTag.trim().toUpperCase();
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public void setEquipmentName(String equipmentName) {
        if (equipmentName == null || equipmentName.trim().isEmpty()) {
            throw new IllegalArgumentException("Equipment name is required.");
        }
        this.equipmentName = equipmentName.trim();
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category is required.");
        }
        this.category = category.trim().toUpperCase();
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = (serialNumber == null
                || serialNumber.trim().isEmpty())
                ? null : serialNumber.trim();
    }

    public String getCurrentStatus() {
        return currentStatus;
    }

    public void setCurrentStatus(String currentStatus) {
        if (currentStatus == null || currentStatus.trim().isEmpty()) {
            throw new IllegalArgumentException("Current status is required.");
        }
        this.currentStatus = currentStatus.trim().toUpperCase();
    }

    public String getConditionStatus() {
        return conditionStatus;
    }

    public void setConditionStatus(String conditionStatus) {
        if (conditionStatus == null || conditionStatus.trim().isEmpty()) {
            throw new IllegalArgumentException("Condition status is required.");
        }
        this.conditionStatus = conditionStatus.trim().toUpperCase();
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public boolean isBorrowable() {
        return "AVAILABLE".equalsIgnoreCase(currentStatus)
                && !"DAMAGED".equalsIgnoreCase(conditionStatus)
                && !"UNDER MAINTENANCE".equalsIgnoreCase(currentStatus);
    }

    public abstract int getMaxBorrowDays();

    public abstract String getCategoryDisplayName();

    @Override
    public String getEntityType() {
        return "EQUIPMENT";
    }

    @Override
    public String toString() {
        return assetTag + " - " + equipmentName
                + " (" + currentStatus + ")";
    }
}
