# 🏥 Hospital Management System
**Beginner to Intermediate Java Project**

## 📝 Project Overview
A complete hospital management system built with Java, featuring secure authentication, patient management, and a modern user interface.

### ✨ Features
- 🔐 Secure Login with BCrypt Password Hashing
- 👥 Patient Management (Add, View, List)
- 💊 Doctor Database
- 📅 Appointment Scheduling
- 🎨 Modern JavaFX UI with Gradient Design
- 🌐 Web Interface (Servlet-based)
- 💾 SQLite Database
- 🔄 Real-time Data Updates

## 🛠️ Technologies Used
- **Java 17** - Core programming language
- **JavaFX 21** - Desktop UI framework
- **Jetty 11** - Embedded web server
- **Servlets** - Web page generation
- **SQLite** - Lightweight database
- **BCrypt** - Password hashing
- **Maven** - Build and dependency management

## 🚀 Quick Start

### Prerequisites
- Java 17 or higher
- Maven 3.6+

### Installation & Running

1. **Build the project:**
   ```bash
   mvn clean package
   ```

2. **Run the application:**
   ```bash
   java -Xmx1024m -jar target/hospital-management-full.jar
   ```
   
   Or simply double-click `START.bat` on Windows.

3. **Login:**
   - Username: `admin`
   - Password: `admin123`

## 📊 Database Schema

### Tables

**users**
- `id` - Primary key
- `username` - Unique login username
- `password_hash` - BCrypt hashed password
- `full_name` - User's full name
- `role` - User role (ADMIN, DOCTOR, RECEPTIONIST)
- `created_at` - Timestamp

**patients**
- `id` - Primary key
- `name` - Patient name
- `age` - Patient age
- `gender` - Gender
- `phone` - Contact number
- `email` - Email address
- `address` - Physical address
- `blood_group` - Blood type
- `created_at` - Timestamp

**doctors**
- `id` - Primary key
- `name` - Doctor name
- `specialization` - Medical specialization
- `phone` - Contact number
- `email` - Email address

**appointments**
- `id` - Primary key
- `patient_id` - Foreign key to patients
- `doctor_id` - Foreign key to doctors
- `appointment_date` - Date of appointment
- `appointment_time` - Time slot
- `reason` - Appointment reason
- `status` - Appointment status
- `created_at` - Timestamp

## 📁 Project Structure

```
hospital-management/
├── src/main/java/com/example/hospital/
│   ├── MainLauncher.java         # Main entry point
│   ├── SimpleServlet.java        # Web servlet for patient list
│   └── ui/
│       └── HospitalApp.java      # JavaFX desktop interface
├── sql/
│   ├── schema.sql                # Database schema
│   └── seed.sql                  # Sample data
├── pom.xml                       # Maven configuration
└── START.bat                     # Windows launcher
```

## 🎨 User Interface

### Login Screen
- Modern gradient background (purple theme)
- White card design with shadow effect
- Secure BCrypt authentication
- User-friendly error messages

### Main Dashboard
- Top navigation bar with user info
- Patient list with formatted table view
- Add patient form with validation
- Auto-refresh after adding patients
- Responsive design with scrolling

## 🔒 Security Features
- **BCrypt Password Hashing** - Passwords are never stored in plain text
- **Prepared Statements** - SQL injection prevention
- **Input Validation** - Form validation before database operations

## 🌐 Web Interface
Access the web interface at: `http://localhost:8080/patients`
- Displays patient list in HTML table format
- Direct JDBC integration

## 🎓 Learning Concepts

This project demonstrates:

### Beginner Level
- ✅ JDBC database connectivity
- ✅ Basic SQL queries (SELECT, INSERT)
- ✅ JavaFX layouts (VBox, HBox, GridPane, BorderPane)
- ✅ Event handling
- ✅ Form validation

### Intermediate Level
- ✅ BCrypt password hashing
- ✅ PreparedStatements for SQL security
- ✅ Servlet programming
- ✅ Embedded server (Jetty)
- ✅ Maven build system
- ✅ CSS styling in JavaFX
- ✅ Foreign key relationships

## 👤 User Accounts

### Creator Accounts (ADMIN)
| Username | Password | Name | Email |
|----------|----------|------|-------|
| nishit | nishit9211 | NISHIT | 0241cs222@niet.co.in |
| payal | payal420 | PAYAL | 0241cs020@niet.co.in |
| riya | riya410 | RIYA | 0241cs205@niet.co.in |

### Default Accounts
| Username | Password | Role |
|----------|----------|------|
| admin | admin123 | ADMIN |
| doctor1 | admin123 | DOCTOR |
| receptionist | admin123 | RECEPTIONIST |

## 📦 Sample Data
The application comes with:
- 3 users
- 3 doctors
- 5 sample patients
- 5 appointments

## 🐛 Troubleshooting

### Build Issues
```bash
# Clean and rebuild
mvn clean package -DskipTests
```

### Database Issues
```bash
# Delete database and restart
rm hospital.db
java -jar target/hospital-management-full.jar
```

### Port Already in Use
```bash
# Find and kill process using port 8080
netstat -ano | findstr :8080
taskkill /PID <process_id> /F
```

### JavaFX Display Issues
- Ensure Java 17+ is installed
- Check if JavaFX libraries are properly loaded

## 🔧 Configuration

### Change Server Port
Edit `MainLauncher.java`:
```java
Server server = new Server(8080); // Change 8080 to desired port
```

### Modify Database Path
Edit database connection string:
```java
Connection conn = DriverManager.getConnection("jdbc:sqlite:hospital.db");
```

## 📝 Code Highlights

### BCrypt Authentication (Intermediate)
```java
// Hashing password
BCrypt.Result result = BCrypt.verifyer().verify(
    password.toCharArray(), 
    storedHash
);
```

### JavaFX Styling (Intermediate)
```java
loginBox.setStyle(
    "-fx-background-color: white; " +
    "-fx-background-radius: 10; " +
    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 5);"
);
```

### JDBC with PreparedStatement (Beginner)
```java
PreparedStatement stmt = conn.prepareStatement(
    "INSERT INTO patients (name, age, phone, email) VALUES (?, ?, ?, ?)"
);
stmt.setString(1, name);
stmt.setInt(2, age);
```

## 🎯 Future Enhancements
- [ ] Appointment booking from UI
- [ ] Patient search functionality
- [ ] Doctor schedule management
- [ ] Medical records
- [ ] Report generation (PDF)
- [ ] Email notifications
- [ ] Role-based access control

## 📚 Dependencies
- `org.eclipse.jetty:jetty-server:11.0.15`
- `org.openjfx:javafx-controls:21`
- `org.xerial:sqlite-jdbc:3.43.0.0`
- `at.favre.lib:bcrypt:0.10.2`

## 💡 Tips for Beginners
1. Start by understanding the database schema
2. Study the login authentication flow
3. Learn how JavaFX layouts work together
4. Experiment with CSS styling
5. Try adding new fields to the patient form

## 🤝 Contributing
This is an educational project. Feel free to fork and enhance!

## 📄 License
Educational Project - Free to use and modify

## 👨‍💻 Creators

**Developed by:**
- **NISHIT** - 0241cs222@niet.co.in
- **PAYAL** - 0241cs020@niet.co.in  
- **RIYA** - 0241cs205@niet.co.in

**Institution:** NIET (Noida Institute of Engineering & Technology)  
**Course:** B.Tech Computer Science & Engineering

---

**Note:** This is a beginner-to-intermediate level project designed for learning Java, JavaFX, JDBC, and web development basics.
