import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.sql.*;
import java.nio.file.Files;
import java.util.Base64;

public class PuneMetroServer {
    // Database Setup
    private static final String DB_URL = "jdbc:mysql://mysql-31c27c69-sonmaliashwini24-d0ce.a.aivencloud.com:14091/defaultdb?sslMode=REQUIRED";
    private static final String DB_USER = "avnadmin";
    private static final String DB_PASS = "AVNS_cp3gop6M8MqdeOZLKID";

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/", new StaticFileHandler());

        server.createContext("/api/login", new LoginHandler());
        server.createContext("/api/fare", new FareHandler());
        server.createContext("/api/claims/submit", new ClaimsSubmitHandler());
        server.createContext("/api/claims/status", new ClaimsStatusHandler());
        server.createContext("/api/claims/all", new ClaimsAllHandler());
        server.createContext("/api/claims/update", new ClaimsUpdateHandler());

        // ---- One Pune Card endpoints ----
        server.createContext("/api/onecard/apply", new OnePuneCardApplyHandler());
        server.createContext("/api/onecard/status", new OnePuneCardStatusHandler());
        server.createContext("/api/onecard/all", new OnePuneCardAllHandler());

        // ---- Lost & Found endpoints ----
        server.createContext("/api/lostfound/submit", new LostFoundSubmitHandler());
        server.createContext("/api/lostfound/status", new LostFoundStatusHandler());
        server.createContext("/api/lostfound/all", new LostFoundAllHandler());
        server.createContext("/api/lostfound/update", new LostFoundUpdateHandler());

