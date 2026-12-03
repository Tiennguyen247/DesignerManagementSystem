package ui;

import java.util.ArrayList;
import java.util.Scanner;
import model.ThietKeVien;
import model.ThietKeVienDoHoa;
import model.ThietKeVienUIUX;
import service.QuanLyThietKeVien;

public class Main {
    private static QuanLyThietKeVien qlTKV = new QuanLyThietKeVien();
    private static Scanner scanner = new Scanner(System.in);

    private static ThietKeVien nhapThongTinTKV(int loai) {
        int soNamKN = 0;
        double mucLuong = 0;
        System.out.print("Nhap ma TKV: ");
        String maTKV = scanner.nextLine();

        System.out.print("Nhap ho ten: ");
        String hoTen = scanner.nextLine();

        System.out.print("Nhap ngay sinh: ");
        String ngaySinh = scanner.nextLine();

        System.out.print("Nhap so dien thoai: ");
        String soDT = scanner.nextLine();

        System.out.print("Nhap chuyen nganh: ");
        String chuyenNganh = scanner.nextLine();

        System.out.print("Nhap phan mem chinh: ");
        String phanMemChinh = scanner.nextLine();

        while (true) {
            try {
                System.out.print("Nhap so nam kinh nghiem: ");
                soNamKN = Integer.parseInt(scanner.nextLine());

                if (soNamKN < 0) {
                    System.out.println("Loi: So nam kinh nghiem phai lon hon hoac bang 0!");
                    continue;
                }

                System.out.print("Nhap muc luong: ");
                mucLuong = Double.parseDouble(scanner.nextLine());

                if (mucLuong <= 0) {
                    System.out.println("Loi: Muc luong phai lon hon 0!");
                    continue;
                }
                break;

            } catch (NumberFormatException e) {
                System.out.println("Loi: Vui long nhap lai!");
            }
        }
        if (loai == 1) {
            int soAnPham = 0;
            double thuongMoiAP = 0;
            while (true) {
                try {
                    System.out.print("Nhap so an pham: ");
                    soAnPham = Integer.parseInt(scanner.nextLine());
                    System.out.print("Nhap thuong moi an pham: ");
                    thuongMoiAP = Double.parseDouble(scanner.nextLine());
                    if (soAnPham < 0 || thuongMoiAP < 0) {
                        System.out.println("Loi: Cac chi so phai >= 0!");
                        continue;
                    }
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Loi: Vui long nhap so hop le!");
                }
            }
            return new ThietKeVienDoHoa(maTKV, hoTen, ngaySinh, soDT, chuyenNganh,
                    phanMemChinh, soNamKN, mucLuong, soAnPham, thuongMoiAP);
        } else {
            int soDuAn = 0;
            double phuCapUX = 0;
            while (true) {
                try {
                    System.out.print("Nhap so du an App/Web: ");
                    soDuAn = Integer.parseInt(scanner.nextLine());
                    System.out.print("Nhap phu cap nghien cuu UX: ");
                    phuCapUX = Double.parseDouble(scanner.nextLine());
                    if (soDuAn < 0 || phuCapUX < 0) {
                        System.out.println("Loi: Cac chi so phai >= 0!");
                        continue;
                    }
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Loi: Vui long nhap so hop le!");
                }
            }
            return new ThietKeVienUIUX(maTKV, hoTen, ngaySinh, soDT, chuyenNganh,
                    phanMemChinh, soNamKN, mucLuong, soDuAn, phuCapUX);
        }
    }

    private static void hienThiMenu() {
        System.out.println("--Menu--");
        System.out.println("1. Them thiet ke vien");
        System.out.println("2. Hien thi danh sach thiet ke vien");
        System.out.println("3. Sua thong tin thiet ke vien");
        System.out.println("4. Xoa thiet ke vien");
        System.out.println("5. Tim kiem theo ten thiet ke vien");
        System.out.println("6. Sap xep danh sach thiet ke vien theo luong giam dan");
        System.out.println("0. Thoat");
    }

