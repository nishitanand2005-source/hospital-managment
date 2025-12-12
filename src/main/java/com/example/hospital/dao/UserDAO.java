package com.example.hospital.dao;

import com.example.hospital.model.User;
import java.sql.SQLException;

public interface UserDAO {
    User findByUsername(String username) throws SQLException;
    User create(User user) throws SQLException;
    boolean updatePassword(Integer userId, String newPasswordHash) throws SQLException;
}
