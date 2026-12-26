package com.blood.model;
public class Patient extends Person {
    private static final long serialVersionUID = 1L;
    private final String hospital;
    public Patient(String id, String name, String phone, BloodGroup group, String hospital) {
        super(id, name, phone, group);
        this.hospital = hospital;
    }
    public String getHospital() { return hospital; }
}
