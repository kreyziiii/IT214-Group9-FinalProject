
package dao;

import java.util.Map;
import java.util.Scanner;

public class UserDAOTest {

    public static void main(String[] args) {

        UserDAO userDAO = new UserDAO();

        Scanner scanner = new Scanner(System.in);

        System.out.println("==============================");
        System.out.println(" CREATE ADMIN ACCOUNT");
        System.out.println("==============================");

        System.out.print("Enter username: ");
        String username = scanner.nextLine();

        System.out.print("Enter full name: ");
        String fullName = scanner.nextLine();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        boolean created = userDAO.addUser(
                username,
                password,
                fullName,
                "ADMIN"
        );

        if (created) {
            System.out.println("\nADMIN ACCOUNT CREATED!");
        } else {
            System.out.println("\nACCOUNT CREATION FAILED.");
        }

        scanner.close();
    }
}
