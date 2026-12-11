# DesignerManagementSystem — Ứng dụng Quản lý Thiết kế viên (Java SE & Swing)

Ứng dụng Desktop quản lý hồ sơ và thu nhập thiết kế viên (**Brand Designer** và **UI/UX Designer**) được xây dựng bằng **Java SE thuần** (không sử dụng thư viện ngoài), áp dụng kiến trúc phân tầng rõ ràng, hỗ trợ thao tác CRUD, tìm kiếm, sắp xếp theo thu nhập giảm dần, minh họa hành động thiết kế (`draw()` và `useDesignTool()`), lưu/đọc danh sách đối tượng ra **file văn bản (`.txt`)** và **file nhị phân (`.dat` / `.bin`)**, xuất báo cáo Excel-compatible `.csv` (UTF-8 BOM) và đóng gói file `.jar` thực thi độc lập trên Windows.

---

## Giao diện ứng dụng (UI Mockup)

![UI Mockup](docs/ui-mockup.png)

_(File thiết kế gốc trên Figma được lưu tại `docs/DesignerManagementSystem.fig`)_

---

## Tính năng chính

- **Quản lý 2 nhóm thiết kế viên (Interface, Lớp trừu tượng, Kế thừa & Tuần tự hóa):**
  - **Interface `IAction`:** quy định các hành động chuẩn gồm `displayInfo()`, `calculateIncome()`, `toFileString()`, `draw()` và `useDesignTool()`.
  - **Lớp trừu tượng `Designer` (triển khai `IAction` và `Serializable`):** đóng gói thuộc tính chung (`designerId`, `fullName`, `dateOfBirth`, `phoneNumber`, `specialization`, `primarySoftware`, `yearsOfExperience`, `baseSalary`) và hành động mặc định `useDesignTool()`.
  - **Brand Designer (`BrandDesigner`):** tính thu nhập theo công thức `baseSalary + publicationsCount * bonusPerPublication`, hỗ trợ phác thảo nhận diện thương hiệu (`draw()`) và thao tác công cụ thiết kế (`useDesignTool()`).
  - **UI/UX Designer (`UIUXDesigner`):** tính thu nhập theo công thức `baseSalary + appWebProjectsCount * 1_500_000 + uxResearchAllowance`, hỗ trợ vẽ wireframe/luồng người dùng (`draw()`) và thao tác công cụ thiết kế (`useDesignTool()`).
- **Tầng quản lý nghiệp vụ chuẩn hóa qua Interface (`IManagement` & `Management`):**
  - **Interface `IManagement`:** định nghĩa đầy đủ các thao tác khởi tạo danh sách mới, thêm phần tử, cập nhật, xóa phần tử, in danh sách, tìm kiếm theo mã/tên, sắp xếp theo thu nhập, ghi/đọc danh sách ra file văn bản và file nhị phân.
  - **Lớp `Management`:** triển khai `IManagement`, quản lý danh sách `Designer` và xử lý xuất/nhập dữ liệu.
- **Giao diện dòng lệnh (`MainConsole`):** Sử dụng `Management` để cung cấp menu tương tác đầy đủ trên console (nhập mới danh sách, thêm, sửa, xóa, in danh sách, tìm kiếm, sắp xếp, chạy thử hành động thiết kế, lưu/tải file văn bản và nhị phân).
- **Giao diện đồ họa Swing & Kiến trúc xử lý sự kiện tách lớp (`ui`):**
  - Tách biệt danh mục sự kiện (`EventCatalog`), danh mục trình xử lý (`EventHandlerCatalog`), bộ đăng ký xử lý (`XEventHandler`), bộ lắng nghe (`XListener`) và bộ điều hợp chuột/cửa sổ (`XAdapter`) khỏi khung giao diện chính (`XFrame` / `MainFrame`).
