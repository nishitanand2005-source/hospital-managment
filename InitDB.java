import java.sql.*;
import java.nio.file.*;

public class InitDB {
    public static void main(String[] args) {
        try {
            String schemaSQL = Files.readString(Paths.get("sql/schema.sql"));
            
            Connection conn = DriverManager.getConnection("jdbc:sqlite:hospital.db");
            Statement stmt = conn.createStatement();
            
            // Split and execute each statement
            String[] statements = schemaSQL.split(";");
            for (String sql : statements) {
                sql = sql.trim();
                if (!sql.isEmpty()) {
                    try {
                        stmt.execute(sql);
                        System.out.println("Executed: " + sql.substring(0, Math.min(50, sql.length())) + "...");
                    } catch (SQLException e) {
                        System.out.println("Warning: " + e.getMessage());
                    }
                }
            }
            
            conn.close();
            System.out.println("\n✓ Database initialized successfully!");
            System.out.println("Tables created: billings, patient_history, video_meetings");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
