package test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import model.BrandDesigner;
import model.Designer;
import model.UIUXDesigner;
import service.IManagement;
import service.Management;
import util.Formatter;
import util.ValidationResult;
import util.Validator;

public class DesignerTestRunner {
    private static int passed = 0;
    private static int failed = 0;

    private static void assertTrue(boolean condition, String testName) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + testName);
        } else {
            failed++;
            System.err.println("[FAIL] " + testName);
        }
    }

    private static void assertEqualsDouble(double expected, double actual, double delta, String testName) {
        if (Math.abs(expected - actual) <= delta) {
            passed++;
            System.out.println("[PASS] " + testName);
        } else {
            failed++;
            System.err.println("[FAIL] " + testName + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    public static void main(String[] args) {
        System.out.println("=== RUNNING DESIGNER MANAGEMENT TESTS ===");

        try {
            BrandDesigner bd = new BrandDesigner(
                    "BD01", "Alice Nguyen", "12/05/1999", "0912345678",
                    "Brand Identity", "Illustrator", 3, 12000000, 4, 800000);
            assertEqualsDouble(15200000.0, bd.calculateIncome(), 0.001, "BrandDesigner calculateIncome()");
            assertTrue(bd.draw().toLowerCase().contains("brand") || bd.draw().toLowerCase().contains("sketch"),
                    "BrandDesigner draw() returns brand sketching action");
            assertTrue(bd.useDesignTool().contains("Illustrator"),
                    "BrandDesigner useDesignTool() uses primarySoftware");

            UIUXDesigner ud = new UIUXDesigner(
                    "UX01", "Bob Tran", "20/08/1998", "0987654321",
                    "Product Design", "Figma", 4, 15000000, 2, 2000000);
            assertEqualsDouble(20000000.0, ud.calculateIncome(), 0.001, "UIUXDesigner calculateIncome()");
            assertTrue(ud.draw().toLowerCase().contains("wireframe") || ud.draw().toLowerCase().contains("flow"),
                    "UIUXDesigner draw() returns wireframe/flow action");
            assertTrue(ud.useDesignTool().contains("Figma"),
                    "UIUXDesigner useDesignTool() uses Figma");

            BrandDesigner invalidBrand = new BrandDesigner(
                    "BD_ERR", "Invalid", "01/01/2000", "0900000000",
                    "Branding", "Photoshop", 1, -5000000, 1, 500000);
            boolean threwException = false;
            try {
                invalidBrand.calculateIncome();
            } catch (IllegalArgumentException ex) {
                threwException = true;
            }
            assertTrue(threwException, "Negative baseSalary throws IllegalArgumentException");

            IManagement manager = new Management();
            assertTrue(manager.addDesigner(bd), "Add BrandDesigner");
            assertTrue(manager.addDesigner(ud), "Add UIUXDesigner");
            assertTrue(!manager.addDesigner(bd), "Reject duplicate Designer ID");

            List<Designer> searchResults = manager.searchByName("bob");
            assertTrue(searchResults.size() == 1 && searchResults.get(0).getDesignerId().equals("UX01"),
                    "Search designer by name (case-insensitive)");

            manager.sortByIncomeDescending();
            assertTrue(manager.getAllDesigners().get(0).getDesignerId().equals("UX01"),
                    "Sort designers by income descending");

            ValidationResult validRes = Validator.validateBasicInfo(
                    "BD02", "Charlie Le", "02/03/2001", "0911223344", "Packaging", "Illustrator");
            assertTrue(validRes.isValid(), "Validator accepts valid basic info");

            ValidationResult invalidRes = Validator.validateMetricsAndSalary(
                    "-1", "10000000", "2", "500000", true);
            assertTrue(!invalidRes.isValid(), "Validator rejects negative years of experience");

            assertTrue(Formatter.formatCurrency(12500000).contains("12,500,000"),
                    "Formatter formats currency cleanly");

            File tempDir = new File("build_test_tmp");
            if (!tempDir.exists()) {
                tempDir.mkdirs();
            }

            // Kiểm thử file văn bản
            File txtFile = new File(tempDir, "test_designers.txt");
            assertTrue(manager.saveToTextFile(txtFile.getAbsolutePath()), "Save designers to text file");

            IManagement loadedTextManager = new Management();
            assertTrue(loadedTextManager.loadFromTextFile(txtFile.getAbsolutePath())
                    && loadedTextManager.getAllDesigners().size() == 2,
                    "Load saved designers from text file");

            // Kiểm thử file nhị phân
            File binFile = new File(tempDir, "test_designers.bin");
            assertTrue(manager.saveToBinaryFile(binFile.getAbsolutePath()), "Save designers to binary file");

            IManagement loadedBinManager = new Management();
            assertTrue(loadedBinManager.loadFromBinaryFile(binFile.getAbsolutePath())
                    && loadedBinManager.getAllDesigners().size() == 2,
                    "Load saved designers from binary file");

            // Kiểm thử xuất CSV
            File csvFile = new File(tempDir, "test_designers.csv");
            boolean exported = loadedTextManager.exportToCSV(csvFile.getAbsolutePath(),
                    loadedTextManager.getAllDesigners());
            assertTrue(exported && csvFile.exists(), "Export designers to CSV");
            List<String> csvLines = Files.readAllLines(csvFile.toPath(), StandardCharsets.UTF_8);
            assertTrue(csvLines.size() == 3, "CSV contains header + 2 designer rows");

            txtFile.delete();
            binFile.delete();
            csvFile.delete();
            tempDir.delete();
        } catch (Exception e) {
            failed++;
            System.err.println("[FAIL] Unexpected test error: " + e.getMessage());
        }

        System.out.println("\nSummary: " + passed + " passed, " + failed + " failed.");
    }
}