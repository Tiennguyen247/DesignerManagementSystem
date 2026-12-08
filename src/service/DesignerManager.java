package service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import model.BrandDesigner;
import model.Designer;
import model.UIUXDesigner;

public class DesignerManager {
    private ArrayList<Designer> designerList;

    public DesignerManager() {
        this.designerList = new ArrayList<>();
    }

    public Designer searchById(String designerId) {
        for (Designer d : designerList) {
            if (d.getDesignerId() != null && d.getDesignerId().equalsIgnoreCase(designerId)) {
                return d;
            }
        }
        return null;
    }

    public ArrayList<Designer> searchByName(String keyword) {
        ArrayList<Designer> results = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return results;
        }
        String lowerKeyword = keyword.toLowerCase().trim();
        for (Designer d : designerList) {
            if (d.getFullName() != null && d.getFullName().toLowerCase().contains(lowerKeyword)) {
                results.add(d);
            }
        }
        return results;
    }

    public boolean addDesigner(Designer designer) {
        if (searchById(designer.getDesignerId()) == null) {
            designerList.add(designer);
            return true;
        }
        return false;
    }

    public boolean updateDesigner(String designerId, Designer updatedDesigner) {
        for (int i = 0; i < designerList.size(); i++) {
            if (designerList.get(i).getDesignerId().equalsIgnoreCase(designerId)) {
                designerList.set(i, updatedDesigner);
                return true;
            }
        }
        return false;
    }

    public boolean deleteDesigner(String designerId) {
        Designer target = searchById(designerId);
        if (target != null) {
            designerList.remove(target);
            return true;
        }
        return false;
    }

    public void sortByIncomeDescending() {
        designerList.sort((a, b) -> {
            try {
                return Double.compare(b.calculateIncome(), a.calculateIncome());
            } catch (Exception e) {
                return 0;
            }
        });
    }

    public ArrayList<Designer> getDesignerList() {
        return this.designerList;
    }

    public void saveToFile(String fileName) {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(fileName), StandardCharsets.UTF_8))) {
            for (Designer d : designerList) {
                bw.write(d.toFileString());
                bw.newLine();
            }
            System.out.println("Data saved successfully!");
        } catch (IOException e) {
            System.err.println("Error saving file: " + e.getMessage());
        }
    }

    public void loadFromFile(String fileName) {
        File file = new File(fileName);
        if (!file.exists()) {
            System.out.println("Data file does not exist yet.");
            return;
        }

        designerList.clear();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(";");
                if (parts.length == 11) {
                    String type = parts[0].trim();
                    String designerId = parts[1].trim();
                    String fullName = parts[2].trim();
                    String dateOfBirth = parts[3].trim();
                    String phoneNumber = parts[4].trim();
                    String specialization = parts[5].trim();
                    String primarySoftware = parts[6].trim();
                    int yearsOfExperience = Integer.parseInt(parts[7].trim());
                    double baseSalary = Double.parseDouble(parts[8].trim());

                    if ("BRAND".equalsIgnoreCase(type) || "DOHOA".equalsIgnoreCase(type)) {
                        int publicationsCount = Integer.parseInt(parts[9].trim());
                        double bonusPerPublication = Double.parseDouble(parts[10].trim());
                        designerList.add(new BrandDesigner(designerId, fullName, dateOfBirth, phoneNumber,
                                specialization, primarySoftware, yearsOfExperience, baseSalary,
                                publicationsCount, bonusPerPublication));
                    } else if ("UIUX".equalsIgnoreCase(type)) {
                        int appWebProjectsCount = Integer.parseInt(parts[9].trim());
                        double uxResearchAllowance = Double.parseDouble(parts[10].trim());
                        designerList.add(new UIUXDesigner(designerId, fullName, dateOfBirth, phoneNumber,
                                specialization, primarySoftware, yearsOfExperience, baseSalary,
                                appWebProjectsCount, uxResearchAllowance));
                    }
                }
            }
            System.out.println("Loaded data successfully! (" + designerList.size() + " records)");
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
    }

    public boolean exportToCSV(String fileName, ArrayList<Designer> list) {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(fileName), StandardCharsets.UTF_8))) {
            bw.write('\uFEFF');
            bw.write(
                    "Designer ID,Full Name,Role,Date of Birth,Phone Number,Specialization,Primary Software,Years Exp,Base Salary,Net Income");
            bw.newLine();

            for (Designer d : list) {
                double netIncome = 0;
                try {
                    netIncome = d.calculateIncome();
                } catch (Exception e) {
                    netIncome = 0;
                }
                String line = String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",%d,%.0f,%.0f",
                        d.getDesignerId(),
                        d.getFullName(),
                        d.getDesignerType(),
                        d.getDateOfBirth(),
                        d.getPhoneNumber(),
                        d.getSpecialization(),
                        d.getPrimarySoftware(),
                        d.getYearsOfExperience(),
                        d.getBaseSalary(),
                        netIncome);
                bw.write(line);
                bw.newLine();
            }
            return true;
        } catch (IOException e) {
            System.err.println("Error exporting CSV: " + e.getMessage());
            return false;
        }
    }
}