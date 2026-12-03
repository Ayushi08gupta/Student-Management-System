package com.example.studentmanagement.dao;

import java.sql.SQLException;

public class DuplicateEmailException extends SQLException {
    private static final long serialVersionUID = 1L;

    public DuplicateEmailException(String email) {
        super("A student with email address '" + email + "' already exists.");
    }
}
