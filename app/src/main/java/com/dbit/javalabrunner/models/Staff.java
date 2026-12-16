package com.dbit.javalabrunner.models;

/**
 * Staff superclass (Module 3 & Lab #4).
 */
public class Staff {
    protected final String staffId;
    protected final String name;
    protected final String phone;
    protected final double salary;

    public Staff(String staffId, String name, String phone, double salary) {
        this.staffId = staffId;
        this.name = name;
        this.phone = phone;
        this.salary = salary;
    }

    public String getCategory() {
        return "Staff";
    }

    public String getDetails() {
        return "[" + getCategory() + "] ID: " + staffId + " | Name: " + name
                + "\nPhone: " + phone + " | Salary: ₹" + String.format("%.2f", salary);
    }
}
