package EquipmentManagementSystem.src.model;

import java.time.LocalDate;

public class ModelTest {

    public static void main(String[] args) {

        System.out.println("================================");
        System.out.println(" EQUIPMENT MANAGEMENT SYSTEM");
        System.out.println(" MODEL TESTING");
        System.out.println("================================");

        // TEST 1: LAPTOP
        System.out.println("\n[TEST 1: LAPTOP]");

        Laptop laptop = new Laptop();

        laptop.setAssetTag("LAP-001");
        laptop.setEquipmentName("Dell Laptop");
        laptop.setSerialNumber("SN12345");

        System.out.println("Equipment: " + laptop);
        System.out.println("Category: " + laptop.getCategoryDisplayName());
        System.out.println("Borrow Days: " + laptop.getMaxBorrowDays());
        System.out.println("Borrowable: " + laptop.isBorrowable());

        // TEST 2: PROJECTOR
        System.out.println("\n[TEST 2: PROJECTOR]");

        Projector projector = new Projector();

        projector.setAssetTag("PROJ-001");
        projector.setEquipmentName("Epson Projector");

        System.out.println("Equipment: " + projector);
        System.out.println("Category: " + projector.getCategoryDisplayName());
        System.out.println("Borrow Days: " + projector.getMaxBorrowDays());

        // TEST 3: BORROWER
        System.out.println("\n[TEST 3: BORROWER]");

        Borrower borrower = new Borrower();

        borrower.setSchoolIdNumber("2026-001");
        borrower.setFullName("Juan Dela Cruz");
        borrower.setBorrowerType("STUDENT");
        borrower.setDepartmentCourse("BSIT");
        borrower.setContactInfo("09123456789");

        System.out.println("Borrower: " + borrower);
        System.out.println("Active: " + borrower.isActive());

        // TEST 4: BORROWING
        System.out.println("\n[TEST 4: BORROWING]");

        BorrowingTransaction transaction = new BorrowingTransaction();

        transaction.setBorrowerId(1);
        transaction.setEquipmentId(1);
        transaction.setBorrowingDate(LocalDate.now());
        transaction.setExpectedReturnDate(LocalDate.now().plusDays(7));

        System.out.println("Borrower ID: " + transaction.getBorrowerId());
        System.out.println("Equipment ID: " + transaction.getEquipmentId());
        System.out.println("Borrow Date: " + transaction.getBorrowingDate());
        System.out.println("Return Date: " + transaction.getExpectedReturnDate());
        System.out.println("Overdue: " + transaction.isOverdue());

        // TEST 5: RETURN
        System.out.println("\n[TEST 5: RETURN]");

        ReturnRecord record = new ReturnRecord();

        record.setTransactionId(1);
        record.setActualReturnDate(LocalDate.now());
        record.setConditionOnReturn("GOOD");
        record.setReturnRemarks("Returned in good condition.");

        System.out.println("Transaction ID: " + record.getTransactionId());
        System.out.println("Return Date: " + record.getActualReturnDate());
        System.out.println("Condition: " + record.getConditionOnReturn());

        // TEST 6: VALIDATION
        System.out.println("\n[TEST 6: VALIDATION]");

        try {
            laptop.setAssetTag("");
            System.out.println("FAILED: Validation not working.");
        } catch (IllegalArgumentException e) {
            System.out.println("PASSED: " + e.getMessage());
        }

        System.out.println("\n================================");
        System.out.println(" ALL MODEL TESTS COMPLETED!");
        System.out.println("================================");
    }
}
