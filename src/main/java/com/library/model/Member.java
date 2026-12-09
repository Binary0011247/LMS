package com.library.model;

public final class Member {
    private final long id;
    private final String name;
    private final String email;
    private final String phone;
    private final boolean active;
    private final String username;

    public Member(long id, String name, String email, String phone, boolean active, String username) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.active = active;
        this.username = username;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public boolean isActive() {
        return active;
    }

    public String getUsername() {
        return username;
    }
}
