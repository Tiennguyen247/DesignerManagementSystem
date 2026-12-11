package service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import model.BrandDesigner;
import model.Designer;
import model.UIUXDesigner;

public class Management implements IManagement {
    private final List<Designer> designers;

    public Management() {
        this.designers = new ArrayList<>();
    }

    @Override
    public void createNewList(List<Designer> newDesigners) {
        designers.clear();
        if (newDesigners != null) {
            for (Designer d : newDesigners) {
                if (d != null && findById(d.getDesignerId()) == null) {
                    designers.add(d);
                }
            }
        }
    }

    @Override
    public boolean addDesigner(Designer designer) {
        if (designer == null || designer.getDesignerId() == null || designer.getDesignerId().isBlank()) {
            return false;
        }
        if (findById(designer.getDesignerId()) != null) {
            return false;
        }
        return designers.add(designer);
    }

    @Override
    public boolean removeDesignerById(String designerId) {
        if (designerId == null || designerId.isBlank()) {
            return false;
        }
        return designers.removeIf(d -> designerId.equalsIgnoreCase(d.getDesignerId()));
    }

    @Override
    public void printAllDesigners() {
        if (designers.isEmpty()) {
            System.out.println("Designer list is empty.");
            return;
        }
        System.out.println("DESIGNER LIST:");
        for (int i = 0; i < designers.size(); i++) {
            Designer d = designers.get(i);
            double income = 0.0;
            try {
                income = d.calculateIncome();
            } catch (Exception e) {
                System.out.println("Error calculating income for ID " + d.getDesignerId() + ": " + e.getMessage());
            }
            System.out.printf("%d. [%s] %s (%s) - Income: %.2f%n",
                    i + 1,
                    d.getDesignerId(),
                    d.getFullName(),
                    d.getDesignerType(),
                    income);
            d.displayInfo();
        }
    }

    @Override
    public Designer findById(String designerId) {
        if (designerId == null) {
            return null;
        }
        for (Designer d : designers) {
            if (designerId.equalsIgnoreCase(d.getDesignerId())) {
                return d;
            }
        }
        return null;
    }

    @Override
    public List<Designer> searchByName(String keyword) {
        List<Designer> result = new ArrayList<>();
        if (keyword == null || keyword.isBlank()) {
            return result;
        }
        String lowerKeyword = keyword.trim().toLowerCase();
        for (Designer d : designers) {
            if (d.getFullName() != null && d.getFullName().toLowerCase().contains(lowerKeyword)) {
                result.add(d);
            }
        }
        return result;
    }

    @Override
    public void sortByIncomeDescending() {
        designers.sort((a, b) -> {
            try {
                return Double.compare(b.calculateIncome(), a.calculateIncome());
            } catch (Exception e) {
                return 0;
            }
        });
    }

    @Override
    public List<Designer> getAllDesigners() {
        return new ArrayList<>(designers);
    }

    @Override
    public boolean saveToTextFile(String filePath) {
        File file = new File(filePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            for (Designer d : designers) {
                writer.write(d.toFileString());
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error writing to file: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean loadFromTextFile(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("Error: File not found " + filePath);
            return false;
        }

        List<Designer> loaded = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                Designer parsed = parseDesignerLine(trimmed);
                if (parsed != null) {
                    loaded.add(parsed);
                }
            }
            designers.clear();
            designers.addAll(loaded);
            return true;
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error reading from file: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean saveToBinaryFile(String filePath) {
        File file = new File(filePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(new ArrayList<>(designers));
            return true;
        } catch (IOException e) {
            System.out.println("Error writing to binary file: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean loadFromBinaryFile(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("Error: File not found " + filePath);
            return false;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = ois.readObject();
            if (obj instanceof List<?>) {
                List<Designer> loaded = new ArrayList<>();
                for (Object item : (List<?>) obj) {
                    if (item instanceof Designer) {
                        loaded.add((Designer) item);
                    }
                }
                designers.clear();
                designers.addAll(loaded);
                return true;
            }
            System.out.println("Invalid data in binary file.");
            return false;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error reading from binary file: " + e.getMessage());
            return false;
        }
    }

    private Designer parseDesignerLine(String line) {
        String[] parts = line.split(";");
        if (parts.length < 11) {
            return null;
        }

        String role = parts[0].trim().toUpperCase();
        String id = parts[1].trim();
        String name = parts[2].trim();
        String dob = parts[3].trim();
        String phone = parts[4].trim();
        String specialization = parts[5].trim();
        String primarySoftware = parts[6].trim();
        int yearsExp = Integer.parseInt(parts[7].trim());
        double baseSalary = Double.parseDouble(parts[8].trim());

        if ("BRAND".equals(role)) {
            int publications = Integer.parseInt(parts[9].trim());
            double bonusPerPub = Double.parseDouble(parts[10].trim());
            return new BrandDesigner(
                    id, name, dob, phone, specialization, primarySoftware,
                    yearsExp, baseSalary, publications, bonusPerPub);
        } else if ("UIUX".equals(role)) {
            int appWebProjects = Integer.parseInt(parts[9].trim());
            double uxAllowance = Double.parseDouble(parts[10].trim());
            return new UIUXDesigner(
                    id, name, dob, phone, specialization, primarySoftware,
                    yearsExp, baseSalary, appWebProjects, uxAllowance);
        }
        return null;
    }

    @Override
    public boolean updateDesigner(String designerId, Designer updatedDesigner) {
        if (designerId == null || updatedDesigner == null) {
            return false;
        }
        for (int i = 0; i < designers.size(); i++) {
            if (designerId.equalsIgnoreCase(designers.get(i).getDesignerId())) {
                designers.set(i, updatedDesigner);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean exportToCSV(String filePath, List<Designer> list) {
        File file = new File(filePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.write('\uFEFF'); // UTF-8 BOM cho Excel
            writer.write(
                    "ID,Full Name,Date of Birth,Phone,Specialization,Primary Tool,Experience,Base Salary,Role,Net Income");
            writer.newLine();
            for (Designer d : list) {
                double income = 0;
                try {
                    income = d.calculateIncome();
                } catch (Exception ignored) {
                }
                writer.write(String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",%d,%.2f,\"%s\",%.2f",
                        d.getDesignerId(), d.getFullName(), d.getDateOfBirth(), d.getPhoneNumber(),
                        d.getSpecialization(), d.getPrimarySoftware(), d.getYearsOfExperience(),
                        d.getBaseSalary(), d.getDesignerType(), income));
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("Lỗi khi xuất CSV: " + e.getMessage());
            return false;
        }
    }
}