        server.setExecutor(null);
        server.start();
        System.out.println("🚀 Pune Metro Web Server started on http://localhost:8080/");
        System.out.println("--> Web App is ready. Please open http://localhost:8080/");
    }

    // =========================================================
    // Static File Handler
    // =========================================================
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            String path = t.getRequestURI().getPath();
            if (path.equals("/") || path.isEmpty())
                path = "/login.html";

            File file = new File("public" + path);
            if (!file.exists() || file.isDirectory()) {
                if (path.startsWith("/images/")) {
                    file = new File("src" + path);
                }
            }
            if (!file.exists() || file.isDirectory()) {
                file = new File("public/login.html");
            }

            byte[] bytes = Files.readAllBytes(file.toPath());
            String contentType = "text/plain";
            if (path.endsWith(".html"))
                contentType = "text/html";
            else if (path.endsWith(".css"))
                contentType = "text/css";
            else if (path.endsWith(".js"))
                contentType = "application/javascript";
            else if (path.endsWith(".png"))
                contentType = "image/png";
            else if (path.endsWith(".jpg") || path.endsWith(".jpeg"))
                contentType = "image/jpeg";

            t.getResponseHeaders().set("Content-Type", contentType);
            t.sendResponseHeaders(200, bytes.length);
            OutputStream os = t.getResponseBody();
            os.write(bytes);
            os.close();
        }
    }

    // =========================================================
    // Login Handler
    // =========================================================
    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            if ("POST".equals(t.getRequestMethod())) {
                String body = new String(t.getRequestBody().readAllBytes());
                String user = extractString(body, "username");
                String pass = extractString(body, "password");

                boolean auth = false;
                String role = "user";
                try (Connection conn = getConnection();
                        PreparedStatement stmt = conn
                                .prepareStatement("SELECT role FROM users WHERE username=? AND password=?")) {
                    stmt.setString(1, user);
                    stmt.setString(2, pass);
                    ResultSet rs = stmt.executeQuery();
                    if (rs.next()) {
                        auth = true;
                        role = rs.getString("role");
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }

                String response = "{\"success\":" + auth + ",\"role\":\"" + role + "\"}";
                t.getResponseHeaders().set("Content-Type", "application/json");
                t.sendResponseHeaders(200, response.length());
                OutputStream os = t.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        }
    }

    // =========================================================
    // Fare Handler
    // =========================================================
    static class FareHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            String response = "{\"fare\": 20}";
            t.getResponseHeaders().set("Content-Type", "application/json");
            t.sendResponseHeaders(200, response.length());
            OutputStream os = t.getResponseBody();
            os.write(response.getBytes());
            os.close();
        }
    }

    // =========================================================
    // Medical Claims – Submit
    // =========================================================
    static class ClaimsSubmitHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            if ("POST".equals(t.getRequestMethod())) {
                String body = new String(t.getRequestBody().readAllBytes());
                String id = "CLM-" + (int) (1000 + Math.random() * 9000);
                String name = extractString(body, "name");
                String ticket = extractString(body, "ticket");
                String date = extractString(body, "date");
                String hospital = extractString(body, "hospital");
                String doctor = extractString(body, "doctor");
                String amountStr = extractNumber(body, "amount");
                String filename = extractString(body, "filename");
                String base64 = extractString(body, "documentBase64");

                int amount = amountStr.isEmpty() ? 0 : Integer.parseInt(amountStr);

                String docLoc = "NOT_SAVED";
                try {
                    File claimsDir = new File("claim_documents");
                    claimsDir.mkdirs();
                    String ext = "";
                    if (filename.contains("."))
                        ext = filename.substring(filename.lastIndexOf('.'));
                    File dest = new File(claimsDir, id + ext);
                    byte[] decoded = Base64.getDecoder().decode(base64);
                    Files.write(dest.toPath(), decoded);
                    docLoc = dest.getName();
                } catch (Exception e) {
                    e.printStackTrace();
                }

                try (Connection conn = getConnection();
                        PreparedStatement stmt = conn.prepareStatement(
                                "INSERT INTO medical_claims (id, passenger_name, ticket_details, incident_date, hospital_name, doctor_name, claim_amount, document_name, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'UNDER REVIEW')")) {
                    stmt.setString(1, id);
                    stmt.setString(2, name);
                    stmt.setString(3, ticket);
                    stmt.setString(4, date);
                    stmt.setString(5, hospital);
                    stmt.setString(6, doctor);
                    stmt.setInt(7, amount);
                    stmt.setString(8, docLoc);
                    stmt.executeUpdate();
                } catch (SQLException e) {
                    e.printStackTrace();
                }

                String response = "{\"success\":true, \"claimId\":\"" + id + "\"}";
                t.getResponseHeaders().set("Content-Type", "application/json");
                t.sendResponseHeaders(200, response.length());
                OutputStream os = t.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        }
    }

    // =========================================================
    // Medical Claims – Status
    // =========================================================
    static class ClaimsStatusHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            if ("POST".equals(t.getRequestMethod())) {
                String body = new String(t.getRequestBody().readAllBytes());
                String claimId = extractString(body, "claimId");

                String response = "{\"found\":false}";
                try (Connection conn = getConnection();
                        PreparedStatement stmt = conn.prepareStatement("SELECT * FROM medical_claims WHERE id=?")) {
                    stmt.setString(1, claimId);
                    ResultSet rs = stmt.executeQuery();
                    if (rs.next()) {
                        response = String.format(
                                "{\"found\":true, \"date\":\"%s\", \"hospital\":\"%s\", \"doctor\":\"%s\", \"amount\":%d, \"status\":\"%s\"}",
                                rs.getString("incident_date"), rs.getString("hospital_name"),
                                rs.getString("doctor_name"), rs.getInt("claim_amount"), rs.getString("status"));
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }

                t.getResponseHeaders().set("Content-Type", "application/json");
                t.sendResponseHeaders(200, response.getBytes("UTF-8").length);
                OutputStream os = t.getResponseBody();
                os.write(response.getBytes("UTF-8"));
                os.close();
            }
        }
    }

    // =========================================================
    // Medical Claims – All (Admin)
    // =========================================================
    static class ClaimsAllHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            StringBuilder jsonArray = new StringBuilder("[");
            try (Connection conn = getConnection();
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery("SELECT * FROM medical_claims")) {
                boolean first = true;
                while (rs.next()) {
                    if (!first)
                        jsonArray.append(",");
                    first = false;
                    jsonArray.append(String.format(
                            "{\"id\":\"%s\",\"passenger_name\":\"%s\",\"ticket_details\":\"%s\",\"incident_date\":\"%s\",\"hospital_name\":\"%s\",\"doctor_name\":\"%s\",\"claim_amount\":%d,\"document_name\":\"%s\",\"status\":\"%s\"}",
                            rs.getString("id"), rs.getString("passenger_name"), rs.getString("ticket_details"),
                            rs.getString("incident_date"), rs.getString("hospital_name"), rs.getString("doctor_name"),
                            rs.getInt("claim_amount"), rs.getString("document_name"), rs.getString("status")));
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            jsonArray.append("]");

            t.getResponseHeaders().set("Content-Type", "application/json");
            byte[] bytes = jsonArray.toString().getBytes("UTF-8");
            t.sendResponseHeaders(200, bytes.length);
            OutputStream os = t.getResponseBody();
            os.write(bytes);
            os.close();
        }
    }

    // =========================================================
    // Medical Claims – Update Status (Admin)
    // =========================================================
    static class ClaimsUpdateHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            if ("POST".equals(t.getRequestMethod())) {
                String body = new String(t.getRequestBody().readAllBytes());
                String id = extractString(body, "id");
                String status = extractString(body, "status");

                boolean ok = false;
                try (Connection conn = getConnection();
                        PreparedStatement stmt = conn
                                .prepareStatement("UPDATE medical_claims SET status=? WHERE id=?")) {
                    stmt.setString(1, status);
                    stmt.setString(2, id);
                    if (stmt.executeUpdate() > 0)
                        ok = true;
                } catch (SQLException e) {
                    e.printStackTrace();
                }

                String response = "{\"success\":" + ok + "}";
                t.getResponseHeaders().set("Content-Type", "application/json");
                t.sendResponseHeaders(200, response.length());
                OutputStream os = t.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        }
    }

    // =========================================================
    // ONE PUNE CARD – Apply (e-Form Submission)
    // =========================================================
    static class OnePuneCardApplyHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            // Allow CORS for local dev
            t.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            if ("OPTIONS".equals(t.getRequestMethod())) {
                t.getResponseHeaders().set("Access-Control-Allow-Methods", "POST, OPTIONS");
                t.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
                t.sendResponseHeaders(204, -1);
                return;
            }
            if ("POST".equals(t.getRequestMethod())) {
                String body = new String(t.getRequestBody().readAllBytes());

                // Generate unique application ID
                String id = "OPC-" + (int) (1000 + Math.random() * 9000);

                // Extract all form fields
                String fullName = sanitize(extractString(body, "full_name"));
                String dob = sanitize(extractString(body, "dob"));
                String gender = sanitize(extractString(body, "gender"));
                String mobile = sanitize(extractString(body, "mobile"));
                String email = sanitize(extractString(body, "email"));
                String addr1 = sanitize(extractString(body, "address_line1"));
                String addr2 = sanitize(extractString(body, "address_line2"));
                String city = sanitize(extractString(body, "city"));
                String pincode = sanitize(extractString(body, "pincode"));
                String kycType = sanitize(extractString(body, "kyc_type"));
                String idType = sanitize(extractString(body, "id_type"));
                String idNumber = sanitize(extractString(body, "id_number"));
                String panNumber = sanitize(extractString(body, "pan_number"));
                String cardType = sanitize(extractString(body, "card_type"));
                String studentIdNum = sanitize(extractString(body, "student_id_number"));
                String institution = sanitize(extractString(body, "institution_name"));
                String guardianName = sanitize(extractString(body, "guardian_name"));
                String guardianMob = sanitize(extractString(body, "guardian_mobile"));
                String guardianRel = sanitize(extractString(body, "guardian_relation"));
                String loadAmtStr = extractNumber(body, "initial_load_amount");
                int loadAmount = loadAmtStr.isEmpty() ? 100 : Integer.parseInt(loadAmtStr);

                // Basic validation
                if (fullName.isEmpty() || mobile.isEmpty() || idType.isEmpty() || idNumber.isEmpty()) {
                    String err = "{\"success\":false, \"message\":\"Missing required fields.\"}";
                    t.getResponseHeaders().set("Content-Type", "application/json");
                    t.sendResponseHeaders(400, err.length());
                    t.getResponseBody().write(err.getBytes());
                    t.getResponseBody().close();
                    return;
                }
                if (loadAmount < 50)
                    loadAmount = 50;

                boolean saved = false;
                try (Connection conn = getConnection();
                        PreparedStatement stmt = conn.prepareStatement(
                                "INSERT INTO one_pune_card_applications " +
                                        "(id, full_name, dob, gender, mobile, email, address_line1, address_line2, city, pincode, "
                                        +
                                        "kyc_type, id_type, id_number, pan_number, card_type, student_id_number, institution_name, "
                                        +
                                        "guardian_name, guardian_mobile, guardian_relation, initial_load_amount, status) "
                                        +
                                        "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,'PENDING')")) {
                    stmt.setString(1, id);
                    stmt.setString(2, fullName);
                    stmt.setString(3, dob);
                    stmt.setString(4, gender);
                    stmt.setString(5, mobile);
                    stmt.setString(6, email);
                    stmt.setString(7, addr1);
                    stmt.setString(8, addr2);
                    stmt.setString(9, city);
                    stmt.setString(10, pincode);
                    stmt.setString(11, kycType.isEmpty() ? "LIMITED" : kycType);
                    stmt.setString(12, idType);
                    stmt.setString(13, idNumber);
                    stmt.setString(14, panNumber);
                    stmt.setString(15, cardType.isEmpty() ? "STANDARD" : cardType);
                    stmt.setString(16, studentIdNum);
                    stmt.setString(17, institution);
                    stmt.setString(18, guardianName);
                    stmt.setString(19, guardianMob);
                    stmt.setString(20, guardianRel);
                    stmt.setInt(21, loadAmount);
                    stmt.executeUpdate();
                    saved = true;
                } catch (SQLException e) {
                    e.printStackTrace();
                }

                String response = saved
                        ? "{\"success\":true, \"applicationId\":\"" + id
                                + "\", \"message\":\"Application submitted! Visit your nearest Pune Metro station with Application ID and OVD documents to collect your card.\"}"
                        : "{\"success\":false, \"message\":\"Database error. Please try again.\"}";
                t.getResponseHeaders().set("Content-Type", "application/json");
                byte[] rb = response.getBytes("UTF-8");
                t.sendResponseHeaders(200, rb.length);
                t.getResponseBody().write(rb);
                t.getResponseBody().close();
            }
        }
    }

    // =========================================================
    // ONE PUNE CARD – Check Application Status
    // =========================================================
    static class OnePuneCardStatusHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            t.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            if ("POST".equals(t.getRequestMethod())) {
                String body = new String(t.getRequestBody().readAllBytes());
                String appId = extractString(body, "applicationId");

                String response = "{\"found\":false}";
                try (Connection conn = getConnection();
                        PreparedStatement stmt = conn.prepareStatement(
                                "SELECT id, full_name, card_type, status, ucrn, applied_on FROM one_pune_card_applications WHERE id=?")) {
                    stmt.setString(1, appId);
                    ResultSet rs = stmt.executeQuery();
                    if (rs.next()) {
                        String ucrn = rs.getString("ucrn") != null ? rs.getString("ucrn") : "";
                        response = String.format(
                                "{\"found\":true,\"id\":\"%s\",\"name\":\"%s\",\"cardType\":\"%s\",\"status\":\"%s\",\"ucrn\":\"%s\",\"appliedOn\":\"%s\"}",
                                rs.getString("id"), rs.getString("full_name"), rs.getString("card_type"),
                                rs.getString("status"), ucrn, rs.getString("applied_on"));
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }

                t.getResponseHeaders().set("Content-Type", "application/json");
                byte[] rb = response.getBytes("UTF-8");
                t.sendResponseHeaders(200, rb.length);
                t.getResponseBody().write(rb);
                t.getResponseBody().close();
            }
        }
    }

    // =========================================================
    // ONE PUNE CARD – All Applications (Admin)
    // =========================================================
    static class OnePuneCardAllHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            t.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            StringBuilder json = new StringBuilder("[");
            try (Connection conn = getConnection();
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(
                            "SELECT id, full_name, mobile, card_type, kyc_type, id_type, initial_load_amount, status, ucrn, applied_on FROM one_pune_card_applications ORDER BY applied_on DESC")) {
                boolean first = true;
                while (rs.next()) {
                    if (!first)
                        json.append(",");
                    first = false;
                    String ucrn = rs.getString("ucrn") != null ? rs.getString("ucrn") : "";
                    json.append(String.format(
                            "{\"id\":\"%s\",\"full_name\":\"%s\",\"mobile\":\"%s\",\"card_type\":\"%s\",\"kyc_type\":\"%s\",\"id_type\":\"%s\",\"initial_load_amount\":%d,\"status\":\"%s\",\"ucrn\":\"%s\",\"applied_on\":\"%s\"}",
                            rs.getString("id"), rs.getString("full_name"), rs.getString("mobile"),
                            rs.getString("card_type"), rs.getString("kyc_type"), rs.getString("id_type"),
                            rs.getInt("initial_load_amount"), rs.getString("status"), ucrn,
                            rs.getString("applied_on")));
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            json.append("]");

            t.getResponseHeaders().set("Content-Type", "application/json");
            byte[] bytes = json.toString().getBytes("UTF-8");
            t.sendResponseHeaders(200, bytes.length);
            t.getResponseBody().write(bytes);
            t.getResponseBody().close();
        }
    }

    // =========================================================
    // Lost & Found - Submit
    // =========================================================
    static class LostFoundSubmitHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            if ("POST".equals(t.getRequestMethod())) {
                String body = new String(t.getRequestBody().readAllBytes());
                String pName = sanitize(extractString(body, "passenger_name"));
                String pContact = sanitize(extractString(body, "contact_number"));
                String pDesc = sanitize(extractString(body, "item_description"));
                String pDate = sanitize(extractString(body, "lost_date"));

                String trackingId = "LF-" + (int) (Math.random() * 90000 + 10000);

                try (Connection conn = getConnection();
                        PreparedStatement stmt = conn.prepareStatement(
                                "INSERT INTO lost_items (id, passenger_name, contact_number, item_description, lost_date, status) VALUES (?, ?, ?, ?, ?, 'LOST')")) {
                    stmt.setString(1, trackingId);
                    stmt.setString(2, pName);
                    stmt.setString(3, pContact);
                    stmt.setString(4, pDesc);
                    stmt.setString(5, pDate);
                    stmt.executeUpdate();
                } catch (SQLException e) {
                    e.printStackTrace();
                }

                String response = "{\"success\":true, \"trackingId\":\"" + trackingId + "\", \"status\":\"LOST\"}";
                t.getResponseHeaders().set("Content-Type", "application/json");
                t.sendResponseHeaders(200, response.length());
                OutputStream os = t.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        }
    }

    // =========================================================
    // Lost & Found - Status
    // =========================================================
    static class LostFoundStatusHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            if ("POST".equals(t.getRequestMethod())) {
                String body = new String(t.getRequestBody().readAllBytes());
                String trackingId = extractString(body, "trackingId");

                String response = "{\"found\":false}";
                try (Connection conn = getConnection();
                        PreparedStatement stmt = conn.prepareStatement("SELECT * FROM lost_items WHERE id=?")) {
                    stmt.setString(1, trackingId);
                    ResultSet rs = stmt.executeQuery();
                    if (rs.next()) {
                        response = String.format(
                                "{\"found\":true, \"name\":\"%s\", \"description\":\"%s\", \"date\":\"%s\", \"status\":\"%s\"}",
                                rs.getString("passenger_name"), rs.getString("item_description"),
                                rs.getString("lost_date"), rs.getString("status"));
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }

                t.getResponseHeaders().set("Content-Type", "application/json");
                byte[] bytes = response.getBytes("UTF-8");
                t.sendResponseHeaders(200, bytes.length);
                t.getResponseBody().write(bytes);
                t.getResponseBody().close();
            }
        }
    }

    // =========================================================
    // Lost & Found - Update (Admin)
    // =========================================================
    static class LostFoundUpdateHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            if ("POST".equals(t.getRequestMethod())) {
                String body = new String(t.getRequestBody().readAllBytes());
                String id = extractString(body, "id");
                String status = extractString(body, "status");

                try (Connection conn = getConnection();
                        PreparedStatement stmt = conn.prepareStatement("UPDATE lost_items SET status=? WHERE id=?")) {
                    stmt.setString(1, status);
                    stmt.setString(2, id);
                    stmt.executeUpdate();
                } catch (SQLException e) {
                    e.printStackTrace();
                }

                String response = "{\"success\":true}";
                t.getResponseHeaders().set("Content-Type", "application/json");
                t.sendResponseHeaders(200, response.length());
                t.getResponseBody().write(response.getBytes());
                t.getResponseBody().close();
            }
        }
    }

    // =========================================================
    // Lost & Found - All (Admin)
    // =========================================================
    static class LostFoundAllHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            StringBuilder json = new StringBuilder("[");
            try (Connection conn = getConnection();
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery("SELECT * FROM lost_items")) {
                boolean first = true;
                while (rs.next()) {
                    if (!first)
                        json.append(",");
                    first = false;
                    json.append(String.format(
                            "{\"id\":\"%s\",\"passenger_name\":\"%s\",\"contact_number\":\"%s\",\"item_description\":\"%s\",\"lost_date\":\"%s\",\"status\":\"%s\"}",
                            rs.getString("id"), rs.getString("passenger_name"), rs.getString("contact_number"),
                            rs.getString("item_description"), rs.getString("lost_date"), rs.getString("status")));
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            json.append("]");

            t.getResponseHeaders().set("Content-Type", "application/json");
            byte[] bytes = json.toString().getBytes("UTF-8");
            t.sendResponseHeaders(200, bytes.length);
            t.getResponseBody().write(bytes);
            t.getResponseBody().close();
        }
    }

    // =========================================================
    // Helpers
    // =========================================================
    private static String sanitize(String s) {
        return s.replace("\"", "").replace("'", "").replace("<", "").replace(">", "").trim();
    }

    private static String extractString(String json, String key) {
        String search = "\"" + key + "\":\"";
        int start = json.indexOf(search);
        if (start == -1)
            return "";
        start += search.length();
        int end = json.indexOf("\"", start);
        if (end == -1)
            return "";
        return json.substring(start, end);
    }

    private static String extractNumber(String json, String key) {
        String search = "\"" + key + "\":";
        int start = json.indexOf(search);
        if (start == -1)
            return "";
        start += search.length();
        int end = start;
        while (end < json.length() && Character.isDigit(json.charAt(end)))
            end++;
        return json.substring(start, end);
    }
}