    public static void main(String[] args) {
        int chon;
        qlTKV.docFile("thietkevien.txt");
        do {
            hienThiMenu();
            System.out.print("Chon chuc nang: ");
            try {
                chon = Integer.parseInt(scanner.nextLine());
                switch (chon) {
                    case 1:
                        System.out.print("Chon loai TKV (1. Do hoa | 2. UI/UX): ");
                        int loai = Integer.parseInt(scanner.nextLine().trim());
                        if (loai != 1 && loai != 2) {
                            System.out.println("Loai TKV khong hop le!");
                            break;
                        }
                        ThietKeVien tkv = nhapThongTinTKV(loai);
                        if (qlTKV.themTKV(tkv)) {
                            System.out.println("Them thiet ke vien thanh cong!");
                        } else {
                            System.out.println("Ma TKV da ton tai. Them that bai!");
                        }
                        break;
                    case 2:
                        ArrayList<ThietKeVien> danhSach = qlTKV.getDanhSachTKV();
                        if (danhSach.isEmpty()) {
                            System.out.println("Danh sach thiet ke vien rong.");
                        } else {
                            for (ThietKeVien t : danhSach) {
                                t.hienThiThongTin();
                            }
                        }
                        break;
                    case 3:
                        System.out.print("Nhap ma TKV can sua: ");
                        String maCanSua = scanner.nextLine().trim();
                        if (qlTKV.timKiemTheoMa(maCanSua) == null) {
                            System.out.println("Khong tim thay thiet ke vien voi ma TKV nay.");
                            break;
                        }
                        System.out.print("Chon loai moi (1. Do hoa | 2. UI/UX): ");
                        int loaiMoi = Integer.parseInt(scanner.nextLine().trim());
                        if (loaiMoi != 1 && loaiMoi != 2) {
                            System.out.println("Loai TKV khong hop le!");
                            break;
                        }
                        ThietKeVien tkvSua = nhapThongTinTKV(loaiMoi);
                        tkvSua.setMaTKV(maCanSua);
                        if (qlTKV.suaTKV(maCanSua, tkvSua)) {
                            System.out.println("Sua thong tin thiet ke vien thanh cong!");
                        }
                        break;
                    case 4:
                        System.out.print("Nhap ma TKV can xoa: ");
                        String maCanXoa = scanner.nextLine().trim();
                        if (qlTKV.xoaTKV(maCanXoa)) {
                            System.out.println("Xoa thiet ke vien thanh cong!");
                        } else {
                            System.out.println("Khong tim thay thiet ke vien voi ma TKV nay.");
                        }
                        break;
                    case 5:
                        System.out.print("Nhap tu khoa tim kiem: ");
                        String tuKhoa = scanner.nextLine();
                        ArrayList<ThietKeVien> ketQua = qlTKV.timKiemTheoTen(tuKhoa);
                        if (ketQua.isEmpty()) {
                            System.out.println("Khong tim thay thiet ke vien nao voi ten nay.");
                        } else {
                            for (ThietKeVien t : ketQua) {
                                t.hienThiThongTin();
                            }
                        }
                        break;
                    case 6:
                        qlTKV.sapXepTheoLuongGiamDan();
                        System.out.println("Danh sach thiet ke vien da duoc sap xep theo luong giam dan.");
                        for (ThietKeVien t : qlTKV.getDanhSachTKV()) {
                            t.hienThiThongTin();
                        }
                        break;
                    case 0:
                        qlTKV.ghiFile("thietkevien.txt");
                        System.out.println("Thoat chuong trinh.");
                        scanner.close();
                        return;
                    default:
                        System.out.println("Lua chon khong hop le. Vui long chon lai.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Loi: Vui long nhap mot so nguyen!");
                chon = -1;
            }
        } while (chon != 0);
    }
}
