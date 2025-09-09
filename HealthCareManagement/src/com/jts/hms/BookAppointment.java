package com.jts.hms;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.Scanner;

public class BookAppointment {
    private static final int MAX_APPOINTMENTS_PER_SLOT = 3;

    private Connection connection;
    private Patient patient;
    private Doctor doctor;

    Scanner scanner = new Scanner(System.in);

    public BookAppointment(Connection connection, Patient patient, Doctor doctor) {
        this.connection = connection;
        this.patient = patient;
        this.doctor = doctor;
    }

    public void bookAppointment() throws SQLException {
        System.out.print("Enter Patient ID: ");
        int patientId = scanner.nextInt();

        System.out.print("Enter Doctor ID: ");
        int doctorId = scanner.nextInt();

        System.out.print("Enter appointment date (yyyy-mm-dd): ");
        String appointmentDateStr = scanner.next();

        System.out.print("Enter appointment time (HH:mm): ");
        String appointmentTimeStr = scanner.next();

        Date appointmentDate;
        Time appointmentTime;

        // Convert date and check for past date
        try {
            appointmentDate = Date.valueOf(appointmentDateStr);
            Date today = new Date(System.currentTimeMillis());
            if (appointmentDate.before(today)) {
                System.out.println("You cannot book an appointment for a past date.");
                System.out.println("Please enter a valid date.");
                return;
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid date format. Please use yyyy-mm-dd.");
            return;
        }

        // Convert time
        try {
            appointmentTime = Time.valueOf(appointmentTimeStr + ":00"); // append seconds
        } catch (IllegalArgumentException e) {
            System.out.println(" Invalid time format. Please use HH:mm (e.g., 10:30).");
            return;
        }

        // Validate patient and doctor
        if (!patient.getPatientById(patientId)) {
            System.out.println("Invalid patient ID.");
            return;
        }

        if (!doctor.getDoctorById(doctorId)) {
            System.out.println("Invalid doctor ID.");
            return;
        }

        // Check availability
        if (!checkAvailability(doctorId, appointmentDate, appointmentTime)) {
            System.out.println("This time slot is fully booked. Please choose another time.");
            return;
        }

        // Insert appointment
        String query = "INSERT INTO appointments(patient_id, doctor_id, appointment_date, appointment_time) VALUES (?, ?, ?, ?)";

        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, patientId);
            preparedStatement.setInt(2, doctorId);
            preparedStatement.setDate(3, appointmentDate);
            preparedStatement.setTime(4, appointmentTime);

            int rows = preparedStatement.executeUpdate();
            if (rows > 0) {
                System.out.println("Appointment booked successfully.");
            } else {
                System.out.println("Failed to book appointment.");
            }
        }
    }

    public boolean checkAvailability(int doctorId, Date appointmentDate, Time appointmentTime) throws SQLException {
        String query = "SELECT COUNT(*) FROM appointments WHERE doctor_id = ? AND appointment_date = ? AND appointment_time = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, doctorId);
            preparedStatement.setDate(2, appointmentDate);
            preparedStatement.setTime(3, appointmentTime);

            try (ResultSet rs = preparedStatement.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt(1);
                    return count < MAX_APPOINTMENTS_PER_SLOT;
                }

            }
        }

        return false;
    }
}
