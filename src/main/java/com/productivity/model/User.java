package com.productivity.model;

import java.io.Serializable;
import java.util.UUID;

// defining user and implementing serializable for user profiles
public class User implements Serializable {
    private static final long serialVersionUID = 1;

    private final UUID id;
    private final String username;

    public User(String username) {
        this.id = UUID.randomUUID();
        this.username = username.trim();
    }

    // defining the getter functions, don't need setters since they are finals
    public UUID getId() { return this.id; }

    public String getUsername() { return this.username; }

    @Override
    public String toString() { return username; }
}
