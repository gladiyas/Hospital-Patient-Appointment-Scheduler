package storage;

import model.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class FileStorageManager {
    private final Path dataDir = Paths.get("data");
    private final Path doctorsFile = dataDir.resolve("doctors.csv");
    private final Path patientsFile = dataDir.resolve("patients.csv");
    private final Path appointmentsFile = dataDir.resolve("appointments.csv");

    public FileStorageManager() {
        try {
            Files.createDirectories(dataDir);
            initFile(doctorsFile, "doctorId,name,specialization");
            initFile(patientsFile, "patientId,name,age,contact");
            initFile(appointmentsFile, "appointmentId,patientId,doctorId,dateTime,status");
        } catch (IOException e) {
            throw new RuntimeException("Storage initialization failed: " + e.getMessage(), e);
        }
    }

    private void initFile(Path file, String header) throws IOException {
        if (Files.notExists(file)) {
            Files.writeString(file, header + System.lineSeparator(), StandardOpenOption.CREATE);
        }
    }

    public List<Doctor> loadDoctors() {
        return readCsv(doctorsFile).stream().map(Doctor::fromCsv).collect(Collectors.toList());
    }

    public List<Patient> loadPatients() {
        return readCsv(patientsFile).stream().map(Patient::fromCsv).collect(Collectors.toList());
    }

    public List<Appointment> loadAppointments() {
        return readCsv(appointmentsFile).stream().map(Appointment::fromCsv).collect(Collectors.toList());
    }

    public void saveDoctors(Collection<Doctor> doctors) {
        List<String> lines = new ArrayList<>(List.of("doctorId,name,specialization"));
        doctors.forEach(d -> lines.add(d.toCsv()));
        writeCsv(doctorsFile, lines);
    }

    public void savePatients(Collection<Patient> patients) {
        List<String> lines = new ArrayList<>(List.of("patientId,name,age,contact"));
        patients.forEach(p -> lines.add(p.toCsv()));
        writeCsv(patientsFile, lines);
    }

    public void saveAppointments(Collection<Appointment> appointments) {
        List<String> lines = new ArrayList<>(List.of("appointmentId,patientId,doctorId,dateTime,status"));
        appointments.forEach(a -> lines.add(a.toCsv()));
        writeCsv(appointmentsFile, lines);
    }

    private List<String> readCsv(Path path) {
        try {
            return Files.readAllLines(path).stream()
                .skip(1)
                .filter(line -> !line.isBlank())
                .collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException("Failed reading " + path, e);
        }
    }

    private void writeCsv(Path path, List<String> lines) {
        try {
            Files.write(path, lines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Failed writing " + path, e);
        }
    }
}