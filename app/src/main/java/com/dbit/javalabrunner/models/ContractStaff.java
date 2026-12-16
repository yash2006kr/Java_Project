package com.dbit.javalabrunner.models;

/**
 * Contract subclass of Staff (Lab #4 - Inheritance & Method Overriding).
 */
public class ContractStaff extends Staff {
    private final String period;

    public ContractStaff(String staffId, String name, String phone, double salary, String period) {
        super(staffId, name, phone, salary);
        this.period = period;
    }

    @Override
    public String getCategory() {
        return "Contract";
    }

    @Override
    public String getDetails() {
        return super.getDetails() + "\nContract Period: " + period;
    }
}
