# 🏥 Hospital Management System - START HERE
## Beginner-Friendly Quick Start Guide

---

## ⚠️ IMPORTANT: This is NOT Spring Boot!

**This project uses:**
- ✅ Plain Java 17
- ✅ Jetty (embedded web server)
- ✅ JavaFX (desktop UI)
- ✅ SQLite (database)

**DO NOT run:** ❌ `mvn spring-boot:run` (This will fail!)

---

## 🚀 How to Run (3 Easy Steps)

### Step 1: Make Sure Java 17 is Installed

```cmd
java -version
```

Should show: `openjdk version "17..."`

If not, download from: https://adoptium.net/

---

### Step 2: Build the Project (First Time Only)

```cmd
mvn clean package
```

This creates: `target\hospital-management-full.jar`

**Note:** First build takes 2-5 minutes (downloads dependencies)

---

### Step 3: Run the Application

**Option A - Double-click:**
```
run-all.bat
```

**Option B - Command line:**
```cmd
java -jar target\hospital-management-full.jar
```

---

## 🔐 Login Credentials

The app will open a login window. Use these credentials:

| Username | Password | Role |
|----------|----------|------|
| admin | password123 | Admin |
| dr.smith | password123 | Doctor |
| reception | password123 | Receptionist |

⚠️ **These are stored in the database with BCrypt hashing!**

---

## 🌐 What Happens When You Run

1. **Console** shows:
   ```
   Hospital Management System
   Database initialized...
   Server running at http://localhost:8080
   ```

2. **JavaFX Window** opens automatically with login screen

3. **After Login** you see:
   - Dashboard
   - Patients tab
   - Preventive Care (SDG-3) tab

---

## 🧪 Test the Backend API

While the app is running, open your browser:

### Get all patients:
```
http://localhost:8080/api/patients
```

### Get specific patient:
```
http://localhost:8080/api/patients/1
```

You'll see JSON responses with patient data!

---

## 📁 Project Files

```
hospital-management/
├── pom.xml              ← Maven configuration (NOT Spring Boot!)
├── run-all.bat          ← Easy run script
├── sql/
│   ├── schema.sql       ← Database structure
│   └── seed.sql         ← Sample data
├── src/main/java/...    ← Java source code
└── target/
    └── hospital-management-full.jar  ← Runnable application
```

---

## ❌ Common Mistakes

| Wrong Command | Why It Fails | Correct Command |
|--------------|--------------|-----------------|
| `mvn spring-boot:run` | ❌ Not Spring Boot | `java -jar target\hospital-management-full.jar` |
| `npm start` | ❌ Not Node.js | `run-all.bat` |
| Running without building | ❌ JAR not created | `mvn clean package` first |

---

## 🐛 Troubleshooting

### Problem: "No plugin found for prefix 'spring-boot'"

**Solution:** This isn't Spring Boot! Use:
```cmd
java -jar target\hospital-management-full.jar
```

---

### Problem: "Port 8080 already in use"

**Solution:** Something else is using port 8080. Stop it:
```powershell
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

---

### Problem: JAR file not found

**Solution:** Build first:
```cmd
mvn clean package
```

Then run:
```cmd
java -jar target\hospital-management-full.jar
```

---

### Problem: JavaFX window doesn't open

**Solution:** Make sure you have OpenJDK 17 (includes JavaFX):
```cmd
java -version
```

Download from: https://adoptium.net/

---

## 🎯 For Beginners

### What is this project?

This is a **complete hospital management system** that runs on your computer without internet.

### What can it do?

- ✅ Manage patients (add, edit, view, search)
- ✅ Schedule appointments
- ✅ Track medical records
- ✅ Send preventive care reminders (SDG-3)
- ✅ User authentication with secure passwords
- ✅ REST API for integration

### How is it built?

- **Backend:** Java servlets on Jetty server
- **Frontend:** JavaFX desktop application
- **Database:** SQLite (a simple file-based database)
- **API:** RESTful endpoints with JSON

---

## 📚 Next Steps

### After Successfully Running:

1. ✅ **Explore the UI**
   - Login as admin
   - Click through all tabs
   - See sample data

2. ✅ **Test the API**
   - Open browser
   - Visit: http://localhost:8080/api/patients
   - See JSON response

3. ✅ **View the Database**
   - Download: DB Browser for SQLite
   - Open: `hospital.db`
   - Explore tables and data

4. ✅ **Read Full Documentation**
   - Open: `README.md`
   - 563 lines of detailed docs!

---

## 🔧 Development Commands

### Build (compile and package):
```cmd
mvn clean package
```

### Run tests:
```cmd
mvn test
```

### Clean build files:
```cmd
mvn clean
```

### Run without building (if JAR exists):
```cmd
java -jar target\hospital-management-full.jar
```

---

## 🆘 Need Help?

1. **Check logs:** Look at `hospital.log` file
2. **Check console:** Read error messages
3. **Read docs:** Open `README.md` for detailed guide
4. **Database issues:** Delete `hospital.db` and restart (recreates from scratch)

---

## ✅ Success Checklist

Before asking for help, verify:

- [ ] Java 17 installed (`java -version`)
- [ ] Maven installed (`mvn -version`)
- [ ] Built successfully (`mvn clean package`)
- [ ] In correct folder (where `pom.xml` is)
- [ ] Port 8080 is free
- [ ] Using correct command (not `spring-boot:run`)

---

## 🎓 Learning Resources

- **Java Basics:** https://docs.oracle.com/javase/tutorial/
- **Maven Guide:** https://maven.apache.org/guides/getting-started/
- **JavaFX Tutorial:** https://openjfx.io/openjfx-docs/
- **REST APIs:** https://restfulapi.net/

---

## 🎉 You're Ready!

Just run:
```cmd
run-all.bat
```

Login with: **admin / password123**

Enjoy your Hospital Management System! 🏥💙

---

**Default Credentials (for testing):**
- Username: `admin`, Password: `password123`
- Username: `dr.smith`, Password: `password123`
- Username: `reception`, Password: `password123`

⚠️ **Change these after first login!**
