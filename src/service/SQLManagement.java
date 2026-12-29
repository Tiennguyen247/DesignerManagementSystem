package service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import model.BrandDesigner;
import model.Designer;
import model.UIUXDesigner;
import util.DatabaseConnection;

public class SQLManagement implements IManagement {
    private final Management fileHelper = new Management();
    private boolean sortByIncomeDesc = false;

    @Override
    public void createNewList(List<Designer> list) {
        sortByIncomeDesc = false;
        replaceAllInDb(list);
    }

    @Override
    public boolean addDesigner(Designer d) {
        String sql = "INSERT INTO designers "
                + "(ID, Name, dateOfBirth, phoneNumber, specialization, software, numberOfProduct, salary) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getDesignerId());
            ps.setString(2, d.getFullName());
            ps.setString(3, d.getDateOfBirth());
            ps.setString(4, d.getPhoneNumber());
            ps.setString(5, d.getSpecialization());
            ps.setString(6, d.getPrimarySoftware());
            ps.setInt(7, getNumberOfProduct(d));
            ps.setDouble(8, d.getBaseSalary());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[SQL ERROR] addDesigner: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updateDesigner(String id, Designer d) {
        String sql = "UPDATE designers SET Name=?, dateOfBirth=?, phoneNumber=?, "
                + "specialization=?, software=?, numberOfProduct=?, salary=? WHERE ID=?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getFullName());
            ps.setString(2, d.getDateOfBirth());
            ps.setString(3, d.getPhoneNumber());
            ps.setString(4, d.getSpecialization());
            ps.setString(5, d.getPrimarySoftware());
            ps.setInt(6, getNumberOfProduct(d));
            ps.setDouble(7, d.getBaseSalary());
            ps.setString(8, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[SQL ERROR] updateDesigner: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean removeDesignerById(String id) {
        String sql = "DELETE FROM designers WHERE ID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[SQL ERROR] removeDesignerById: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Designer findById(String id) {
        String sql = "SELECT * FROM designers WHERE ID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[SQL ERROR] findById: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Designer> searchByName(String keyword) {
        List<Designer> list = new ArrayList<>();
        String sql = "SELECT * FROM designers WHERE LOWER(Name) LIKE ? ORDER BY ID";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword.toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[SQL ERROR] searchByName: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Designer> getAllDesigners() {
        List<Designer> list = new ArrayList<>();
        String sql = "SELECT * FROM designers ORDER BY ID";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("[SQL ERROR] getAllDesigners: " + e.getMessage());
        }
        if (sortByIncomeDesc) {
            list.sort(Comparator.comparingDouble((Designer d) -> {
                try {
                    return d.calculateIncome();
                } catch (Exception e) {
                    return 0.0;
                }
            }).reversed());
        }
        return list;
    }

    @Override
    public void printAllDesigners() {
        List<Designer> list = getAllDesigners();
        if (list.isEmpty()) {
            System.out.println("Danh sach trong.");
            return;
        }
        for (Designer d : list) {
            d.displayInfo();
        }
    }

    @Override
    public void sortByIncomeDescending() {
        sortByIncomeDesc = true;
    }

    @Override
    public boolean saveToTextFile(String path) {
        fileHelper.createNewList(getAllDesigners());
        return fileHelper.saveToTextFile(path);
    }

    @Override
    public boolean loadFromTextFile(String path) {
        if (!fileHelper.loadFromTextFile(path)) {
            return false;
        }
        sortByIncomeDesc = false;
        return replaceAllInDb(fileHelper.getAllDesigners());
    }

    @Override
    public boolean saveToBinaryFile(String path) {
        fileHelper.createNewList(getAllDesigners());
        return fileHelper.saveToBinaryFile(path);
    }

    @Override
    public boolean loadFromBinaryFile(String path) {
        if (!fileHelper.loadFromBinaryFile(path)) {
            return false;
        }
        sortByIncomeDesc = false;
        return replaceAllInDb(fileHelper.getAllDesigners());
    }

    @Override
    public boolean exportToCSV(String path, List<Designer> list) {
        return fileHelper.exportToCSV(path, list);
    }

    private int getNumberOfProduct(Designer d) {
        if (d instanceof BrandDesigner bd) {
            return bd.getPublicationsCount();
        }
        if (d instanceof UIUXDesigner ud) {
            return ud.getAppWebProjectsCount();
        }
        return 0;
    }

    private boolean replaceAllInDb(List<Designer> list) {
        String deleteSql = "DELETE FROM designers";
        String insertSql = "INSERT INTO designers "
                + "(ID, Name, dateOfBirth, phoneNumber, specialization, software, numberOfProduct, salary) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement delPs = conn.prepareStatement(deleteSql);
                    PreparedStatement insPs = conn.prepareStatement(insertSql)) {
                delPs.executeUpdate();
                for (Designer d : list) {
                    insPs.setString(1, d.getDesignerId());
                    insPs.setString(2, d.getFullName());
                    insPs.setString(3, d.getDateOfBirth());
                    insPs.setString(4, d.getPhoneNumber());
                    insPs.setString(5, d.getSpecialization());
                    insPs.setString(6, d.getPrimarySoftware());
                    insPs.setInt(7, getNumberOfProduct(d));
                    insPs.setDouble(8, d.getBaseSalary());
                    insPs.addBatch();
                }
                insPs.executeBatch();
                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                System.err.println("[SQL ERROR] replaceAllInDb: " + ex.getMessage());
                return false;
            }
        } catch (SQLException e) {
            System.err.println("[SQL ERROR] replaceAllInDb: " + e.getMessage());
            return false;
        }
    }

    private Designer mapRow(ResultSet rs) throws SQLException {
        String id = rs.getString("ID");
        String name = rs.getString("Name");
        String dob = rs.getString("dateOfBirth");
        String phone = rs.getString("phoneNumber");
        String spec = rs.getString("specialization");
        String software = rs.getString("software");
        int products = rs.getInt("numberOfProduct");
        double salary = rs.getDouble("salary");

        String upperId = id == null ? "" : id.toUpperCase();
        String upperSpec = spec == null ? "" : spec.toUpperCase();
        if (upperId.startsWith("UX") || upperSpec.contains("UI") || upperSpec.contains("UX")) {
            return new UIUXDesigner(id, name, dob, phone, spec, software, 0, salary, products, 0);
        }
        return new BrandDesigner(id, name, dob, phone, spec, software, 0, salary, products, 0);
    }
}
