package com.blood.model;
public class Donor extends Person {
    private static final long serialVersionUID = 1L;
    private final Gender gender;
    private final Date birthDate;
    private final double weight;
    public Donor(String id, String name, String phone, BloodGroup group, Gender gender, Date birthDate, double weight) {
        super(id, name, phone, group);
        this.gender = gender; this.birthDate = birthDate; this.weight = weight;
    }
    public Gender getGender() { return gender; }
    public Date getBirthDate() { return birthDate; }
    public double getWeight() { return weight; }
}
