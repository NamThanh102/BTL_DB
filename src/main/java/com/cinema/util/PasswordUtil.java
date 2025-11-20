package com.cinema.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {
    
    /**
     * Hash password using BCrypt
     */
    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
    }
    
    /**
     * Verify password against hashed password
     */
    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        try {
            // Try BCrypt verification first
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (IllegalArgumentException e) {
            // If BCrypt fails (invalid salt), compare plain text (for development/testing only)
            // In production, all passwords should be properly hashed
            return plainPassword.equals(hashedPassword);
        }
    }
    
    /**
     * Validate password meets requirements:
     * - Minimum 8 characters
     * - At least 1 uppercase letter
     * - At least 1 special character
     * - No spaces
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        
        if (password.contains(" ")) {
            return false;
        }
        
        boolean hasUppercase = false;
        boolean hasSpecialChar = false;
        
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUppercase = true;
            }
            if (!Character.isLetterOrDigit(c)) {
                hasSpecialChar = true;
            }
        }
        
        return hasUppercase && hasSpecialChar;
    }
}
