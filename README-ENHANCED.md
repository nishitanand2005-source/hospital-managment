# Hospital Management System - Enhanced Version

## 🚀 Quick Start Guide

### Prerequisites
- Java 17 or higher installed
- JavaFX libraries in Maven repository
- SQLite JDBC driver

### Running the Application

#### Option 1: Using Batch File (Recommended)
1. Double-click `HospitalApp.bat`
2. The application will auto-compile and launch

#### Option 2: Using PowerShell
1. Right-click `HospitalApp.ps1`
2. Select "Run with PowerShell"

#### Option 3: Using run-enhanced.bat
1. Double-click `run-enhanced.bat`

### Default Login Credentials
- **Username:** admin
- **Password:** admin123

## ✨ New Features in Login Page

### Enhanced Login Screen
- ✅ **Password Visibility Toggle** - Click the eye icon to show/hide password
- ✅ **Create Account** - Register new users directly from login screen
- ✅ **Close Button** - Exit application from login page
- ✅ **Remember Me** - Option to remember login (UI implemented)
- ✅ **Better UI/UX** - Modern gradient background with smooth animations
- ✅ **Input Validation** - Real-time validation with helpful error messages

### Account Creation Features
- Create accounts for different roles: PATIENT, DOCTOR, NURSE, ADMIN
- Password strength validation (minimum 6 characters)
- Username uniqueness check
- Password confirmation
- Automatic redirect to login after successful registration

## 🎯 Application Features

### 1. **Patient Management**
- Add, view, and manage patient records
- Patient demographics and contact information

### 2. **Billing System**
- Create invoices with automatic tax calculation (18% GST)
- Track payments and balances
- Multiple payment methods support

### 3. **Patient History**
- Comprehensive medical records
- Diagnosis and prescription tracking
- Visit history

### 4. **Appointments**
- Book and manage appointments
- Patient and doctor scheduling
- Appointment status tracking

### 5. **Video Consultations**
- Schedule video meetings
- Jitsi integration for virtual consultations
- Meeting room management

## 📊 User Roles

- **ADMIN**: Full system access
- **DOCTOR**: Patient management, appointments, consultations
- **NURSE**: Patient care, history records
- **PATIENT**: Book appointments, view own records

## 🔧 Troubleshooting

### Compilation Errors
- Check `compile_errors.txt` for details
- Ensure all dependencies are in Maven repository
- Verify Java version: `java -version`

### Application Won't Start
- Verify JavaFX libraries are installed
- Check database file exists: `hospital.db`
- Run from command line to see error messages

### Database Issues
- Run `InitDB.java` to reset database
- Run `CheckAndSeedData.java` to add sample data

## 📁 Project Structure
```
hospital-management/
├── HospitalApp.bat          # Windows launcher (batch)
├── HospitalApp.ps1           # Windows launcher (PowerShell)
├── run-enhanced.bat          # Alternative launcher
├── hospital.db               # SQLite database
├── src/
│   └── main/
│       └── java/
│           └── com/example/hospital/
│               ├── dao/       # Data Access Objects
│               ├── model/     # Data models
│               ├── service/   # Business logic
│               ├── ui/        # User interface
│               └── util/      # Utilities
├── sql/
│   ├── schema.sql            # Database schema
│   └── seed.sql              # Sample data
└── target/
    └── classes/              # Compiled classes
```

## 💡 Tips

1. **First Time Users**: Create an account from the login screen
2. **Testing**: Use the default admin account to access all features
3. **Video Calls**: Requires JavaFX web module for embedded calls (currently opens in browser)
4. **Data Entry**: Use the provided ComboBoxes to select patients/doctors (prevents foreign key errors)

## 🐛 Known Issues

- JavaFX WebView module not included (video calls open URL in message window)
- Some Java warnings about restricted methods (can be ignored)

## 👨‍💻 Developed By
**NISHIT | PAYAL | RIYA**  
📧 Contact: 0241cs222@niet.co.in

## 📝 License
Educational Project - NIET 2025
