package model;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
public class Appointment {
    public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final String appointmentId;
    private final String patientId;
    private final String doctorId;
    private LocalDateTime dateTime;
    private AppointmentStatus status;
    public Appointment(String appointmentId, String patientId, String doctorId,
                       LocalDateTime dateTime, AppointmentStatus status) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.dateTime = dateTime;
        this.status = status;
    }
    public String getAppointmentId() { return appointmentId; }
    public String getPatientId() { return patientId; }
    public String getDoctorId() { return doctorId; }
    public LocalDateTime getDateTime() { return dateTime; }
    public AppointmentStatus getStatus() { return status; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }
    public void setStatus(AppointmentStatus status) { this.status = status; }
    public String toCsv() {
        return String.join(",",
            appointmentId, patientId, doctorId,
            dateTime.format(FORMATTER), status.name()
        );
    }
    public static Appointment fromCsv(String line) {
        String[] p = line.split(",");
        return new Appointment(
            p[0].trim(), p[1].trim(), p[2].trim(),
            LocalDateTime.parse(p[3].trim(), FORMATTER),
            AppointmentStatus.valueOf(p[4].trim())
        );
    }
    @Override
    public String toString() {
        return String.format("[%s] Patient: %s | Doctor: %s | Slot: %s | Status: %s",
            appointmentId, patientId, doctorId, dateTime.format(FORMATTER), status);
    }
}