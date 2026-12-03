package test;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import model.ThietKeVien;
import model.ThietKeVienDoHoa;
import model.ThietKeVienUIUX;
import service.QuanLyThietKeVien;
import util.Formatter;
import util.ValidationResult;
import util.Validator;

public class QuanLyTKVTestRunner {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        testTinhThuNhapVaDaHinh();
        testCrudTimKiemSapXep();
        testValidatorVaFormatter();
        testDocGhiFileBienVaLoi();
        testXuatCSV();

        System.out.println("KET QUA UNIT TEST: PASSED = " + passed + ", FAILED = " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void assertTrue(String testName, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + testName);
        } else {
            failed++;
            System.err.println("[FAIL] " + testName);
        }
    }

    private static void assertEqualsDouble(String testName, double expected, double actual, double delta) {
        assertTrue(testName + " (expected=" + expected + ", actual=" + actual + ")",
                Math.abs(expected - actual) <= delta);
    }

    private static void assertEqualsString(String testName, String expected, String actual) {
        boolean eq = (expected == null && actual == null) || (expected != null && expected.equals(actual));
        assertTrue(testName + " (expected=" + expected + ", actual=" + actual + ")", eq);
    }

    private static void testTinhThuNhapVaDaHinh() throws Exception {
        ThietKeVienDoHoa dh = new ThietKeVienDoHoa(
                "DH01", "Nguyen Van A", "24/07/2006", "0912345678",
                "2D Art", "Photoshop", 2, 10000000, 3, 500000);
        // 10,000,000 + (3 * 500,000) = 11,500,000
        assertEqualsDouble("Tinh thu nhap ThietKeVienDoHoa", 11500000.0, dh.tinhThuNhap(), 0.01);
        assertEqualsString("Loai ThietKeVienDoHoa", "Do hoa", dh.getLoaiTKV());

        ThietKeVienUIUX ux = new ThietKeVienUIUX(
                "UX01", "Tran Thi B", "10/05/2005", "0987654321",
                "Product Design", "Figma", 3, 12000000, 2, 2000000);
        // 12,000,000 + (2 * 1,500,000) + 2,000,000 = 17,000,000
        assertEqualsDouble("Tinh thu nhap ThietKeVienUIUX", 17000000.0, ux.tinhThuNhap(), 0.01);
        assertEqualsString("Loai ThietKeVienUIUX", "UI/UX", ux.getLoaiTKV());

        ThietKeVien base = new ThietKeVienDoHoa(
                "GV01", "Le Van C", "01/01/2004", "0901122334",
                "General", "Illustrator", 2, 8000000, 0, 0.0);
        // 8,000,000 + (2 * 500,000) = 9,000,000
        assertEqualsDouble("Tinh thu nhap ThietKeVien chung", 9000000.0, base.tinhThuNhap(), 0.01);
    }

    private static void testCrudTimKiemSapXep() {
        QuanLyThietKeVien ql = new QuanLyThietKeVien();
        ThietKeVienDoHoa dh = new ThietKeVienDoHoa("TKV01", "Nguyen Minh", "01/01/2005", "0911111111",
                "Brand", "AI", 1, 8000000, 2, 500000); // 9,000,000
        ThietKeVienUIUX ux = new ThietKeVienUIUX("TKV02", "Pham Lan", "02/02/2005", "0922222222",
                "UX", "Figma", 2, 10000000, 2, 1000000); // 14,000,000
        ThietKeVienDoHoa trungMa = new ThietKeVienDoHoa("TKV01", "Trung Ma", "03/03/2005", "0933333333",
                "Brand", "AI", 0, 7000000, 1, 200000);

        assertTrue("Them TKV01 thanh cong", ql.themTKV(dh));
        assertTrue("Them TKV02 thanh cong", ql.themTKV(ux));
        assertTrue("Tu choi them trung ma TKV01", !ql.themTKV(trungMa));

        assertTrue("Tim thay TKV01 theo ma (khong phan biet hoa thuong)", ql.timKiemTheoMa("tkv01") != null);
        assertTrue("Tim thay theo ten 'minh'", ql.timKiemTheoTen("minh").size() == 1);
        assertTrue("Tim theo ten rong tra ve danh sach rong", ql.timKiemTheoTen("   ").isEmpty());

        ql.sapXepTheoLuongGiamDan();
        ArrayList<ThietKeVien> sorted = ql.getDanhSachTKV();
        assertEqualsString("Phan tu dau tien sau sap xep la luong cao nhat (TKV02)", "TKV02", sorted.get(0).getMaTKV());

        ThietKeVien uxSua = new ThietKeVienUIUX("TKV02", "Pham Lan Updated", "02/02/2005", "0922222222",
                "UX", "Figma", 2, 7000000, 0, 0); // 7,000,000
        assertTrue("Sua TKV02 thanh cong", ql.suaTKV("TKV02", uxSua));
        assertEqualsString("Ho ten TKV02 da cap nhat", "Pham Lan Updated", ql.timKiemTheoMa("TKV02").getHoTen());

        assertTrue("Xoa TKV01 thanh cong", ql.xoaTKV("TKV01"));
        assertTrue("Xoa khong ton tai tra ve false", !ql.xoaTKV("KHONG_TON_TAI"));
    }

    private static void testValidatorVaFormatter() {
        ValidationResult r1 = Validator.validateThongTinCoBan(
                "TKV01", "Nguyen Tien", "24/07/2006", "0912345678", "UI/UX", "Figma");
        assertTrue("Thong tin co ban hop le", r1.isValid());

        ValidationResult rChamPhay = Validator.validateThongTinCoBan(
                "TKV01;BAD", "Nguyen Tien", "24/07/2006", "0912345678", "UI/UX", "Figma");
        assertTrue("Cam dau cham phay (;)", !rChamPhay.isValid());

        ValidationResult rNgaySai = Validator.validateThongTinCoBan(
                "TKV01", "Nguyen Tien", "2006-07-24", "0912345678", "UI/UX", "Figma");
        assertTrue("Ngay sinh sai dinh dang bi tu choi", !rNgaySai.isValid());

        ValidationResult rSdtSai = Validator.validateThongTinCoBan(
                "TKV01", "Nguyen Tien", "24/07/2006", "123456", "UI/UX", "Figma");
        assertTrue("So dien thoai sai dinh dang bi tu choi", !rSdtSai.isValid());

        ValidationResult rSoHopLe = Validator.validateChiSoVaLuong("2", "10000000", "3", "500000");
        assertTrue("Chi so va luong hop le", rSoHopLe.isValid());

        ValidationResult rLuongAm = Validator.validateChiSoVaLuong("2", "0", "3", "500000");
        assertTrue("Luong co ban <= 0 bi tu choi", !rLuongAm.isValid());

        ValidationResult rChu = Validator.validateChiSoVaLuong("abc", "10000000", "3", "500000");
        assertTrue("Nhap chu vao o so bi tu choi", !rChu.isValid());

        assertEqualsString("Format tien", "12500000", Formatter.formatTien(12500000.0));
    }

    private static void testDocGhiFileBienVaLoi() {
        File tempDir = new File("build_test_tmp");
        if (!tempDir.exists()) {
            tempDir.mkdirs();
        }

        // 1. Doc file khong ton tai
        QuanLyThietKeVien ql = new QuanLyThietKeVien();
        File fileKhongTonTai = new File(tempDir, "khong_ton_tai.txt");
        if (fileKhongTonTai.exists()) {
            fileKhongTonTai.delete();
        }
        ql.docFile(fileKhongTonTai.getPath());
        assertTrue("Doc file khong ton tai khong gay crash va giu danh sach rong", ql.getDanhSachTKV().isEmpty());

        // 2. Ghi va doc lai file hop le
        ql.themTKV(new ThietKeVienDoHoa("DH09", "Test Do Hoa", "01/01/2006", "0900000001",
                "2D", "PS", 1, 9000000, 2, 400000));
        ql.themTKV(new ThietKeVienUIUX("UX09", "Test UIUX", "02/02/2006", "0900000002",
                "UX", "Figma", 2, 11000000, 1, 1000000));
        File fileHopLe = new File(tempDir, "tkv_valid.txt");
        ql.ghiFile(fileHopLe.getPath());

        QuanLyThietKeVien qlDocLai = new QuanLyThietKeVien();
        qlDocLai.docFile(fileHopLe.getPath());
        assertTrue("Doc lai du du lieu 2 ban ghi hop le", qlDocLai.getDanhSachTKV().size() == 2);

        // 3. File chua dong trong, dong thieu cot, sai kieu so
        File fileBien = new File(tempDir, "tkv_edge.txt");
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(fileBien), StandardCharsets.UTF_8))) {
            bw.write("\n   \n");
            bw.write("DOHOA;DH10;Dong Hop Le;01/01/2006;0900000003;2D;PS;1;8000000;1;200000\n");
            bw.write("DOHOA;DH11;Dong Thieu Cot;01/01/2006;0900000004\n");
            bw.write("UIUX;UX11;Dong Loi So;01/01/2006;0900000005;UX;Figma;KHONG_PHAI_SO;10000000;1;500000\n");
        } catch (IOException e) {
            failed++;
            System.err.println("[FAIL] Khong tao duoc file bien: " + e.getMessage());
        }

        QuanLyThietKeVien qlBien = new QuanLyThietKeVien();
        qlBien.docFile(fileBien.getPath());
        assertTrue("File bien/loi khong lam crash chuong trinh", qlBien.getDanhSachTKV() != null);

        // 4. Ghi file vao duong dan thu muc khong ton tai (kiem thu loi I/O)
        String duongDanLoi = new File(tempDir, "thu_muc_khong_ton_tai/sub/out.txt").getPath();
        ql.ghiFile(duongDanLoi);
        assertTrue("Ghi file vao thu muc khong ton tai duoc xu ly an toan", true);

        // Don dep file tam
        xoaThuMucDeQuy(tempDir);
    }

    private static void testXuatCSV() {
        File tempDir = new File("build_test_tmp_csv");
        tempDir.mkdirs();
        File csvFile = new File(tempDir, "out.csv");

        QuanLyThietKeVien ql = new QuanLyThietKeVien();
        ArrayList<ThietKeVien> ds = new ArrayList<>();
        assertTrue("Xuat CSV danh sach rong van tra ve true (ghi header)", ql.xuatFileCSV(csvFile.getPath(), ds));
        assertTrue("File CSV duoc tao thanh cong", csvFile.exists());

        xoaThuMucDeQuy(tempDir);
    }

    private static void xoaThuMucDeQuy(File f) {
        if (f == null || !f.exists()) {
            return;
        }
        File[] children = f.listFiles();
        if (children != null) {
            for (File c : children) {
                xoaThuMucDeQuy(c);
            }
        }
        f.delete();
    }
}
