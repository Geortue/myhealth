package com.myhealth.dao;

import java.time.LocalDateTime;

import com.myhealth.model.HealthRecord;

public class HealthRecordDAO {
    //returns null until database is wired up
    public HealthRecord login(String username, String password) {
        return null;
    }

    public boolean createHealthRecord(int id, Double weight, Double temperature, 
                          String note, LocalDateTime timestamp) {
        return false;
    }

    public boolean healthRecordExists(int id) {
        return false;
    }
}
