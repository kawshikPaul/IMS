package com.ims.internship;

public class Session {
    private static int userId;
    private static String role;
    private static String userName;
    private static String userEmail;

    public static void set(int id, String r, String name, String email) {
        userId = id;
        role = r;
        userName = name;
        userEmail = email;
    }

    public static int getUserId() { return userId; }
    public static String getRole() { return role; }
    public static String getUserName() { return userName; }
    public static String getUserEmail() { return userEmail; }

    public static boolean isAuthenticated() {
        return userId > 0 && role != null && !role.isEmpty();
    }

    public static boolean isStudent() {
        return "STUDENT".equals(role);
    }

    public static boolean isCompany() {
        return "COMPANY".equals(role);
    }

    public static boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public static void clear() {
        userId = 0;
        role = null;
        userName = null;
        userEmail = null;
    }

    public static void printSessionInfo() {
        System.out.println("Session: UserId=" + userId + ", Role=" + role + ", Name=" + userName);
    }
}