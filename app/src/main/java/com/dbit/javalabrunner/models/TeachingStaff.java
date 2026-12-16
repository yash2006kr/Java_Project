package com.dbit.javalabrunner.models;

/**
 * Teaching subclass of Staff (Lab #4 - Inheritance & Method Overriding).
 */
public class TeachingStaff extends Staff {
    private final String domain;
    private final int publications;

    public TeachingStaff(String staffId, String name, String phone, double salary, String domain, int publications) {
        super(staffId, name, phone, salary);
        this.domain = domain;
        this.publications = publications;
    }

    @Override
    public String getCategory() {
        return "Teaching";
    }

    @Override
    public String getDetails() {
        return super.getDetails() + "\nDomain: " + domain + " | Publications: " + publications;
    }
}
