package com.dbit.javalabrunner.models;

/**
 * Student model (Lab #2 & Lab #7).
 * Demonstrates constructor overloading and Resume interface implementation.
 */
public class Student implements Resume {
    private final String usn;
    private final String name;
    private final String branch;
    private final String phone;
    private final String result;
    private final String discipline;

    // Constructor 1 (Lab #2 fields)
    public Student(String usn, String name, String branch, String phone) {
        this(usn, name, branch, phone, "N/A", branch);
    }

    // Overloaded Constructor 2 (Lab #5 & Lab #7 fields)
    public Student(String usn, String name, String branch, String phone, String result, String discipline) {
        this.usn = usn;
        this.name = name;
        this.branch = branch;
        this.phone = phone;
        this.result = result;
        this.discipline = discipline;
    }

    public String getSummary() {
        return "USN: " + usn + " | Name: " + name + "\nBranch: " + branch + " | Phone: " + phone;
    }

    @Override
    public String biodata() {
        return header("Student Resume")
                + Resume.formatField("Name", name)
                + Resume.formatField("USN", usn)
                + Resume.formatField("Phone", phone)
                + Resume.formatField("Discipline / Branch", discipline)
                + Resume.formatField("Academic Result", result);
    }
}
