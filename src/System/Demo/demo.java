package System.Demo;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class demo {

    static final String url = "jdbc:mysql://localhost:3306/hospital";
    static final String username = "root";
    static final String password = "root";

    static final String ADMIN_USER = "admin";
    static final String ADMIN_PASS = "1234";

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        if (!adminLogin(sc)) {
            System.out.println("Too many failed attempts. System exiting.");
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(url, username, password);
            System.out.println("Database Connected Successfully!");

            while (true) {

                System.out.println("\n===== HOSPITAL MANAGEMENT SYSTEM =====");
                System.out.println("1. Add Patient");
                System.out.println("2. View Patients");
                System.out.println("3. Add Doctor");
                System.out.println("4. View Doctors");
                System.out.println("5. Book Appointment");
                System.out.println("6. View Appointments");
                System.out.println("7. Cancel Appointment");
                System.out.println("8. Exit");
                System.out.print("Enter choice: ");

                int choice = sc.nextInt();
                sc.nextLine();

                switch (choice) {
                    case 1 -> addPatient(con, sc);
                    case 2 -> viewPatients(con);
                    case 3 -> addDoctor(con, sc);
                    case 4 -> viewDoctors(con);
                    case 5 -> bookAppointment(con, sc);
                    case 6 -> viewAppointments(con);
                    case 7 -> cancelAppointment(con, sc);
                    case 8 -> {
                        System.out.println("System Closed.");
                        con.close();
                        return;
                    }
                    default -> System.out.println("Invalid choice!");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---------------- ADMIN LOGIN ----------------

    static boolean adminLogin(Scanner sc) {

        for (int i = 1; i <= 3; i++) {

            System.out.println("\n===== ADMIN LOGIN =====");
            System.out.print("Username: ");
            String user = sc.nextLine();

            System.out.print("Password: ");
            String pass = sc.nextLine();

            if (user.equals(ADMIN_USER) && pass.equals(ADMIN_PASS)) {
                System.out.println("Login Successful!");
                return true;
            } else {
                System.out.println("Invalid Credentials! Attempt " + i + "/3");
            }
        }
        return false;
    }

    // ---------------- PATIENT ----------------

    static void addPatient(Connection con, Scanner sc) throws SQLException {

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Age: ");
        int age = sc.nextInt();
        sc.nextLine();

        if (age <= 0) {
            System.out.println("Age cannot be negative or zero!");
            return;
        }

        System.out.print("Enter Gender: ");
        String gender = sc.nextLine();

        String sql = "INSERT INTO patients(name, age, gender) VALUES (?, ?, ?)";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, name);
        ps.setInt(2, age);
        ps.setString(3, gender);
        ps.executeUpdate();

        System.out.println("Patient Registered Successfully!");
    }

    static void viewPatients(Connection con) throws SQLException {

        Statement stmt = con.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM patients");

        System.out.println("\nID | Name | Age | Gender");
        while (rs.next()) {
            System.out.println(rs.getInt("id") + " | "
                    + rs.getString("name") + " | "
                    + rs.getInt("age") + " | "
                    + rs.getString("gender"));
        }
    }

    // ---------------- DOCTOR ----------------

    static void addDoctor(Connection con, Scanner sc) throws SQLException {

        System.out.print("Enter Doctor Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Specialization: ");
        String spec = sc.nextLine();

        String sql = "INSERT INTO doctors(name, specialization) VALUES (?, ?)";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, name);
        ps.setString(2, spec);
        ps.executeUpdate();

        System.out.println("Doctor Added Successfully!");
    }

    static void viewDoctors(Connection con) throws SQLException {

        Statement stmt = con.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM doctors");

        System.out.println("\nID | Name | Specialization");
        while (rs.next()) {
            System.out.println(rs.getInt("id") + " | "
                    + rs.getString("name") + " | "
                    + rs.getString("specialization"));
        }
    }

    // ---------------- APPOINTMENT ----------------

    static void bookAppointment(Connection con, Scanner sc) throws SQLException {

        System.out.print("Enter Patient ID: ");
        int patientId = sc.nextInt();

        if (!recordExists(con, "patients", patientId)) {
            System.out.println("Patient ID not found!");
            return;
        }

        System.out.print("Enter Doctor ID: ");
        int doctorId = sc.nextInt();
        sc.nextLine();

        if (!recordExists(con, "doctors", doctorId)) {
            System.out.println("Doctor ID not found!");
            return;
        }

        System.out.print("Enter Appointment Date (YYYY-MM-DD): ");
        String dateInput = sc.nextLine();

        try {
            LocalDate appointmentDate = LocalDate.parse(dateInput);
            LocalDate today = LocalDate.now();

            if (appointmentDate.isBefore(today)) {
                System.out.println("Appointment cannot be in the past!");
                return;
            }

            if (appointmentDate.isAfter(today.plusDays(21))) {
                System.out.println("Appointment only allowed within 21 days!");
                return;
            }

            if (doctorBusy(con, doctorId, appointmentDate)) {
                System.out.println("Doctor already has appointment on this date!");
                return;
            }

            String sql = "INSERT INTO appointments(patient_id, doctor_id, appointment_date) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, patientId);
            ps.setInt(2, doctorId);
            ps.setDate(3, Date.valueOf(appointmentDate));
            ps.executeUpdate();

            System.out.println("Appointment Booked Successfully!");

        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format!");
        }
    }

    static void viewAppointments(Connection con) throws SQLException {

        String sql = "SELECT a.id, p.name, d.name, a.appointment_date " +
                "FROM appointments a " +
                "JOIN patients p ON a.patient_id = p.id " +
                "JOIN doctors d ON a.doctor_id = d.id";

        Statement stmt = con.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        System.out.println("\nID | Patient | Doctor | Date");
        while (rs.next()) {
            System.out.println(rs.getInt(1) + " | "
                    + rs.getString(2) + " | "
                    + rs.getString(3) + " | "
                    + rs.getDate(4));
        }
    }

    static void cancelAppointment(Connection con, Scanner sc) throws SQLException {

        System.out.print("Enter Appointment ID to cancel: ");
        int id = sc.nextInt();

        String sql = "DELETE FROM appointments WHERE id = ?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, id);

        int rows = ps.executeUpdate();

        if (rows > 0)
            System.out.println("Appointment Cancelled Successfully!");
        else
            System.out.println("Appointment ID not found!");
    }

    //  HELPER METHODS 

    static boolean recordExists(Connection con, String table, int id) throws SQLException {

        String sql = "SELECT id FROM " + table + " WHERE id = ?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();

        return rs.next();
    }

    static boolean doctorBusy(Connection con, int doctorId, LocalDate date) throws SQLException {

        String sql = "SELECT * FROM appointments WHERE doctor_id = ? AND appointment_date = ?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, doctorId);
        ps.setDate(2, Date.valueOf(date));

        ResultSet rs = ps.executeQuery();
        return rs.next();
    }
}
