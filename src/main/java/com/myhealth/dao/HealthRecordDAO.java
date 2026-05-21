package com.myhealth.dao;

import com.myhealth.model.HealthRecord;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HealthRecordDAO {
    private final Connection connection;

    public HealthRecordDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }
    
    //returns null until database is wired up
    public boolean addRecord() {
        return false;
    }

    public boolean updateRecord() {
        return false;
    }

    public boolean deleteRecord() {
        return false;
    }

    public List<HealthRecord> getRecordsForDate(LocalDate date) {
        return new ArrayList<>();
    }
}
