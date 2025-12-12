# Hospital Management System - Enhanced Features

## 🎉 New Features Added

### 1. 💰 Billing Management
- **Invoice Generation**: Automatic invoice number generation with format `INV{DATE}{SEQUENCE}`
- **Tax Calculation**: Automatic 18% GST calculation on billing amounts
- **Payment Processing**: Support for multiple payment methods (Cash, Credit Card, Debit Card, Insurance, UPI, Net Banking)
- **Payment Status Tracking**: Track billing status (Pending, Partially Paid, Paid, Overdue, Cancelled)
- **Balance Management**: Automatic calculation of balance due based on payments received
- **Detailed Billing Items**: Store itemized billing information in JSON format

### 2. 📊 Patient History & Reports
- **Medical History Records**: Comprehensive patient medical history tracking
- **Visit Documentation**: Record chief complaints, diagnoses, treatments, and prescriptions
- **Lab Results**: Store and view laboratory test results
- **Vital Signs**: Track patient vital signs (blood pressure, temperature, heart rate, etc.)
- **Follow-up Management**: Schedule and track follow-up visits
- **Search by Patient**: Quick search to view complete medical history of any patient
- **Treatment History**: View all past treatments and medications prescribed

### 3. 📅 Appointment Booking for Non-Admin Users
- **Patient Role**: New PATIENT user role added to the system
- **Self-Service Booking**: Patients can book their own appointments
- **Doctor Selection**: Choose preferred doctor for consultation
- **Date & Time Selection**: Select preferred appointment date and time
- **Reason Specification**: Provide reason for visit during booking
- **Appointment Status**: Track appointment status (Scheduled, Confirmed, In Progress, Completed, Cancelled, No Show)
- **View Appointments**: Patients can view their appointment history

### 4. 🎥 Video Call & Meeting Features (Jitsi Integration)
- **Video Consultations**: Schedule and conduct video consultations with patients
- **Jitsi Meet Integration**: Seamless integration with Jitsi Meet for video calls
- **Automatic Room Creation**: Unique room names generated for each meeting
- **Meeting Scheduling**: Schedule video meetings with date, time, and duration
- **Direct Join**: Join scheduled meetings directly from the application
- **Meeting Management**: Track meeting status (Scheduled, Active, Completed, Cancelled)
- **Participant Info**: Display patient and doctor names in video calls
- **Full-Featured Video**: Access to all Jitsi features (screen sharing, chat, recording, etc.)
- **Browser Controls**: Mute/unmute, camera control, and other standard video call features

### 5. 🎨 Enhanced User Interface
- **Modern GUI**: Professional, modern JavaFX interface with gradient backgrounds
- **Sidebar Navigation**: Easy-to-use sidebar menu for feature navigation
- **Role-Based Views**: Different views and permissions based on user roles
- **Responsive Design**: Clean, responsive layout that adapts to content
- **Color-Coded Status**: Visual indicators for different statuses
- **Tabular Data Display**: Well-formatted tables for easy data viewing
- **Form Validation**: Input validation and error messages
- **Success Notifications**: Clear feedback for successful operations

## 📋 Database Schema Updates

### New Tables Added:

1. **billings** - Store billing and invoice information
   - Invoice number, amounts, tax, payment status
   - Links to patients and appointments

2. **patient_history** - Store comprehensive medical history
   - Visit records, diagnoses, treatments, prescriptions
   - Lab results, vital signs, follow-up instructions

3. **video_meetings** - Manage video consultation scheduling
   - Jitsi room information, meeting URLs
   - Scheduled time, duration, status
   - Links to patients and doctors

### Enhanced Tables:

- **users** - Added PATIENT role for non-admin users
- All new tables have proper foreign key relationships

## 🚀 How to Use New Features

### Running the Enhanced Application

```powershell
# Compile the project
mvn clean compile

# Run the enhanced version
mvn exec:java -Dexec.mainClass="com.example.hospital.ui.HospitalAppEnhanced"

# Or run the packaged version
mvn package
java -jar target/hospital-management-full.jar
```

### Using Billing Management

1. Navigate to **💰 Billing** from the sidebar
2. View all billing records in the list
3. Create new invoice:
   - Enter Patient ID
   - Add description
   - Enter amount (tax will be calculated automatically)
   - Select payment method
   - Click "Create Invoice"
4. Invoice number is generated automatically

### Recording Patient History

