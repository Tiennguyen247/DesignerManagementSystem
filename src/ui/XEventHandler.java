package ui;

public class XEventHandler {
    private final XFrame frame;

    public XEventHandler(XFrame frame) {
        this.frame = frame;
        registerAll();
    }

    private void registerAll() {
        EventHandlerCatalog.register(EventCatalog.EVT_ADD, frame::handleAdd);
        EventHandlerCatalog.register(EventCatalog.EVT_UPDATE, frame::handleUpdate);
        EventHandlerCatalog.register(EventCatalog.EVT_DELETE, frame::handleDelete);
        EventHandlerCatalog.register(EventCatalog.EVT_CLEAR, frame::clearForm);
        EventHandlerCatalog.register(EventCatalog.EVT_SEARCH, frame::handleSearch);
        EventHandlerCatalog.register(EventCatalog.EVT_SHOW_ALL, frame::handleShowAll);
        EventHandlerCatalog.register(EventCatalog.EVT_SORT_INCOME, frame::handleSortIncome);
        EventHandlerCatalog.register(EventCatalog.EVT_ACTION_DEMO, frame::handleActionDemo);
        EventHandlerCatalog.register(EventCatalog.EVT_SAVE_FILE, frame::handleSaveFile);
        EventHandlerCatalog.register(EventCatalog.EVT_LOAD_FILE, frame::handleLoadFile);
        EventHandlerCatalog.register(EventCatalog.EVT_EXPORT_CSV, frame::handleExportCsv);
        EventHandlerCatalog.register(EventCatalog.EVT_ROLE_CHANGED, frame::updateRoleLabels);
        EventHandlerCatalog.register(EventCatalog.EVT_ROW_SELECTED, frame::fillFormFromSelectedRow);
        EventHandlerCatalog.register(EventCatalog.EVT_WINDOW_CLOSING, frame::handleWindowClosing);
    }
}
