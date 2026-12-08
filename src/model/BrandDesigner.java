package model;

public class BrandDesigner extends Designer {
    private int publicationsCount;
    private double bonusPerPublication;

    public BrandDesigner() {
        super();
    }

    public BrandDesigner(String designerId, String fullName, String dateOfBirth, String phoneNumber,
            String specialization, String primarySoftware, int yearsOfExperience, double baseSalary,
            int publicationsCount, double bonusPerPublication) {
        super(designerId, fullName, dateOfBirth, phoneNumber, specialization, primarySoftware,
                yearsOfExperience, baseSalary);
        this.publicationsCount = publicationsCount;
        this.bonusPerPublication = bonusPerPublication;
    }

    public int getPublicationsCount() {
        return publicationsCount;
    }

    public double getBonusPerPublication() {
        return bonusPerPublication;
    }

    public void setPublicationsCount(int publicationsCount) {
        this.publicationsCount = publicationsCount;
    }

    public void setBonusPerPublication(double bonusPerPublication) {
        this.bonusPerPublication = bonusPerPublication;
    }

    @Override
    public String getDesignerType() {
        return "Brand Designer";
    }

    @Override
    public double calculateIncome() throws Exception {
        if (baseSalary < 0 || publicationsCount < 0 || bonusPerPublication < 0) {
            throw new IllegalArgumentException("Invalid income data for Brand Designer!");
        }
        return baseSalary + (publicationsCount * bonusPerPublication);
    }

    @Override
    public String draw() {
        return "[Brand Sketch] " + fullName + " is sketching logos, brand identity concepts, and print layouts.";
    }

    @Override
    public String useDesignTool() {
        String tool = (primarySoftware != null && !primarySoftware.trim().isEmpty())
                ? primarySoftware
                : "Adobe Illustrator";
        return "[Design Tool] " + fullName + " is designing brand assets using " + tool + ".";
    }

    @Override
    public void displayInfo() {
        try {
            super.displayInfo();
            System.out.printf(" %-14s | Pubs: %-4d | Bonus/Pub: %,9.0f | Net Income: %,12.0f |\n",
                    getDesignerType(), publicationsCount, bonusPerPublication, calculateIncome());
        } catch (Exception e) {
            System.out.println("Error displaying income: " + e.getMessage());
        }
    }

    @Override
    public String toFileString() {
        return "BRAND;" + super.toFileString() + ";" + publicationsCount + ";" + bonusPerPublication;
    }
}