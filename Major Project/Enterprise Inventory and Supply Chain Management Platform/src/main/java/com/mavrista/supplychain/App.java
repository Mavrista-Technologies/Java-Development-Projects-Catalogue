package com.mavrista.supplychain;

import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Embedded JDK HTTP server powering Enterprise Inventory and Supply Chain Management Platform (Port 6018). */
public class App {
    private final HttpServer server;
    private final DataStore store;
    private final DomainService service;
    private final Path staticDir;

    public App(int port, Path dataDir, Path staticDir) throws IOException {
        this.store = new DataStore(dataDir);
        this.service = new DomainService(store);
        this.staticDir = staticDir;
        this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        this.server.createContext("/api/health", this::handleHealth);
        this.server.createContext("/api/login", this::handleLogin);
        this.server.createContext("/api/summary", this::handleSummary);
        this.server.createContext("/api/records", this::handleRecords);
        this.server.createContext("/api/action", this::handleAction);
        this.server.createContext("/api/audit", this::handleAudit);
        this.server.createContext("/api/export", this::handleExport);
        this.server.createContext("/", this::handleStatic);
    }

    public void start() { server.start(); }
    public void stop() { server.stop(0); }
    public int getPort() { return server.getAddress().getPort(); }
    public DataStore getStore() { return store; }
    public DomainService getService() { return service; }

    private void handleHealth(HttpExchange ex) throws IOException {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("status", "ok");
        m.put("project", "Enterprise Inventory and Supply Chain Management Platform");
        m.put("tier", "Major");
        m.put("javaVersion", System.getProperty("java.version"));
        sendJson(ex, 200, JsonUtil.toJsonObject(m));
    }

    private void handleLogin(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) { sendJson(ex, 405, "{\"error\":\"Method not allowed\"}"); return; }
        Map<String, String> body = JsonUtil.parseFlatObject(readBody(ex));
        String token = service.authenticate(body.get("username"), body.get("password"));
        if (token == null) {
            sendJson(ex, 401, "{\"error\":\"Invalid credentials. Demo: admin / admin123\"}");
            return;
        }
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("token", token);
        res.put("username", body.get("username"));
        sendJson(ex, 200, JsonUtil.toJsonObject(res));
    }

    private String checkActor(HttpExchange ex) {
        String token = ex.getRequestHeaders().getFirst("X-Auth-Token");
        String user = store.validateSession(token);
        if (user != null) return user;
        return false ? "demo-user" : null;
    }

    private void handleSummary(HttpExchange ex) throws IOException {
        sendJson(ex, 200, JsonUtil.toJsonObject(service.summary()));
    }

    private void handleRecords(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod().toUpperCase(Locale.ROOT);
        String path = ex.getRequestURI().getPath();
        String id = path.length() > "/api/records/".length() ? path.substring("/api/records/".length()).trim() : "";

        if ("GET".equals(method)) {
            if (!id.isEmpty()) {
                Map<String, String> rec = store.get(id);
                if (rec == null) sendJson(ex, 404, "{\"error\":\"Not found\"}");
                else sendJson(ex, 200, JsonUtil.toJsonObject(rec));
            } else {
                String query = ex.getRequestURI().getQuery();
                String q = "";
                if (query != null) {
                    for (String p : query.split("&")) {
                        if (p.startsWith("q=")) q = java.net.URLDecoder.decode(p.substring(2), StandardCharsets.UTF_8).toLowerCase(Locale.ROOT);
                    }
                }
                List<Map<String, String>> list = store.listAll();
                if (!q.isEmpty()) {
                    final String fq = q;
                    list.removeIf(r -> r.values().stream().noneMatch(v -> v.toLowerCase(Locale.ROOT).contains(fq)));
                }
                sendJson(ex, 200, JsonUtil.toJsonValue(list));
            }
            return;
        }

        String actor = checkActor(ex);
        if (actor == null) {
            sendJson(ex, 401, "{\"error\":\"Authentication required. Sign in first.\"}");
            return;
        }

        if ("POST".equals(method)) {
            Map<String, String> body = JsonUtil.parseFlatObject(readBody(ex));
            Map<String, String> created = store.create(body, actor);
            sendJson(ex, 201, JsonUtil.toJsonObject(created));
        } else if ("PUT".equals(method) && !id.isEmpty()) {
            Map<String, String> body = JsonUtil.parseFlatObject(readBody(ex));
            Map<String, String> updated = store.update(id, body, actor);
            if (updated == null) sendJson(ex, 404, "{\"error\":\"Not found\"}");
            else sendJson(ex, 200, JsonUtil.toJsonObject(updated));
        } else if ("DELETE".equals(method) && !id.isEmpty()) {
            boolean ok = store.delete(id, actor);
            if (!ok) sendJson(ex, 404, "{\"error\":\"Not found\"}");
            else sendJson(ex, 200, "{\"deleted\":true}");
        } else {
            sendJson(ex, 405, "{\"error\":\"Unsupported operation\"}");
        }
    }

    private void handleAction(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) { sendJson(ex, 405, "{\"error\":\"Method not allowed\"}"); return; }
        String actor = checkActor(ex);
        if (actor == null) { sendJson(ex, 401, "{\"error\":\"Authentication required. Sign in first.\"}"); return; }
        Map<String, String> body = JsonUtil.parseFlatObject(readBody(ex));
        try {
            Map<String, Object> res = service.executeAction(body.get("id"), body.get("action"), actor);
            sendJson(ex, 200, JsonUtil.toJsonObject(res));
        } catch (NoSuchElementException e) {
            sendJson(ex, 404, JsonUtil.toJsonObject(Map.of("error", e.getMessage())));
        } catch (IllegalArgumentException e) {
            sendJson(ex, 400, JsonUtil.toJsonObject(Map.of("error", e.getMessage())));
        }
    }

    private void handleAudit(HttpExchange ex) throws IOException {
        sendJson(ex, 200, JsonUtil.toJsonValue(store.getAuditLog()));
    }

    private void handleExport(HttpExchange ex) throws IOException {
        byte[] bytes = store.toCsv().getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/csv; charset=utf-8");
        ex.getResponseHeaders().set("Content-Disposition", "attachment; filename=\"supplychain_export.csv\"");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    private void handleStatic(HttpExchange ex) throws IOException {
        String reqPath = ex.getRequestURI().getPath();
        if ("/".equals(reqPath)) reqPath = "/index.html";
        Path target = staticDir.resolve(reqPath.substring(1)).normalize();
        if (!target.startsWith(staticDir) || !Files.exists(target) || Files.isDirectory(target)) {
            target = staticDir.resolve("index.html");
        }
        String name = target.getFileName().toString().toLowerCase(Locale.ROOT);
        String ct = name.endsWith(".css") ? "text/css; charset=utf-8"
                  : name.endsWith(".js") ? "application/javascript; charset=utf-8"
                  : name.endsWith(".html") ? "text/html; charset=utf-8"
                  : "application/octet-stream";
        byte[] bytes = Files.readAllBytes(target);
        ex.getResponseHeaders().set("Content-Type", ct);
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    private static String readBody(HttpExchange ex) throws IOException {
        try (InputStream is = ex.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static void sendJson(HttpExchange ex, int code, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 6018;
        Path base = Path.of("").toAbsolutePath();
        App app = new App(port, base.resolve("data"), base.resolve("src/main/resources/static"));
        app.start();
        System.out.println("Mavrista Java App running: Enterprise Inventory and Supply Chain Management Platform -> http://127.0.0.1:" + port);
    }
}
