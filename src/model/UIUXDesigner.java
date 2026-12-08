package model;

public class UIUXDesigner extends Designer {
    private int appWebProjectsCount;
    private double uxResearchAllowance;

    public UIUXDesigner() {
        super();
    }

    public UIUXDesigner(String designerId, String fullName, String dateOfBirth, String phoneNumber,
            String specialization, String primarySoftware, int yearsOfExperience, double baseSalary,
            int appWebProjectsCount, double uxResearchAllowance) {
        super(designerId, fullName, dateOfBirth, phoneNumber, specialization, primarySoftware,
                yearsOfExperience, baseSalary);
        this.appWebProjectsCount = appWebProjectsCount;
        this.uxResearchAllowance = uxResearchAllowance;
    }

    public int getAppWebProjectsCount() {
        return appWebProjectsCount;
    }

    public double getUxResearchAllowance() {
        return uxResearchAllowance;
    }

    public void setAppWebProjectsCount(int appWebProjectsCount) {
        this.appWebProjectsCount = appWebProjectsCount;
    }

    public void setUxResearchAllowance(double uxResearchAllowance) {
        this.uxResearchAllowance = uxResearchAllowance;
    }

    @Override
    public String getDesignerType() {
        return "UI/UX Designer";
    }

    @Override
    public double calculateIncome() throws Exception {
        if (baseSalary < 0 || appWebProjectsCount < 0 || uxResearchAllowance < 0) {
            throw new IllegalArgumentException("Invalid income data for UI/UX Designer!");
        }
        return baseSalary + (appWebProjectsCount * 1500000) + uxResearchAllowance;
    }

    @Override
    public String draw() {
        return "[Wireframe Sketch] " + fullName + " is drawing user flows, wireframes, and layout grids.";
    }

    @Override
    public String useDesignTool() {
        String tool = (primarySoftware != null && !primarySoftware.trim().isEmpty())
                ? primarySoftware
                : "Figma";
        return "[Design Tool] " + fullName + " is building UI components and prototypes in " + tool + ".";
    }

    @Override
    public void displayInfo() {
        try {
            super.displayInfo();
            System.out.printf(" %-14s | Projects: %-2d | UX Allow: %,10.0f | Net Income: %,12.0f |\n",
                    getDesignerType(), appWebProjectsCount, uxResearchAllowance, calculateIncome());
        } catch (Exception e) {
            System.out.println("Error displaying income: " + e.getMessage());
        }
    }

    @Override
    public String toFileString() {
        return "UIUX;" + super.toFileString() + ";" + appWebProjectsCount + ";" + uxResearchAllowance;
    }
}