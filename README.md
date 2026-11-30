# QuanLyTKV — Ứng dụng Quản lý Thiết kế viên (Java SE & Swing)

Ứng dụng Desktop quản lý hồ sơ và thu nhập thiết kế viên (**Thiết kế viên Đồ họa** và **Thiết kế viên UI/UX**) được xây dựng bằng **Java SE thuần** (không sử dụng thư viện ngoài), áp dụng kiến trúc phân tầng rõ ràng, hỗ trợ thao tác CRUD, tìm kiếm, sắp xếp theo thu nhập giảm dần, lưu trữ file `.txt` (phân cách bằng `;`), xuất báo cáo Excel-compatible `.csv` (UTF-8 BOM) và đóng gói file `.jar` thực thi độc lập trên Windows.

---

## Tính năng chính

- **Quản lý 2 nhóm thiết kế viên (Đa hình & Kế thừa):**
  - **Thiết kế viên Đồ họa (`ThietKeVienDoHoa`):** tính thu nhập theo công thức `luongCoBan + soAnPham * thuongMoiAnPham`.
  - **Thiết kế viên UI/UX (`ThietKeVienUIUX`):** tính thu nhập theo công thức `luongCoBan + soDuAnAppWeb * 1_500_000 + phuCapNghienCuuUX`.
  - **Lớp cơ sở (`ThietKeVien`):** đóng gói thuộc tính chung và phương thức `tinhThuNhap()` mặc định (`luongCoBan + soNamKN * 500_000`).
- **Thao tác CRUD đầy đủ:** Thêm mới (chống trùng mã), cập nhật theo mã TKV, xóa (có xác nhận), làm mới form/bảng.
- **Tìm kiếm & Sắp xếp:** Tìm kiếm theo tên (không phân biệt chữ hoa/thường), sắp xếp danh sách theo thu nhập thực lĩnh giảm dần.
- **Lưu trữ & Xuất dữ liệu:** Tự động đọc/ghi dữ liệu từ file `thietkevien.txt` (mã hóa UTF-8, phân cách bằng dấu `;`), xuất danh sách hiện tại ra file `.csv` kèm BOM để mở tiếng Việt chuẩn trên Microsoft Excel.
- **Tách lớp tiện ích & Kiểm thử tự động:** Tách riêng `Validator`, `ValidationResult`, `Formatter` khỏi giao diện `MainFrame`, kèm bộ kiểm thử tự động `QuanLyTKVTestRunner` chạy trực tiếp bằng Java SE thuần.

---

## Kiến trúc & Sơ đồ lớp (Mermaid)

Dự án tổ chức theo hướng phân tầng:

- `model`: Các thực thể dữ liệu và quy tắc tính thu nhập.
- `service`: Xử lý nghiệp vụ CRUD, tìm kiếm, sắp xếp, đọc/ghi file `.txt` và xuất `.csv`.
- `util`: Kiểm tra dữ liệu đầu vào (`Validator`, `ValidationResult`) và định dạng hiển thị (`Formatter`).
- `ui`: Giao diện đồ họa Java Swing (`MainFrame`) và giao diện dòng lệnh (`Main`).
- `test`: Bộ kiểm thử tự động thuần Java SE (`QuanLyTKVTestRunner`).

```mermaid
classDiagram
    direction TB

    class ThietKeVien {
        #String maTKV
        #String hoTen
        #String ngaySinh
        #String soDT
        #String chuyenNganh
        #String phanMemChinh
        #int soNamKN
        #double luongCoBan
        +getLoaiTKV() String
        +tinhThuNhap() double
        +toFileString() String
        +hienThiThongTin() void
    }

    class ThietKeVienDoHoa {
        -int soAnPham
        -double thuongMoiAnPham
        +getLoaiTKV() String
        +tinhThuNhap() double
        +toFileString() String
    }

    class ThietKeVienUIUX {
        -int soDuAnAppWeb
        -double phuCapNghienCuuUX
        +getLoaiTKV() String
        +tinhThuNhap() double
        +toFileString() String
    }

    class QuanLyThietKeVien {
        -ArrayList~ThietKeVien~ danhSachTKV
        +timKiemTheoMa(String maTKV) ThietKeVien
        +timKiemTheoTen(String tuKhoa) ArrayList~ThietKeVien~
        +themTKV(ThietKeVien tkv) boolean
        +suaTKV(String maTKV, ThietKeVien tkv) boolean
        +xoaTKV(String maTKV) boolean
        +sapXepTheoLuongGiamDan() void
        +ghiFile(String tenFile) void
        +docFile(String tenFile) void
        +xuatFileCSV(String tenFile, ArrayList~ThietKeVien~ danhSach) boolean
    }

    class Validator {
        +validateThongTinCoBan(...) ValidationResult
        +validateChiSoVaLuong(...) ValidationResult
    }

    class ValidationResult {
        -boolean valid
        -String message
        +isValid() boolean
        +getMessage() String
    }

    class Formatter {
        +formatTien(double value) String
        +formatChiSo1(ThietKeVien tkv) String
        +formatChiSo2(ThietKeVien tkv) String
        +formatSummary(int count, double tongQuyLuong) String
    }

    class MainFrame {
        -QuanLyThietKeVien quanLyTKV
        +main(String[] args) void
    }

    class Main {
        +main(String[] args) void
    }

    ThietKeVien <|-- ThietKeVienDoHoa
    ThietKeVien <|-- ThietKeVienUIUX
    QuanLyThietKeVien o-- ThietKeVien : quản lý
    Validator ..> ValidationResult : trả về
    MainFrame --> QuanLyThietKeVien : sử dụng
    MainFrame --> Validator : kiểm tra form
    MainFrame --> Formatter : định dạng hiển thị
    Main --> QuanLyThietKeVien : sử dụng
```
