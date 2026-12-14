package model;

import java.time.LocalDate;

public abstract class HydrationRecord {
    private LocalDate date;

    public HydrationRecord(LocalDate date) {
        this.date = date;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public abstract void displayDetails();
}