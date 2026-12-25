package test;

import service.DesignerDatabaseSync;
import util.DatabaseConnection;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class MySqlConnectionTest {
    private static final String TEST_ID = "__TEST_DB_01__";
    private static final String DATA_FILE = "designers.txt";

    public static void main(String[] args) {
        int passed = 0;
        int failed = 0;

        // 1. Kiem tra file du lieu designers.txt (chay doc lap ngay ca khi tat MySQL)
        try {
            List<String[]> rows = DesignerDatabaseSync.readValidLines(DATA_FILE);
            if (!rows.isEmpty()) {
                System.out.println("[PASS] File " + DATA_FILE + " hop le (" + rows.size() + " dong chuan 11 cot).");
                passed++;
            } else {
                System.out.println(
                        "[FAIL] File " + DATA_FILE + " trong hoac khong co dong nao dung chuan BRAND;/UIUX; 11 cot.");
                failed++;
            }
        } catch (IOException e) {
            System.out.println("[FAIL] Khong doc duoc " + DATA_FILE + ": " + e.getMessage());
            failed++;
        }

        // 2. Kiem tra nap Driver MySQL Connector/J
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("[PASS] Da nap driver com.mysql.cj.jdbc.Driver.");
            passed++;
        } catch (ClassNotFoundException e) {
            System.out.println("[FAIL] Thieu mysql-connector-j trong thu muc lib\\");
            failed++;
            printSummary(passed, failed);
            return;
        }

        // 3. Kiem tra ket noi MySQL tren XAMPP
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("[PASS] Ket noi thanh cong toi MySQL (designer_management).");
            passed++;

            // 4. Kiem tra bang designers ton tai
            try (PreparedStatement countPs = conn.prepareStatement("SELECT COUNT(*) FROM designers");
                    ResultSet rs = countPs.executeQuery()) {
                if (rs.next()) {
                    System.out.println("[PASS] Bang 'designers' ton tai (hien co " + rs.getInt(1) + " ban ghi).");
                    passed++;
                }
            }

            // 5. Kiem tra INSERT -> SELECT (UTF-8) -> UPDATE -> DELETE va tu don rac
            String insertSql = "INSERT INTO designers "
                    + "(id, designer_type, full_name, dob, phone, specialization, primary_tool, "
                    + "exp_years, base_salary, metric1, metric2) "
                    + "VALUES (?, 'UIUX', ?, '01/01/2003', '0900000000', 'Test UX', 'Figma', 1, 10000000, 1, 500000)";
            String selectSql = "SELECT full_name FROM designers WHERE id = ?";
            String updateSql = "UPDATE designers SET full_name = ? WHERE id = ?";
            String deleteSql = "DELETE FROM designers WHERE id = ?";

            try (PreparedStatement ins = conn.prepareStatement(insertSql)) {
                ins.setString(1, TEST_ID);
                ins.setString(2, "Nguyễn Test Kết Nối");
                int inserted = ins.executeUpdate();
                if (inserted == 1) {
                    System.out.println("[PASS] INSERT bang PreparedStatement thanh cong.");
                    passed++;
                } else {
                    System.out.println("[FAIL] INSERT khong tac dong dong nao.");
                    failed++;
                }
            }

            try (PreparedStatement upd = conn.prepareStatement(updateSql)) {
                upd.setString(1, "Nguyễn Test Cập Nhật");
                upd.setString(2, TEST_ID);
                int updated = upd.executeUpdate();
                if (updated == 1) {
                    System.out.println("[PASS] UPDATE bang PreparedStatement thanh cong.");
                    passed++;
                } else {
                    System.out.println("[FAIL] UPDATE that bai.");
                    failed++;
                }
            }

            try (PreparedStatement sel = conn.prepareStatement(selectSql)) {
                sel.setString(1, TEST_ID);
                try (ResultSet rs = sel.executeQuery()) {
                    if (rs.next() && "Nguyễn Test Cập Nhật".equals(rs.getString("full_name"))) {
                        System.out.println("[PASS] SELECT doc dung tieng Viet UTF-8: " + rs.getString("full_name"));
                        passed++;
                    } else {
                        System.out.println("[FAIL] SELECT sai du lieu hoac loi ma hoa UTF-8.");
                        failed++;
                    }
                }
            } finally {
                try (PreparedStatement del = conn.prepareStatement(deleteSql)) {
                    del.setString(1, TEST_ID);
                    del.executeUpdate();
                }
            }
            System.out.println("[PASS] DELETE da don sach ban ghi test.");
            passed++;

        } catch (SQLException e) {
            System.out.println("[FAIL] Loi MySQL (" + e.getErrorCode() + "): " + e.getMessage());
            System.out.println(
                    "  -> Goi y: Kiem tra XAMPP da Start MySQL (mau xanh) va da chay schema.sql tren phpMyAdmin.");
            failed++;
        }

        printSummary(passed, failed);
    }

    private static void printSummary(int passed, int failed) {
        System.out.println("----------------------------------------");
        System.out.println("KET QUA: " + passed + " PASS | " + failed + " FAIL");
    }
}
