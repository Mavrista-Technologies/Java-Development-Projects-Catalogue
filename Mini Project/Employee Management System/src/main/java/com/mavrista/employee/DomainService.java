package com.mavrista.employee;

import java.util.*;

/** Domain service encapsulating business rules, validation, KPI aggregation, and workflow actions. */
public class DomainService {
    private final DataStore store;
    private static final Map<String, String> USER_HASHES = Map.of(
        "admin", DataStore.sha256("admin123"),
        "operator", DataStore.sha256("ops123")
    );

    public DomainService(DataStore store) {
        this.store = store;
    }

    public String authenticate(String username, String password) {
        if (username == null || password == null) return null;
        String expected = USER_HASHES.get(username.trim().toLowerCase());
        if (expected == null || !expected.equals(DataStore.sha256(password))) return null;
        String token = store.createSession(username.trim().toLowerCase());
        store.logAudit(username, "LOGIN", "Authenticated session created");
        return token;
    }

    public boolean isAuthRequired() {
        return false;
    }

    public Map<String, Object> summary() {
        List<Map<String, String>> all = store.listAll();
        int alerts = 0;
        double metricSum = 0;
        Map<String, Integer> statusCounts = new LinkedHashMap<>();
        for (Map<String, String> r : all) {
            if (num(r, "experienceYrs") > 5) alerts++;
            metricSum += num(r, "salary");
            String st = r.getOrDefault("status", "Unknown");
            statusCounts.put(st, statusCounts.getOrDefault(st, 0) + 1);
        }
        double avg = all.isEmpty() ? 0.0 : metricSum / all.size();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("project", "Employee Management System");
        out.put("tier", "Mini");
        out.put("track", "HR Tech");
        out.put("totalRecords", all.size());
        out.put("alertCount", alerts);
        out.put("alertLabel", "Senior Staff (>5 yrs)");
        out.put("metricLabel", "Avg Salary (INR)");
        out.put("metricValue", Math.round(avg * 100.0) / 100.0);
        out.put("statusBreakdown", statusCounts);
        out.put("authRequired", isAuthRequired());
        return out;
    }

    public Map<String, Object> executeAction(String id, String action, String actor) {
        Map<String, String> rec = store.get(id);
        if (rec == null) throw new NoSuchElementException("Record not found: " + id);
        String msg = applyAction(rec, action);
        Map<String, String> updated = store.update(id, rec, actor);
        store.logAudit(actor, "ACTION:" + action, "#" + id + " -> " + msg);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", msg);
        res.put("record", updated);
        return res;
    }

    private String applyAction(Map<String, String> rec, String action) {
        switch (action) {

            case "give_raise":
                double sal = num(rec, "salary") * 1.10;
                rec.put("salary", fmt(Math.round(sal)));
                return "Applied 10% merit hike. New salary: " + rec.get("salary");
            case "toggle_leave":
                String st = "On Leave".equals(rec.get("status")) ? "Active" : "On Leave";
                rec.put("status", st);
                return "Status changed to " + st;
            default:
                throw new IllegalArgumentException("Unknown action: " + action);
        }
    }

    public static double num(Map<String, String> rec, String key) {
        try {
            return Double.parseDouble(rec.getOrDefault(key, "0").trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    public static String fmt(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.format(Locale.US, "%.2f", v);
    }
}
