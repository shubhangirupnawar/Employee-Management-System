package com.ems.model;

public class Department extends BaseEntity {

    private String name;

    public Department() {
    }

    public Department(int id, String name) {
        setId(id);
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
