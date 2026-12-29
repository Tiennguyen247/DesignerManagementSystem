# DesignerManagementSystem — Ứng dụng Quản lý Thiết kế viên (Java SE, Swing & MySQL JDBC)

Ứng dụng Desktop quản lý hồ sơ thiết kế viên (**Brand Designer** và **UI/UX Designer**) được xây dựng bằng **Java SE**, giao diện **Swing** và kết nối **MySQL qua JDBC** (`mysql-connector-j`). Ứng dụng áp dụng kiến trúc phân tầng rõ ràng (`model`, `service`, `ui`, `util`), hỗ trợ **tự động chuyển đổi chế độ `[MySQL Mode]` / `[File Mode]`**, thao tác CRUD, in danh sách, đọc/ghi **file văn bản (`.txt`)**, hỗ trợ phương thức đọc/ghi **file nhị phân** và xuất **`.csv` (UTF-8 BOM)** trong tầng `service`.

---

## Giao diện ứng dụng (UI Mockup)

![UI Mockup](docs/ui-mockup.png)

_(File thiết kế gốc trên Figma được lưu tại `docs/DesignerManagementSystem.fig`)_

---

## Tính năng chính

- **Quản lý 2 nhóm thiết kế viên (Interface, Lớp trừu tượng, Kế thừa & Tuần tự hóa):**
  - **Interface `IAction`:** quy định các hành động `displayInfo()`, `calculateIncome() throws Exception`, `toFileString()`, `draw()` và `useDesignTool()`.
  - **Lớp trừu tượng `Designer` (triển khai `IAction` và `Serializable`, `serialVersionUID = 1L`):** đóng gói thuộc tính chung (`designerId`, `fullName`, `dateOfBirth`, `phoneNumber`, `specialization`, `primarySoftware`, `yearsOfExperience`, `baseSalary`) và cài đặt mặc định `useDesignTool()`, `displayInfo()`, `toFileString()`, `toString()`.
  - **Brand Designer (`BrandDesigner`):** bổ sung `publicationsCount`, `bonusPerPublication`; tính thu nhập theo công thức `baseSalary + (publicationsCount * bonusPerPublication)` (ném `IllegalArgumentException` nếu giá trị âm), ghi đè `draw()`, `useDesignTool()`, `displayInfo()`, `toFileString()`.
  - **UI/UX Designer (`UIUXDesigner`):** bổ sung `appWebProjectsCount`, `uxResearchAllowance`; tính thu nhập theo công thức `baseSalary + (appWebProjectsCount * 1500000) + uxResearchAllowance` (ném `IllegalArgumentException` nếu giá trị âm), ghi đè `draw()`, `useDesignTool()`, `displayInfo()`, `toFileString()`.
- **Tầng quản lý nghiệp vụ chuẩn hóa qua Interface (`IManagement`):**
  - Định nghĩa đầy đủ 14 phương thức: `createNewList`, `addDesigner`, `removeDesignerById`, `printAllDesigners`, `findById`, `searchByName`, `sortByIncomeDescending`, `getAllDesigners`, `saveToTextFile`, `loadFromTextFile`, `saveToBinaryFile`, `loadFromBinaryFile`, `updateDesigner`, `exportToCSV`.
  - **`Management`:** quản lý danh sách `List<Designer>` trong bộ nhớ, hỗ trợ đọc/ghi file văn bản (`designers.txt`, UTF-8, phân cách `;`, 11 trường), đọc/ghi file nhị phân (`ObjectOutputStream` / `ObjectInputStream`) và xuất CSV có UTF-8 BOM (`\uFEFF`) mở đúng tiếng Việt trên Excel.
  - **`SQLManagement`:** thao tác trực tiếp bảng `designers` (8 cột) trong MySQL qua `PreparedStatement`, `ResultSet` và `try-with-resources`; dùng transaction + batch insert (`replaceAllInDb`) khi nạp file hoặc thay thế toàn bộ danh sách; ủy quyền thao tác file/CSV cho `fileHelper: Management`.
- **Tiện ích kết nối cơ sở dữ liệu (`util.DatabaseConnection`):**
  - Nạp trình điều khiển `com.mysql.cj.jdbc.Driver`, thiết lập kết nối JDBC tới `jdbc:mysql://localhost:3306/designer_management` (`getConnection()`), và kiểm tra trạng thái sẵn sàng của MySQL (`isAvailable()`).
