package com.goldloan.service;

import com.goldloan.dao.AdminDAO;
import com.goldloan.model.Admin;
import com.goldloan.util.PasswordUtil;

import java.sql.SQLException;

public class AuthService {

    private final AdminDAO adminDAO = new AdminDAO();

    public Admin authenticate(String username, String password) throws SQLException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            return null;
        }
        Admin admin = adminDAO.findByUsername(username.trim());
        if (admin == null || !admin.isActive()) {
            return null;
        }
        if (!PasswordUtil.verifyPassword(password, admin.getPasswordHash())) {
            return null;
        }
        adminDAO.updateLastLogin(admin.getAdminId());
        return admin;
    }
}
