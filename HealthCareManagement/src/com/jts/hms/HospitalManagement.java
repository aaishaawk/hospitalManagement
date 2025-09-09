package com.jts.hms;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class HospitalManagement
{
	// ...existing code...

	// Approve/Reject Pending Doctors
	public static void handlePendingDoctors(Connection conn, Scanner sc) throws SQLException 
	{
		String query = "SELECT * FROM pending_doctors";
		try (PreparedStatement ps = conn.prepareStatement(query);
			ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				int id = rs.getInt("id");
				String name = rs.getString("name");
				String department = rs.getString("department");
				String username = rs.getString("username");
				System.out.println("\nPending Doctor ID: " + id + ", Name: " + name + ", Department: " + department + ", Username: " + username);
				System.out.print("Approve (A) / Reject (R) / Skip (S): ");
				String choice = sc.nextLine().trim().toUpperCase();
				if ("A".equals(choice)) {
					// Move to doctors table
					String insert = "INSERT INTO doctors (name, department, username, password, approved) SELECT name, department, username, password, 1 FROM pending_doctors WHERE id=?";
					try (PreparedStatement ins = conn.prepareStatement(insert)) {
						ins.setInt(1, id);
						ins.executeUpdate();
					}
					// Delete from pending
					try (PreparedStatement del = conn.prepareStatement("DELETE FROM pending_doctors WHERE id=?")) {
						del.setInt(1, id);
						del.executeUpdate();
					}
					System.out.println("Doctor approved.");
				} else if ("R".equals(choice)) {
					try (PreparedStatement del = conn.prepareStatement("DELETE FROM pending_doctors WHERE id=?")) {
						del.setInt(1, id);
						del.executeUpdate();
					}
					System.out.println("Doctor rejected.");
				} else {
					System.out.println("Skipped.");
				}
			}
		}
	}

	// Approve/Reject Pending Patients
	public static void handlePendingPatients(Connection conn, Scanner sc) throws SQLException {
		String query = "SELECT * FROM pending_patients";
		try (PreparedStatement ps = conn.prepareStatement(query);
			ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				int id = rs.getInt("id");
				String name = rs.getString("name");
				int age = rs.getInt("age");
				String gender = rs.getString("gender");
				String username = rs.getString("username");
				System.out.println("\nPending Patient ID: " + id + ", Name: " + name + ", Age: " + age + ", Gender: " + gender + ", Username: " + username);
				System.out.print("Approve (A) / Reject (R) / Skip (S): ");
				String choice = sc.nextLine().trim().toUpperCase();
				if ("A".equals(choice)) {
					// Move to patients table
					String insert = "INSERT INTO patients (name, age, gender, username, password, approved) SELECT name, age, gender, username, password, 1 FROM pending_patients WHERE id=?";
					try (PreparedStatement ins = conn.prepareStatement(insert)) {
						ins.setInt(1, id);
						ins.executeUpdate();
					}
					// Delete from pending
					try (PreparedStatement del = conn.prepareStatement("DELETE FROM pending_patients WHERE id=?")) {
						del.setInt(1, id);
						del.executeUpdate();
					}
					System.out.println("Patient approved.");
				} else if ("R".equals(choice)) {
					try (PreparedStatement del = conn.prepareStatement("DELETE FROM pending_patients WHERE id=?")) {
						del.setInt(1, id);
						del.executeUpdate();
					}
					System.out.println("Patient rejected.");
				} else {
					System.out.println("Skipped.");
				}
			}
		}
	}
// ...existing code...

	public static void main(String[] args)  
	{
		Scanner sc = new Scanner(System.in);

		try (Connection conn = DatabaseService.getConnection()) 
		{
			Patient patient = new Patient(conn);
			Doctor doctor = new Doctor(conn);
			Bill bill = new Bill(conn);
			BookAppointment appointment = new BookAppointment(conn, patient, doctor);


			String role = HospitalLoginSystem.startLogin(sc, conn);

			if(role==null)
			{
				System.out.println("Login failed.");
				return;
			}
			while(true)
			{
				switch(role)
				{
					case "patient":
						System.out.println("\n=== Patient Portal ===");
						System.out.println("1. View Doctors");
                        System.out.println("2. Book Appointment");
                        System.out.println("3.View Prescription");
						System.out.println("4. View Bill");
                        System.out.println("5. Exit");
                        System.out.print("Enter your choice: ");
						int patientChoice = sc.nextInt();
						sc.nextLine();

						switch (patientChoice) 
						{
                            case 1: doctor.viewDoctors(); break;
                            case 2: appointment.bookAppointment(); break;
							case 3: doctor.viewPrescriptionByPatientId(); break;
							case 4: bill.viewBills(); break;
                            case 5: return;
                            default: System.out.println("Invalid choice.");
                        }
                        break;

					case "admin":
						System.out.println("\n=== Admin Portal ===");
                        System.out.println("1. Add Patient");
                        System.out.println("2. Add Doctor");
                        System.out.println("3. View Patients");
                        System.out.println("4. View Doctors");
                        System.out.println("5. Analyse Reports");
						System.out.println("6. Approve/Reject Pending Doctors");
						System.out.println("7. Approve/Reject Pending Patients");
						System.out.println("8. View Bill");
						System.out.println("9. Edit Bill");
                        System.out.println("10. Exit");
                        System.out.print("Enter your choice: ");
                        int adminChoice = sc.nextInt();
						sc.nextLine();

						switch (adminChoice) 
						{
                            case 1: patient.addPatient(); break;
                            case 2: doctor.addDoctor(); break;
                            case 3: patient.viewPatients(); break;
                            case 4: doctor.viewDoctors(); break;
                            case 5:
                                AdminReports reports = new AdminReports(conn);
                                reports.showReportsMenu();
                                break;
							case 6:
								handlePendingDoctors(conn, sc);
								break;
							case 7:
								handlePendingPatients(conn, sc);
								break;
							case 8:
								bill.viewBills(); break;
						    case 9:
								bill.editBill(); break;	
	                        
                            case 10: return;
                            default: System.out.println("Invalid choice.");
                        }
						break;
					case "doctor":
						System.out.println("\n=== Doctor Portal ===");
						System.out.println("1. View Patients");
						System.out.println("2. Add Prescription");
						System.out.println("3. View Prescription");
						System.out.println("4. Add Bill");
                        System.out.println("5. Exit");
                        System.out.print("Enter your choice: ");
                        int doctorChoice = sc.nextInt();
						sc.nextLine();

						switch (doctorChoice) 
						{
                            case 1: patient.viewPatients(); break;
							case 2: doctor.addPrescriptionToPatient(); break;
							case 3: doctor.viewPrescriptionByPatientId(); break;
							case 4: bill.addBill(); break;
                            case 5: return;
                            default: System.out.println("Invalid choice.");
                        }
                        break;
					default: 
						System.out.println("Unknown role. Exiting.");
                        return;
				}
			}
		}
		catch(ClassNotFoundException e)
		{
			System.out.println("JDBC Driver not found. " + e.getMessage());
		}
		catch(SQLException e)
		{
			System.out.println("Database error: " + e.getMessage());
		}
		finally
		{
			sc.close();
		}
	}
}
