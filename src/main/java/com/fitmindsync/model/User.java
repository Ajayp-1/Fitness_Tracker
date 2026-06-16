package com.fitmindsync.model;

public class User {
    private int id;
    private String username;
    private String passwordHash;
    private String goal;

    public User() {}

    public User(int id, String username, String passwordHash, String goal) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.goal = goal;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getGoal() { return goal; }
    public void setGoal(String goal) { this.goal = goal; }
}