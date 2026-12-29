package ui;

import java.util.ArrayList;
import java.util.Scanner;
import model.BrandDesigner;
import model.Designer;
import model.UIUXDesigner;
import service.IManagement;
import service.Management;

public class MainConsole {
    private static final String DATA_FILE = "designers.txt";
    private final IManagement management = new Management();
    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        new MainConsole().start();
    }

    public void start() {
        while (true) {
            System.out.println(
                    "\n1. Add  2. Update  3. Delete  4. Refresh  5. Save  6. Load  7. Print  0. Exit");
            System.out.print("Choose: ");
            switch (scanner.nextLine().trim()) {
                case "1" -> System.out.println(management.loadFromTextFile(DATA_FILE)
                        ? "Loaded from " + DATA_FILE
                        : "Load failed.");
                case "2" -> management.printAllDesigners();
                case "3" -> System.out.println(management.saveToTextFile(DATA_FILE)
                        ? "Saved to " + DATA_FILE
                        : "Save failed.");
                case "4" -> {
                    Designer d = inputDesigner(null);
                    if (d != null) {
                        System.out.println(management.addDesigner(d) ? "Added!" : "ID already exists.");
                    }
                }
                case "5" -> {
                    System.out.print("ID to update: ");
                    String id = scanner.nextLine().trim();
                    if (management.findById(id) == null) {
                        System.out.println("ID not found.");
                    } else {
                        Designer d = inputDesigner(id);
                        if (d != null) {
                            System.out.println(management.updateDesigner(id, d) ? "Updated!" : "Update failed.");
                        }
                    }
                }
                case "6" -> {
                    System.out.print("ID to delete: ");
                    System.out.println(management.removeDesignerById(scanner.nextLine().trim())
                            ? "Deleted!"
                            : "ID not found.");
                }
                case "7" -> {
                    management.createNewList(new ArrayList<>());
                    System.out.println("Cleared list.");
                }
                case "0" -> {
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private Designer inputDesigner(String fixedId) {
        try {
            System.out.print("Role (1: Brand, 2: UI/UX): ");
            String role = scanner.nextLine().trim();
            String id = fixedId != null ? fixedId : ask("ID: ");
            String name = ask("Name: ");
            String dob = ask("Birthday: ");
            String phone = ask("Phone Number: ");
            String spec = ask("Specialization: ");
            String software = ask("Software: ");
            int products = Integer.parseInt(ask("Product Count: "));
            double salary = Double.parseDouble(ask("Salary: "));
            if ("1".equals(role)) {
                return new BrandDesigner(id, name, dob, phone, spec, software, 0, salary, products, 0);
            }
            return new UIUXDesigner(id, name, dob, phone, spec, software, 0, salary, products, 0);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid input: " + e.getMessage());
            return null;
        }
    }

    private String ask(String label) {
        System.out.print(label);
        return scanner.nextLine().trim();
    }
}
