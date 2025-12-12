package com.example.hospital.service;

import com.example.hospital.dao.UserDAO;
import com.example.hospital.dao.UserDAOImpl;
import com.example.hospital.model.User;
import com.example.hospital.util.Logger;
import com.example.hospital.util.PasswordUtil;

import java.sql.SQLException;

public class AuthenticationService {
    private final UserDAO userDAO;

    public AuthenticationService() {
        this.userDAO = new UserDAOImpl();
    }

    public User login(String username, String password) {
        try {
            User user = userDAO.findByUsername(username);
            if (user == null) {
                Logger.warn("Login attempt with non-existent username: " + username);
                return null;
            }
            if (PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
                Logger.info("Successful login: " + username);
                return user;
            } else {
                Logger.warn("Failed login for: " + username);
                return null;
            }
        } catch (SQLException e) {
            Logger.logException("Error during login", e);
            return null;
        }
    }
}
