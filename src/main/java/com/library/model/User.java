package com.library.model;

/**
 * Shared login identity. Admin and Student specialize this type.
 */
public abstract class User {
    private final long id;
    private final String username;
    private final String passwordHash;
    private final Role role;

    protected User(long id, String username, String passwordHash, Role role) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public abstract String displayLabel();
}
