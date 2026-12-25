package ui;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.BrandDesigner;
import model.Designer;
import model.UIUXDesigner;
import service.IManagement;
import service.Management;
import service.DesignerDatabaseSync;
import util.DatabaseConnection;
import util.Formatter;
import util.ValidationResult;
import util.Validator;

public class MainFrame extends JFrame {
    private static final String DATA_FILE = "designers.txt";

    private IManagement designerManager;
    private List<Designer> currentList;

    private JTextField txtDesignerId, txtFullName, txtDateOfBirth, txtPhoneNumber,
            txtSpecialization, txtPrimarySoftware, txtYearsExp, txtBaseSalary,
            txtMetric1, txtMetric2, txtSearch;
    private JLabel lblMetric1, lblMetric2, lblSummary;
    private JComboBox<String> cboRole;
    private JTable tblDesigners;
    private DefaultTableModel tableModel;
    private JButton btnAdd, btnUpdate, btnDelete, btnSearch, btnShowAll,
            btnSortIncome, btnSaveFile, btnLoadFile, btnExportCsv, btnClear, btnActionDemo;

    public MainFrame() {
        designerManager = new Management();
        currentList = designerManager.getAllDesigners();

        initComponents();
        loadInitialData();
    }

    private void initComponents() {
        setTitle("Designer Management System");
        setSize(1260, 740);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (designerManager.saveToTextFile(DATA_FILE)) {
                    System.out.println("[INFO] " + syncToMySqlAfterSave());
                }
                dispose();
                System.exit(0);
            }
        });

        JPanel pnlForm = new JPanel(new GridLayout(6, 4, 10, 8));
        pnlForm.setBorder(BorderFactory.createTitledBorder("Designer Information"));

        txtDesignerId = new JTextField();
        txtFullName = new JTextField();
        txtDateOfBirth = new JTextField();
        txtPhoneNumber = new JTextField();
        txtSpecialization = new JTextField();
        txtPrimarySoftware = new JTextField();
        txtYearsExp = new JTextField();
        txtBaseSalary = new JTextField();
        cboRole = new JComboBox<>(new String[] { "Brand Designer", "UI/UX Designer" });
        txtMetric1 = new JTextField();
        txtMetric2 = new JTextField();

        lblMetric1 = new JLabel("Publications Count:");
        lblMetric2 = new JLabel("Bonus / Publication:");

        pnlForm.add(new JLabel("Designer ID:"));
        pnlForm.add(txtDesignerId);
        pnlForm.add(new JLabel("Full Name:"));
        pnlForm.add(txtFullName);

        pnlForm.add(new JLabel("Date of Birth:"));
        pnlForm.add(txtDateOfBirth);
        pnlForm.add(new JLabel("Phone Number:"));
        pnlForm.add(txtPhoneNumber);

        pnlForm.add(new JLabel("Specialization:"));
        pnlForm.add(txtSpecialization);
        pnlForm.add(new JLabel("Primary Software:"));
        pnlForm.add(txtPrimarySoftware);

        pnlForm.add(new JLabel("Years of Experience:"));
        pnlForm.add(txtYearsExp);
        pnlForm.add(new JLabel("Base Salary:"));
        pnlForm.add(txtBaseSalary);

        pnlForm.add(new JLabel("Designer Role:"));
        pnlForm.add(cboRole);
        pnlForm.add(lblMetric1);
        pnlForm.add(txtMetric1);

        pnlForm.add(lblMetric2);
        pnlForm.add(txtMetric2);
        pnlForm.add(new JLabel(""));
        pnlForm.add(new JLabel(""));

        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        txtSearch = new JTextField(25);
        btnSearch = new JButton("Search by Name");
        btnShowAll = new JButton("Show All");
        btnSortIncome = new JButton("Sort by Income");
        btnActionDemo = new JButton("Draw & Tool");

        pnlSearch.add(new JLabel("Search Name:"));
        pnlSearch.add(txtSearch);
        pnlSearch.add(btnSearch);
        pnlSearch.add(btnShowAll);
        pnlSearch.add(btnSortIncome);
        pnlSearch.add(btnActionDemo);

        JPanel pnlTop = new JPanel(new BorderLayout(5, 5));
        pnlTop.add(pnlForm, BorderLayout.CENTER);
        pnlTop.add(pnlSearch, BorderLayout.SOUTH);
        add(pnlTop, BorderLayout.NORTH);

        String[] columns = {
                "ID", "Full Name", "Date of Birth", "Phone", "Specialization",
                "Primary Tool", "Exp (Yrs)", "Base Salary", "Role",
                "Metric 1", "Metric 2", "Net Income"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblDesigners = new JTable(tableModel);
        tblDesigners.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tblDesigners), BorderLayout.CENTER);

        JPanel pnlBottom = new JPanel(new BorderLayout(5, 5));

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        btnAdd = new JButton("Add");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnClear = new JButton("Clear");
        btnSaveFile = new JButton("Save File");
        btnLoadFile = new JButton("Load File");
        btnExportCsv = new JButton("Export CSV");

        pnlButtons.add(btnAdd);
        pnlButtons.add(btnUpdate);
        pnlButtons.add(btnDelete);
        pnlButtons.add(btnClear);
        pnlButtons.add(btnSaveFile);
        pnlButtons.add(btnLoadFile);
        pnlButtons.add(btnExportCsv);

        lblSummary = new JLabel(Formatter.formatSummary(0, 0));
        lblSummary.setBorder(BorderFactory.createEmptyBorder(0, 15, 8, 15));
        lblSummary.setFont(lblSummary.getFont().deriveFont(Font.BOLD, 13f));

        pnlBottom.add(pnlButtons, BorderLayout.CENTER);
        pnlBottom.add(lblSummary, BorderLayout.SOUTH);
        add(pnlBottom, BorderLayout.SOUTH);

        cboRole.addActionListener(e -> updateRoleLabels());

        tblDesigners.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelectedRow();
            }
        });

        btnAdd.addActionListener(e -> handleAdd());
        btnUpdate.addActionListener(e -> handleUpdate());
        btnDelete.addActionListener(e -> handleDelete());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> handleSearch());
        btnShowAll.addActionListener(e -> {
            currentList = designerManager.getAllDesigners();
            refreshTable(currentList);
        });
        btnSortIncome.addActionListener(e -> {
            designerManager.sortByIncomeDescending();
            currentList = designerManager.getAllDesigners();
            refreshTable(currentList);
        });
        btnActionDemo.addActionListener(e -> handleActionDemo());
        btnSaveFile.addActionListener(e -> {
            if (designerManager.saveToTextFile(DATA_FILE)) {
                JOptionPane.showMessageDialog(this, syncToMySqlAfterSave());
            } else {
                JOptionPane.showMessageDialog(this, "Failed to save " + DATA_FILE, "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
        btnLoadFile.addActionListener(e -> {
            String msg = syncFromMySqlBeforeLoad();
            File f = new File(DATA_FILE);
            if (f.exists()) {
                designerManager.loadFromTextFile(DATA_FILE);
            }
            currentList = designerManager.getAllDesigners();
            refreshTable(currentList);
            JOptionPane.showMessageDialog(this, msg);
        });
        btnExportCsv.addActionListener(e -> handleExportCsv());
    }

    private void updateRoleLabels() {
        boolean isBrand = "Brand Designer".equals(cboRole.getSelectedItem());
        if (isBrand) {
            lblMetric1.setText("Publications Count:");
            lblMetric2.setText("Bonus / Publication:");
        } else {
            lblMetric1.setText("App/Web Projects:");
            lblMetric2.setText("UX Allowance:");
        }
    }

    private void loadInitialData() {
        System.out.println("[INFO] " + syncFromMySqlBeforeLoad());
        File f = new File(DATA_FILE);
        if (f.exists()) {
            designerManager.loadFromTextFile(DATA_FILE);
        }
        currentList = designerManager.getAllDesigners();
        refreshTable(currentList);
    }

    private Designer buildDesignerFromForm() {
        String id = txtDesignerId.getText().trim();
        String name = txtFullName.getText().trim();
        String dob = txtDateOfBirth.getText().trim();
        String phone = txtPhoneNumber.getText().trim();
        String spec = txtSpecialization.getText().trim();
        String tool = txtPrimarySoftware.getText().trim();

        ValidationResult basicResult = Validator.validateBasicInfo(id, name, dob, phone, spec, tool);
        if (!basicResult.isValid()) {
            JOptionPane.showMessageDialog(this, basicResult.getMessage(), "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return null;
        }

        boolean isBrand = "Brand Designer".equals(cboRole.getSelectedItem());
        ValidationResult numResult = Validator.validateMetricsAndSalary(
                txtYearsExp.getText(), txtBaseSalary.getText(),
                txtMetric1.getText(), txtMetric2.getText(), isBrand);
        if (!numResult.isValid()) {
            JOptionPane.showMessageDialog(this, numResult.getMessage(), "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return null;
        }

        int yearsExp = Integer.parseInt(txtYearsExp.getText().trim());
        double baseSalary = Double.parseDouble(txtBaseSalary.getText().trim());
        int metric1 = Integer.parseInt(txtMetric1.getText().trim());
        double metric2 = Double.parseDouble(txtMetric2.getText().trim());

        if (isBrand) {
            return new BrandDesigner(id, name, dob, phone, spec, tool, yearsExp, baseSalary, metric1, metric2);
        } else {
            return new UIUXDesigner(id, name, dob, phone, spec, tool, yearsExp, baseSalary, metric1, metric2);
        }
    }

    private void handleAdd() {
        Designer designer = buildDesignerFromForm();
        if (designer == null) {
            return;
        }
        if (designerManager.addDesigner(designer)) {
            currentList = designerManager.getAllDesigners();
            refreshTable(currentList);
            clearForm();
            JOptionPane.showMessageDialog(this, "Designer added successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Designer ID already exists!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdate() {
        String id = txtDesignerId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select or enter a Designer ID to update.");
            return;
        }
        if (designerManager.findById(id) == null) {
            JOptionPane.showMessageDialog(this, "Designer ID not found!");
            return;
        }
        Designer updated = buildDesignerFromForm();
        if (updated == null) {
            return;
        }
        if (designerManager.updateDesigner(id, updated)) {
            currentList = designerManager.getAllDesigners();
            refreshTable(currentList);
            JOptionPane.showMessageDialog(this, "Designer updated successfully!");
        }
    }

    private void handleDelete() {
        String id = txtDesignerId.getText().trim();
        if (id.isEmpty()) {
            int row = tblDesigners.getSelectedRow();
            if (row >= 0 && row < currentList.size()) {
                id = currentList.get(row).getDesignerId();
            }
        }
        if (id == null || id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a designer to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete designer with ID: " + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (designerManager.removeDesignerById(id)) {
                currentList = designerManager.getAllDesigners();
                refreshTable(currentList);
                clearForm();
                JOptionPane.showMessageDialog(this, "Designer deleted successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Designer ID not found!");
            }
        }
    }

    private void handleSearch() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            currentList = designerManager.getAllDesigners();
        } else {
            currentList = designerManager.searchByName(keyword);
        }
        refreshTable(currentList);
    }

    private void handleActionDemo() {
        int row = tblDesigners.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            JOptionPane.showMessageDialog(this, "Please select a designer from the table first.");
            return;
        }
        Designer selected = currentList.get(row);
        String message = "Designer: " + selected.getFullName() + " (" + selected.getDesignerType() + ")\n\n"
                + selected.draw() + "\n"
                + selected.useDesignTool();
        JOptionPane.showMessageDialog(this, message, "Designer Workflow Actions", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleExportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("designers_export.csv"));
        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File target = chooser.getSelectedFile();
            String path = target.getAbsolutePath();
            if (!path.toLowerCase().endsWith(".csv")) {
                path += ".csv";
            }
            if (designerManager.exportToCSV(path, currentList)) {
                JOptionPane.showMessageDialog(this, "Exported CSV successfully to:\n" + path);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to export CSV!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void fillFormFromSelectedRow() {
        int row = tblDesigners.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            return;
        }
        Designer d = currentList.get(row);
        txtDesignerId.setText(d.getDesignerId());
        txtFullName.setText(d.getFullName());
        txtDateOfBirth.setText(d.getDateOfBirth());
        txtPhoneNumber.setText(d.getPhoneNumber());
        txtSpecialization.setText(d.getSpecialization());
        txtPrimarySoftware.setText(d.getPrimarySoftware());
        txtYearsExp.setText(String.valueOf(d.getYearsOfExperience()));
        txtBaseSalary.setText(String.format("%.0f", d.getBaseSalary()));

        if (d instanceof BrandDesigner) {
            BrandDesigner bd = (BrandDesigner) d;
            cboRole.setSelectedItem("Brand Designer");
            updateRoleLabels();
            txtMetric1.setText(String.valueOf(bd.getPublicationsCount()));
            txtMetric2.setText(String.format("%.0f", bd.getBonusPerPublication()));
        } else if (d instanceof UIUXDesigner) {
            UIUXDesigner ud = (UIUXDesigner) d;
            cboRole.setSelectedItem("UI/UX Designer");
            updateRoleLabels();
            txtMetric1.setText(String.valueOf(ud.getAppWebProjectsCount()));
            txtMetric2.setText(String.format("%.0f", ud.getUxResearchAllowance()));
        }
    }

    private void clearForm() {
        txtDesignerId.setText("");
        txtFullName.setText("");
        txtDateOfBirth.setText("");
        txtPhoneNumber.setText("");
        txtSpecialization.setText("");
        txtPrimarySoftware.setText("");
        txtYearsExp.setText("");
        txtBaseSalary.setText("");
        txtMetric1.setText("");
        txtMetric2.setText("");
        tblDesigners.clearSelection();
    }

    private void refreshTable(List<Designer> list) {
        tableModel.setRowCount(0);
        double totalPayroll = 0;

        for (Designer d : list) {
            double income = 0;
            try {
                income = d.calculateIncome();
            } catch (Exception e) {
                income = 0;
            }
            totalPayroll += income;

            Object[] rowData = {
                    d.getDesignerId(),
                    d.getFullName(),
                    d.getDateOfBirth(),
                    d.getPhoneNumber(),
                    d.getSpecialization(),
                    d.getPrimarySoftware(),
                    d.getYearsOfExperience(),
                    Formatter.formatCurrency(d.getBaseSalary()),
                    d.getDesignerType(),
                    Formatter.formatMetric1(d),
                    Formatter.formatMetric2(d),
                    Formatter.formatCurrency(income)
            };
            tableModel.addRow(rowData);
        }

        lblSummary.setText(Formatter.formatSummary(list.size(), totalPayroll));
    }

    private String syncFromMySqlBeforeLoad() {
        if (DatabaseConnection.isAvailable()) {
            try {
                int dbRows = DesignerDatabaseSync.exportMySQLToTextFile(DATA_FILE);
                if (dbRows > 0) {
                    return "Loaded " + dbRows + " records from MySQL & " + DATA_FILE;
                } else {
                    int pushed = DesignerDatabaseSync.syncTextFileToMySQL(DATA_FILE);
                    return "MySQL empty -> seeded " + pushed + " records from " + DATA_FILE;
                }
            } catch (Exception e) {
                return "MySQL error, loaded from " + DATA_FILE + " only (" + e.getMessage() + ")";
            }
        }
        return "MySQL offline -> loaded from " + DATA_FILE + " only.";
    }

    private String syncToMySqlAfterSave() {
        if (DatabaseConnection.isAvailable()) {
            try {
                int synced = DesignerDatabaseSync.syncTextFileToMySQL(DATA_FILE);
                return "Saved to " + DATA_FILE + " and synced " + synced + " records to MySQL.";
            } catch (Exception e) {
                return "Saved to " + DATA_FILE + " (MySQL sync failed: " + e.getMessage() + ")";
            }
        }
        return "Saved to " + DATA_FILE + " (MySQL offline, file-only mode).";
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new MainFrame().setVisible(true);
        });
    }
}