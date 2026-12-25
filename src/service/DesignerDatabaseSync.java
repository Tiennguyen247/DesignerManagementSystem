package service;

import util.DatabaseConnection;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DesignerDatabaseSync {

    public static List<String[]> readValidLines(String textFilePath) throws IOException {
        List<String[]> rows = new ArrayList<>();
        File file = new File(textFilePath);
        if (!file.exists()) {
            return rows;
        }
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            boolean firstLine = true;
            while ((line = br.readLine()) != null) {
                if (firstLine) {
                    line = line.replace("\uFEFF", "");
                    firstLine = false;
                }
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split(";");
                if (parts.length != 11) {
                    continue;
                }
                String type = parts[0].trim().toUpperCase();
                if (!type.equals("BRAND") && !type.equals("UIUX")) {
                    continue;
                }
                parts[0] = type;
                rows.add(parts);
            }
        }
        return rows;
    }

    /** Dong bo toan bo noi dung designers.txt xuong bang designers trong MySQL. */
    public static int syncTextFileToMySQL(String textFilePath) throws IOException, SQLException {
        List<String[]> rows = readValidLines(textFilePath);
        String deleteSql = "DELETE FROM designers";
        String insertSql = "INSERT INTO designers "
                + "(id, designer_type, full_name, dob, phone, specialization, primary_tool, "
                + "exp_years, base_salary, metric1, metric2) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement deletePs = conn.prepareStatement(deleteSql);
                    PreparedStatement insertPs = conn.prepareStatement(insertSql)) {

                deletePs.executeUpdate();
                int count = 0;
                for (String[] p : rows) {
                    insertPs.setString(1, p[1].trim());
                    insertPs.setString(2, p[0].trim());
                    insertPs.setString(3, p[2].trim());
                    insertPs.setString(4, p[3].trim());
                    insertPs.setString(5, p[4].trim());
                    insertPs.setString(6, p[5].trim());
                    insertPs.setString(7, p[6].trim());
                    insertPs.setInt(8, Integer.parseInt(p[7].trim()));
                    insertPs.setDouble(9, Double.parseDouble(p[8].trim()));
                    insertPs.setInt(10, Integer.parseInt(p[9].trim()));
                    insertPs.setDouble(11, Double.parseDouble(p[10].trim()));
                    insertPs.addBatch();
                    count++;
                }
                insertPs.executeBatch();
                conn.commit();
                return count;
            } catch (Exception ex) {
                conn.rollback();
                if (ex instanceof SQLException) {
                    throw (SQLException) ex;
                }
                throw new SQLException("Loi du lieu khi dong bo len MySQL: " + ex.getMessage(), ex);
            }
        }
    }

    /** Xuat du lieu tu MySQL ra designers.txt (khong ghi de neu bang dang rong). */
    public static int exportMySQLToTextFile(String textFilePath) throws IOException, SQLException {
        String sql = "SELECT designer_type, id, full_name, dob, phone, specialization, "
                + "primary_tool, exp_years, base_salary, metric1, metric2 FROM designers ORDER BY id";

        List<String> lines = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String line = String.join(";",
                        rs.getString("designer_type"),
                        rs.getString("id"),
                        rs.getString("full_name"),
                        rs.getString("dob"),
                        rs.getString("phone"),
                        rs.getString("specialization"),
                        rs.getString("primary_tool"),
                        String.valueOf(rs.getInt("exp_years")),
                        String.valueOf(rs.getDouble("base_salary")),
                        String.valueOf(rs.getInt("metric1")),
                        String.valueOf(rs.getDouble("metric2")));
                lines.add(line);
            }
        }

        if (lines.isEmpty()) {
            return 0;
        }

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(textFilePath), StandardCharsets.UTF_8))) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
        }
        return lines.size();
    }
}