- **Giao diện đồ họa Swing & Xử lý sự kiện tách lớp (`ui`):**
  - **`XListener`**, **`XEventHandler`** (triển khai `ActionListener`) và lớp trừu tượng **`XFrame`** (kế thừa `JFrame`, triển khai `XListener`, cung cấp helper `createButton(text, action)`) tách riêng cơ chế gắn sự kiện khỏi màn hình chính.
  - **`MainFrame`** (kế thừa `XFrame`, kích thước `1020 x 620`):
    - Tự kiểm tra `DatabaseConnection.isAvailable()` khi khởi chạy để chọn **`[MySQL Mode]`** (`SQLManagement`) hoặc **`[File Mode]`** (`Management`) thông qua đa hình `IManagement`.
    - Ở chế độ `[MySQL Mode]`, nếu bảng `designers` rỗng và có sẵn `designers.txt`, ứng dụng tự động nạp dữ liệu từ file vào MySQL.
    - Form **`Designer Info`**: gồm `ID`, `Name`, `Birthday`, `Phone Number`, `Specialization`, `Software`, `Product Count`, `Salary` và dropdown `Role` (`Brand Designer`, `UI/UX Designer`).
    - Bảng **`JTable`** gồm 8 cột không cho sửa trực tiếp (bấm vào dòng sẽ tự điền lên form): `ID`, `Name`, `Birthday`, `Phone Number`, `Specialization`, `Software`, `Product Count`, `Salary`.
    - **7 nút thao tác:** `Add`, `Update`, `Delete`, `Refresh` (xóa dữ liệu hiển thị trên bảng và reset form), `Save File`, `Load File`, `Print` (in danh sách ra terminal).
- **Giao diện dòng lệnh (`ui.MainConsole`):**
  - Sử dụng `Management` qua `IManagement` để thao tác trên `designers.txt` với các chức năng: nạp file, in danh sách, lưu file, thêm, sửa theo ID, xóa theo ID, làm mới (xóa danh sách trong bộ nhớ) và thoát.

---

## Cấu trúc thư mục & Kiến trúc lớp

```text
DesignerManagementSystem/
├── docs/
│   ├── DesignerManagementSystem.fig   # File nguồn thiết kế giao diện Figma
│   └── ui-mockup.png                  # Ảnh xuất giao diện từ Figma
├── lib/
│   └── mysql-connector-j-*.jar        # JDBC Driver kết nối MySQL (tải bổ sung nếu chưa có)
├── src/
│   ├── model/
│   │   ├── BrandDesigner.java         # Lớp con Brand Designer
│   │   ├── Designer.java              # Lớp trừu tượng (implements IAction, Serializable)
│   │   ├── IAction.java               # Interface hành động của Designer
│   │   └── UIUXDesigner.java          # Lớp con UI/UX Designer
│   ├── service/
│   │   ├── IManagement.java           # Interface tầng nghiệp vụ quản lý
│   │   ├── Management.java            # Triển khai lưu trữ bộ nhớ & file/CSV
│   │   └── SQLManagement.java         # Triển khai lưu trữ MySQL (JDBC)
│   ├── ui/
│   │   ├── MainConsole.java           # Giao diện dòng lệnh (CLI)
│   │   ├── MainFrame.java             # Giao diện đồ họa Swing chính
│   │   ├── XEventHandler.java         # Bộ chuyển tiếp ActionListener -> XListener
│   │   ├── XFrame.java                # Lớp cơ sở JFrame có helper createButton
│   │   └── XListener.java             # Interface lắng nghe sự kiện onAction
│   └── util/
│       └── DatabaseConnection.java    # Nạp driver & tạo kết nối MySQL JDBC
├── designers.txt                      # Dữ liệu văn bản (UTF-8, phân cách ';')
└── README.md
```

### Sơ đồ lớp (Mermaid)

