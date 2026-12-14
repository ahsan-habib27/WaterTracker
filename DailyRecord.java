package model;

import java.time.LocalDate;

public class DailyRecord extends HydrationRecord {
    private int goal;     // in ml
    private int intake;   // in ml

    public DailyRecord(LocalDate date, int goal, int intake) {
        super(date);
        this.goal = goal;
        this.intake = intake;
    }

    public int getGoal() {
        return goal;
    }

    public int getIntake() {
        return intake;
    }

    public void setGoal(int goal) {
        this.goal = goal;
    }

    public void setIntake(int intake) {
        this.intake = intake;
    }

    public void addIntake(int amount) {
        this.intake += amount;
    }

    public int getRemaining() {
        return Math.max(0, goal - intake);
    }

    public boolean isGoalReached() {
        return intake >= goal;
    }

    public int getPercentage() {
        if (goal <= 0) return 0;
        return (int) Math.min(100, (intake * 100L) / goal);
    }

    public String toCsv() {
        return getDate() + "," + goal + "," + intake;
    }

    public static DailyRecord fromCsv(String line) {
        String[] p = line.split(",");
        return new DailyRecord(
            LocalDate.parse(p[0].trim()),
            Integer.parseInt(p[1].trim()),
            Integer.parseInt(p[2].trim())
        );
    }

    @Override
    public void displayDetails() {
        System.out.println("Date: " + getDate());
        System.out.println("Goal: " + goal + " ml");
        System.out.println("Intake: " + intake + " ml");
        System.out.println("Remaining: " + getRemaining() + " ml");
    }
}