package com.blood.ui;

import com.blood.model.*;
import com.blood.service.BloodService;
import javax.swing.*;

public class PatientPanel extends BasePanel {
    private final BloodService service;
    private final JTextField id = new JTextField(), name = new JTextField(), phone = new JTextField(), hospital = new JTextField();
    private final JComboBox<BloodGroup> group = new JComboBox<>(BloodGroup.values());

    public PatientPanel(BloodService service) {
        super("Patients", "Register people who need blood. All fields are required.", "Patient records",
                "No patients yet. Add one using the form above.", "ID", "Name", "Phone", "Group", "Hospital");
        this.service = service;
        group.setRenderer(placeholder("Select blood group"));
        field("Patient ID", id); field("Name", name); field("Phone", phone); field("Blood group", group); field("Hospital", hospital);
        button("Add patient", true, () -> { service.savePatient(read(), null); return "Patient saved."; });
        button("Update selected", false, () -> {
            Patient old = service.patients.get(selected());
            service.savePatient(read(), old);
            return "Patient updated.";
        });
        button("Delete selected", false, () -> {
            Patient p = service.patients.get(selected());
            if (!confirm("Delete patient " + p.getName() + " (" + p.getId() + ")?")) return null;
            service.deletePatient(p);
            return "Patient deleted.";
        });
        clearButton();
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) return;
            Patient p = service.patients.get(r);
            id.setText(p.getId()); name.setText(p.getName()); phone.setText(p.getPhone());
            group.setSelectedItem(p.getGroup()); hospital.setText(p.getHospital());
        });
        refresh();
        clearForm();
    }

    private Patient read() {
        return new Patient(text(id), text(name), phone(phone), chosen(group), text(hospital));
    }

    @Override protected void clearForm() {
        for (JTextField f : new JTextField[]{id, name, phone, hospital}) f.setText("");
        group.setSelectedIndex(-1);
    }

    @Override public void refresh() {
        model.setRowCount(0);
        for (Patient p : service.patients)
            model.addRow(new Object[]{p.getId(), p.getName(), p.getPhone(), p.getGroup(), p.getHospital()});
    }
}
