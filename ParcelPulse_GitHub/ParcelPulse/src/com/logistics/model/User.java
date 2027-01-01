
package com.logistics.model;

public class User {

    private int userId;
    private String username;
    private String fullName;
    private String email;
    private String role;
    private String accountStatus;

    public User(int userId, String username,
                String fullName, String email,
                String role, String accountStatus) {

        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.accountStatus = accountStatus;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public String getAccountStatus() {
        return accountStatus;
    }
}
