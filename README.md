# QuanLyTKV - Windows Desktop Designer Management Application

Ứng dụng Desktop viết bằng **Java SE & Java Swing**, hỗ trợ quản lý hồ sơ Thiết kế viên, tự động tính toán quỹ lương thực lĩnh, lưu trữ dữ liệu an toàn và xuất báo cáo Excel (`.csv`).

![Giao diện ứng dụng QuanLyTKV](docs/demo-ui.png)

## Tính năng nổi bật

- **Giao diện chuẩn Windows Desktop:** Tích hợp `Windows Look & Feel`, biểu tượng ứng dụng tùy chỉnh vẽ bằng `Graphics2D`, khóa chỉnh sửa trực tiếp trên bảng `JTable` để bảo toàn dữ liệu.
- **Quản lý hồ sơ (CRUD) & Ràng buộc dữ liệu:** Thêm, sửa, xóa thiết kế viên với bộ kiểm tra Regex (định dạng ngày sinh `dd/MM/yyyy`, số điện thoại 10 chữ số, chặn ký tự phân tách `;`).
- **Thống kê thời gian thực (Real-time Summary):** Tự động tính tổng nhân sự và tổng quỹ lương thực lĩnh ngay trên thanh trạng thái theo kết quả hiển thị.
- **Tìm kiếm nhanh & Sắp xếp:** Lọc theo tên không phân biệt hoa/thường (hỗ trợ phím tắt `Enter`) và sắp xếp theo lương cơ bản giảm dần.
- **Tự động lưu (Auto-Save) & Xuất Excel (.csv):** Tự động đồng bộ dữ liệu xuống tệp UTF-8 sau mỗi thao tác thay đổi; hỗ trợ xuất báo cáo `.csv` chuẩn **UTF-8 BOM** tương thích trực tiếp với Microsoft Excel / WPS Office.

## Kiến trúc dự án (3-Layer Architecture)

````text
QuanLyTKV/
├── src/
│   ├── model/ThietKeVien.java           # Thực thể dữ liệu & logic tính thu nhập thực lĩnh
│   ├── service/QuanLyThietKeVien.java   # Xử lý nghiệp vụ CRUD, tìm kiếm, sắp xếp, File I/O & CSV Export
│   └── ui/
│       ├── MainFrame.java               # Giao diện đồ họa chính (Java Swing)
│       └── Main.java                    # Giao diện dòng lệnh (Console) dự phòng
├── docs/demo-ui.png                     # Ảnh minh họa giao diện ứng dụng
├── manifest.txt                         # Cấu hình đóng gói tệp thực thi JAR
└── README.md

Hướng dẫn chạy & đóng gói ứng dụng
Tải bản chạy trực tiếp (Windows): Vào mục Releases, tải tệp QuanLyTKV.jar và nhấp đúp chuột để chạy (yêu cầu máy đã cài Java Runtime / JDK).

Biên dịch từ mã nguồn:

Bash
javac -d bin src/model/*.java src/service/*.java src/ui/*.java
java -cp bin ui.MainFrame
Đóng gói tệp .jar độc lập:

Bash
jar cfm QuanLyTKV.jar manifest.txt -C bin .
java -jar QuanLyTKV.jar
Tác giả
Nguyễn Mạnh Tiến – Sinh viên Công nghệ Thông tin, Đại học Thủy Lợi

GitHub: Tiennguyen247

```mermaid
classDiagram
    class ThietKeVien {
        #String maTKV
        #String hoTen
        #String ngaySinh
        #String soDT
        #String chuyenNganh
        #String phanMemChinh
        #int soNamKN
        #double luongCoBan
        +ThietKeVien()
        +ThietKeVien(maTKV, hoTen, ngaySinh, soDT, chuyenNganh, phanMemChinh, soNamKN, luongCoBan)
        +getMaTKV() String
        +setMaTKV(String maTKV) void
        +getHoTen() String
        +setHoTen(String hoTen) void
        +getLuongCoBan() double
        +setLuongCoBan(double luongCoBan) void
        +toString() String
        +getLoaiTKV() String
        +tinhThuNhap() double
        +hienThiThongTin() void
    }

    class ThietKeVienDoHoa {
        -int soAnPham
        -double thuongMoiAnPham
        +ThietKeVienDoHoa()
        +ThietKeVienDoHoa(maTKV, hoTen, ngaySinh, soDT, chuyenNganh, phanMemChinh, soNamKN, luongCoBan, soAnPham, thuongMoiAnPham)
        +getSoAnPham() int
        +setSoAnPham(int soAnPham) void
        +getThuongMoiAnPham() double
        +setThuongMoiAnPham(double thuongMoiAnPham) void
        +getLoaiTKV() String
        +tinhThuNhap() double
        +hienThiThongTin() void
    }

    class ThietKeVienUIUX {
        -int soDuAnAppWeb
        -double phuCapNghienCuuUX
        +ThietKeVienUIUX()
        +ThietKeVienUIUX(maTKV, hoTen, ngaySinh, soDT, chuyenNganh, phanMemChinh, soNamKN, luongCoBan, soDuAnAppWeb, phuCapNghienCuuUX)
        +getSoDuAnAppWeb() int
        +setSoDuAnAppWeb(int soDuAnAppWeb) void
        +getPhuCapNghienCuuUX() double
        +setPhuCapNghienCuuUX(double phuCapNghienCuuUX) void
        +getLoaiTKV() String
        +tinhThuNhap() double
        +hienThiThongTin() void
    }

    class QuanLyThietKeVien {
        -ArrayList~ThietKeVien~ danhSachTKV
        +QuanLyThietKeVien()
        +themTKV(ThietKeVien tkv) boolean
        +suaTKV(String maTKV, ThietKeVien tkvMoi) boolean
        +xoaTKV(String maTKV) boolean
        +timKiemTheoMa(String maTKV) ThietKeVien
        +timKiemTheoTen(String tuKhoa) ArrayList~ThietKeVien~
        +sapXepTheoLuongGiamDan() void
        +getDanhSachTKV() ArrayList~ThietKeVien~
        +ghiFile(String tenFile) void
        +docFile(String tenFile) void
    }

    class Main {
        -QuanLyThietKeVien qlTKV
        -Scanner scanner
        +main(String[] args)$ void
        -hienThiMenu()$ void
        -nhapThongTinTKV(int loai)$ ThietKeVien
    }

    ThietKeVien <|-- ThietKeVienDoHoa : extends
    ThietKeVien <|-- ThietKeVienUIUX : extends
    QuanLyThietKeVien "1" --> "0..*" ThietKeVien : quản lý
    Main --> QuanLyThietKeVien : sử dụng
    Main ..> ThietKeVien : phụ thuộc
````
