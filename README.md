# Hospital Management System - Clinic Pro v1.0
## Overview
A Java Swing desktop application for managing patient records, appointments,
prescriptions, and medicine inventory for a local clinic.
## System Requirements
- Java JDK 11 or higher (Java 17+ recommended)
- Minimum 512 MB RAM
- Screen resolution: 1024x768 or higher
- Operating System: Windows 10/11, Linux, macOS
## Quick Start
### Option 1: Run Pre-Built JAR
```
java -jar dist/HospitalMS.jar
```
### Option 2: Build from Source
**Linux/macOS:**
```bash
chmod +x build.sh
./build.sh
java -jar dist/HospitalMS.jar
```
**Windows:**
```
build.bat
java -jar dist\HospitalMS.jar
```
## Project Structure
```
HospitalMS/
├── src/
│
└── hospital/
│
├── HospitalApp.java
# Main entry point
│
├── model/
# Data models
│
│
├── Patient.java
│
│
├── Visit.java
│
│
├── Appointment.java
│
│
├── Medicine.java
│
│
├── Prescription.java
│
│
└── Doctor.java
│
├── service/
# Business logic
│
│
├── PatientService.java
│
│
├── AppointmentService.java
│
│
├── MedicineService.java
│
│
├── PrescriptionService.java
│
│
├── DoctorService.java
│
│
└── ReportService.java
│
└── gui/
# User interface
│
├── MainFrame.java
│
└── panels/
│
├── PatientPanel.java
│
├── AppointmentPanel.java
│
├── PrescriptionPanel.java│
├── MedicinePanel.java
│
└── ReportPanel.java
├── manifest.txt
├── build.sh
├── build.bat
```
## Features
1. **Patient Management** - Register, search, edit, delete patients; view visit
history
2. **Appointment System** - Book, cancel, reschedule appointments; conflict
detection
3. **Prescription Module** - Create prescriptions, drug interaction warnings,
receipts
4. **Medicine Inventory** - Track stock, low-stock alerts, restock management
5. **Reports** - Daily summary, statistics, CSV export
## Keyboard Shortcuts
| Action | Shortcut |
|--------|----------|
| Patients Tab | Ctrl+1 |
| Appointments Tab | Ctrl+2 |
| Prescriptions Tab | Ctrl+3 |
| Medicine Tab | Ctrl+4 |
| Reports Tab | Ctrl+5 |
| Export Data | Ctrl+E |
| Exit | Ctrl+Q |
## Technologies
- Java 11+
- Java Swing (Nimbus Look & Feel)
- Java Collections (HashMap, ArrayList)
- Java Time API (LocalDate, LocalDateTime)

- created by Mary Waithera
