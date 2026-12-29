package com.mavrista.smartlibrary;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** Thread-safe file-backed repository with deterministic seed data and audit trail. */
public class DataStore {
    public static final List<String> COLUMNS = List.of("id", "isbn", "title", "author", "genre", "copies", "borrows", "daysOverdue", "status");
    private final Path dataFile;
    private final Path auditFile;
    private final Map<String, Map<String, String>> records = new LinkedHashMap<>();
    private final List<Map<String, String>> auditLog = new ArrayList<>();
    private final Map<String, String> sessions = new ConcurrentHashMap<>();
    private final AtomicInteger seq = new AtomicInteger(100);

    public DataStore(Path dataDir) {
        this.dataFile = dataDir.resolve("records.tsv");
        this.auditFile = dataDir.resolve("audit.tsv");
        try {
            Files.createDirectories(dataDir);
            if (Files.exists(dataFile) && Files.size(dataFile) > 0) {
                load();
            } else {
                seed();
                save();
            }
            if (Files.exists(auditFile)) {
                loadAudit();
            } else if (true) {
                logAudit("system", "INIT", "Seeded initial Intelligent Library Management System dataset");
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to initialize DataStore", e);
        }
    }

    private void addSeed(Map<String, String> m) {
        String id = m.get("id");
        records.put(id, m);
        try { seq.set(Math.max(seq.get(), Integer.parseInt(id) + 1)); } catch (Exception ignored) {}
    }

    private void seed() {
        addSeed(new LinkedHashMap<>(Map.ofEntries(Map.entry("id", "1"), Map.entry("isbn", "978-0134685991"), Map.entry("title", "Effective Java 3rd Ed"), Map.entry("author", "Joshua Bloch"), Map.entry("genre", "Java"), Map.entry("copies", "5"), Map.entry("borrows", "142"), Map.entry("daysOverdue", "0"), Map.entry("status", "Available"))));
        addSeed(new LinkedHashMap<>(Map.ofEntries(Map.entry("id", "2"), Map.entry("isbn", "978-1492040347"), Map.entry("title", "Designing Data-Intensive Apps"), Map.entry("author", "Martin Kleppmann"), Map.entry("genre", "Systems"), Map.entry("copies", "1"), Map.entry("borrows", "215"), Map.entry("daysOverdue", "4"), Map.entry("status", "Overdue"))));
        addSeed(new LinkedHashMap<>(Map.ofEntries(Map.entry("id", "3"), Map.entry("isbn", "978-1098125974"), Map.entry("title", "Hands-On Machine Learning"), Map.entry("author", "Aurelien Geron"), Map.entry("genre", "AI & ML"), Map.entry("copies", "2"), Map.entry("borrows", "198"), Map.entry("daysOverdue", "0"), Map.entry("status", "Available"))));
        addSeed(new LinkedHashMap<>(Map.ofEntries(Map.entry("id", "4"), Map.entry("isbn", "978-0135166307"), Map.entry("title", "Core Java Volume I"), Map.entry("author", "Cay Horstmann"), Map.entry("genre", "Java"), Map.entry("copies", "3"), Map.entry("borrows", "164"), Map.entry("daysOverdue", "0"), Map.entry("status", "Available"))));
        addSeed(new LinkedHashMap<>(Map.ofEntries(Map.entry("id", "5"), Map.entry("isbn", "978-1491950357"), Map.entry("title", "Building Microservices"), Map.entry("author", "Sam Newman"), Map.entry("genre", "Cloud"), Map.entry("copies", "0"), Map.entry("borrows", "173"), Map.entry("daysOverdue", "7"), Map.entry("status", "Reserved"))));
        addSeed(new LinkedHashMap<>(Map.ofEntries(Map.entry("id", "6"), Map.entry("isbn", "978-0262046305"), Map.entry("title", "Introduction to Algorithms 4e"), Map.entry("author", "CLRS"), Map.entry("genre", "Systems"), Map.entry("copies", "2"), Map.entry("borrows", "209"), Map.entry("daysOverdue", "0"), Map.entry("status", "Available"))));
    }

    public synchronized List<Map<String, String>> listAll() {
        List<Map<String, String>> out = new ArrayList<>();
        for (Map<String, String> r : records.values()) out.add(new LinkedHashMap<>(r));
        return out;
    }

    public synchronized Map<String, String> get(String id) {
        Map<String, String> r = records.get(id);
        return r == null ? null : new LinkedHashMap<>(r);
    }

    public synchronized Map<String, String> create(Map<String, String> input, String actor) {
        String id = String.valueOf(seq.getAndIncrement());
        Map<String, String> rec = new LinkedHashMap<>();
        rec.put("id", id);
        for (String col : COLUMNS) {
            if ("id".equals(col)) continue;
            rec.put(col, sanitize(input.getOrDefault(col, "")));
        }
        records.put(id, rec);
        save();
        logAudit(actor, "CREATE", "Created record #" + id);
        return new LinkedHashMap<>(rec);
    }

    public synchronized Map<String, String> update(String id, Map<String, String> input, String actor) {
        Map<String, String> existing = records.get(id);
        if (existing == null) return null;
        for (String col : COLUMNS) {
            if ("id".equals(col)) continue;
            if (input.containsKey(col)) {
                existing.put(col, sanitize(input.get(col)));
            }
        }
        save();
        logAudit(actor, "UPDATE", "Updated record #" + id);
        return new LinkedHashMap<>(existing);
    }

    public synchronized boolean delete(String id, String actor) {
        Map<String, String> removed = records.remove(id);
        if (removed == null) return false;
        save();
        logAudit(actor, "DELETE", "Deleted record #" + id);
        return true;
    }

    public synchronized String toCsv() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.join(",", COLUMNS)).append("\n");
        for (Map<String, String> r : records.values()) {
            List<String> vals = new ArrayList<>();
            for (String col : COLUMNS) {
                String v = r.getOrDefault(col, "").replace("\"", "\"\"");
                vals.add("\"" + v + "\"");
            }
            sb.append(String.join(",", vals)).append("\n");
        }
        return sb.toString();
    }

    public synchronized List<Map<String, String>> getAuditLog() {
        List<Map<String, String>> copy = new ArrayList<>(auditLog);
        Collections.reverse(copy);
        return copy.size() > 50 ? copy.subList(0, 50) : copy;
    }

    public synchronized void logAudit(String actor, String action, String detail) {
        Map<String, String> entry = new LinkedHashMap<>();
        entry.put("timestamp", Instant.now().toString());
        entry.put("actor", sanitize(actor == null ? "user" : actor));
        entry.put("action", sanitize(action));
        entry.put("detail", sanitize(detail));
        auditLog.add(entry);
        try {
            String line = entry.get("timestamp") + "\t" + entry.get("actor") + "\t" + entry.get("action") + "\t" + entry.get("detail") + "\n";
            Files.writeString(auditFile, line, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {}
    }

    public String createSession(String username) {
        String token = sha256(username + ":" + System.nanoTime() + ":mavrista").substring(0, 24);
        sessions.put(token, username);
        return token;
    }

    public String validateSession(String token) {
        if (token == null || token.isBlank()) return null;
        return sessions.get(token);
    }

    public static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static String sanitize(String s) {
        if (s == null) return "";
        return s.replace("\t", " ").replace("\r", " ").replace("\n", " ").trim();
    }

    private void save() {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append(String.join("\t", COLUMNS)).append("\n");
            for (Map<String, String> r : records.values()) {
                List<String> row = new ArrayList<>();
                for (String col : COLUMNS) row.add(sanitize(r.getOrDefault(col, "")));
                sb.append(String.join("\t", row)).append("\n");
            }
            Files.writeString(dataFile, sb.toString(), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed saving records", e);
        }
    }

    private void load() throws IOException {
        List<String> lines = Files.readAllLines(dataFile, StandardCharsets.UTF_8);
        records.clear();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) continue;
            String[] parts = line.split("\t", -1);
            Map<String, String> rec = new LinkedHashMap<>();
            for (int c = 0; c < COLUMNS.size(); c++) {
                rec.put(COLUMNS.get(c), c < parts.length ? parts[c] : "");
            }
            addSeed(rec);
        }
    }

    private void loadAudit() throws IOException {
        List<String> lines = Files.readAllLines(auditFile, StandardCharsets.UTF_8);
        auditLog.clear();
        for (String line : lines) {
            if (line.isBlank()) continue;
            String[] p = line.split("\t", -1);
            if (p.length >= 4) {
                Map<String, String> entry = new LinkedHashMap<>();
                entry.put("timestamp", p[0]);
                entry.put("actor", p[1]);
                entry.put("action", p[2]);
                entry.put("detail", p[3]);
                auditLog.add(entry);
            }
        }
    }
}
