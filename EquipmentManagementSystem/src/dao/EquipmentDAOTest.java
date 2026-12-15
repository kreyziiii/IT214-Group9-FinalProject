
package dao;

import model.Laptop;
import java.util.List;
import java.util.Map;

public class EquipmentDAOTest {

    public static void main(String[] args) {

        EquipmentDAO dao = new EquipmentDAO();

        // CREATE a temporary test record
        Laptop laptop = new Laptop();

        laptop.setAssetTag("LAP-CRUD-TEST-002");
        laptop.setEquipmentName("Test Laptop");
        laptop.setSerialNumber("TEST-SERIAL-002");
        laptop.setCurrentStatus("AVAILABLE");
        laptop.setConditionStatus("GOOD");
        laptop.setNotes("Temporary CRUD test");

        System.out.println("TESTING CREATE...");

        if (!dao.addEquipment(laptop)) {
            System.out.println("CREATE FAILED");
            return;
        }

        System.out.println("CREATE PASSED");

        // FIND the newly created record
        int equipmentId = -1;

        List<Map<String, Object>> records = dao.getAllEquipment();

        for (Map<String, Object> record : records) {
            if ("LAP-CRUD-TEST-002".equals(record.get("asset_tag"))) {
                equipmentId = (int) record.get("equipment_id");
                break;
            }
        }

        if (equipmentId == -1) {
            System.out.println("Could not find test record.");
            return;
        }

        // UPDATE
        laptop.setEquipmentName("Updated Test Laptop");
        laptop.setNotes("Updated successfully");

        System.out.println("\nTESTING UPDATE...");

        boolean updated = dao.updateEquipment(equipmentId, laptop);

        System.out.println(updated ? "UPDATE PASSED" : "UPDATE FAILED");

        // DELETE
        System.out.println("\nTESTING DELETE...");

        boolean deleted = dao.deleteEquipment(equipmentId);

        System.out.println(deleted ? "DELETE PASSED" : "DELETE FAILED");

        System.out.println("\nCRUD TEST FINISHED");
    }
}
