import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DbMigrator {
    public static void main(String[] args) {
        String url = "jdbc:mysql://mysql-31c27c69-sonmaliashwini24-d0ce.a.aivencloud.com:14091/defaultdb?sslMode=REQUIRED";
        String user = "avnadmin";
        String pwd = "AVNS_cp3gop6M8MqdeOZLKID";

        System.out.println("Connecting to Aiven Cloud Database...");

        try (Connection c = DriverManager.getConnection(url, user, pwd);
                Statement s = c.createStatement()) {

            System.out.println("Connected! Creating users table...");
            s.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS users (id INT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(50) NOT NULL UNIQUE, password VARCHAR(100) NOT NULL, role VARCHAR(20) NOT NULL DEFAULT 'user')");

            System.out.println("Creating medical_claims table...");
            s.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS medical_claims (id VARCHAR(20) PRIMARY KEY, passenger_name VARCHAR(100) NOT NULL, ticket_details VARCHAR(100), incident_date VARCHAR(20) NOT NULL, hospital_name VARCHAR(100) NOT NULL, doctor_name VARCHAR(100) NOT NULL, claim_amount INT NOT NULL, document_name VARCHAR(255) NOT NULL, status VARCHAR(20) NOT NULL DEFAULT 'UNDER REVIEW')");

            System.out.println("Creating lost_items table...");
            s.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS lost_items (id VARCHAR(20) PRIMARY KEY, passenger_name VARCHAR(100) NOT NULL, contact_number VARCHAR(20) NOT NULL, item_description VARCHAR(255) NOT NULL, lost_date VARCHAR(20) NOT NULL, status VARCHAR(20) NOT NULL DEFAULT 'LOST')");

            System.out.println("Creating one_pune_card_applications table...");
            s.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS one_pune_card_applications (" +
                    "id VARCHAR(20) PRIMARY KEY, " +
                    "full_name VARCHAR(100) NOT NULL, " +
                    "dob VARCHAR(20), " +
                    "gender VARCHAR(10), " +
                    "mobile VARCHAR(15) NOT NULL, " +
                    "email VARCHAR(50), " +
                    "address_line1 VARCHAR(150), " +
                    "address_line2 VARCHAR(150), " +
                    "city VARCHAR(50), " +
                    "pincode VARCHAR(10), " +
                    "kyc_type VARCHAR(20), " +
                    "id_type VARCHAR(50), " +
                    "id_number VARCHAR(50), " +
                    "pan_number VARCHAR(20), " +
                    "card_type VARCHAR(20), " +
                    "student_id_number VARCHAR(50), " +
                    "institution_name VARCHAR(100), " +
                    "guardian_name VARCHAR(100), " +
                    "guardian_mobile VARCHAR(15), " +
                    "guardian_relation VARCHAR(20), " +
                    "initial_load_amount INT, " +
                    "status VARCHAR(20) DEFAULT 'PENDING', " +
                    "ucrn VARCHAR(50), " +
                    "applied_on TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ")");

            System.out.println("Inserting default admin and user...");
            s.executeUpdate(
                    "INSERT IGNORE INTO users (username, password, role) VALUES ('admin', 'admin123', 'admin')");
            s.executeUpdate("INSERT IGNORE INTO users (username, password, role) VALUES ('user', 'pass', 'user')");

            System.out.println("✅ MIGRATION SUCCESSFUL! Your Aiven database is ready to use ONLINE.");
        } catch (Exception e) {
            System.out.println("❌ Error connecting or building the database:");
            e.printStackTrace();
        }
    }
}
