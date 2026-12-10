package app;

import java.util.Scanner;

import model.User;
import model.Medicine;
import service.UserService;
import exception.InvalidInputException;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        UserService userService = new UserService();

        System.out.println("========================================");
        System.out.println("          SMART PHARMACY");
        System.out.println("     Medicine Substitute Finder");
        System.out.println("========================================");

        try {

            // User Registration
            System.out.println("\n--- User Registration ---");

            System.out.print("Enter Username : ");
            String username = sc.nextLine();

            System.out.print("Enter Password : ");
            String password = sc.nextLine();

            // Create User object
            User user = new User(username, password);

            // Validate user
            userService.validateUser(user);

            System.out.println("\nRegistration Successful!");

            user.displayUser();

            // Create Medicine object
            Medicine medicine = new Medicine(
                    "Paracetamol 500",
                    "Paracetamol 500mg",
                    "Pain Relief"
            );

            medicine.displayMedicine();

            // Login section
            System.out.println("\n--- Login Test ---");

            System.out.print("Enter Username : ");
            String loginUsername = sc.nextLine();

            System.out.print("Enter Password : ");
            String loginPassword = sc.nextLine();

            boolean loginStatus = userService.login(
                    user,
                    loginUsername,
                    loginPassword
            );

            if (loginStatus) {
                System.out.println("\nLogin Successful!");
                System.out.println("Welcome, " + user.getUsername() + "!");
            } else {
                System.out.println("\nInvalid username or password.");
            }

        } catch (InvalidInputException e) {

            System.out.println("\nError: " + e.getMessage());

        } finally {

            sc.close();
            System.out.println("\nProgram completed.");
        }
    }
}