- **Lưu trữ & Xuất dữ liệu đa định dạng:**
  - Đọc/ghi danh sách đối tượng ra **file văn bản** (`designers.txt`, UTF-8, phân cách `;`).
  - Đọc/ghi danh sách đối tượng ra **file nhị phân** (`designers.bin` / `.dat`) thông qua `ObjectOutputStream` và `ObjectInputStream`.
  - Xuất danh sách hiện tại ra **file `.csv`** kèm UTF-8 BOM để mở tiếng Việt chuẩn trên Microsoft Excel.
- **Tách lớp tiện ích & Kiểm thử tự động:** Tách riêng `Validator`, `ValidationResult`, `Formatter` khỏi giao diện, kèm bộ kiểm thử tự động `DesignerTestRunner` chạy trực tiếp bằng Java SE thuần.

---

## Cấu trúc thư mục & Kiến trúc lớp

```text
DesignerManagementSystem/
├── docs/
│   ├── DesignerManagementSystem.fig   # File nguồn thiết kế giao diện Figma
│   └── ui-mockup.png                  # Ảnh xuất giao diện từ Figma
├── src/
│   ├── model/                         # IAction, Designer, BrandDesigner, UIUXDesigner
│   ├── service/                       # IManagement, Management
│   ├── ui/                            # XFrame, MainFrame, MainConsole, EventCatalog, EventHandlerCatalog, XEventHandler, XListener, XAdapter
│   ├── util/                          # Validator, ValidationResult, Formatter
│   └── test/                          # DesignerTestRunner
├── build_jar.bat                      # Đóng gói file .jar thực thi
├── manifest.txt                       # Khai báo Main-Class cho file .jar
├── run_cli.bat                        # Chạy giao diện dòng lệnh (MainConsole)
├── run_gui.bat                        # Chạy giao diện đồ họa Swing (XFrame / MainFrame)
├── run_tests.bat                      # Chạy bộ kiểm thử tự động
└── README.md
```

### Sơ đồ lớp (Mermaid)

