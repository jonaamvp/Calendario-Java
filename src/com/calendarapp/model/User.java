package com.calendarapp.model;

import java.io.Serializable;

/**
 * Simple User model.
 * Passwords are not stored in plain text — only salt and hashed password (PBKDF2) are saved by the storage layer.
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private String username;
    private byte[] passwordHash;
    private byte[] salt;

    public User(String username, byte[] passwordHash, byte[] salt) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.salt = salt;
    }

    public String getUsername() { return username; }
    public byte[] getPasswordHash() { return passwordHash; }
    public byte[] getSalt() { return salt; }
}
