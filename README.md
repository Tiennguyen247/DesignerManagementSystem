# DesignerManagementSystem — Ứng dụng Quản lý Thiết kế viên (Java SE & Swing)

Ứng dụng Desktop quản lý hồ sơ và thu nhập thiết kế viên (**Brand Designer** và **UI/UX Designer**) được xây dựng bằng **Java SE thuần** (không sử dụng thư viện ngoài), áp dụng kiến trúc phân tầng rõ ràng, hỗ trợ thao tác CRUD, tìm kiếm, sắp xếp theo thu nhập giảm dần, minh họa hành động thiết kế (`draw()` và `useDesignTool()`), lưu trữ file `.txt` (phân cách bằng `;`), xuất báo cáo Excel-compatible `.csv` (UTF-8 BOM) và đóng gói file `.jar` thực thi độc lập trên Windows.

---

## Tính năng chính

- **Quản lý 2 nhóm thiết kế viên (Interface, Lớp trừu tượng & Kế thừa):**
  - **Interface `IAction`:** quy định các hành động chuẩn gồm `displayInfo()`, `calculateIncome()`, `toFileString()`, `draw()` và `useDesignTool()`.
  - **Lớp trừu tượng `Designer`:** đóng gói thuộc tính chung (`designerId`, `fullName`, `dateOfBirth`, `phoneNumber`, `specialization`, `primarySoftware`, `yearsOfExperience`, `baseSalary`) và triển khai hành động mặc định cho `useDesignTool()`.
  - **Brand Designer (`BrandDesigner`):** tính thu nhập theo công thức `baseSalary + publicationsCount * bonusPerPublication`, hỗ trợ phác thảo nhận diện thương hiệu (`draw()`) và thao tác công cụ thiết kế (`useDesignTool()`).
  - **UI/UX Designer (`UIUXDesigner`):** tính thu nhập theo công thức `baseSalary + appWebProjectsCount * 1_500_000 + uxResearchAllowance`, hỗ trợ vẽ wireframe/luồng người dùng (`draw()`) và thao tác công cụ thiết kế (`useDesignTool()`).
- **Thao tác CRUD đầy đủ:** Thêm mới (chống trùng mã), cập nhật theo mã thiết kế viên, xóa (có xác nhận), làm mới form/bảng trên cả CLI (`Main`) và giao diện Swing (`MainFrame`).
- **Tìm kiếm, Sắp xếp & Minh họa hành động:** Tìm kiếm theo tên (không phân biệt chữ hoa/thường), sắp xếp danh sách theo thu nhập thực lĩnh giảm dần, và xem hành động `draw()` / `useDesignTool()` trực tiếp trên CLI hoặc giao diện Swing.
- **Lưu trữ & Xuất dữ liệu:** Tự động đọc/ghi dữ liệu từ file `designers.txt` (mã hóa UTF-8, phân cách bằng dấu `;`), xuất danh sách hiện tại ra file `.csv` kèm BOM để mở tiếng Việt chuẩn trên Microsoft Excel.
- **Tách lớp tiện ích & Kiểm thử tự động:** Tách riêng `Validator`, `ValidationResult`, `Formatter` khỏi giao diện `MainFrame`, kèm bộ kiểm thử tự động `DesignerTestRunner` chạy trực tiếp bằng Java SE thuần.

---

## Kiến trúc & Sơ đồ lớp (Mermaid)

Dự án tổ chức theo hướng phân tầng:

- `model`: Interface `IAction`, lớp trừu tượng `Designer` và các lớp cụ thể `BrandDesigner`, `UIUXDesigner`.
- `service`: Lớp `DesignerManager` xử lý nghiệp vụ CRUD, tìm kiếm, sắp xếp, đọc/ghi file `.txt` và xuất `.csv`.
- `util`: Kiểm tra dữ liệu đầu vào (`Validator`, `ValidationResult`) và định dạng hiển thị (`Formatter`).
- `ui`: Giao diện đồ họa Java Swing (`MainFrame`) và giao diện dòng lệnh (`Main`).
- `test`: Bộ kiểm thử tự động thuần Java SE (`DesignerTestRunner`).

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

    class DesignerManager {
        -ArrayList~Designer~ designerList
        +searchById(String designerId) Designer
        +searchByName(String keyword) ArrayList~Designer~
        +addDesigner(Designer designer) boolean
        +updateDesigner(String designerId, Designer updatedDesigner) boolean
        +deleteDesigner(String designerId) boolean
        +sortByIncomeDescending() void
        +saveToFile(String fileName) void
        +loadFromFile(String fileName) void
        +exportToCSV(String fileName, ArrayList~Designer~ list) boolean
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

    class MainFrame {
        -DesignerManager designerManager
        +main(String[] args) void
    }

    class Main {
        -DesignerManager designerManager
        +main(String[] args) void
    }

    class DesignerTestRunner {
        +main(String[] args) void
    }

    Designer ..|> IAction
    Designer <|-- BrandDesigner
    Designer <|-- UIUXDesigner
    DesignerManager o-- Designer : manages
    Validator ..> ValidationResult : returns
    MainFrame --> DesignerManager : uses
    MainFrame --> Validator : validates form
    MainFrame --> Formatter : formats display
    Main --> DesignerManager : uses
    DesignerTestRunner --> DesignerManager : tests
    DesignerTestRunner --> Validator : tests
    DesignerTestRunner --> Formatter : tests
```

## Hướng dẫn sử dụng & Chạy dự án

### Yêu cầu môi trường

- **JDK:** Java 17 trở lên (đã kiểm thử với JDK 21)[cite: 14, 15, 16, 17].
- **Hệ điều hành:** Windows (sử dụng các script `.bat` ở thư mục gốc)[cite: 14, 15, 16, 17].

### Chạy ứng dụng & kiểm thử bằng file `.bat`

- **Chạy giao diện dòng lệnh (CLI):** `.\run_cli.bat` (chạy lớp `ui.Main`)[cite: 15].
- **Chạy giao diện đồ họa (Swing GUI):** `.\run_gui.bat` (chạy lớp `ui.MainFrame`)[cite: 16].
- **Chạy bộ kiểm thử tự động:** `.\run_tests.bat` (chạy lớp `test.DesignerTestRunner`)[cite: 17].
- **Đóng gói file `.jar` thực thi:** `.\build_jar.bat` (xuất file `dist\DesignerManagementSystem.jar` với main class `ui.MainFrame`)[cite: 14].

### Chạy trực tiếp file `.jar` sau khi build

```powershell
java -jar .\dist\DesignerManagementSystem.jar
```
