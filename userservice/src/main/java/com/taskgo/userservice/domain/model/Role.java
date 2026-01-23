package com.taskgo.userservice.domain.model;

import java.util.Objects;

public final class Role {
    public static final Role USER = new Role("USER");
    public static final Role ADMIN = new Role("ADMIN");

    private final String value;

    private Role(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public boolean isUser() {
        return this == USER;
    }

    public boolean isAdmin() {
        return this == ADMIN;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Role role = (Role) o;
        return value.equals(role.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }

    public static Role fromString(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Role cannot be null");
        }

        switch (value.toUpperCase()) {
            case "USER":
                return USER;
            case "ADMIN":
                return ADMIN;
            default:
                throw new IllegalArgumentException("Unknown role: " + value);
        }
    }

    public static String fromString(Role role) {
        if (role == null) {
            return null;
        }

        switch (role.getValue().toUpperCase()) {
            case "USER":
                return USER.getValue();
            case "ADMIN":
                return ADMIN.getValue();
            default:
                throw new IllegalArgumentException("Unknown role: " + role.getValue());
        }
    }
}