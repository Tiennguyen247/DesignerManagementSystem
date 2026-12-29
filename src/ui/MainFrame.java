package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import model.BrandDesigner;
import model.Designer;
import model.UIUXDesigner;
import service.IManagement;
import service.Management;
import service.SQLManagement;
import util.DatabaseConnection;

public class MainFrame extends XFrame {
    private static final String DATA_FILE = "designers.txt";

    private final Management fileManager = new Management();
    private final SQLManagement sqlManager = new SQLManagement();
    private final IManagement designerManager;
    private List<Designer> currentList = new ArrayList<>();

    private JTextField txtId, txtName, txtDob, txtPhone, txtSpec, txtSoftware, txtProducts, txtSalary;
    private JComboBox<String> cboRole;
    private JTable tblDesigners;
    private DefaultTableModel tableModel;

    public MainFrame() {
        designerManager = DatabaseConnection.isAvailable() ? sqlManager : fileManager;
        initComponents();
        setTitle("Designer Management System - "
                + (designerManager == sqlManager ? "[MySQL Mode]" : "[File Mode]"));
        loadInitialData();
    }

    private void initComponents() {
        setSize(1020, 620);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel pnlForm = new JPanel(new GridLayout(5, 4, 8, 6));
        pnlForm.setBorder(BorderFactory.createTitledBorder("Designer Info"));

        txtId = new JTextField();
        txtName = new JTextField();
        txtDob = new JTextField();
        txtPhone = new JTextField();
        txtSpec = new JTextField();
        txtSoftware = new JTextField();
        txtProducts = new JTextField();
        txtSalary = new JTextField();
        cboRole = new JComboBox<>(new String[] { "Brand Designer", "UI/UX Designer" });

        pnlForm.add(new JLabel("ID:"));
        pnlForm.add(txtId);
        pnlForm.add(new JLabel("Name:"));
        pnlForm.add(txtName);

        pnlForm.add(new JLabel("Birthday:"));
        pnlForm.add(txtDob);
        pnlForm.add(new JLabel("Phone Number:"));
        pnlForm.add(txtPhone);

        pnlForm.add(new JLabel("Specialization:"));
        pnlForm.add(txtSpec);
        pnlForm.add(new JLabel("Software:"));
        pnlForm.add(txtSoftware);

        pnlForm.add(new JLabel("Product Count:"));
        pnlForm.add(txtProducts);
        pnlForm.add(new JLabel("Salary:"));
        pnlForm.add(txtSalary);

        pnlForm.add(new JLabel("Role:"));
        pnlForm.add(cboRole);
        pnlForm.add(new JLabel(""));
        pnlForm.add(new JLabel(""));

        add(pnlForm, BorderLayout.NORTH);

        String[] columns = {
                "ID", "Name", "Birthday", "Phone Number",
                "Specialization", "Software", "Product Count", "Salary"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblDesigners = new JTable(tableModel);
        tblDesigners.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblDesigners.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelectedRow();
            }
        });
        add(new JScrollPane(tblDesigners), BorderLayout.CENTER);

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        pnlButtons.add(createButton("Add", "ADD"));
        pnlButtons.add(createButton("Update", "UPDATE"));
        pnlButtons.add(createButton("Delete", "DELETE"));
        pnlButtons.add(createButton("Refresh", "REFRESH"));
        pnlButtons.add(createButton("Save File", "SAVE"));
        pnlButtons.add(createButton("Load File", "LOAD"));
        pnlButtons.add(createButton("Print", "PRINT"));
        add(pnlButtons, BorderLayout.SOUTH);
    }

    @Override
    public void onAction(String action) {
        switch (action) {
            case "LOAD" -> handleLoadFile();
            case "PRINT" -> handlePrint();
            case "SAVE" -> handleSaveFile();
            case "ADD" -> handleAdd();
            case "UPDATE" -> handleUpdate();
            case "DELETE" -> handleDelete();
            case "REFRESH" -> handleRefresh();
            default -> {
            }
        }
    }

    private void loadInitialData() {
        File f = new File(DATA_FILE);
        if (designerManager == sqlManager) {
            currentList = sqlManager.getAllDesigners();
            if (currentList.isEmpty() && f.exists()) {
                sqlManager.loadFromTextFile(DATA_FILE);
                currentList = sqlManager.getAllDesigners();
            }
        } else if (f.exists()) {
            fileManager.loadFromTextFile(DATA_FILE);
            currentList = fileManager.getAllDesigners();
        }
        refreshTable(currentList);
    }

    private void handleLoadFile() {
        File f = new File(DATA_FILE);
        if (!f.exists()) {
            JOptionPane.showMessageDialog(this, "File not found: " + DATA_FILE);
            return;
        }
        if (designerManager.loadFromTextFile(DATA_FILE)) {
            currentList = designerManager.getAllDesigners();
            refreshTable(currentList);
            JOptionPane.showMessageDialog(this, "Loaded " + currentList.size() + " records from " + DATA_FILE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to load " + DATA_FILE, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handlePrint() {
        designerManager.printAllDesigners();
        JOptionPane.showMessageDialog(this, "Printed list to terminal.");
    }

    private void handleSaveFile() {
        if (designerManager.saveToTextFile(DATA_FILE)) {
            JOptionPane.showMessageDialog(this, "Saved data to " + DATA_FILE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to save " + DATA_FILE, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleAdd() {
        Designer d = buildDesignerFromForm();
        if (d == null) {
            return;
        }
        if (designerManager.addDesigner(d)) {
            currentList = designerManager.getAllDesigners();
            refreshTable(currentList);
            clearForm();
            JOptionPane.showMessageDialog(this, "Added successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "ID already exists or database error.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdate() {
        String id = txtId.getText().trim();
        if (id.isEmpty() || designerManager.findById(id) == null) {
            JOptionPane.showMessageDialog(this, "Select an existing ID to update.");
            return;
        }
        Designer updated = buildDesignerFromForm();
        if (updated == null) {
            return;
        }
        if (designerManager.updateDesigner(id, updated)) {
            currentList = designerManager.getAllDesigners();
            refreshTable(currentList);
            JOptionPane.showMessageDialog(this, "Updated successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Update failed!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDelete() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            int row = tblDesigners.getSelectedRow();
            if (row >= 0 && row < currentList.size()) {
                id = currentList.get(row).getDesignerId();
            }
        }
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a row to delete.");
            return;
        }
        if (designerManager.removeDesignerById(id)) {
            currentList = designerManager.getAllDesigners();
            refreshTable(currentList);
            clearForm();
            JOptionPane.showMessageDialog(this, "Deleted ID: " + id);
        } else {
            JOptionPane.showMessageDialog(this, "ID not found: " + id);
        }
    }

    private void handleRefresh() {
        tableModel.setRowCount(0);
        currentList = new ArrayList<>();
        clearForm();
    }

    private Designer buildDesignerFromForm() {
        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        String dob = txtDob.getText().trim();
        String phone = txtPhone.getText().trim();
        String spec = txtSpec.getText().trim();
        String software = txtSoftware.getText().trim();
        if (id.isEmpty() || name.isEmpty() || dob.isEmpty() || phone.isEmpty()
                || spec.isEmpty() || software.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all text fields.");
            return null;
        }
        try {
            int products = Integer.parseInt(txtProducts.getText().trim());
            double salary = Double.parseDouble(txtSalary.getText().trim());
            if (products < 0 || salary < 0) {
                JOptionPane.showMessageDialog(this, "numberOfProduct and salary must be >= 0.");
                return null;
            }
            if ("Brand Designer".equals(cboRole.getSelectedItem())) {
                return new BrandDesigner(id, name, dob, phone, spec, software, 0, salary, products, 0);
            }
            return new UIUXDesigner(id, name, dob, phone, spec, software, 0, salary, products, 0);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Invalid number/data: " + e.getMessage());
            return null;
        }
    }

    private void fillFormFromSelectedRow() {
        int row = tblDesigners.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            return;
        }
        Designer d = currentList.get(row);
        txtId.setText(d.getDesignerId());
        txtName.setText(d.getFullName());
        txtDob.setText(d.getDateOfBirth());
        txtPhone.setText(d.getPhoneNumber());
        txtSpec.setText(d.getSpecialization());
        txtSoftware.setText(d.getPrimarySoftware());
        txtSalary.setText(String.format("%.0f", d.getBaseSalary()));

        if (d instanceof BrandDesigner bd) {
            cboRole.setSelectedItem("Brand Designer");
            txtProducts.setText(String.valueOf(bd.getPublicationsCount()));
        } else if (d instanceof UIUXDesigner ud) {
            cboRole.setSelectedItem("UI/UX Designer");
            txtProducts.setText(String.valueOf(ud.getAppWebProjectsCount()));
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtName.setText("");
        txtDob.setText("");
        txtPhone.setText("");
        txtSpec.setText("");
        txtSoftware.setText("");
        txtProducts.setText("");
        txtSalary.setText("");
        tblDesigners.clearSelection();
    }

    private void refreshTable(List<Designer> list) {
        tableModel.setRowCount(0);
        for (Designer d : list) {
            int products = 0;
            if (d instanceof BrandDesigner bd) {
                products = bd.getPublicationsCount();
            } else if (d instanceof UIUXDesigner ud) {
                products = ud.getAppWebProjectsCount();
            }
            tableModel.addRow(new Object[] {
                    d.getDesignerId(),
                    d.getFullName(),
                    d.getDateOfBirth(),
                    d.getPhoneNumber(),
                    d.getSpecialization(),
                    d.getPrimarySoftware(),
                    products,
                    String.format("%.0f", d.getBaseSalary())
            });
        }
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
