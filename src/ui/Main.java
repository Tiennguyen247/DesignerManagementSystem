package ui;

import java.util.ArrayList;
import java.util.Scanner;
import model.BrandDesigner;
import model.Designer;
import model.UIUXDesigner;
import service.DesignerManager;

public class Main {
    private static DesignerManager designerManager = new DesignerManager();
    private static Scanner scanner = new Scanner(System.in);

    private static Designer inputDesignerInfo(int roleType) {
        int yearsOfExperience = 0;
        double baseSalary = 0;

        System.out.print("Enter Designer ID: ");
        String designerId = scanner.nextLine();

        System.out.print("Enter Full Name: ");
        String fullName = scanner.nextLine();

        System.out.print("Enter Date of Birth (dd/MM/yyyy): ");
        String dateOfBirth = scanner.nextLine();

        System.out.print("Enter Phone Number: ");
        String phoneNumber = scanner.nextLine();

        System.out.print("Enter Specialization: ");
        String specialization = scanner.nextLine();

        System.out.print("Enter Primary Software (e.g., Figma, Illustrator): ");
        String primarySoftware = scanner.nextLine();

        while (true) {
            try {
                System.out.print("Enter Years of Experience: ");
                yearsOfExperience = Integer.parseInt(scanner.nextLine());
                if (yearsOfExperience < 0) {
                    System.out.println("Error: Years of experience must be >= 0!");
                    continue;
                }

                System.out.print("Enter Base Salary: ");
                baseSalary = Double.parseDouble(scanner.nextLine());
                if (baseSalary <= 0) {
                    System.out.println("Error: Base salary must be > 0!");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number!");
            }
        }

        if (roleType == 1) {
            int publicationsCount = 0;
            double bonusPerPublication = 0;
            while (true) {
                try {
                    System.out.print("Enter Publications Count: ");
                    publicationsCount = Integer.parseInt(scanner.nextLine());
                    System.out.print("Enter Bonus per Publication: ");
                    bonusPerPublication = Double.parseDouble(scanner.nextLine());
                    if (publicationsCount < 0 || bonusPerPublication < 0) {
                        System.out.println("Error: Values must be >= 0!");
                        continue;
                    }
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Error: Please enter a valid number!");
                }
            }
            return new BrandDesigner(designerId, fullName, dateOfBirth, phoneNumber,
                    specialization, primarySoftware, yearsOfExperience, baseSalary,
                    publicationsCount, bonusPerPublication);
        } else {
            int appWebProjectsCount = 0;
            double uxResearchAllowance = 0;
            while (true) {
                try {
                    System.out.print("Enter App/Web Projects Count: ");
                    appWebProjectsCount = Integer.parseInt(scanner.nextLine());
                    System.out.print("Enter UX Research Allowance: ");
                    uxResearchAllowance = Double.parseDouble(scanner.nextLine());
                    if (appWebProjectsCount < 0 || uxResearchAllowance < 0) {
                        System.out.println("Error: Values must be >= 0!");
                        continue;
                    }
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Error: Please enter a valid number!");
                }
            }
            return new UIUXDesigner(designerId, fullName, dateOfBirth, phoneNumber,
                    specialization, primarySoftware, yearsOfExperience, baseSalary,
                    appWebProjectsCount, uxResearchAllowance);
        }
    }

    private static void displayMenu() {
        System.out.println("\n--- DESIGNER MANAGEMENT SYSTEM ---");
        System.out.println("1. Add Designer");
        System.out.println("2. Display All Designers");
        System.out.println("3. Update Designer");
        System.out.println("4. Delete Designer");
        System.out.println("5. Search Designer by Name");
        System.out.println("6. Sort Designers by Income (Descending)");
        System.out.println("7. Demonstrate Actions (Draw & Design Tool)");
        System.out.println("0. Exit");
    }

    public static void main(String[] args) {
        int choice;
        designerManager.loadFromFile("designers.txt");
        do {
            displayMenu();
            System.out.print("Select an option: ");
            try {
                choice = Integer.parseInt(scanner.nextLine());
                switch (choice) {
                    case 1:
                        System.out.print("Select Role (1. Brand Designer | 2. UI/UX Designer): ");
                        int roleType = Integer.parseInt(scanner.nextLine().trim());
                        if (roleType != 1 && roleType != 2) {
                            System.out.println("Invalid designer role!");
                            break;
                        }
                        Designer designer = inputDesignerInfo(roleType);
                        if (designerManager.addDesigner(designer)) {
                            System.out.println("Designer added successfully!");
                        } else {
                            System.out.println("Designer ID already exists. Failed to add!");
                        }
                        break;
                    case 2:
                        ArrayList<Designer> list = designerManager.getDesignerList();
                        if (list.isEmpty()) {
                            System.out.println("Designer list is empty.");
                        } else {
                            for (Designer d : list) {
                                d.displayInfo();
                            }
                        }
                        break;
                    case 3:
                        System.out.print("Enter Designer ID to update: ");
                        String updateId = scanner.nextLine().trim();
                        if (designerManager.searchById(updateId) == null) {
                            System.out.println("Designer not found with this ID.");
                            break;
                        }
                        System.out.print("Select New Role (1. Brand Designer | 2. UI/UX Designer): ");
                        int newRole = Integer.parseInt(scanner.nextLine().trim());
                        if (newRole != 1 && newRole != 2) {
                            System.out.println("Invalid designer role!");
                            break;
                        }
                        Designer updated = inputDesignerInfo(newRole);
                        updated.setDesignerId(updateId);
                        if (designerManager.updateDesigner(updateId, updated)) {
                            System.out.println("Designer updated successfully!");
                        }
                        break;
                    case 4:
                        System.out.print("Enter Designer ID to delete: ");
                        String deleteId = scanner.nextLine().trim();
                        if (designerManager.deleteDesigner(deleteId)) {
                            System.out.println("Designer deleted successfully!");
                        } else {
                            System.out.println("Designer not found with this ID.");
                        }
                        break;
                    case 5:
                        System.out.print("Enter search keyword: ");
                        String keyword = scanner.nextLine();
                        ArrayList<Designer> results = designerManager.searchByName(keyword);
                        if (results.isEmpty()) {
                            System.out.println("No designers found matching that name.");
                        } else {
                            for (Designer d : results) {
                                d.displayInfo();
                            }
                        }
                        break;
                    case 6:
                        designerManager.sortByIncomeDescending();
                        System.out.println("Designers sorted by net income (descending):");
                        for (Designer d : designerManager.getDesignerList()) {
                            d.displayInfo();
                        }
                        break;
                    case 7:
                        ArrayList<Designer> activeList = designerManager.getDesignerList();
                        if (activeList.isEmpty()) {
                            System.out.println("Designer list is empty.");
                        } else {
                            for (Designer d : activeList) {
                                System.out.println(d.draw());
                                System.out.println(d.useDesignTool());
                            }
                        }
                        break;
                    case 0:
                        designerManager.saveToFile("designers.txt");
                        System.out.println("Exiting program.");
                        scanner.close();
                        return;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid integer!");
                choice = -1;
            }
        } while (choice != 0);
    }
}