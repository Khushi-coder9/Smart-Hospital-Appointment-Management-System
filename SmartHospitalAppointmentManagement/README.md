# Smart Hospital Appointment Management

A small Java console app for managing hospital appointments. You can look up doctors and patients, book or cancel appointments, and view a basic hospital report.

## What you need

- JDK 21 or later
- No extra libraries or database

## Run the app

Open PowerShell in the project folder and run:

```powershell
javac -d out src\hospital\*.java
java -cp out hospital.Main
```

The app's menu will appear in the terminal. Choose **11** to exit.

## Included sample data

## Doctor Records

| ID  | Doctor Name | Specialization | Consultation Fee (₹) |
|-----|-------------|----------------|----------------------|
| 101 | Dr. Amit    | Cardiologist   | 800                  |
| 102 | Dr. Priya   | Dermatologist  | 600                  |
| 103 | Dr. Rahul   | Neurologist    | 1000                 |
| 104 | Dr. Neha    | Dentist        | 500                  |
| 105 | Dr. Karan   | Orthopedic     | 700                  |

## Patient Records

| Patient ID | Name | Age |
|------------|------|-----|
| 201        | Rahul| 22  |
| 202        | Priya| 25  |
| 203        | Aman | 30  |
| 204        | Sneha| 21  |

## Features

- View doctors and search by specialization
- Search for a patient by ID
- Book, find, and cancel appointments
- Avoid booking the same doctor at the same date and time
- View today's appointments
- See appointment totals, revenue, and doctor-wise counts
- Generate a report asynchronously

Appointments are kept in memory, so they are cleared when the app closes. Cancelled appointments don't count toward revenue, and their time slots can be booked again.
