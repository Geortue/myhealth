package com.myhealth.model;

/**
 * Model class for health record entry.
 */
public class HealthRecord {
    private int id;
    private int userId;
    private Double weight;
    private Double temperature;
    private String bloodPressure;
    private String note;
    private String timestamp;

    // Constructor
    public HealthRecord(int id, int userId, Double weight, Double temperature, String bloodPressure, String note, String timestamp) {
        this.id = id;
        this.userId = userId;
        this.weight = weight;
        this.temperature = temperature;
        this.bloodPressure = bloodPressure; 
        this.note = note;
        this.timestamp = timestamp;
    }

    // Getters

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public Double getWeight() { return weight; }
    public Double getTemperature() { return temperature; }
    public String getBloodPressure() { return bloodPressure; }
    public String getNote() { return note; }
    public String getTimeStamp() { return timestamp; }

    // Setters

    public void setWeight(Double weight) { this.weight = weight; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }
    public void setBloodPressure(String bloodPressure) { this.bloodPressure = bloodPressure; }
    public void setNote(String note) { this.note = note; }
    public void setTimeStamp(String timeStamp) { this.timestamp = timeStamp; }

    /**
     * Returns a formatted summary of the record for display purposes.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (weight != null) {
            sb.append("Weight: ").append(weight).append(" kg  ");
        }

        if (temperature != null) {
            sb.append("Temp: ").append(temperature).append(" °C  ");
        }

        if (bloodPressure != null && !bloodPressure.isEmpty()) {
            sb.append("BP: ").append(bloodPressure).append("  ");
        }

        if (note != null && !note.isEmpty()){  
            sb.append("Note: ").append(note);
        }
        return sb.toString();
    }
}
