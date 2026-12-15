package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ReturnRecord extends BaseEntity {

    private int transactionId;
    private LocalDate actualReturnDate;
    private String conditionOnReturn;
    private String returnRemarks;

    public ReturnRecord() {
        super();
    }

    public ReturnRecord(int id, int transactionId,
            LocalDate actualReturnDate, String conditionOnReturn,
            String returnRemarks, LocalDateTime createdAt) {

        super(id, createdAt);
        setTransactionId(transactionId);
        setActualReturnDate(actualReturnDate);
        setConditionOnReturn(conditionOnReturn);
        this.returnRemarks = returnRemarks;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        if (transactionId <= 0) {
            throw new IllegalArgumentException("Invalid transaction ID.");
        }
        this.transactionId = transactionId;
    }

    public LocalDate getActualReturnDate() {
        return actualReturnDate;
    }

    public void setActualReturnDate(LocalDate actualReturnDate) {
        if (actualReturnDate == null) {
            throw new IllegalArgumentException("Return date is required.");
        }
        this.actualReturnDate = actualReturnDate;
    }

    public String getConditionOnReturn() {
        return conditionOnReturn;
    }

    public void setConditionOnReturn(String conditionOnReturn) {
        if (conditionOnReturn == null || conditionOnReturn.trim().isEmpty()) {
            throw new IllegalArgumentException("Return condition is required.");
        }
        this.conditionOnReturn = conditionOnReturn.trim().toUpperCase();
    }

    public String getReturnRemarks() {
        return returnRemarks;
    }

    public void setReturnRemarks(String returnRemarks) {
        this.returnRemarks = returnRemarks;
    }

    @Override
    public String getEntityType() {
        return "RETURN RECORD";
    }
}
