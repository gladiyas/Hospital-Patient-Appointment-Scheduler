import exception.SchedulingException;
import model.Appointment;
import service.SchedulerService;
import storage.FileStorageManager;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
public class HospitalSchedulerApp {
    public static void main(String[] args) {
        SchedulerService scheduler = new SchedulerService(new FileStorageManager());
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n1. Register Patient | 2. Add Doctor | 3. Directory by Specialty");
            System.out.println("4. Book Slot | 5. Reschedule Slot | 6. Cancel Slot | 7. View Schedule | 0. Exit");
            System.out.print("Choice: ");
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> {
                        System.out.print("Name: "); String name = sc.nextLine();
                        System.out.print("Age: "); int age = Integer.parseInt(sc.nextLine());
                        System.out.print("Contact: "); String contact = sc.nextLine();
                        System.out.println("Registered: " + scheduler.registerPatient(name, age, contact));
                    }
                    case "2" -> {
                        System.out.print("Doctor Name: "); String name = sc.nextLine();
                        System.out.print("Specialization: "); String spec = sc.nextLine();
                        System.out.println("Added: " + scheduler.addDoctor(name, spec));
                    }
                    case "3" -> scheduler.getDoctorsBySpecialization().forEach((spec, list) -> {
                        System.out.println("\n[" + spec + "]");
                        list.forEach(d -> System.out.println("  " + d));
                    });
                    case "4" -> {
                        System.out.print("Patient ID: "); String pId = sc.nextLine().trim().toUpperCase();
                        System.out.print("Doctor ID: "); String dId = sc.nextLine().trim().toUpperCase();
                        System.out.print("DateTime (yyyy-MM-dd HH:mm): ");
                        LocalDateTime dt = LocalDateTime.parse(sc.nextLine().trim(), Appointment.FORMATTER);
                        System.out.println("Confirmed: " + scheduler.bookAppointment(pId, dId, dt));
                    }
                    case "5" -> {
                        System.out.print("Appointment ID: "); String aId = sc.nextLine().trim().toUpperCase();
                        System.out.print("New DateTime (yyyy-MM-dd HH:mm): ");
                        LocalDateTime dt = LocalDateTime.parse(sc.nextLine().trim(), Appointment.FORMATTER);
                        System.out.println("Updated: " + scheduler.rescheduleAppointment(aId, dt));
                    }
                    case "6" -> {
                        System.out.print("Appointment ID: "); String aId = sc.nextLine().trim().toUpperCase();
                        scheduler.cancelAppointment(aId);
                        System.out.println("Cancelled " + aId);
                    }
                    case "7" -> scheduler.getAllAppointments().forEach(System.out::println);
                    case "0" -> { System.out.println("Exiting..."); return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (SchedulingException e) {
                System.out.println("[REJECTED] " + e.getMessage());
            } catch (DateTimeParseException | NumberFormatException e) {
                System.out.println("[INPUT ERROR] Check date (yyyy-MM-dd HH:mm) or numeric format.");
            }
        }
    }
}
