package ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import model.BrandDesigner;
import model.Designer;
import model.UIUXDesigner;
import service.IManagement;
import service.Management;
import service.DesignerDatabaseSync;
import util.DatabaseConnection;

public class MainConsole {
    private static final String DEFAULT_TEXT_FILE = "designers.txt";
    private static final String DEFAULT_BIN_FILE = "designers.bin";

    private final IManagement management;
    private final Scanner scanner;

    public MainConsole() {
        this(new Management(), new Scanner(System.in));
    }

    public MainConsole(IManagement management, Scanner scanner) {
        this.management = management;
        this.scanner = scanner;
    }

    public static void main(String[] args) {
        new MainConsole().start();
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> handleCreateNewList();
                case "2" -> handleAddDesigner();
                case "3" -> handleRemoveDesigner();
                case "4" -> management.printAllDesigners();
                case "5" -> handleFindOrSearch();
                case "6" -> {
                    management.sortByIncomeDescending();
                    System.out.println("List sorted by income in descending order.");
                }
                case "7" -> handleSaveText();
                case "8" -> handleLoadText();
                case "9" -> handleSaveBinary();
                case "10" -> handleLoadBinary();
                case "11" -> handleTriggerDesignActions();
                case "0" -> {
                    running = false;
                    System.out.println("Exiting console program.");
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\nDESIGNER MANAGEMENT CONSOLE");
        System.out.println("1. Create new list");
        System.out.println("2. Add designer to list");
        System.out.println("3. Remove designer by ID");
        System.out.println("4. Print list to screen");
        System.out.println("5. Search by ID or name");
        System.out.println("6. Sort by income descending");
        System.out.println("7. Write list to text file (" + DEFAULT_TEXT_FILE + ")");
        System.out.println("8. Load list from text file (" + DEFAULT_TEXT_FILE + ")");
        System.out.println("9. Write list to binary file (" + DEFAULT_BIN_FILE + ")");
        System.out.println("10. Load list from binary file (" + DEFAULT_BIN_FILE + ")");
        System.out.println("11. Trigger draw() & useDesignTool() by ID");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private void handleCreateNewList() {
        int count = readInt("Enter the number of designers to create: ");
        if (count < 0) {
            System.out.println("The count cannot be negative.");
            return;
        }
        List<Designer> newList = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            System.out.println("--- Enter designer " + (i + 1) + " ---");
            Designer d = inputDesigner();
            if (d != null) {
                newList.add(d);
            }
        }
        management.createNewList(newList);
        System.out.println("New list updated (" + management.getAllDesigners().size() + " items).");
    }

    private void handleAddDesigner() {
        Designer d = inputDesigner();
        if (d == null) {
            return;
        }
        if (management.addDesigner(d)) {
            System.out.println("Designer added successfully.");
        } else {
            System.out.println("Failed to add designer (ID might already exist or data is invalid).");
        }
    }

    private void handleRemoveDesigner() {
        System.out.print("Enter ID to remove: ");
        String id = scanner.nextLine().trim();
        if (management.removeDesignerById(id)) {
            System.out.println("Designer with ID " + id + " has been removed.");
        } else {
            System.out.println("Designer with ID " + id + " not found.");
        }
    }

    private void handleFindOrSearch() {
        System.out.print("Search by (1) ID or (2) Name? ");
        String mode = scanner.nextLine().trim();
        if ("1".equals(mode)) {
            System.out.print("Enter ID: ");
            Designer found = management.findById(scanner.nextLine().trim());
            if (found != null) {
                found.displayInfo();
            } else {
                System.out.println("Designer not found.");
            }
        } else {
            System.out.print("Enter name keyword: ");
            List<Designer> matches = management.searchByName(scanner.nextLine().trim());
            if (matches.isEmpty()) {
                System.out.println("No matching designers found.");
            } else {
                for (Designer d : matches) {
                    d.displayInfo();
                }
            }
        }
    }

    private void handleSaveText() {
        System.out.print("Enter text file path (Press Enter to use " + DEFAULT_TEXT_FILE + "): ");
        String path = scanner.nextLine().trim();
        if (path.isEmpty()) {
            path = DEFAULT_TEXT_FILE;
        }
        if (management.saveToTextFile(path)) {
            System.out.println("Successfully wrote text file: " + path);
            if (DatabaseConnection.isAvailable()) {
                try {
                    int synced = DesignerDatabaseSync.syncTextFileToMySQL(path);
                    System.out.println("[INFO] Da dong bo " + synced + " ban ghi xuong MySQL.");
                } catch (Exception e) {
                    System.out.println("[WARN] Da luu file nhung loi dong bo MySQL: " + e.getMessage());
                }
            } else {
                System.out.println("[WARN] MySQL chua bat -> chi luu vao file: " + path);
            }
        }
    }

    private void handleLoadText() {
        System.out.print("Enter text file path (Press Enter to use " + DEFAULT_TEXT_FILE + "): ");
        String path = scanner.nextLine().trim();
        if (path.isEmpty()) {
            path = DEFAULT_TEXT_FILE;
        }
        if (DatabaseConnection.isAvailable()) {
            try {
                int dbRows = DesignerDatabaseSync.exportMySQLToTextFile(path);
                if (dbRows > 0) {
                    System.out.println("[INFO] Da tai " + dbRows + " ban ghi tu MySQL.");
                } else {
                    int pushed = DesignerDatabaseSync.syncTextFileToMySQL(path);
                    System.out.println("[INFO] Bang MySQL rong -> da nap san " + pushed + " ban ghi tu " + path);
                }
            } catch (Exception e) {
                System.out.println("[WARN] Loi MySQL, tiep tuc doc tu file: " + e.getMessage());
            }
        } else {
            System.out.println("[WARN] MySQL chua bat -> chay che do File (" + path + ").");
        }
        if (management.loadFromTextFile(path)) {
            System.out.println("Successfully loaded list from text file: " + path);
        }
    }

    private void handleSaveBinary() {
        System.out.print("Enter binary file path (Press Enter to use " + DEFAULT_BIN_FILE + "): ");
        String path = scanner.nextLine().trim();
        if (path.isEmpty()) {
            path = DEFAULT_BIN_FILE;
        }
        if (management.saveToBinaryFile(path)) {
            System.out.println("Successfully wrote binary file: " + path);
        }
    }

    private void handleLoadBinary() {
        System.out.print("Enter binary file path (Press Enter to use " + DEFAULT_BIN_FILE + "): ");
        String path = scanner.nextLine().trim();
        if (path.isEmpty()) {
            path = DEFAULT_BIN_FILE;
        }
        if (management.loadFromBinaryFile(path)) {
            System.out.println("Successfully loaded list from binary file: " + path);
        }
    }

    private void handleTriggerDesignActions() {
        System.out.print("Enter designer ID: ");
        String id = scanner.nextLine().trim();
        Designer d = management.findById(id);
        if (d == null) {
            System.out.println("Designer not found with ID: " + id);
            return;
        }
        System.out.println("draw() -> " + d.draw());
        System.out.println("useDesignTool() -> " + d.useDesignTool());
    }

    private Designer inputDesigner() {
        System.out.print("Enter designer type (1: BrandDesigner, 2: UIUXDesigner): ");
        String type = scanner.nextLine().trim();
        if (!"1".equals(type) && !"2".equals(type)) {
            System.out.println("Invalid designer type.");
            return null;
        }

        System.out.print("ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Full name: ");
        String fullName = scanner.nextLine().trim();
        System.out.print("Date of birth: ");
        String dob = scanner.nextLine().trim();
        System.out.print("Phone number: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Specialization: ");
        String specialization = scanner.nextLine().trim();
        System.out.print("Primary software: ");
        String primarySoftware = scanner.nextLine().trim();
        int yearsExp = readInt("Years of experience: ");
        double baseSalary = readDouble("Lương cơ bản: ");

        if ("1".equals(type)) {
            int publications = readInt("Number of publications: ");
            double bonusPerPub = readDouble("Bonus per publication: ");
            return new BrandDesigner(
                    id, fullName, dob, phone, specialization, primarySoftware,
                    yearsExp, baseSalary, publications, bonusPerPub);
        } else {
            int appWebProjects = readInt("Number of App/Web projects: ");
            double uxAllowance = readDouble("UX research allowance: ");
            return new UIUXDesigner(
                    id, fullName, dob, phone, specialization, primarySoftware,
                    yearsExp, baseSalary, appWebProjects, uxAllowance);
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim();
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim();
            try {
                return Double.parseDouble(raw);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid decimal number.");
            }
        }
    }
}