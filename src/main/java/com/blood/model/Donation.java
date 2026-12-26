package com.blood.model;
import java.io.Serializable;

/** Link entity between Donor and Patient. */
public class Donation implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String donorId, patientId;
    private final Date date;
    public Donation(String donorId, String patientId, Date date) {
        this.donorId = donorId; this.patientId = patientId; this.date = date;
    }
    public String getDonorId() { return donorId; }
    public String getPatientId() { return patientId; }
    public Date getDate() { return date; }
}
