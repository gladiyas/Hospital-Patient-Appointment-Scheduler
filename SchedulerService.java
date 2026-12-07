package service;
import exception.SchedulingException;
import model.*;
import storage.FileStorageManager;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
public class SchedulerService {
    private static final int SLOT_MINUTES = 30;
    private final FileStorageManager storage;
    private final Map<String, Doctor> doctors = new LinkedHashMap<>();
    private final Map<String, Patient> patients = new LinkedHashMap<>();
    private final Map<String, Appointment> appointments = new LinkedHashMap<>();
    public SchedulerService(FileStorageManager storage) {
        this.storage = storage;
        storage.loadDoctors().forEach(d -> doctors.put(d.getDoctorId(), d));
        storage.loadPatients().forEach(p -> patients.put(p.getPatientId(), p));
        storage.loadAppointments().forEach(a -> appointments.put(a.getAppointmentId(), a));
    }
    public Doctor addDoctor(String name, String specialization) {
        String id = String.format("DOC-%03d", doctors.size() + 1);
        Doctor doc = new Doctor(id, name, specialization);
        doctors.put(id, doc);
        storage.saveDoctors(doctors.values());
        return doc;
    }
    public Patient registerPatient(String name, int age, String contact) {
        String id = String.format("PAT-%03d", patients.size() + 1);
        Patient pat = new Patient(id, name, age, contact);
        patients.put(id, pat);
        storage.savePatients(patients.values());
        return pat;
    }
    public Map<String, List<Doctor>> getDoctorsBySpecialization() {
        return doctors.values().stream()
            .collect(Collectors.groupingBy(Doctor::getSpecialization, LinkedHashMap::new, Collectors.toList()));
    }
    public List<Appointment> getAllAppointments() {
        return new ArrayList<>(appointments.values());
    }
    public Appointment bookAppointment(String patientId, String doctorId, LocalDateTime slot)
            throws SchedulingException {
        if (!patients.containsKey(patientId)) throw new SchedulingException("Unknown Patient ID: " + patientId);
        if (!doctors.containsKey(doctorId)) throw new SchedulingException("Unknown Doctor ID: " + doctorId);
        validateSlot(doctorId, slot, null);
        String id = String.format("APT-%03d", appointments.size() + 1);
        Appointment app = new Appointment(id, patientId, doctorId, slot, AppointmentStatus.BOOKED);
        appointments.put(id, app);
        storage.saveAppointments(appointments.values());
        return app;
    }
    public Appointment rescheduleAppointment(String appointmentId, LocalDateTime newSlot)
            throws SchedulingException {
        Appointment app = appointments.get(appointmentId);
        if (app == null) throw new SchedulingException("Unknown Appointment ID: " + appointmentId);
        if (app.getStatus() == AppointmentStatus.CANCELLED) {
            throw new SchedulingException("Cancelled appointments cannot be rescheduled.");
        }
        validateSlot(app.getDoctorId(), newSlot, appointmentId);
        app.setDateTime(newSlot);
        app.setStatus(AppointmentStatus.RESCHEDULED);
        storage.saveAppointments(appointments.values());
        return app;
    }
    public void cancelAppointment(String appointmentId) throws SchedulingException {
        Appointment app = appointments.get(appointmentId);
        if (app == null) throw new SchedulingException("Unknown Appointment ID: " + appointmentId);
        if (app.getStatus() == AppointmentStatus.CANCELLED) {
            throw new SchedulingException("Appointment is already cancelled.");
        }
        app.setStatus(AppointmentStatus.CANCELLED);
        storage.saveAppointments(appointments.values());
    }
    private void validateSlot(String doctorId, LocalDateTime start, String ignoreAppId)
            throws SchedulingException {
        if (!start.isAfter(LocalDateTime.now())) {
            throw new SchedulingException("Appointments must be scheduled in the future.");
        }
    LocalDateTime end = start.plusMinutes(SLOT_MINUTES);
        for (Appointment existing : appointments.values()) {
            if (existing.getStatus() == AppointmentStatus.CANCELLED) continue;
            if (existing.getAppointmentId().equals(ignoreAppId)) continue;
            if (!existing.getDoctorId().equals(doctorId)) continue;
            LocalDateTime exStart = existing.getDateTime();
            LocalDateTime exEnd = exStart.plusMinutes(SLOT_MINUTES);
            if (start.isBefore(exEnd) && end.isAfter(exStart)) {
                throw new SchedulingException(String.format(
                    "Conflict: Doctor %s is booked %s - %s (%s).",
                    doctorId, exStart.format(Appointment.FORMATTER),
                    exEnd.format(Appointment.FORMATTER), existing.getAppointmentId()
                ));
            }
        }
    }
}