# MediTrack — Clinic & Appointment Management System

A complete Java application demonstrating core and advanced OOP, design patterns, collections, generics, file I/O, and more.

## Quick Start

```bash
# 1. Compile
chmod +x compile.sh && ./compile.sh

# 2. Run (interactive menu)
java -cp out com.airtribe.meditrack.Main

# 3. Run tests only
java -cp out com.airtribe.meditrack.Main --runTests

# 4. Run with persisted CSV data
java -cp out com.airtribe.meditrack.Main --loadData
```

## Features

| Feature | Where |
|---|---|
| Encapsulation | `Person`, `Patient`, `Doctor` — private fields + getters/setters |
| Inheritance | `Person → Doctor`, `Person → Patient` |
| Polymorphism (overloading) | `searchByAge(int)`, `searchByAge(int, int)`, `searchByBloodGroup()` |
| Polymorphism (overriding) | `generateBill()` in `Doctor` vs `Patient` |
| Abstraction | Abstract `Person.generateBill()`, `Person.getRole()` |
| Interfaces | `Searchable<T>`, `Payable` with default methods |
| Deep Clone | `Patient.clone()`, `Doctor.clone()`, `Appointment.clone()` |
| Immutable Class | `BillSummary` — final class, final fields, no setters |
| Enums | `Specialization`, `AppointmentStatus` |
| Static blocks | `Constants`, `Person`, `Doctor`, `Patient` |
| Generics | `DataStore<T>`, `Searchable<T>` |
| Singleton | `IdGenerator` (eager + lazy holder) |
| Strategy Pattern | `Bill.BillingStrategy` — Standard, Insurance, Senior Citizen |
| Observer Pattern | `AppointmentObserver` → `ConsoleNotifier` |
| Factory (conceptual) | `AppointmentService.completeAppointment()` creates `Bill` |
| Java 8 Streams | `DataStore.findWhere()`, reports in `Main.reportsMenu()` |
| File I/O | `CSVUtil` — save/load Patient/Doctor/Appointment with try-with-resources |
| Custom Exceptions | `AppointmentNotFoundException`, `InvalidDataException` |
| AtomicInteger | `IdGenerator` — thread-safe ID generation |

## Package Structure

```
src/main/java/com/airtribe/meditrack/
├── Main.java
├── constants/Constants.java
├── entity/Person.java, Doctor.java, Patient.java,
│         Appointment.java, Bill.java, BillSummary.java,
│         Specialization.java, AppointmentStatus.java
├── service/PatientService.java, DoctorService.java, AppointmentService.java
├── util/Validator.java, DateUtil.java, CSVUtil.java,
│        IdGenerator.java, DataStore.java, AIHelper.java
├── exception/AppointmentNotFoundException.java, InvalidDataException.java
├── interfaces/Searchable.java, Payable.java
└── test/TestRunner.java
docs/
├── JVM_Report.md
├── Setup_Instructions.md
└── Design_Decisions.md
```

## Documentation

- [JVM Report](docs/JVM_Report.md) — Class Loader, Runtime Data Areas, Execution Engine, JIT vs Interpreter, WORA
- [Setup Instructions](docs/Setup_Instructions.md) — Install JDK, compile, run
- [Design Decisions](docs/Design_Decisions.md) — Rationale for key architectural choices