```mermaid
classDiagram
    direction TB

    class IAction {
        <<interface>>
        +displayInfo() void
        +calculateIncome() double
        +toFileString() String
        +draw() String
        +useDesignTool() String
    }

    class Designer {
        <<abstract>>
        #String designerId
        #String fullName
        #String dateOfBirth
        #String phoneNumber
        #String specialization
        #String primarySoftware
        #int yearsOfExperience
        #double baseSalary
        +getDesignerType() String
        +calculateIncome()* double
        +draw()* String
        +useDesignTool() String
        +displayInfo() void
        +toFileString() String
    }

    class BrandDesigner {
        -int publicationsCount
        -double bonusPerPublication
        +getDesignerType() String
        +calculateIncome() double
        +draw() String
        +useDesignTool() String
        +displayInfo() void
        +toFileString() String
    }

    class UIUXDesigner {
        -int appWebProjectsCount
        -double uxResearchAllowance
        +getDesignerType() String
        +calculateIncome() double
        +draw() String
        +useDesignTool() String
        +displayInfo() void
        +toFileString() String
    }

    class IManagement {
        <<interface>>
        +createNewList(List~Designer~) void
        +addDesigner(Designer) boolean
        +updateDesigner(String, Designer) boolean
        +deleteDesigner(String) boolean
        +printAllDesigners() void
        +searchById(String) Designer
        +searchByName(String) List~Designer~
        +sortByIncomeDescending() void
        +getAllDesigners() List~Designer~
        +saveToTextFile(String) boolean
        +loadFromTextFile(String) boolean
        +saveToBinaryFile(String) boolean
        +loadFromBinaryFile(String) boolean
        +exportToCSV(String, List~Designer~) boolean
    }

    class Management {
        -List~Designer~ designers
        +createNewList(List~Designer~) void
        +addDesigner(Designer) boolean
        +updateDesigner(String, Designer) boolean
        +deleteDesigner(String) boolean
        +printAllDesigners() void
        +saveToTextFile(String) boolean
        +loadFromTextFile(String) boolean
        +saveToBinaryFile(String) boolean
        +loadFromBinaryFile(String) boolean
        +exportToCSV(String, List~Designer~) boolean
    }

    class MainConsole {
        -IManagement management
        -Scanner scanner
        +start() void
        +main(String[] args) void
    }

    class EventCatalog {
        +EVT_ADD$ String
        +EVT_UPDATE$ String
        +EVT_DELETE$ String
        +EVT_SAVE_FILE$ String
        +EVT_LOAD_FILE$ String
        +getAllEvents()$ Map~String, String~
        +getDescription(String)$ String
    }

    class EventHandlerCatalog {
        +register(String, Runnable)$ void
        +getHandler(String)$ Runnable
        +dispatch(String)$ void
    }

    class XEventHandler {
        -XFrame frame
        +XEventHandler(XFrame)
    }

    class XListener {
        -String actionEventCode
        +actionPerformed(ActionEvent) void
        +valueChanged(ListSelectionEvent) void
    }

    class XAdapter {
        -XFrame frame
        +mouseClicked(MouseEvent) void
        +asWindowAdapter() WindowAdapter
    }

    class XFrame {
        -IManagement management
        -XAdapter adapter
        +main(String[] args) void
    }

    class Validator {
        +validateBasicInfo(...) ValidationResult
        +validateMetricsAndSalary(...) ValidationResult
    }

    class ValidationResult {
        -boolean valid
        -String message
        +isValid() boolean
        +getMessage() String
    }

    class Formatter {
        +formatCurrency(double value) String
        +formatMetric1(Designer designer) String
        +formatMetric2(Designer designer) String
        +formatSummary(int count, double totalPayroll) String
    }

    class DesignerTestRunner {
        +main(String[] args) void
    }

    Designer ..|> IAction
    Designer <|-- BrandDesigner
    Designer <|-- UIUXDesigner
    Management ..|> IManagement
    Management o-- Designer : manages
    MainConsole --> IManagement : uses
    MainConsole ..> BrandDesigner : creates
    MainConsole ..> UIUXDesigner : creates
    XFrame --> IManagement : uses
    XFrame --> XAdapter : uses
    XFrame --> Validator : validates form
    XFrame --> Formatter : formats display
    XFrame ..> XListener : binds
    XEventHandler --> XFrame : delegates
    XEventHandler ..> EventHandlerCatalog : registers
    XListener ..> EventHandlerCatalog : dispatches
    XAdapter ..> EventHandlerCatalog : dispatches
    EventHandlerCatalog ..> EventCatalog : maps
    Validator ..> ValidationResult : returns
    DesignerTestRunner --> Management : tests
    DesignerTestRunner --> Validator : tests
    DesignerTestRunner --> Formatter : tests
```

---

## Hướng dẫn sử dụng & Chạy dự án

### Yêu cầu môi trường

- **JDK:** Java 17 trở lên (đã kiểm thử với JDK 21).
- **Hệ điều hành:** Windows (sử dụng các script `.bat` ở thư mục gốc).

### Chạy ứng dụng & kiểm thử bằng file `.bat`

- **Chạy giao diện dòng lệnh (CLI):** `.\run_cli.bat` (khởi chạy `ui.MainConsole`)
- **Chạy giao diện đồ họa (Swing GUI):** `.\run_gui.bat` (khởi chạy `ui.XFrame` / `ui.MainFrame`)
- **Chạy bộ kiểm thử tự động:** `.\run_tests.bat` (khởi chạy `test.DesignerTestRunner`)
- **Đóng gói file `.jar` thực thi:** `.\build_jar.bat` (xuất file `dist\DesignerManagementSystem.jar`)

### Chạy trực tiếp file `.jar` sau khi build

```powershell
java -jar .\dist\DesignerManagementSystem.jar
```
