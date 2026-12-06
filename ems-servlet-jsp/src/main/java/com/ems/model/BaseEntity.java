package com.ems.model;

import java.time.LocalDateTime;

/**
 * Base domain entity demonstrating OOP abstraction and inheritance.
 */
public abstract class BaseEntity {

    private int id;
    private LocalDateTime createdAt;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
