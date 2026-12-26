package com.blood.model;
import java.io.Serializable;

public abstract class Person implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String id, name, phone;
    private final BloodGroup group;
    protected Person(String id, String name, String phone, BloodGroup group) {
        this.id = id; this.name = name; this.phone = phone; this.group = group;
    }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public BloodGroup getGroup() { return group; }
    @Override public String toString() { return id + " - " + name + " (" + group + ")"; }
}
