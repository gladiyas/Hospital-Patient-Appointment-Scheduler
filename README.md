# Hospital-Patient-Appointment-Scheduler
# Hospital Patient & Appointment Scheduler

A modular Java 17+ console application for managing patient profiles, specialized doctor directories, and conflict-free medical appointment scheduling backed by `java.time` and NIO.2 CSV persistence.

---

## Project Architecture (4 Files)

| File | Layer | Responsibility |
| :--- | :--- | :--- |
| **`Appointment.java`** | Data Model | Stores booking details (`appointmentId`, `patientId`, `doctorId`, `dateTime`, `status`), formats slot timestamps (`yyyy-MM-dd HH:mm`) via `java.time.LocalDateTime`, and handles CSV serialization. |
| **`FileStorageManager.java`** | Persistence (NIO.2) | Uses `java.nio.file.Files` and `Paths` to initialize `data/*.csv` files on startup and reliably read/write doctors, patients, and appointments across restarts. |
| **`SchedulerService.java`** | Core Logic | Manages `LinkedHashMap` collections, groups doctors by specialization (`Map<String, List<Doctor>>`), rejects past dates, and prevents 30-minute double-booking conflicts. |
| **`HospitalSchedulerApp.java`** | Presentation (CLI) | Runs the interactive console menu for patient/doctor registration, slot booking, rescheduling, cancellation, and input validation. |

---

## Repository Structure

```text
HospitalAppointmentScheduler/
├── data/
│   ├── doctors.csv
│   ├── patients.csv
│   └── appointments.csv
├── src/
│   ├── Appointment.java
│   ├── FileStorageManager.java
│   ├── SchedulerService.java
│   └── HospitalSchedulerApp.java
└── README.md
