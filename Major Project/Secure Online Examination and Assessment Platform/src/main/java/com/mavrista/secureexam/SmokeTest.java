package com.mavrista.secureexam;

import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.util.*;

/** Automated end-to-end smoke test verifying CRUD, domain actions, auth (Major), and HTTP API. */
public class SmokeTest {
    public static void main(String[] args) throws Exception {
        Path tempDir = Files.createTempDirectory("mavrista_test_secureexam_");
        App app = new App(0, tempDir, Path.of("src/main/resources/static").toAbsolutePath());
        app.start();
        int port = app.getPort();
        HttpClient client = HttpClient.newHttpClient();
        String base = "http://127.0.0.1:" + port;
        try {
            // 1. Health check
            HttpResponse<String> health = client.send(
                HttpRequest.newBuilder(URI.create(base + "/api/health")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
            assertTrue(health.statusCode() == 200 && health.body().contains("\"ok\""), "Health failed: " + health.body());

            // 2. Summary check
            HttpResponse<String> sum = client.send(
                HttpRequest.newBuilder(URI.create(base + "/api/summary")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
            assertTrue(sum.statusCode() == 200 && sum.body().contains("totalRecords"), "Summary failed");

            // 3. Seed list check
            HttpResponse<String> list = client.send(
                HttpRequest.newBuilder(URI.create(base + "/api/records")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
            assertTrue(list.statusCode() == 200 && list.body().startsWith("["), "List failed");

            // 4. Auth for Major projects
            String token = "";
            if (true) {
                HttpResponse<String> unauth = client.send(
                    HttpRequest.newBuilder(URI.create(base + "/api/records"))
                        .POST(HttpRequest.BodyPublishers.ofString("{\"attemptId\":\"TEST\"}")).build(),
                    HttpResponse.BodyHandlers.ofString());
                assertTrue(unauth.statusCode() == 401, "Expected 401 without token on Major project");

                HttpResponse<String> login = client.send(
                    HttpRequest.newBuilder(URI.create(base + "/api/login"))
                        .POST(HttpRequest.BodyPublishers.ofString("{\"username\":\"admin\",\"password\":\"admin123\"}")).build(),
                    HttpResponse.BodyHandlers.ofString());
                assertTrue(login.statusCode() == 200 && login.body().contains("token"), "Login failed: " + login.body());
                token = JsonUtil.parseFlatObject(login.body()).get("token");
            }

            // 5. Create record
            HttpRequest.Builder createReq = HttpRequest.newBuilder(URI.create(base + "/api/records"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"attemptId\":\"SMOKE-999\",\"status\":\"Active\"}"));
            if (!token.isEmpty()) createReq.header("X-Auth-Token", token);
            HttpResponse<String> created = client.send(createReq.build(), HttpResponse.BodyHandlers.ofString());
            assertTrue(created.statusCode() == 201, "Create failed: " + created.statusCode() + " " + created.body());
            String newId = JsonUtil.parseFlatObject(created.body()).get("id");
            assertTrue(newId != null && !newId.isEmpty(), "Missing created id");

            // 6. Execute domain action on seeded record #1
            HttpRequest.Builder actReq = HttpRequest.newBuilder(URI.create(base + "/api/action"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"id\":\"1\",\"action\":\"log_violation\"}"));
            if (!token.isEmpty()) actReq.header("X-Auth-Token", token);
            HttpResponse<String> act = client.send(actReq.build(), HttpResponse.BodyHandlers.ofString());
            assertTrue(act.statusCode() == 200 && act.body().contains("message"), "Action failed: " + act.body());

            // 7. Delete created record
            HttpRequest.Builder delReq = HttpRequest.newBuilder(URI.create(base + "/api/records/" + newId)).DELETE();
            if (!token.isEmpty()) delReq.header("X-Auth-Token", token);
            HttpResponse<String> del = client.send(delReq.build(), HttpResponse.BodyHandlers.ofString());
            assertTrue(del.statusCode() == 200, "Delete failed");

            // 8. Export CSV
            HttpResponse<String> csv = client.send(
                HttpRequest.newBuilder(URI.create(base + "/api/export")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
            assertTrue(csv.statusCode() == 200 && csv.body().contains("id,"), "CSV export failed");

            System.out.println("PASS: Secure Online Examination and Assessment Platform (port 6017, tier Major)");
        } finally {
            app.stop();
        }
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
    }
}
