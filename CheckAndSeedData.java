import java.sql.*;

public class CheckAndSeedData {
    public static void main(String[] args) {
        String url = "jdbc:sqlite:hospital.db";
        
        try (Connection conn = DriverManager.getConnection(url)) {
            System.out.println("Connected to database.");
            
            // Check existing data
            System.out.println("\n=== EXISTING DATA ===");
            
            System.out.println("\nPatients:");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, name FROM patients")) {
                while (rs.next()) {
                    System.out.println("  ID: " + rs.getInt("id") + " - " + rs.getString("name"));
                }
            }
            
            System.out.println("\nDoctors:");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, name, specialization FROM doctors")) {
                while (rs.next()) {
                    System.out.println("  ID: " + rs.getInt("id") + " - " + rs.getString("name") + 
                                     " (" + rs.getString("specialization") + ")");
                }
            }
            
            // Add sample data if tables are empty
            System.out.println("\n=== ADDING SAMPLE DATA ===");
            
            // Check if we need to add doctors
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM doctors")) {
                if (rs.next() && rs.getInt("count") == 0) {
                    System.out.println("Adding sample doctors...");
                    String sql = "INSERT INTO doctors (name, specialization, email, phone) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                        // Doctor 1
                        pstmt.setString(1, "Dr. Sarah Johnson");
                        pstmt.setString(2, "Cardiology");
                        pstmt.setString(3, "sarah.johnson@hospital.com");
                        pstmt.setString(4, "555-0101");
                        pstmt.executeUpdate();
                        
                        // Doctor 2
                        pstmt.setString(1, "Dr. Michael Chen");
                        pstmt.setString(2, "Neurology");
                        pstmt.setString(3, "michael.chen@hospital.com");
                        pstmt.setString(4, "555-0102");
                        pstmt.executeUpdate();
                        
                        // Doctor 3
                        pstmt.setString(1, "Dr. Emily Davis");
                        pstmt.setString(2, "Pediatrics");
                        pstmt.setString(3, "emily.davis@hospital.com");
                        pstmt.setString(4, "555-0103");
                        pstmt.executeUpdate();
                        
                        System.out.println("✓ Added 3 doctors");
                    }
                }
            }
            
            // Check if we need to add patients
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM patients")) {
                if (rs.next() && rs.getInt("count") == 0) {
                    System.out.println("Adding sample patients...");
                    String sql = "INSERT INTO patients (name, date_of_birth, gender, phone, email, address) VALUES (?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                        // Patient 1
                        pstmt.setString(1, "John Smith");
                        pstmt.setString(2, "1980-05-15");
                        pstmt.setString(3, "Male");
                        pstmt.setString(4, "555-1001");
                        pstmt.setString(5, "john.smith@email.com");
                        pstmt.setString(6, "123 Main St");
                        pstmt.executeUpdate();
                        
                        // Patient 2
                        pstmt.setString(1, "Mary Wilson");
                        pstmt.setString(2, "1992-08-22");
                        pstmt.setString(3, "Female");
                        pstmt.setString(4, "555-1002");
                        pstmt.setString(5, "mary.wilson@email.com");
                        pstmt.setString(6, "456 Oak Ave");
                        pstmt.executeUpdate();
                        
                        // Patient 3
                        pstmt.setString(1, "Robert Brown");
                        pstmt.setString(2, "1975-12-10");
                        pstmt.setString(3, "Male");
                        pstmt.setString(4, "555-1003");
                        pstmt.setString(5, "robert.brown@email.com");
                        pstmt.setString(6, "789 Pine Rd");
                        pstmt.executeUpdate();
                        
                        System.out.println("✓ Added 3 patients");
                    }
                }
            }
            
            System.out.println("\n=== CURRENT DATA ===");
            
            System.out.println("\nPatients:");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, name FROM patients")) {
                while (rs.next()) {
                    System.out.println("  ID: " + rs.getInt("id") + " - " + rs.getString("name"));
                }
            }
            
            System.out.println("\nDoctors:");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, name, specialization FROM doctors")) {
                while (rs.next()) {
                    System.out.println("  ID: " + rs.getInt("id") + " - " + rs.getString("name") + 
                                     " (" + rs.getString("specialization") + ")");
                }
            }
            
            System.out.println("\n✓ Database ready! You can now:");
            System.out.println("  1. Use the application normally");
            System.out.println("  2. Schedule video meetings with existing patients/doctors");
            System.out.println("  3. Create billing records");
            System.out.println("  4. Add patient history");
            
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
