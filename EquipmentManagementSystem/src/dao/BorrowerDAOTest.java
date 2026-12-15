
package dao;

import model.Borrower;
import java.util.List;
import java.util.Map;

public class BorrowerDAOTest {

    public static void main(String[] args) {

        BorrowerDAO dao = new BorrowerDAO();

        System.out.println("================================");
        System.out.println(" BORROWER DAO CRUD TEST");
        System.out.println("================================");

        // CREATE
        Borrower borrower = new Borrower();

        borrower.setSchoolIdNumber("TEST-STUDENT-001");
        borrower.setFullName("Juan Dela Cruz");
        borrower.setBorrowerType("STUDENT");
        borrower.setDepartmentCourse("BSIT");
        borrower.setContactInfo("09123456789");
        borrower.setAccountStatus("ACTIVE");

        System.out.println("\nTESTING CREATE...");

        boolean added = dao.addBorrower(borrower);

        if (!added) {
            System.out.println("CREATE FAILED");
            return;
        }

        System.out.println("CREATE PASSED");

        // FIND TEST RECORD
        int borrowerId = -1;

        List<Map<String, Object>> records = dao.getAllBorrowers();

        for (Map<String, Object> record : records) {
            if ("TEST-STUDENT-001".equals(
                    record.get("school_id_number"))) {

                borrowerId = (int) record.get("borrower_id");
                break;
            }
        }

        if (borrowerId == -1) {
            System.out.println("Could not find test borrower.");
            return;
        }

        // READ
        System.out.println("\nTESTING READ...");

        Map<String, Object> found = dao.getBorrowerById(borrowerId);

        System.out.println(found != null ? "READ PASSED" : "READ FAILED");

        // UPDATE
        borrower.setFullName("Juan Dela Cruz Updated");
        borrower.setContactInfo("09987654321");

        System.out.println("\nTESTING UPDATE...");

        boolean updated = dao.updateBorrower(borrowerId, borrower);

        System.out.println(updated ? "UPDATE PASSED" : "UPDATE FAILED");

        // DELETE
        System.out.println("\nTESTING DELETE...");

        boolean deleted = dao.deleteBorrower(borrowerId);

        System.out.println(deleted ? "DELETE PASSED" : "DELETE FAILED");

        System.out.println("\nBORROWER CRUD TEST FINISHED");
    }
}
