
package dao;

import model.BorrowingTransaction;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class BorrowTransactionDAOTest {

    public static void main(String[] args) {

        BorrowerDAO borrowerDAO = new BorrowerDAO();
        EquipmentDAO equipmentDAO = new EquipmentDAO();
        BorrowTransactionDAO borrowingDAO = new BorrowTransactionDAO();
        ReturnDAO returnDAO = new ReturnDAO();

        System.out.println("================================");
        System.out.println(" BORROWING AND RETURN DAO TEST");
        System.out.println("================================");

        // Find an active borrower
        int borrowerId = -1;

        List<Map<String, Object>> borrowers =
                borrowerDAO.getAllBorrowers();

        for (Map<String, Object> borrower : borrowers) {

            if ("ACTIVE".equalsIgnoreCase(
                    String.valueOf(borrower.get("account_status")))) {

                borrowerId = ((Number) borrower.get("borrower_id")).intValue();
                break;
            }
        }

        if (borrowerId == -1) {
            System.out.println("TEST STOPPED: No active borrower found.");
            return;
        }

        // Find available equipment
        int equipmentId = -1;

        List<Map<String, Object>> equipmentList =
                equipmentDAO.getAllEquipment();

        for (Map<String, Object> equipment : equipmentList) {

            if ("AVAILABLE".equalsIgnoreCase(
                    String.valueOf(equipment.get("current_status")))) {

                equipmentId =
                        ((Number) equipment.get("equipment_id")).intValue();
                break;
            }
        }

        if (equipmentId == -1) {
            System.out.println("TEST STOPPED: No available equipment found.");
            return;
        }

        System.out.println("\nBorrower ID: " + borrowerId);
        System.out.println("Equipment ID: " + equipmentId);

        // CREATE BORROWING
        System.out.println("\nTESTING BORROWING...");

        BorrowingTransaction transaction = new BorrowingTransaction();

        transaction.setBorrowerId(borrowerId);
        transaction.setEquipmentId(equipmentId);
        transaction.setBorrowingDate(LocalDate.now());
        transaction.setExpectedReturnDate(LocalDate.now().plusDays(3));
        transaction.setTransactionStatus("ACTIVE");
        transaction.setRemarks("DAO integration test");

        boolean borrowingPassed =
                borrowingDAO.addBorrowing(transaction);

        if (!borrowingPassed) {
            System.out.println("BORROWING FAILED");
            return;
        }

        System.out.println("BORROWING PASSED");

        // Find the newly created transaction
        int transactionId = -1;

        List<Map<String, Object>> borrowingList =
                borrowingDAO.getAllBorrowings();

        for (Map<String, Object> row : borrowingList) {

            if (((Number) row.get("borrower_id")).intValue() == borrowerId
                    && ((Number) row.get("equipment_id")).intValue()
                    == equipmentId
                    && "DAO integration test".equals(row.get("remarks"))) {

                transactionId =
                        ((Number) row.get("transaction_id")).intValue();
                break;
            }
        }

        if (transactionId == -1) {
            System.out.println("TEST FAILED: Transaction not found.");
            return;
        }

        System.out.println("Transaction ID: " + transactionId);

        // CHECK EQUIPMENT STATUS
        Map<String, Object> updatedEquipment =
                equipmentDAO.getEquipmentById(equipmentId);

        String borrowedStatus =
                String.valueOf(updatedEquipment.get("current_status"));

        if (!"BORROWED".equalsIgnoreCase(borrowedStatus)) {
            System.out.println("TEST FAILED: Equipment status not updated.");
            return;
        }

        System.out.println("EQUIPMENT STATUS PASSED: BORROWED");

        // CREATE RETURN
        System.out.println("\nTESTING RETURN...");

        boolean returnPassed = returnDAO.addReturn(
                transactionId,
                LocalDate.now(),
                "GOOD",
                "DAO integration test return"
        );

        if (!returnPassed) {
            System.out.println("RETURN FAILED");
            return;
        }

        System.out.println("RETURN PASSED");

        // VERIFY RETURN RECORD
        List<Map<String, Object>> returnList =
                returnDAO.getAllReturns();

        boolean returnFound = false;

        for (Map<String, Object> row : returnList) {

            if (((Number) row.get("transaction_id")).intValue()
                    == transactionId) {

                returnFound = true;
                break;
            }
        }

        if (!returnFound) {
            System.out.println("TEST FAILED: Return record not found.");
            return;
        }

        System.out.println("RETURN RECORD READ PASSED");

        // VERIFY EQUIPMENT STATUS AFTER RETURN
        Map<String, Object> returnedEquipment =
                equipmentDAO.getEquipmentById(equipmentId);

        String returnedStatus =
                String.valueOf(returnedEquipment.get("current_status"));

        if (!"AVAILABLE".equalsIgnoreCase(returnedStatus)) {
            System.out.println("TEST FAILED: Equipment is not AVAILABLE.");
            return;
        }

        System.out.println("EQUIPMENT STATUS PASSED: AVAILABLE");

        System.out.println("\n================================");
        System.out.println(" ALL TESTS COMPLETED SUCCESSFULLY");
        System.out.println("================================");
    }
}
