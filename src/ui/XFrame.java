package ui;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JTable;

public class XFrame extends JFrame {
    private final XEventHandler eventHandler;
    private final XAdapter adapter;

    protected JButton btnAdd;
    protected JButton btnUpdate;
    protected JButton btnDelete;
    protected JButton btnClear;
    protected JButton btnSearch;
    protected JButton btnShowAll;
    protected JButton btnSortIncome;
    protected JButton btnActionDemo;
    protected JButton btnSaveFile;
    protected JButton btnLoadFile;
    protected JButton btnExportCsv;
    protected JComboBox<String> cboRole;
    protected JTable tblDesigners;

    public XFrame() {
        setTitle("Designer Management System");
        setSize(1260, 740);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        initComponents();

        this.adapter = new XAdapter(this);
        this.eventHandler = new XEventHandler(this);

        bindEvents();
    }

    public XEventHandler getEventHandler() {
        return eventHandler;
    }

    private void initComponents() {
        // Initialize GUI components here (buttons, combo box, table, etc.)
    }

    private void bindEvents() {
        addWindowListener(adapter.asWindowAdapter());
        tblDesigners.addMouseListener(adapter);

        btnAdd.addActionListener(new XListener(EventCatalog.EVT_ADD));
        btnUpdate.addActionListener(new XListener(EventCatalog.EVT_UPDATE));
        btnDelete.addActionListener(new XListener(EventCatalog.EVT_DELETE));
        btnClear.addActionListener(new XListener(EventCatalog.EVT_CLEAR));
        btnSearch.addActionListener(new XListener(EventCatalog.EVT_SEARCH));
        btnShowAll.addActionListener(new XListener(EventCatalog.EVT_SHOW_ALL));
        btnSortIncome.addActionListener(new XListener(EventCatalog.EVT_SORT_INCOME));
        btnActionDemo.addActionListener(new XListener(EventCatalog.EVT_ACTION_DEMO));
        btnSaveFile.addActionListener(new XListener(EventCatalog.EVT_SAVE_FILE));
        btnLoadFile.addActionListener(new XListener(EventCatalog.EVT_LOAD_FILE));
        btnExportCsv.addActionListener(new XListener(EventCatalog.EVT_EXPORT_CSV));
        cboRole.addActionListener(new XListener(EventCatalog.EVT_ROLE_CHANGED));

        tblDesigners.getSelectionModel().addListSelectionListener(
                new XListener(EventCatalog.EVT_ROW_SELECTED));
    }

    // Event handling methods to be overridden by subclasses or implemented as
    // needed
    protected void handleAdd() {
    }

    protected void handleUpdate() {
    }

    protected void handleDelete() {
    }

    protected void clearForm() {
    }

    protected void handleSearch() {
    }

    protected void handleShowAll() {
    }

    protected void handleSortIncome() {
    }

    protected void handleActionDemo() {
    }

    protected void handleSaveFile() {
    }

    protected void handleLoadFile() {
    }

    protected void handleExportCsv() {
    }

    protected void updateRoleLabels() {
    }

    protected void fillFormFromSelectedRow() {
    }

    protected void handleWindowClosing() {
        dispose();
        System.exit(0);
    }
}
