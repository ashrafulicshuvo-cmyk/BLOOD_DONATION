package com.blood.ui;

import com.blood.model.*;
import com.blood.model.Date;
import com.blood.service.BloodService;
import javax.swing.*;

public class DonationPanel extends BasePanel {
    private final BloodService service;
    private final JComboBox<Donor> donor = new JComboBox<>();
    private final JComboBox<Patient> patient = new JComboBox<>();
    private final DatePicker date = new DatePicker();

    public DonationPanel(BloodService service) {
        super("Donations", "Link a donor to the patient who received the blood.", "Donation records",
                "No donations yet. Record one using the form above.", "Donor", "Patient", "Date");
        this.service = service;
        field("Donor", donor);
        field("Patient", patient);
        field("Donation date", date);
        help("Checks date, age, weight, red cell compatibility and a 90-day gap.");
        donor.setRenderer(placeholder("Select a donor"));
        patient.setRenderer(placeholder("Select a patient"));
        button("Record donation", true, () -> {
            service.donate((Donor) donor.getSelectedItem(), (Patient) patient.getSelectedItem(), date.getDate());
            return "Donation recorded.";
        });
        button("Delete selected", false, () -> {
            Donation x = service.donations.get(selected());
            if (!confirm("Delete the donation dated " + x.getDate() + "?")) return null;
            service.deleteDonation(x);
            return "Donation deleted.";
        });
        clearButton();
        refresh();
        clearForm();
    }

    @Override protected void clearForm() {
        donor.setSelectedIndex(-1);
        patient.setSelectedIndex(-1);
        date.setDate(Date.today());
    }

    @Override public void onShow() { refresh(); }

    @Override public void refresh() {
        reload(donor, service.donors);
        reload(patient, service.patients);
        model.setRowCount(0);
        for (Donation x : service.donations)
            model.addRow(new Object[]{name(service.find(service.donors, x.getDonorId()), x.getDonorId()),
                    name(service.find(service.patients, x.getPatientId()), x.getPatientId()), x.getDate()});
    }

    private static Object name(Person p, String id) { return p != null ? p : "Missing record " + id; }

    private static <T extends Person> void reload(JComboBox<T> box, java.util.List<T> items) {
        Person before = (Person) box.getSelectedItem();
        box.removeAllItems();
        items.forEach(box::addItem);
        box.setSelectedIndex(-1);
        if (before != null)
            items.stream().filter(p -> p.getId().equals(before.getId())).findFirst().ifPresent(box::setSelectedItem);
    }
}
