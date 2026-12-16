package com.dbit.javalabrunner.models;

/**
 * Teacher model implementing Resume (Lab #7).
 */
public class Teacher implements Resume {
    private final String personalInfo;
    private final String qualification;
    private final String experience;
    private final String achievements;

    public Teacher(String personalInfo, String qualification, String experience, String achievements) {
        this.personalInfo = personalInfo;
        this.qualification = qualification;
        this.experience = experience;
        this.achievements = achievements;
    }

    @Override
    public String biodata() {
        return header("Teacher Resume")
                + Resume.formatField("Personal Info", personalInfo)
                + Resume.formatField("Qualification", qualification)
                + Resume.formatField("Experience", experience)
                + Resume.formatField("Achievements", achievements);
    }
}
