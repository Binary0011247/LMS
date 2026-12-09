package com.library.model;

public final class Student extends User {
    private final long memberId;

    public Student(long id, String username, String passwordHash, long memberId) {
        super(id, username, passwordHash, Role.STUDENT);
        this.memberId = memberId;
    }

    public long getMemberId() {
        return memberId;
    }

    @Override
    public String displayLabel() {
        return "Student";
    }
}
