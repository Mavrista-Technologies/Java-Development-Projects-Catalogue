package com.mavrista.supplychain;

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
    public static final List<String> COLUMNS = List.of("id", "sku", "itemName", "warehouse", "supplier", "stockQty", "reorderPt", "unitCost", "status");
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
                logAudit("system", "INIT", "Seeded initial Enterprise Inventory and Supply Chain Management Platform dataset");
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
        addSeed(new LinkedHashMap<>(Map.ofEntries(Map.entry("id", "1"), Map.entry("sku", "SCM-301"), Map.entry("itemName", "ESP32-S3 DevKit"), Map.entry("warehouse", "BLR-North"), Map.entry("supplier", "ElectroCore Ltd"), Map.entry("stockQty", "240"), Map.entry("reorderPt", "80"), Map.entry("unitCost", "480"), Map.entry("status", "Optimal"))));
        addSeed(new LinkedHashMap<>(Map.ofEntries(Map.entry("id", "2"), Map.entry("sku", "SCM-302"), Map.entry("itemName", "LiFePO4 Cell 3.2V"), Map.entry("warehouse", "MUM-West"), Map.entry("supplier", "VoltPack India"), Map.entry("stockQty", "35"), Map.entry("reorderPt", "100"), Map.entry("unitCost", "650"), Map.entry("status", "Critical"))));
        addSeed(new LinkedHashMap<>(Map.ofEntries(Map.entry("id", "3"), Map.entry("sku", "SCM-303"), Map.entry("itemName", "CNC Aluminum Frame"), Map.entry("warehouse", "DEL-Hub"), Map.entry("supplier", "PrecisionMetal Co"), Map.entry("stockQty", "72"), Map.entry("reorderPt", "50"), Map.entry("unitCost", "1420"), Map.entry("status", "Optimal"))));
        addSeed(new LinkedHashMap<>(Map.ofEntries(Map.entry("id", "4"), Map.entry("sku", "SCM-304"), Map.entry("itemName", "Servo Motor MG996R"), Map.entry("warehouse", "HYD-South"), Map.entry("supplier", "RoboParts Global"), Map.entry("stockQty", "45"), Map.entry("reorderPt", "60"), Map.entry("unitCost", "390"), Map.entry("status", "PO Pending"))));
        addSeed(new LinkedHashMap<>(Map.ofEntries(Map.entry("id", "5"), Map.entry("sku", "SCM-305"), Map.entry("itemName", "Power Supply 24V 10A"), Map.entry("warehouse", "BLR-North"), Map.entry("supplier", "MeanWell Dist"), Map.entry("stockQty", "18"), Map.entry("reorderPt", "40"), Map.entry("unitCost", "1250"), Map.entry("status", "In Transit"))));
        addSeed(new LinkedHashMap<>(Map.ofEntries(Map.entry("id", "6"), Map.entry("sku", "SCM-306"), Map.entry("itemName", "Industrial Ethernet Switch"), Map.entry("warehouse", "DEL-Hub"), Map.entry("supplier", "NetLink Corp"), Map.entry("stockQty", "95"), Map.entry("reorderPt", "30"), Map.entry("unitCost", "3200"), Map.entry("status", "Optimal"))));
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
