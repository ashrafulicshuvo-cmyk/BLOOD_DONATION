package com.blood.model;
public enum BloodGroup {
    O_NEG("O-"), O_POS("O+"), A_NEG("A-"), A_POS("A+"), B_NEG("B-"), B_POS("B+"), AB_NEG("AB-"), AB_POS("AB+");
    private final String label;
    BloodGroup(String label) { this.label = label; }
    /** Red cell compatibility. */
    public boolean canGiveTo(BloodGroup r) {
        String mine = label.substring(0, label.length() - 1), theirs = r.label.substring(0, r.label.length() - 1);
        boolean abo = mine.equals("O") || mine.equals(theirs) || theirs.equals("AB");
        boolean rh = label.endsWith("-") || r.label.endsWith("+");
        return abo && rh;
    }
    @Override public String toString() { return label; }
}
