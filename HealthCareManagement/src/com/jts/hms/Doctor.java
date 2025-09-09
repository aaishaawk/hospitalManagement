package com.jts.hms;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Doctor {
	private Connection conn;
	Scanner sc = new Scanner(System.in);

	public Doctor(Connection conn) {
		this.conn = conn;
	}

	public void addDoctor() throws SQLException 
	{
		System.out.print("Enter Doctor Name: ");
		String name = sc.nextLine().trim();

		System.out.print("Enter Department: ");
		String department = sc.nextLine().trim();

		String query = "Insert into doctors(name, department) values (?, ?)";

		try (PreparedStatement ps = conn.prepareStatement(query)) 
		{
			ps.setString(1, name);
			ps.setString(2, department);

			if (ps.executeUpdate() > 0) 
			{
				System.out.println("Doctor details add successfully.");
			} else 
			{
				System.out.println("Failed to add Doctor details.");
			}
		}
	}

	public void viewDoctors() throws SQLException 
	{
		String query = "select * from doctors";

		try (PreparedStatement ps = conn.prepareStatement(query)) 
		{
			try (ResultSet rs = ps.executeQuery()) 
			{
				System.out.println("Doctor details : ");

				while (rs.next()) 
				{
					int id = rs.getInt("id");
					String name = rs.getString("name");
					String department = rs.getString("department");

					System.out.println();
					System.out.println("Doctor id :" + id);
					System.out.println("Doctor Name :" + name);
					System.out.println("Doctor Department :" + department+"\n");
				}
			}
		}
	}
	
	public boolean getDoctorById(int id) throws SQLException 
	{
		String query = "select count(1) from doctors where id = ?";
		
		try (PreparedStatement ps = conn.prepareStatement(query)) 
		{
			ps.setInt(1, id);
			
			try (ResultSet rs = ps.executeQuery()) 
			{
				if (rs.next()) 
				{
					return rs.getInt(1) > 0;
				}
			}
		}
		return false;
	}


public void addPrescriptionToPatient() throws SQLException {
    System.out.print("Enter Patient ID: ");
    int patientId = Integer.parseInt(sc.nextLine().trim());
 
    System.out.print("Enter Prescription Details: ");
    String prescription = sc.nextLine().trim();
 
    String query = "UPDATE patients SET prescription = ? WHERE id = ?";
 
    try (PreparedStatement ps = conn.prepareStatement(query)) {
        ps.setString(1, prescription);
        ps.setInt(2, patientId);
 
        if (ps.executeUpdate() > 0) {
            System.out.println("Prescription added successfully.");
        } else {
            System.out.println("Failed to add prescription. Patient ID may not exist.");
        }
    }
}
public void viewPrescriptionByPatientId() throws SQLException {
    System.out.print("Enter Patient ID: ");
    int patientId = Integer.parseInt(sc.nextLine().trim());
 
    String query = "SELECT name, prescription FROM patients WHERE id = ?";
 
    try (PreparedStatement ps = conn.prepareStatement(query)) {
        ps.setInt(1, patientId);
 
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                String name = rs.getString("name");
                String prescription = rs.getString("prescription");
 
                System.out.println("Patient Name: " + name);
                System.out.println("Prescription: " + (prescription != null ? prescription : "No prescription added."));
            } else {
                System.out.println("Patient not found.");
            }
        }
    }
}
}