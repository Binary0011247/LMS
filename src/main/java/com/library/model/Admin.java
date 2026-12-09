package com.library.model;

public final class Admin extends User {
    public Admin(long id, String username, String passwordHash) {
        super(id, username, passwordHash, Role.ADMIN);
    }

    @Override
    public String displayLabel() {
        return "Administrator";
    }
}
