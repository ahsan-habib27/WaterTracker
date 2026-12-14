package service;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import model.DailyRecord;

public class WaterService {
    private static final int DEFAULT_GOAL = 2000;

    private final ArrayList<DailyRecord> history = new ArrayList<>();
    private final String filePath;
    private DailyRecord today;

    public WaterService(String filePath) {
        this.filePath = filePath;
        load();
        ensureToday();
    }

    // Makes sure a record exists for the current date (handles midnight rollover)
    private void ensureToday() {
        LocalDate now = LocalDate.now();
        for (DailyRecord r : history) {
            if (r.getDate().equals(now)) {
                today = r;
                return;
            }
        }
        int goal = history.isEmpty()
                ? DEFAULT_GOAL
                : history.get(history.size() - 1).getGoal();
        today = new DailyRecord(now, goal, 0);
        history.add(today);
    }

    public DailyRecord getToday() {
        ensureToday();
        return today;
    }

    public boolean setDailyGoal(int goal) {
        if (goal <= 0) return false;
        getToday().setGoal(goal);
        return true;
    }

    public boolean addIntake(int amount) {
        if (amount <= 0) return false;
        getToday().addIntake(amount);
        return true;
    }

    public int getTotalIntake() {
        return getToday().getIntake();
    }

    public int getRemaining() {
        return getToday().getRemaining();
    }

    public void resetToday() {
        getToday().setIntake(0);
    }

    public void clearHistory() {
        DailyRecord t = getToday();
        history.clear();
        history.add(t);
    }

    public ArrayList<DailyRecord> getHistory() {
        return history;
    }

    // ---------- File persistence ----------
    public void save() throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(filePath))) {
            for (DailyRecord r : history) {
                out.println(r.toCsv());
            }
        }
    }

    private void load() {
        File f = new File(filePath);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                try {
                    history.add(DailyRecord.fromCsv(line));
                } catch (Exception ignored) {
                    // skip corrupted line
                }
            }
        } catch (IOException ignored) {
        }
    }
}