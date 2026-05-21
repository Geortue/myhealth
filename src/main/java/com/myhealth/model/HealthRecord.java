package com.myhealth.model;

import java.time.LocalDateTime;

public class HealthRecord {
    private int id;
    private Double weight;
    private Double temperature;
    private String note;
    private LocalDateTime timestamp;

    public HealthRecord(int id, Double weight, Double temperature, String note, LocalDateTime timestamp) {
        this.id = id;
        this.weight = weight;
        this.temperature = temperature;
        this.note = note;
        this.timestamp = timestamp;
    }

    public int getId() { return id; }
    public Double getWeight() { return weight; }
    public Double getTemperature() { return temperature; }
    public String getNote() { return note; }
    public LocalDateTime getTimestamp() { return timestamp; }
}