1. Navigate to **📊 Patient History** from the sidebar
2. Search for a specific patient by ID or view all records
3. Add new medical record:
   - Enter Patient ID
   - Add diagnosis
   - Write prescription
   - Add notes
   - Click "Add Record"

### Booking Appointments (for Patients)

1. Log in with a PATIENT role account
2. Navigate to **📝 Book Appointment**
3. Fill in the form:
   - Select Doctor ID
   - Choose preferred date
   - Enter preferred time (HH:MM format)
   - Specify reason for visit
4. Click "Book Appointment"

### Scheduling & Joining Video Calls

1. Navigate to **🎥 Video Calls** from the sidebar
2. Schedule a new meeting:
   - Enter Patient ID and Doctor ID
   - Select date and time
   - Set duration (default 30 minutes)
   - Add purpose/reason
   - Click "Schedule Meeting"
3. Join existing meeting:
   - Enter Meeting ID
   - Click "Join Video Call"
   - Video call window will open with Jitsi interface

## 🔒 User Roles & Permissions

### ADMIN
- Full access to all features
- Patient management
- Billing management
- Patient history
- Appointment management
- Video call scheduling

### DOCTOR
- View and manage appointments
- Access patient history
- Create medical records
- Conduct video consultations

### NURSE/RECEPTIONIST
- Patient registration
- Appointment scheduling
- Basic patient information access

### PATIENT (New)
- Book own appointments
- View appointment history
- Join video consultations

## 💻 Technical Implementation

### Models Created:
- `Billing.java` - Billing entity with tax calculation
- `PatientHistoryRecord.java` - Medical history entity
- `VideoMeeting.java` - Video consultation entity

### DAO Layer:
- `BillingDAO` & `BillingDAOImpl`
- `PatientHistoryDAO` & `PatientHistoryDAOImpl`
- `VideoMeetingDAO` & `VideoMeetingDAOImpl`
- `AppointmentDAO` & `AppointmentDAOImpl`

### Service Layer:
- `BillingService` - Business logic for billing
- `VideoMeetingService` - Video meeting management

### UI Components:
- `HospitalAppEnhanced.java` - Main application with all features
- `VideoCallWindow.java` - Jitsi video call integration window

### Dependencies Added:
- JavaFX WebView for video call integration
- Jitsi Meet External API

## 📱 UI Features

### Main Screen:
- Professional gradient background
- Top navigation bar with user info
- Left sidebar with menu options
- Main content area with scrollable views
- Role-based menu items

### Forms:
- Clean, modern form inputs
- Input validation
- Clear error messages
- Success notifications
- Auto-refresh on data changes

### Data Display:
- Monospaced font for tables
- Column-aligned data
- Header rows
- Status indicators
- Easy-to-read formatting

## 🎯 Key Benefits

1. **Complete Patient Management**: From registration to medical history to billing
2. **Modern Telemedicine**: Video consultation capabilities for remote healthcare
3. **Financial Tracking**: Comprehensive billing and payment management
4. **Patient Empowerment**: Self-service appointment booking for patients
5. **Data Organization**: Structured medical records with easy retrieval
6. **Professional Interface**: Modern, user-friendly GUI
7. **Role-Based Access**: Appropriate features for different user types
8. **Scalability**: Modular architecture for easy feature additions

## 🔧 Configuration

### Jitsi Server:
- Default: `meet.jit.si` (public Jitsi server)
- Can be configured to use private Jitsi server
- Modify in `VideoMeetingService` constructor

### Tax Rate:
- Default: 18% GST
- Can be modified in `BillingService.createBilling()`

### Database:
- SQLite database: `hospital.db`
- Auto-created on first run
- Schema auto-initialized

## 📞 Support

For issues or questions:
- Email: 0241cs222@niet.co.in
- Developed by: NISHIT | PAYAL | RIYA

## 🎓 Educational Value

This enhanced system demonstrates:
- **Object-Oriented Programming**: Proper use of encapsulation, inheritance
- **Design Patterns**: DAO pattern, Service layer pattern
- **Database Design**: Normalized schema, foreign keys, relationships
- **Modern UI Development**: JavaFX with CSS styling
- **Web Integration**: JavaFX WebView with external APIs
- **Business Logic**: Tax calculation, payment processing
- **Security**: Password hashing, role-based access
- **Real-World Application**: Complete healthcare management solution

---

**Version**: 2.0 Enhanced
**Last Updated**: December 2025
