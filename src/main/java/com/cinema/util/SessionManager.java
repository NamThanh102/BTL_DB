package com.cinema.util;

public class SessionManager {
    private static SessionManager instance;
    private String userId;
    private String userRole;
    private String userName;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void setUser(String userId, String userRole, String userName) {
        this.userId = userId;
        this.userRole = userRole;
        this.userName = userName;
    }

    public String getUserId() {
        return userId;
    }

    public String getUserRole() {
        return userRole;
    }

    public String getUserName() {
        return userName;
    }

    public void clearSession() {
        userId = null;
        userRole = null;
        userName = null;
    }

    public boolean isLoggedIn() {
        return userId != null && userRole != null;
    }
}
