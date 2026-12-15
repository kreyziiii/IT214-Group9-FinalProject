package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class BorrowingTransaction extends BaseEntity {

    private int borrowerId;
    private int equipmentId;
    private LocalDate borrowingDate;
    private LocalDate expectedReturnDate;
    private String transactionStatus;
    private String remarks;

    public BorrowingTransaction() {
        super();
        this.transactionStatus = "ACTIVE";
    }

    public BorrowingTransaction(int id, int borrowerId,
            int equipmentId, LocalDate borrowingDate,
            LocalDate expectedReturnDate, String transactionStatus,
            String remarks, LocalDateTime createdAt) {

        super(id, createdAt);
        setBorrowerId(borrowerId);
        setEquipmentId(equipmentId);
        setBorrowingDate(borrowingDate);
        setExpectedReturnDate(expectedReturnDate);
        setTransactionStatus(transactionStatus);
        this.remarks = remarks;
    }

    public int getBorrowerId() {
        return borrowerId;
    }

    public void setBorrowerId(int borrowerId) {
        if (borrowerId <= 0) {
            throw new IllegalArgumentException("Invalid borrower ID.");
        }
        this.borrowerId = borrowerId;
    }

    public int getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(int equipmentId) {
        if (equipmentId <= 0) {
            throw new IllegalArgumentException("Invalid equipment ID.");
        }
        this.equipmentId = equipmentId;
    }

    public LocalDate getBorrowingDate() {
        return borrowingDate;
    }

    public void setBorrowingDate(LocalDate borrowingDate) {
        if (borrowingDate == null) {
            throw new IllegalArgumentException("Borrowing date is required.");
        }
        this.borrowingDate = borrowingDate;
    }

    public LocalDate getExpectedReturnDate() {
        return expectedReturnDate;
    }

    public void setExpectedReturnDate(LocalDate expectedReturnDate) {
        if (expectedReturnDate == null || borrowingDate == null
                || expectedReturnDate.isBefore(borrowingDate)) {
            throw new IllegalArgumentException("Invalid return date.");
        }
        this.expectedReturnDate = expectedReturnDate;
    }

    public String getTransactionStatus() {
        return transactionStatus;
    }

    public void setTransactionStatus(String transactionStatus) {
        if (transactionStatus == null || transactionStatus.trim().isEmpty()) {
            throw new IllegalArgumentException("Transaction status is required.");
        }
        this.transactionStatus = transactionStatus.trim().toUpperCase();
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public boolean isOverdue() {
        return "ACTIVE".equalsIgnoreCase(transactionStatus)
                && expectedReturnDate != null
                && LocalDate.now().isAfter(expectedReturnDate);
    }

    @Override
    public String getEntityType() {
        return "BORROWING TRANSACTION";
    }
}
