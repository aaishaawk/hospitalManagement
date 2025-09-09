package com.jts.hms;

import java.sql.*;
import java.util.*;

public class Bill {
    private Connection conn;
    private Scanner sc = new Scanner(System.in);

    // Static test catalog
    private static final Map<String, Double> TEST_CATALOG = new HashMap<>();
    static {
        TEST_CATALOG.put("Blood Test", 500.0);
        TEST_CATALOG.put("X-Ray", 800.0);
        TEST_CATALOG.put("MRI", 2500.0);
    }

    public Bill(Connection conn) {
        this.conn = conn;
    }

    // Helper: Get patient ID from name
    private int getPatientIdByName(String patientName) throws SQLException {
        String query = "SELECT id FROM patients WHERE name = ?";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, patientName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        return -1;
    }

    // Add a new bill
    public void addBill() throws SQLException {
        System.out.print("Enter Patient Name: ");
        String patientName = sc.nextLine().trim();

        int patientId = getPatientIdByName(patientName);
        if (patientId == -1) {
            System.out.println("Patient not found.");
            return;
        }

        System.out.print("Enter Doctor ID: ");
        int doctorId = Integer.parseInt(sc.nextLine().trim());

        double consultationFee = getConsultationFee(doctorId);
        if (consultationFee == -1) {
            System.out.println("Doctor ID not found.");
            return;
        }

        System.out.println("Consultation Fee: " + consultationFee);

        List<String> selectedTests = new ArrayList<>();
        double testTotal = 0.0;

        System.out.println("\nSelect tests performed (type 'yes' to include):");
        for (Map.Entry<String, Double> entry : TEST_CATALOG.entrySet()) {
            System.out.print(entry.getKey() + entry.getValue() + "): ");
            String response = sc.nextLine().trim().toLowerCase();
            if (response.equals("yes")) {
                selectedTests.add(entry.getKey());
                testTotal += entry.getValue();
            }
        }

        double totalAmount = consultationFee + testTotal;

        System.out.println("\nSelected Tests:");
        for (String test : selectedTests) {
            System.out.println("- " + test  + " (₹" + TEST_CATALOG.get(test) + ")");
        }
        System.out.println("Total Test Charges: " + testTotal);
        System.out.println("Final Bill Amount: " + totalAmount);

        System.out.print("Enter Bill Date (YYYY-MM-DD): ");
        String bill_date = sc.nextLine().trim();

        String query = "INSERT INTO bills(patient_id, doctor_id, amount, bill_date) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, patientId);
            ps.setInt(2, doctorId);
            ps.setDouble(3, totalAmount);
            ps.setDate(4, java.sql.Date.valueOf(bill_date)); // CORRECTED

            if (ps.executeUpdate() > 0) {
                System.out.println("Bill added successfully.");
            } else {
                System.out.println("Failed to add bill.");
            }
        }
    }

    // View all bills
    public void viewBills() throws SQLException {
        String query = "SELECT b.id, p.name AS patient_name, b.amount, b.bill_date, d.name AS doctor_name " +
                       "FROM bills b " +
                       "JOIN doctors d ON b.doctor_id = d.id " +
                       "JOIN patients p ON b.patient_id = p.id";

        try (PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("Bill Details:");
            while (rs.next()) {
                System.out.println("Bill ID: " + rs.getInt("id"));
                System.out.println("Patient Name: " + rs.getString("patient_name"));
                System.out.println("Doctor Name: " + rs.getString("doctor_name"));
                System.out.println("Amount: " + rs.getDouble("amount"));
                System.out.println("Date: " + rs.getString("bill_date"));
                System.out.println("---------------------------");
            }
        }
    }

    // Edit bill (change doctor or recalculate amount)
    public void editBill() throws SQLException {
        System.out.print("Enter Bill ID to edit: ");
        int billId = Integer.parseInt(sc.nextLine().trim());

        if (!billExists(billId)) {
            System.out.println("Bill ID not found.");
            return;
        }

        System.out.print("Enter new Doctor ID: ");
        int newDoctorId = Integer.parseInt(sc.nextLine().trim());

        double newConsultationFee = getConsultationFee(newDoctorId);
        if (newConsultationFee == -1) {
            System.out.println("Doctor ID not found.");
            return;
        }

        System.out.println("New Consultation Fee: " + newConsultationFee);

        List<String> selectedTests = new ArrayList<>();
        double testTotal = 0.0;

        System.out.println("\nSelect updated tests (type 'yes' to include):");
        for (Map.Entry<String, Double> entry : TEST_CATALOG.entrySet()) {
            System.out.print(entry.getKey() + " (₹" + entry.getValue() + "): ");
            String response = sc.nextLine().trim().toLowerCase();
            if (response.equals("yes")) {
                selectedTests.add(entry.getKey());
                testTotal += entry.getValue();
            }
        }

        double newTotalAmount = newConsultationFee + testTotal;

        String query = "UPDATE bills SET doctor_id = ?, amount = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, newDoctorId);
            ps.setDouble(2, newTotalAmount);
            ps.setInt(3, billId);

            if (ps.executeUpdate() > 0) {
                System.out.println("Bill updated successfully. New Amount: " + newTotalAmount);
            } else {
                System.out.println("Failed to update bill.");
            }
        }
    }

    // Delete bill
    public void deleteBill() throws SQLException {
        System.out.print("Enter Bill ID to delete: ");
        int billId = Integer.parseInt(sc.nextLine().trim());

        if (!billExists(billId)) {
            System.out.println("Bill ID not found.");
            return;
        }

        String query = "DELETE FROM bills WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, billId);

            if (ps.executeUpdate() > 0) {
                System.out.println("Bill deleted successfully.");
            } else {
                System.out.println("Failed to delete bill.");
            }
        }
    }

    // Helper: Get consultation fee
    private double getConsultationFee(int doctorId) throws SQLException 
    {

        String query = "SELECT consultation_fee FROM doctors WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double fee = rs.getDouble("consultation_fee");
                    System.out.println("DEBUG: Found consultation_fee = " + fee + " for doctorId = " + doctorId);
                    return fee;
                } else {
                    System.out.println("DEBUG: No doctor found with id = " + doctorId);
                }
            }
        }
        return -1;
    }

    // Helper: Check if bill exists
    private boolean billExists(int billId) throws SQLException {
        String query = "SELECT COUNT(1) FROM bills WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, billId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
}