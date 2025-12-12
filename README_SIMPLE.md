# Hospital Management System
## Beginner Java Project

### What is this?
A simple hospital management system made with Java. It has:
- Login page
- Patient list
- Add new patients
- Web page to view patients

### Technologies Used
- Java 17
- JavaFX (for the windows interface)
- SQLite (database)
- Jetty (web server)
- Servlets (for web pages)

### How to Run

1. Make sure you have Java installed
2. Open terminal in project folder
3. Run this command:
   ```
   mvn clean package
   ```
4. Then double-click `START.bat` or run:
   ```
   java -Xmx1024m -jar target/hospital-management-full.jar
   ```

### Login Details
- Username: `admin`
- Password: `admin123`

### What You Can Do

1. **Login**: Use the username and password above
2. **View Patients**: Click "Show Patients" button
3. **Add Patient**: Fill in name, age, phone and click "Add Patient"
4. **Web View**: Go to http://localhost:8080/patients in your browser

### Database Structure

**users table**
- id (auto)
- username
- password
- name

**patients table**
- id (auto)
- name
- age
- gender
- phone
- address

**appointments table**
- id (auto)
- patient_id
- doctor_name
- appointment_date
- reason

### Files Explained

```
src/main/java/com/example/hospital/
├── MainLauncher.java       - Starts everything
├── SimpleServlet.java      - Web page for patients
└── ui/
    └── HospitalApp.java    - Login and main window

sql/
├── schema.sql              - Database structure
└── seed.sql                - Sample data
```

### How It Works

1. **MainLauncher.java** runs first
   - Creates database if needed
   - Starts web server on port 8080
   - Opens the JavaFX window

2. **HospitalApp.java** shows the interface
   - Login screen first
   - Then main screen with patient management
   - Uses direct SQL queries to database

3. **SimpleServlet.java** creates web page
   - Shows patient list in HTML table
   - Access at http://localhost:8080/patients

### Learning Points

- **JDBC**: Direct database connections with SQL queries
- **JavaFX**: Creating simple desktop windows
- **Servlets**: Making basic web pages with Java
- **Maven**: Building and packaging Java projects

### Problems?

**Can't build**: Make sure Maven is installed
**Can't run**: Make sure Java 17 or newer
**Port error**: Close other programs using port 8080
**Database error**: Delete hospital.db file and run again

### Made By
Beginner Java Student
