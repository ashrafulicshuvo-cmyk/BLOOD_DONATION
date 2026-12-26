package com.blood.service;
import com.blood.model.*;
import com.blood.model.Date;
import com.blood.repository.FileRepository;
import java.time.Period;
import java.util.*;

public class BloodService {
    private final FileRepository<Donor> donorFile;
    private final FileRepository<Patient> patientFile;
    private final FileRepository<Donation> donationFile;
    public final List<Donor> donors;
    public final List<Patient> patients;
    public final List<Donation> donations;

    public BloodService(String dir) {
        donorFile = new FileRepository<>(dir + "/donors.dat");
        patientFile = new FileRepository<>(dir + "/patients.dat");
        donationFile = new FileRepository<>(dir + "/donations.dat");
        donors = donorFile.load(); patients = patientFile.load(); donations = donationFile.load();
    }
    public Person find(List<? extends Person> list, String id) {
        return list.stream().filter(p -> p.getId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }
    private <T extends Person> void put(List<T> list, T p, T old) {
        check(old == null ? find(list, p.getId()) == null : old.getId().equals(p.getId()),
                old == null ? "ID already exists" : "ID cannot be changed");
        check(old == null || old.getGroup() == p.getGroup() || !used(old), "Blood group has donation history");
        if (old == null) list.add(p); else list.set(list.indexOf(old), p);
    }
    public void saveDonor(Donor d, Donor old) { commit(donors, donorFile, () -> put(donors, d, old)); }
    public void savePatient(Patient p, Patient old) { commit(patients, patientFile, () -> put(patients, p, old)); }
    private boolean used(Person p) {
        return donations.stream().anyMatch(x -> (p instanceof Donor ? x.getDonorId() : x.getPatientId()).equals(p.getId()));
    }
    public void deleteDonor(Donor d) {
        check(!used(d), "Donor has donation history"); commit(donors, donorFile, () -> donors.remove(d));
    }
    public void deletePatient(Patient p) {
        check(!used(p), "Patient has donation history"); commit(patients, patientFile, () -> patients.remove(p));
    }
    public void donate(Donor d, Patient p, Date date) {
        check(d != null && p != null, "Select a donor and a patient");
        check(date.compareTo(Date.today()) <= 0, "Date cannot be in the future");
        int age = Period.between(d.getBirthDate().toLocalDate(), date.toLocalDate()).getYears();
        check(age >= 18 && age <= 60, "Donor age must be 18 to 60");
        check(d.getWeight() >= 50, "Donor weight must be at least 50 kg");
        check(d.getGroup().canGiveTo(p.getGroup()), "Blood group is not compatible");
        check(donations.stream().noneMatch(x -> x.getDonorId().equals(d.getId())
                && Math.abs(x.getDate().daysUntil(date)) < 90), "Donations must be 90 days apart");
        commit(donations, donationFile, () -> donations.add(new Donation(d.getId(), p.getId(), date)));
    }
    public void deleteDonation(Donation x) { commit(donations, donationFile, () -> donations.remove(x)); }
    /** Applies a change and saves it; restores the list if either step fails. */
    private static <T extends java.io.Serializable> void commit(List<T> list, FileRepository<T> file, Runnable change) {
        List<T> before = new ArrayList<>(list);
        try {
            change.run();
            file.save(list);
        } catch (RuntimeException e) {
            list.clear();
            list.addAll(before);
            throw e;
        }
    }
    private static void check(boolean ok, String message) {
        if (!ok) throw new IllegalArgumentException(message);
    }
}