```mermaid
classDiagram
    direction TB

    class Serializable {
        <<interface>>
    }

    class ActionListener {
        <<interface>>
    }

    class JFrame {
        <<abstract>>
    }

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
        -long serialVersionUID$
        +getDesignerType() String
        +calculateIncome()* double
        +draw()* String
        +useDesignTool() String
        +displayInfo() void
        +toFileString() String
        +toString() String
    }

    class BrandDesigner {
        -int publicationsCount
        -double bonusPerPublication
        +getPublicationsCount() int
        +getBonusPerPublication() double
        +setPublicationsCount(int) void
        +setBonusPerPublication(double) void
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
        +getAppWebProjectsCount() int
        +getUxResearchAllowance() double
        +setAppWebProjectsCount(int) void
        +setUxResearchAllowance(double) void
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
        +removeDesignerById(String) boolean
        +printAllDesigners() void
        +findById(String) Designer
        +searchByName(String) List~Designer~
        +sortByIncomeDescending() void
        +getAllDesigners() List~Designer~
        +saveToTextFile(String) boolean
        +loadFromTextFile(String) boolean
        +saveToBinaryFile(String) boolean
        +loadFromBinaryFile(String) boolean
        +updateDesigner(String, Designer) boolean
        +exportToCSV(String, List~Designer~) boolean
    }

    class Management {
        -List~Designer~ designers
        +Management()
        +createNewList(List~Designer~) void
        +addDesigner(Designer) boolean
        +removeDesignerById(String) boolean
        +printAllDesigners() void
        +findById(String) Designer
        +searchByName(String) List~Designer~
        +sortByIncomeDescending() void
        +getAllDesigners() List~Designer~
        +saveToTextFile(String) boolean
        +loadFromTextFile(String) boolean
        +saveToBinaryFile(String) boolean
        +loadFromBinaryFile(String) boolean
        -parseDesignerLine(String) Designer
        +updateDesigner(String, Designer) boolean
        +exportToCSV(String, List~Designer~) boolean
    }

    class SQLManagement {
        -Management fileHelper
        -boolean sortByIncomeDesc
        +createNewList(List~Designer~) void
        +addDesigner(Designer) boolean
        +updateDesigner(String, Designer) boolean
        +removeDesignerById(String) boolean
        +findById(String) Designer
        +searchByName(String) List~Designer~
        +getAllDesigners() List~Designer~
        +printAllDesigners() void
        +sortByIncomeDescending() void
        +saveToTextFile(String) boolean
        +loadFromTextFile(String) boolean
        +saveToBinaryFile(String) boolean
        +loadFromBinaryFile(String) boolean
        +exportToCSV(String, List~Designer~) boolean
        -getNumberOfProduct(Designer) int
        -replaceAllInDb(List~Designer~) boolean
        -mapRow(ResultSet) Designer
    }

    class DatabaseConnection {
        -String URL$
        -String USER$
        -String PASSWORD$
        +getConnection()$ Connection
        +isAvailable()$ boolean
    }

    class XListener {
        <<interface>>
        +onAction(String) void
    }

    class XEventHandler {
        -String action
        -XListener listener
        +XEventHandler(String, XListener)
        +actionPerformed(ActionEvent) void
    }

    class XFrame {
        <<abstract>>
        #createButton(String, String) JButton
    }

    class MainFrame {
        -String DATA_FILE$
        -Management fileManager
        -SQLManagement sqlManager
        -IManagement designerManager
        -List~Designer~ currentList
        +MainFrame()
        +onAction(String) void
        +main(String[] args)$ void
    }

    class MainConsole {
        -String DATA_FILE$
        -IManagement management
        -Scanner scanner
        +start() void
        -inputDesigner(String) Designer
        -ask(String) String
        +main(String[] args)$ void
    }

    Designer ..|> IAction
    Designer ..|> Serializable
    Designer <|-- BrandDesigner
    Designer <|-- UIUXDesigner

    Management ..|> IManagement
    SQLManagement ..|> IManagement
    Management o-- Designer : manages
    Management ..> BrandDesigner : creates
    Management ..> UIUXDesigner : creates
    SQLManagement *-- Management : fileHelper
    SQLManagement ..> DatabaseConnection : uses
    SQLManagement ..> BrandDesigner : creates
    SQLManagement ..> UIUXDesigner : creates

    XFrame --|> JFrame
    XFrame ..|> XListener
    XEventHandler ..|> ActionListener
    XFrame ..> XEventHandler : creates
    XEventHandler --> XListener : notifies
    MainFrame --|> XFrame
    MainFrame --> IManagement : designerManager
    MainFrame *-- Management : fileManager
    MainFrame *-- SQLManagement : sqlManager
    MainFrame ..> DatabaseConnection : checks
    MainFrame ..> BrandDesigner : creates
    MainFrame ..> UIUXDesigner : creates
    MainConsole --> IManagement : management
    MainConsole ..> Management : creates
    MainConsole ..> BrandDesigner : creates
    MainConsole ..> UIUXDesigner : creates
```

