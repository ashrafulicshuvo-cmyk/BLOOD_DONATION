package com.blood.ui;

import com.blood.model.*;
import com.blood.service.BloodService;
import javax.swing.*;

public class DonorPanel extends BasePanel {
    private final BloodService service;
    private final JTextField id = new JTextField(), name = new JTextField(), phone = new JTextField(), weight = new JTextField();
    private final JComboBox<BloodGroup> group = new JComboBox<>(BloodGroup.values());
    private final RadioGroup<Gender> gender = new RadioGroup<>(Gender.class);
    private final DatePicker birth = new DatePicker();

    public DonorPanel(BloodService service) {
        super("Donors", "Register people who give blood. All fields are required.", "Donor records",
                "No donors yet. Add one using the form above.",
                "ID", "Name", "Phone", "Group", "Gender", "Birth date", "Weight (kg)");
        this.service = service;
        group.setRenderer(placeholder("Select blood group"));
        field("Donor ID", id); field("Name", name); field("Phone", phone); field("Blood group", group);
        field("Gender", gender); field("Birth date", birth);
        field("Weight (kg)", weight);
        help("Donating requires age 18 to 60 and at least 50 kg.");
        button("Add donor", true, () -> { service.saveDonor(read(), null); return "Donor saved."; });
        button("Update selected", false, () -> {
            Donor old = service.donors.get(selected());
            service.saveDonor(read(), old);
            return "Donor updated.";
        });
        button("Delete selected", false, () -> {
            Donor d = service.donors.get(selected());
            if (!confirm("Delete donor " + d.getName() + " (" + d.getId() + ")?")) return null;
            service.deleteDonor(d);
            return "Donor deleted.";
        });
        clearButton();
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) return;
            Donor d = service.donors.get(r);
            id.setText(d.getId()); name.setText(d.getName()); phone.setText(d.getPhone()); weight.setText("" + d.getWeight());
            group.setSelectedItem(d.getGroup()); gender.set(d.getGender()); birth.setDate(d.getBirthDate());
        });
        refresh();
        clearForm();
    }

    private Donor read() {
        String donorId = text(id), donorName = text(name), donorPhone = phone(phone);
        if (birth.getDate().compareTo(Date.today()) >= 0)
            throw new FieldError(birth, "Choose a birth date in the past.");
        double w;
        try {
            w = Double.parseDouble(text(weight));
        } catch (NumberFormatException e) {
            throw new FieldError(weight, "Enter weight as a number, for example 62.5.");
        }
        if (!(w > 0 && w <= 400)) throw new FieldError(weight, "Enter a weight between 1 and 400 kg.");
        return new Donor(donorId, donorName, donorPhone, chosen(group), gender.get(), birth.getDate(), w);
    }

    @Override protected void clearForm() {
        for (JTextField f : new JTextField[]{id, name, phone, weight}) f.setText("");
        group.setSelectedIndex(-1);
        gender.set(Gender.values()[0]);
        birth.setDate(Date.today());
    }

    @Override public void refresh() {
        model.setRowCount(0);
        for (Donor d : service.donors)
            model.addRow(new Object[]{d.getId(), d.getName(), d.getPhone(), d.getGroup(), d.getGender(), d.getBirthDate(), d.getWeight()});
    }
}
