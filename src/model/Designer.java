package model;

import java.io.Serializable;

public abstract class Designer implements IAction, Serializable {
    protected String designerId;
    protected String fullName;
    protected String dateOfBirth;
    protected String phoneNumber;
    protected String specialization;
    protected String primarySoftware;
    protected int yearsOfExperience;
    protected double baseSalary;

    private static final long serialVersionUID = 1L;

    public Designer() {
    }

    public Designer(String designerId, String fullName, String dateOfBirth, String phoneNumber,
            String specialization, String primarySoftware, int yearsOfExperience, double baseSalary) {
        this.designerId = designerId;
        this.fullName = fullName;
        this.dateOfBirth = dateOfBirth;
        this.phoneNumber = phoneNumber;
        this.specialization = specialization;
        this.primarySoftware = primarySoftware;
        this.yearsOfExperience = yearsOfExperience;
        this.baseSalary = baseSalary;
    }

    public String getDesignerId() {
        return designerId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getSpecialization() {
        return specialization;
    }

    public String getPrimarySoftware() {
        return primarySoftware;
    }

    public int getYearsOfExperience() {
        return yearsOfExperience;
    }

    public double getBaseSalary() {
        return baseSalary;
    }

    public void setDesignerId(String designerId) {
        this.designerId = designerId;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public void setPrimarySoftware(String primarySoftware) {
        this.primarySoftware = primarySoftware;
    }

    public void setYearsOfExperience(int yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public void setBaseSalary(double baseSalary) {
        this.baseSalary = baseSalary;
    }

    public String getDesignerType() {
        return "General Designer";
    }

    @Override
    public abstract double calculateIncome() throws Exception;

    @Override
    public abstract String draw();

    @Override
    public String useDesignTool() {
        String tool = (primarySoftware != null && !primarySoftware.trim().isEmpty())
                ? primarySoftware
                : "Standard Design Tool";
        return fullName + " is working with " + tool + ".";
    }

    @Override
    public void displayInfo() {
        System.out.printf("| %-8s | %-18s | %-10s | %-11s | %-14s | %-12s | %2d yrs | %,12.0f |",
                designerId, fullName, dateOfBirth, phoneNumber, specialization,
                primarySoftware, yearsOfExperience, baseSalary);
    }

    @Override
    public String toFileString() {
        return designerId + ";" + fullName + ";" + dateOfBirth + ";" + phoneNumber + ";"
                + specialization + ";" + primarySoftware + ";" + yearsOfExperience + ";" + baseSalary;
    }

    @Override
    public String toString() {
        String incomeStr;
        try {
            incomeStr = String.format("%.0f", calculateIncome());
        } catch (Exception e) {
            incomeStr = "Error";
        }
        return "Designer{" +
                "designerId='" + designerId + '\'' +
                ", fullName='" + fullName + '\'' +
                ", type='" + getDesignerType() + '\'' +
                ", income=" + incomeStr +
                '}';
    }
}