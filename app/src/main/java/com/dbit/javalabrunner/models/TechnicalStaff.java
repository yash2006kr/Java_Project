package com.dbit.javalabrunner.models;

/**
 * Technical subclass of Staff (Lab #4 - Inheritance & Method Overriding).
 */
public class TechnicalStaff extends Staff {
    private final String skills;

    public TechnicalStaff(String staffId, String name, String phone, double salary, String skills) {
        super(staffId, name, phone, salary);
        this.skills = skills;
    }

    @Override
    public String getCategory() {
        return "Technical";
    }

    @Override
    public String getDetails() {
        return super.getDetails() + "\nSkills: " + skills;
    }
}
