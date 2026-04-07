import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DbMigrator {
    public static void main(String[] args) {
        String url = "jdbc:mysql://mysql-31c27c69-sonmaliashwini24-d0ce.a.aivencloud.com:14091/defaultdb?sslMode=REQUIRED";
        String user = "avnadmin";
        String pwd = "AVNS_TDCuRqerKQmBGaXgbQq";

        System.out.println("Connecting to Aiven Cloud Database...");

        try (Connection c = DriverManager.getConnection(url, user, pwd);
             Statement s = c.createStatement()) {

            System.out.println("Connected! Creating users table...");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS users (id INT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(50) NOT NULL UNIQUE, password VARCHAR(100) NOT NULL, role VARCHAR(20) NOT NULL DEFAULT 'user')");
            
            System.out.println("Creating medical_claims table...");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS medical_claims (id VARCHAR(20) PRIMARY KEY, passenger_name VARCHAR(100) NOT NULL, ticket_details VARCHAR(100), incident_date VARCHAR(20) NOT NULL, hospital_name VARCHAR(100) NOT NULL, doctor_name VARCHAR(100) NOT NULL, claim_amount INT NOT NULL, document_name VARCHAR(255) NOT NULL, status VARCHAR(20) NOT NULL DEFAULT 'UNDER REVIEW')");
            
            System.out.println("Inserting default admin and user...");
            s.executeUpdate("INSERT IGNORE INTO users (username, password, role) VALUES ('admin', 'admin123', 'admin')");
            s.executeUpdate("INSERT IGNORE INTO users (username, password, role) VALUES ('user', 'pass', 'user')");
            
            System.out.println("✅ MIGRATION SUCCESSFUL! Your Aiven database is ready to use ONLINE.");
        } catch (Exception e) {
            System.out.println("❌ Error connecting or building the database:");
            e.printStackTrace();
        }
    }
}
