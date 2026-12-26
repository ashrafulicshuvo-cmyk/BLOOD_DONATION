package com.blood.model;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Date implements Serializable, Comparable<Date> {
    private static final long serialVersionUID = 1L;
    private final int day, month, year;
    public Date(int day, int month, int year) {
        LocalDate.of(year, month, day); // validates
        this.day = day; this.month = month; this.year = year;
    }
    public static Date of(LocalDate d) { return new Date(d.getDayOfMonth(), d.getMonthValue(), d.getYear()); }
    public static Date today() { return of(LocalDate.now()); }
    public LocalDate toLocalDate() { return LocalDate.of(year, month, day); }
    public long daysUntil(Date o) { return ChronoUnit.DAYS.between(toLocalDate(), o.toLocalDate()); }
    @Override public int compareTo(Date o) { return toLocalDate().compareTo(o.toLocalDate()); }
    @Override public String toString() { return String.format("%02d-%02d-%d", day, month, year); }
}