---

## Cấu hình Cơ sở dữ liệu MySQL (XAMPP)

Mở **XAMPP Control Panel** và khởi động **MySQL** (mặc định `localhost:3306`, user `root`, mật khẩu rỗng theo cấu hình trong `util.DatabaseConnection`). Tạo database `designer_management` và bảng `designers` 8 cột (kiểu dữ liệu dưới đây tương thích với câu lệnh SQL trong `SQLManagement`):

```sql
CREATE DATABASE IF NOT EXISTS designer_management
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE designer_management;

CREATE TABLE IF NOT EXISTS designers (
  ID VARCHAR(50) PRIMARY KEY,
  Name VARCHAR(150) NOT NULL,
  dateOfBirth VARCHAR(30) NOT NULL,
  phoneNumber VARCHAR(30) NOT NULL,
  specialization VARCHAR(100) NOT NULL,
  software VARCHAR(100) NOT NULL,
  numberOfProduct INT NOT NULL DEFAULT 0,
  salary DOUBLE NOT NULL DEFAULT 0
);
```

> **Lưu ý ánh xạ dữ liệu:** Khi đọc từ bảng `designers` (`mapRow`), nếu `ID` bắt đầu bằng `UX` hoặc `specialization` chứa `UI` / `UX`, bản ghi được tạo thành `UIUXDesigner`, ngược lại là `BrandDesigner`. Do bảng chỉ lưu 8 cột nên các thuộc tính `yearsOfExperience`, `bonusPerPublication` và `uxResearchAllowance` được gán mặc định `0` khi đọc từ MySQL hoặc nhập qua form rút gọn.

---

## Hướng dẫn sử dụng & Chạy dự án

### Yêu cầu môi trường

- **JDK:** Java 17 trở lên (mã nguồn dùng cú pháp `switch ->` và pattern matching `instanceof`).
- **MySQL Server** (khuyến nghị XAMPP) — tùy chọn; nếu MySQL chưa bật, `MainFrame` vẫn chạy bình thường ở `[File Mode]`.
- **JDBC Driver:** đặt file `mysql-connector-j-*.jar` vào thư mục `lib/`.

### Biên dịch và chạy bằng dòng lệnh (Windows PowerShell)

```powershell
# Biên dịch toàn bộ 4 package vào thư mục out/
javac -encoding UTF-8 -cp "lib\*" -d out src\model\*.java src\util\*.java src\service\*.java src\ui\*.java

# Chạy giao diện đồ họa Swing (tự chọn MySQL Mode / File Mode)
java "-Dfile.encoding=UTF-8" -cp "out;lib\*" ui.MainFrame

# Chạy giao diện dòng lệnh (CLI - File Mode)
java "-Dfile.encoding=UTF-8" -cp "out;lib\*" ui.MainConsole
```

### Chạy trên macOS / Linux

```bash
javac -encoding UTF-8 -cp "lib/*" -d out src/model/*.java src/util/*.java src/service/*.java src/ui/*.java
java -Dfile.encoding=UTF-8 -cp "out:lib/*" ui.MainFrame
java -Dfile.encoding=UTF-8 -cp "out:lib/*" ui.MainConsole
```

### Chạy bằng script `.bat` trên Windows (nếu giữ lại trong repo)

- **Chạy giao diện đồ họa (Swing GUI):** `.\run_gui.bat`
- **Chạy giao diện dòng lệnh (CLI):** `.\run_cli.bat`
- **Đóng gói file `.jar`:** `.\build_jar.bat` (chạy bằng `java -jar .\dist\DesignerManagementSystem.jar` với driver MySQL trên classpath nếu chạy `[MySQL Mode]`)
