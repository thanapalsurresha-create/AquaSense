package com.aquasense.model;

import java.time.LocalDate;

/** One water meter reading recorded by a household. Matches the "meter_readings" table. */
public class MeterReading {
    private int readingId;
    private int userId;
    private LocalDate readingDate;
    private double readingValue;   // meter value in m3
    private String note;

    public MeterReading() {
    }

    public MeterReading(int readingId, int userId, LocalDate readingDate,
                        double readingValue, String note) {
        this.readingId = readingId;
        this.userId = userId;
        this.readingDate = readingDate;
        this.readingValue = readingValue;
        this.note = note;
    }

    public int getReadingId() { return readingId; }
    public void setReadingId(int readingId) { this.readingId = readingId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public LocalDate getReadingDate() { return readingDate; }
    public void setReadingDate(LocalDate readingDate) { this.readingDate = readingDate; }

    public double getReadingValue() { return readingValue; }
    public void setReadingValue(double readingValue) { this.readingValue = readingValue; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}