# Hospital Management System - Quick Start Guide for Enhanced Features

## 🚀 Quick Start

### Step 1: Build the Project
```powershell
mvn clean compile
```

### Step 2: Run the Enhanced Application
```powershell
mvn exec:java -Dexec.mainClass="com.example.hospital.ui.HospitalAppEnhanced"
```

Or simply double-click: `run-enhanced.bat`

### Step 3: Login
- Username: `admin`
- Password: `admin123`

## ✨ What's New?

### 1. Billing Management (💰)
- Create invoices with automatic invoice numbers
- 18% GST auto-calculation
- Track payments and balances
- Multiple payment methods support

**How to Use:**
1. Click "💰 Billing" in sidebar
2. Enter patient ID, description, and amount
3. Select payment method
4. Click "Create Invoice"
5. Invoice number is generated automatically (e.g., INV202512110001)

### 2. Patient History Reports (📊)
- Comprehensive medical record keeping
- Diagnoses, prescriptions, and treatment history
- Search by patient ID
- Lab results and vital signs tracking

**How to Use:**
1. Click "📊 Patient History" in sidebar
2. To view specific patient: Enter Patient ID and click "Search"
3. To add record: Fill form with Patient ID, diagnosis, prescription, notes
4. Click "Add Record"

### 3. Appointment Booking for Patients (📅)
- New PATIENT user role
- Self-service appointment booking
- Date and time selection
- Track appointment status

**How to Use:**
1. Login as a patient user
2. Click "📝 Book Appointment" in sidebar
3. Enter Doctor ID, select date and time
4. Add reason for visit
5. Click "Book Appointment"

### 4. Video Consultations (🎥)
- Jitsi Meet integration
- Schedule video meetings
- Join meetings directly from app
- Full video call features

**How to Schedule:**
1. Click "🎥 Video Calls" in sidebar
2. Enter Patient ID and Doctor ID
3. Select date, time, and duration
4. Add purpose
5. Click "Schedule Meeting"
6. Meeting URL is created automatically

**How to Join:**
1. Enter the Meeting ID
2. Click "Join Video Call"
3. Video call window opens with Jitsi interface
4. Use browser-like controls for mute, camera, screen share, etc.

## 📋 Menu Navigation

### Sidebar Menu:
- **👥 Patients** - View and add patients
- **📅 Appointments** - Manage appointments
- **💰 Billing** - Create and manage invoices
- **📊 Patient History** - Medical records
- **🎥 Video Calls** - Schedule and join video consultations
- **📝 Book Appointment** - (Patients only) Self-service booking

## 💡 Pro Tips

### For Billing:
- Leave payment method empty for pending invoices
- Tax is automatically calculated at 18%
- Invoice numbers are sequential by date

### For Patient History:
- Use the search feature to quickly find patient records
- Add detailed notes for better patient care tracking
- Link records to appointments when possible

### For Video Calls:
- Schedule meetings in advance
- Duration defaults to 30 minutes
- Meeting rooms are uniquely generated
- Jitsi provides: screen sharing, chat, recording, background blur

### For Appointments:
- Use 24-hour time format (e.g., 14:30 for 2:30 PM)
- Book appointments at least 1 day in advance
- Check doctor availability before booking

## 🎨 UI Features

### Professional Design:
- Gradient backgrounds
- Hover effects on buttons
- Color-coded status indicators
- Clean, modern forms
- Responsive layouts

### Data Display:
- Monospaced fonts for data tables
- Column-aligned information
- Easy-to-read formatting
- Auto-refresh capabilities

## 🔧 Troubleshooting

### Video Calls Not Working?
- Ensure internet connection is active
- Allow browser permissions for camera/microphone
- Jitsi uses meet.jit.si (public server)

### Database Issues?
- Database file: `hospital.db` (auto-created)
- Delete `hospital.db` to reset database
- Schema is auto-initialized on startup

### Build Errors?
- Run: `mvn clean install`
- Ensure Java 17+ is installed
- Check Maven is properly configured

## 📊 Sample Data

### Create Test Patients:
1. Go to Patients section
2. Add patient: "John Doe", Age 35, Phone: 1234567890
3. Add patient: "Jane Smith", Age 28, Phone: 0987654321

### Create Test Doctors:
```sql
INSERT INTO doctors (name, specialization, phone, email) 
VALUES ('Dr. Sarah Wilson', 'Cardiology', '5551234567', 'sarah@hospital.com');

INSERT INTO doctors (name, specialization, phone, email) 
VALUES ('Dr. Michael Brown', 'General Medicine', '5559876543', 'michael@hospital.com');
```

### Create Test Appointments:
1. Patient ID: 1 (from patients list)
2. Doctor ID: 1 (from doctors table)
3. Date: Tomorrow
4. Time: 10:00
5. Reason: "Regular checkup"

## 🎯 Recommended Workflow

1. **Patient Registration** (👥 Patients)
   - Add new patient with details

2. **Appointment Booking** (📅 Appointments)
   - Schedule appointment with doctor

3. **Video Consultation** (🎥 Video Calls)
   - Schedule or join video meeting

4. **Medical Record** (📊 Patient History)
   - Add diagnosis, prescription, notes after consultation

5. **Billing** (💰 Billing)
   - Generate invoice for services
   - Process payment

## 📱 Keyboard Shortcuts

- **Enter** on password field → Login
- **Tab** → Navigate form fields
- **Esc** in video window → (Browser control)

## 🔐 Security Features

- BCrypt password hashing
- Role-based access control
- Secure database connections
- Input validation
- SQL injection prevention

## 📞 Need Help?

Contact the development team:
- **Email**: 0241cs222@niet.co.in
- **Developers**: NISHIT | PAYAL | RIYA

## 🎓 Learning Resources

This system demonstrates:
- JavaFX UI development
- DAO design pattern
- Service layer architecture
- Database integration
- Web API integration (Jitsi)
- Business logic implementation

---

**Enjoy using the enhanced Hospital Management System! 🏥**
