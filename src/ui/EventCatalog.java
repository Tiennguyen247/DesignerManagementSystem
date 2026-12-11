package ui;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class EventCatalog {
    public static final String EVT_ADD = "DESIGNER_ADD";
    public static final String EVT_UPDATE = "DESIGNER_UPDATE";
    public static final String EVT_DELETE = "DESIGNER_DELETE";
    public static final String EVT_CLEAR = "FORM_CLEAR";
    public static final String EVT_SEARCH = "DESIGNER_SEARCH";
    public static final String EVT_SHOW_ALL = "DESIGNER_SHOW_ALL";
    public static final String EVT_SORT_INCOME = "DESIGNER_SORT_INCOME";
    public static final String EVT_ACTION_DEMO = "DESIGNER_ACTION_DEMO";
    public static final String EVT_SAVE_FILE = "FILE_SAVE";
    public static final String EVT_LOAD_FILE = "FILE_LOAD";
    public static final String EVT_EXPORT_CSV = "FILE_EXPORT_CSV";
    public static final String EVT_ROLE_CHANGED = "ROLE_CHANGED";
    public static final String EVT_ROW_SELECTED = "TABLE_ROW_SELECTED";
    public static final String EVT_WINDOW_CLOSING = "WINDOW_CLOSING";

    private static final Map<String, String> EVENTS = new LinkedHashMap<>();

    static {
        EVENTS.put(EVT_ADD, "Thêm mới Designer vào danh sách");
        EVENTS.put(EVT_UPDATE, "Cập nhật thông tin Designer theo ID");
        EVENTS.put(EVT_DELETE, "Xóa Designer khỏi danh sách");
        EVENTS.put(EVT_CLEAR, "Xóa trắng form nhập liệu");
        EVENTS.put(EVT_SEARCH, "Tìm kiếm Designer theo tên");
        EVENTS.put(EVT_SHOW_ALL, "Hiển thị toàn bộ danh sách Designer");
        EVENTS.put(EVT_SORT_INCOME, "Sắp xếp danh sách theo thu nhập giảm dần");
        EVENTS.put(EVT_ACTION_DEMO, "Chạy thao tác draw() và useDesignTool()");
        EVENTS.put(EVT_SAVE_FILE, "Lưu dữ liệu ra file");
        EVENTS.put(EVT_LOAD_FILE, "Đọc dữ liệu từ file");
        EVENTS.put(EVT_EXPORT_CSV, "Xuất dữ liệu ra file CSV");
        EVENTS.put(EVT_ROLE_CHANGED, "Thay đổi vai trò Designer trên form");
        EVENTS.put(EVT_ROW_SELECTED, "Chọn một dòng trên bảng dữ liệu");
        EVENTS.put(EVT_WINDOW_CLOSING, "Đóng cửa sổ chương trình");
    }

    private EventCatalog() {
    }

    public static Map<String, String> getAllEvents() {
        return Collections.unmodifiableMap(EVENTS);
    }

    public static String getDescription(String eventCode) {
        return EVENTS.getOrDefault(eventCode, "Sự kiện chưa đăng ký");
    }

}
