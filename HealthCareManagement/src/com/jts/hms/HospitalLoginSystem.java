package com.jts.hms;
import java.sql.*;
import java.util.Scanner;

public class HospitalLoginSystem {

    public static String startLogin(Scanner scanner, Connection conn)
    {
        System.out.println("\n\n");
        System.out.println("================================================================================================================");
        System.out.println("||                                                                                                            ||");
        System.out.println("||---------------------------------------- HOSPITAL MANAGEMENT SYSTEM ----------------------------------------||");
        System.out.println("||                                                                                                            ||");
        System.out.println("================================================================================================================");
        System.out.println("\n");

        System.out.println("Please select your role to login:");
        System.out.println("1. Admin");
        System.out.println("2. Doctor");
        System.out.println("3. Patient");
        System.out.print("Enter choice (1/2/3): ");
        int choice = scanner.nextInt();
        scanner.nextLine(); // consume newline

        switch (choice) {
            case 1:
                 return loginAsAdmin(scanner);
            case 2:
                return loginOrSignupDoctor(scanner, conn);
            case 3:
                return loginOrSignupPatient(scanner, conn);
            default:
                System.out.println(" Invalid choice. Please restart the application.");
                return null;
        }
    }

    // ...existing admin login code...

    public static String loginOrSignupDoctor(Scanner scanner, Connection conn) {
        System.out.println("\n--------------------- DOCTOR LOGIN ---------------------");
        System.out.print("1. Login\n2. Sign Up\nEnter choice: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice == 2) {
            System.out.print("Enter Name: ");
            String name = scanner.nextLine();
            System.out.print("Enter Department: ");
            String department = scanner.nextLine();
            System.out.print("Create Username: ");
            String username = scanner.nextLine();
            System.out.print("Create Password: ");
            String password = scanner.nextLine();

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO pending_doctors(name, department, username, password) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, name);
                ps.setString(2, department);
                ps.setString(3, username);
                ps.setString(4, password);
                ps.executeUpdate();
                System.out.println("Sign up request submitted. Await admin approval.");
            } catch (SQLException e) {
                System.out.println("Error during sign up: " + e.getMessage());
            }
            return null;
        } else {
            System.out.print("Enter Username: ");
            String username = scanner.nextLine();
            System.out.print("Enter Password: ");
            String password = scanner.nextLine();

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM doctors WHERE username=? AND password=? AND approved=1")) {
                ps.setString(1, username);
                ps.setString(2, password);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("Doctor login successful!");
                        return "doctor";
                    } else {
                        System.out.println("Invalid credentials or not approved yet.");
                    }
                }
            } catch (SQLException e) {
                System.out.println("Error during login: " + e.getMessage());
            }
            return null;
        }
    }

    public static String loginAsAdmin(Scanner scanner) {
        System.out.print("Enter Admin Username: ");
        String username = scanner.nextLine();
        System.out.print("Enter Admin Password: ");
        String password = scanner.nextLine();

        // Default admin credentials
        if ("admin".equals(username) && "admin123".equals(password)) {
            System.out.println("Admin login successful!");
            return "admin";
        } else {
            System.out.println("Invalid admin credentials.");
            return null;
        }
    }

    public static String loginOrSignupPatient(Scanner scanner, Connection conn) {
        System.out.println("\n--------------------- PATIENT LOGIN ---------------------");
        System.out.print("1. Login\n2. Sign Up\nEnter choice: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice == 2) {
            System.out.print("Enter Name: ");
            String name = scanner.nextLine();
            System.out.print("Enter Age: ");
            int age = scanner.nextInt();
            scanner.nextLine();
            System.out.print("Enter Gender: ");
            String gender = scanner.nextLine();
            System.out.print("Create Username: ");
            String username = scanner.nextLine();
            System.out.print("Create Password: ");
            String password = scanner.nextLine();

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO pending_patients(name, age, gender, username, password) VALUES (?, ?, ?, ?, ?)")) {
                ps.setString(1, name);
                ps.setInt(2, age);
                ps.setString(3, gender);
                ps.setString(4, username);
                ps.setString(5, password);
                ps.executeUpdate();
                System.out.println("Sign up request submitted. Await admin approval.");
            } catch (SQLException e) {
                System.out.println("Error during sign up: " + e.getMessage());
            }
            return null;
        } else {
            System.out.print("Enter Username: ");
            String username = scanner.nextLine();
            System.out.print("Enter Password: ");
            String password = scanner.nextLine();

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM patients WHERE username=? AND password=? AND approved=1")) {
                ps.setString(1, username);
                ps.setString(2, password);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("Patient login successful!");
                        return "patient";
                    } else {
                        System.out.println("Invalid credentials or not approved yet.");
                    }
                }
            } catch (SQLException e) {
                System.out.println("Error during login: " + e.getMessage());
            }
            return null;
        }
    }
}