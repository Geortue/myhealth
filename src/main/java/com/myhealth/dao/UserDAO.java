package com.myhealth.dao;

import com.myhealth.model.User;

public class UserDAO {
    //returns null until database is wired up
    public User login(String username, String password) {
        return null;
    }

    public boolean signup(String username, String password,
                          String firstName, String lastName) {
        return false;
    }

    public boolean usernameExists(String username) {
        return false;
    }
}