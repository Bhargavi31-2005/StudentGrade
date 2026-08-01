import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * ApiServer.java
 * A lightweight web server (using Java's built-in com.sun.net.httpserver)
 * that:
 *  1. Serves the static frontend (HTML/CSS/JS) from the webapp/ folder.
 *  2. Exposes a REST-style JSON API backed by JDBC + MySQL for CRUD
 *     operations on students.
 *
 * Endpoints:
 *   GET    /api/students        -> list all students
 *   GET    /api/students/{id}   -> get one student
 *   POST   /api/students        -> create a student   (JSON body)
 *   PUT    /api/students/{id}   -> update a student    (JSON body)
 *   DELETE /api/students/{id}   -> delete a student
 */
public class ApiServer {

    private static final StudentDAO dao = new StudentDAO();
    private static final Pattern ID_PATH = Pattern.compile("^/api/students/(\\d+)$");

    public static void main(String[] args) throws IOException {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/api/students", new StudentsHandler());
        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null); // default executor
        server.start();

        System.out.println("=================================================");
        System.out.println(" Student Management System running!");
        System.out.println(" Open: http://localhost:" + port);
        System.out.println("=================================================");
    }

    /** Handles all /api/students and /api/students/{id} requests */
    static class StudentsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            Matcher m = ID_PATH.matcher(path);

            try {
                if (path.equals("/api/students") && method.equals("GET")) {
                    List<Student> students = dao.getAllStudents();
                    StringBuilder json = new StringBuilder("[");
                    for (int i = 0; i < students.size(); i++) {
                        json.append(students.get(i).toJson());
                        if (i < students.size() - 1) json.append(",");
                    }
                    json.append("]");
                    sendJson(exchange, 200, json.toString());

                } else if (path.equals("/api/students") && method.equals("POST")) {
                    Map<String, String> body = parseJson(readBody(exchange));
                    Student s = fromMap(body);
                    Student created = dao.addStudent(s);
                    sendJson(exchange, 201, created.toJson());

                } else if (m.matches() && method.equals("GET")) {
                    int id = Integer.parseInt(m.group(1));
                    Student s = dao.getStudentById(id);
                    if (s == null) {
                        sendJson(exchange, 404, "{\"error\":\"Student not found\"}");
                    } else {
                        sendJson(exchange, 200, s.toJson());
                    }

                } else if (m.matches() && method.equals("PUT")) {
                    int id = Integer.parseInt(m.group(1));
                    Map<String, String> body = parseJson(readBody(exchange));
                    Student s = fromMap(body);
                    boolean updated = dao.updateStudent(id, s);
                    if (updated) {
                        sendJson(exchange, 200, dao.getStudentById(id).toJson());
                    } else {
                        sendJson(exchange, 404, "{\"error\":\"Student not found\"}");
                    }

                } else if (m.matches() && method.equals("DELETE")) {
                    int id = Integer.parseInt(m.group(1));
                    boolean deleted = dao.deleteStudent(id);
                    if (deleted) {
                        sendJson(exchange, 200, "{\"message\":\"Deleted successfully\"}");
                    } else {
                        sendJson(exchange, 404, "{\"error\":\"Student not found\"}");
                    }

                } else {
                    sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                }
            } catch (SQLException e) {
                sendJson(exchange, 500, "{\"error\":\"Database error: " + escapeJson(e.getMessage()) + "\"}");
            } catch (Exception e) {
                sendJson(exchange, 400, "{\"error\":\"Bad request: " + escapeJson(e.getMessage()) + "\"}");
            }
        }
    }

    /** Serves static files (index.html, style.css, script.js) from the webapp/ folder */
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";

            File file = new File("webapp" + path);
            if (!file.exists() || file.isDirectory()) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }

            String contentType = "text/plain";
            if (path.endsWith(".html")) contentType = "text/html";
            else if (path.endsWith(".css")) contentType = "text/css";
            else if (path.endsWith(".js")) contentType = "application/javascript";

            exchange.getResponseHeaders().set("Content-Type", contentType);
            byte[] bytes = Files.readAllBytes(file.toPath());
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    // ---------- Helper methods ----------

    private static void sendJson(HttpExchange exchange, int statusCode, String json) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        return new String(is.readAllBytes(), StandardCharsets.UTF_8);
    }

    /** Very small manual JSON object parser: {"key":"value", ...} -> Map */
    private static Map<String, String> parseJson(String json) {
        Map<String, String> map = new HashMap<>();
        json = json.trim();
        if (json.startsWith("{")) json = json.substring(1);
        if (json.endsWith("}")) json = json.substring(0, json.length() - 1);

        Pattern pairPattern = Pattern.compile("\"(.*?)\"\\s*:\\s*\"(.*?)\"");
        Matcher matcher = pairPattern.matcher(json);
        while (matcher.find()) {
            map.put(matcher.group(1), matcher.group(2));
        }
        return map;
    }

    private static Student fromMap(Map<String, String> body) {
        Student s = new Student();
        s.setName(body.getOrDefault("name", ""));
        s.setEmail(body.getOrDefault("email", ""));
        s.setPhone(body.getOrDefault("phone", ""));
        s.setCourse(body.getOrDefault("course", ""));
        return s;
    }

    private static String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
