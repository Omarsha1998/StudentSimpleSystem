import java.util.Scanner;

public class StudentManagementSystem {
    public static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== STUDENT MANAGEMENT SYSTEM ===");

        DatabaseConnection db = new DatabaseConnection();

        if (db.connect()) {
            System.out.println("System is ready to use!\n");

            StudentMenu studentMenu = new StudentMenu();
            studentMenu.showMainMenu();

            db.closeConnection();

        } else {
            System.out.println("Cannot start system without database connection.");
            System.out.println("Please check your MySQL server and database settings.");
        }

        System.out.println("Program executed.");
        scanner.close();
    }
}
