package System;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

public class HospitalManagement {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        while (true) {
            System.out.println("\n====== HOSPITAL MANAGEMENT SYSTEM ======");
            System.out.println("1. Add Patient");
            System.out.println("2. View Patients");
            System.out.println("3. Add Doctor");
            System.out.println("4. View Doctors");
            System.out.println("5. Book Appointment");
            System.out.println("6. View Appointments");
            System.out.println("7. Exit");
            System.out.print("Enter choice: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1: addPatient(); break;
                case 2: viewFile("patients.txt", "PATIENT RECORDS"); break;
                case 3: addDoctor(); break;
                case 4: viewFile("doctors.txt", "DOCTOR RECORDS"); break;
                case 5: bookAppointment(); break;
                case 6: viewFile("appointments.txt", "APPOINTMENT RECORDS"); break;
                case 7: System.exit(0);
                default: System.out.println("Invalid Choice!");
            }
        }
    }

    // ================= AUTO INCREMENT =================

    static int getNextId(String fileName) {
        int lastId = 0;
        try {
            File file = new File(fileName);
            if (!file.exists()) return 1;

            Scanner reader = new Scanner(file);
            while (reader.hasNextLine()) {
                String line = reader.nextLine();
                String[] parts = line.split(",");
                lastId = Integer.parseInt(parts[0]);
            }
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lastId + 1;
    }

    // ================= PATIENT =================

    static void addPatient() {
        try {
            System.out.print("Enter Name: ");
            String name = sc.nextLine().trim();

            System.out.print("Enter Age: ");
            int age = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter Gender: ");
            String gender = sc.nextLine().trim();

            if (name.isEmpty() || gender.isEmpty()) {
                System.out.println(" Fields cannot be empty.");
                return;
            }

            if (age <= 0) {
                System.out.println(" Age must be positive.");
                return;
            }

            int id = getNextId("patients.txt");

            FileWriter fw = new FileWriter("patients.txt", true);
            fw.write(id + "," + name + "," + age + "," + gender + "\n");
            fw.close();

            System.out.println(" Patient added successfully. Generated ID: " + id);

        } catch (Exception e) {
            System.out.println("Error adding patient.");
        }
    }

    // ================= DOCTOR =================

    static void addDoctor() {
        try {
            System.out.print("Enter Name: ");
            String name = sc.nextLine().trim();

            System.out.print("Enter Specialization: ");
            String spec = sc.nextLine().trim();

            if (name.isEmpty() || spec.isEmpty()) {
                System.out.println("Fields cannot be empty.");
                return;
            }

            int id = getNextId("doctors.txt");

            FileWriter fw = new FileWriter("doctors.txt", true);
            fw.write(id + "," + name + "," + spec + "\n");
            fw.close();

            System.out.println("Doctor added successfully. Generated ID: " + id);

        } catch (Exception e) {
            System.out.println("Error adding doctor.");
        }
    }

    // ================= APPOINTMENT =================

    static void bookAppointment() {
        try {
            System.out.print("Enter Patient ID: ");
            String patientId = sc.nextLine();

            System.out.print("Enter Doctor ID: ");
            String doctorId = sc.nextLine();

            if (!recordExists("patients.txt", patientId)) {
                System.out.println(" Patient ID does not exist.");
                return;
            }

            if (!recordExists("doctors.txt", doctorId)) {
                System.out.println(" Doctor ID does not exist.");
                return;
            }

            System.out.print("Enter Date (YYYY-MM-DD): ");
            String inputDate = sc.nextLine();

            LocalDate today = LocalDate.now();
            LocalDate appointmentDate = LocalDate.parse(inputDate);

            if (appointmentDate.isBefore(today)) {
                System.out.println(" Appointment cannot be in the past.");
                return;
            }

            if (appointmentDate.isAfter(today.plusWeeks(3))) {
                System.out.println(" Appointment must be within 3 weeks.");
                return;
            }

            int id = getNextId("appointments.txt");

            FileWriter fw = new FileWriter("appointments.txt", true);
            fw.write(id + "," + patientId + "," + doctorId + "," + inputDate + "\n");
            fw.close();

            System.out.println(" Appointment booked successfully. ID: " + id);

        } catch (DateTimeParseException e) {
            System.out.println(" Invalid date format. Use YYYY-MM-DD.");
        } catch (Exception e) {
            System.out.println("Error booking appointment.");
        }
    }

    // ================= COMMON METHODS =================

    static boolean recordExists(String fileName, String id) {
        try {
            File file = new File(fileName);
            if (!file.exists()) return false;

            Scanner reader = new Scanner(file);
            while (reader.hasNextLine()) {
                String line = reader.nextLine();
                String[] parts = line.split(",");
                if (parts[0].equals(id)) {
                    reader.close();
                    return true;
                }
            }
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    static void viewFile(String fileName, String title) {
        try {
            File file = new File(fileName);
            if (!file.exists()) {
                System.out.println("No records found.");
                return;
            }

            System.out.println("\n==== " + title + " ====");
            Scanner reader = new Scanner(file);

            while (reader.hasNextLine()) {
                String[] parts = reader.nextLine().split(",");
                System.out.println(Arrays.toString(parts));
            }
            reader.close();

        } catch (Exception e) {
            System.out.println("Error reading file.");
        }
    }
}
