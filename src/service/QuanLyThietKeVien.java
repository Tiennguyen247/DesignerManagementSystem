package service;

import java.io.BufferedWriter;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import model.ThietKeVien;
import model.ThietKeVienDoHoa;
import model.ThietKeVienUIUX;

public class QuanLyThietKeVien {
    private ArrayList<ThietKeVien> danhSachTKV;

    public QuanLyThietKeVien() {
        this.danhSachTKV = new ArrayList<>();
    }

    public ThietKeVien timKiemTheoMa(String maTKV) {
        for (ThietKeVien tkv : danhSachTKV) {
            if (tkv.getMaTKV() != null && tkv.getMaTKV().equalsIgnoreCase(maTKV)) {
                return tkv;
            }
        }
        return null;
    }

    public ArrayList<ThietKeVien> timKiemTheoTen(String tuKhoa) {
        ArrayList<ThietKeVien> ketQua = new ArrayList<>();

        if (tuKhoa == null || tuKhoa.trim().isEmpty()) {
            return ketQua;
        }

        String tuKhoaThuong = tuKhoa.toLowerCase().trim();

        for (ThietKeVien tkv : danhSachTKV) {
            if (tkv.getHoTen() != null && tkv.getHoTen().toLowerCase().contains(tuKhoaThuong)) {
                ketQua.add(tkv);
            }
        }
        return ketQua;
    }

    public boolean themTKV(ThietKeVien tkv) {
        if (timKiemTheoMa(tkv.getMaTKV()) == null) {
            danhSachTKV.add(tkv);
            return true;
        }
        return false;
    }

    public boolean suaTKV(String maTKV, ThietKeVien tkv) {
        for (int i = 0; i < danhSachTKV.size(); i++) {
            if (danhSachTKV.get(i).getMaTKV().equalsIgnoreCase(maTKV)) {
                danhSachTKV.set(i, tkv);
                return true;
            }
        }
        return false;
    }

    public boolean xoaTKV(String maTKV) {
        ThietKeVien tkvCanXoa = timKiemTheoMa(maTKV);
        if (tkvCanXoa != null) {
            danhSachTKV.remove(tkvCanXoa);
            return true;
        }
        return false;
    }

    public void sapXepTheoLuongGiamDan() {
        danhSachTKV.sort((a, b) -> {
            try {
                return Double.compare(b.tinhThuNhap(), a.tinhThuNhap());
            } catch (Exception e) {
                return 0;
            }
        });
    }

    public ArrayList<ThietKeVien> getDanhSachTKV() {
        return this.danhSachTKV;
    }

    public void ghiFile(String tenFile) {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(tenFile), StandardCharsets.UTF_8))) {
            for (ThietKeVien tkv : danhSachTKV) {
                bw.write(tkv.toFileString());
                bw.newLine();
            }
            System.out.println("Ghi file thanh cong!");
        } catch (IOException e) {
            System.err.println("Loi khi ghi file: " + e.getMessage());
        }
    }

    public void docFile(String tenFile) {
        File file = new File(tenFile);

        if (!file.exists()) {
            System.out.println("File chua ton tai");
            return;
        }

        danhSachTKV.clear();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split(";");

                if (parts.length == 11) {
                    String loai = parts[0].trim();
                    String maTKV = parts[1].trim();
                    String hoTen = parts[2].trim();
                    String ngaySinh = parts[3].trim();
                    String soDT = parts[4].trim();
                    String chuyenNganh = parts[5].trim();
                    String phanMemChinh = parts[6].trim();
                    int soNamKN = Integer.parseInt(parts[7].trim());
                    double luongCoBan = Double.parseDouble(parts[8].trim());

                    if ("DOHOA".equalsIgnoreCase(loai)) {
                        int soAnPham = Integer.parseInt(parts[9].trim());
                        double thuongMoiAP = Double.parseDouble(parts[10].trim());
                        danhSachTKV.add(new ThietKeVienDoHoa(maTKV, hoTen, ngaySinh, soDT, chuyenNganh,
                                phanMemChinh, soNamKN, luongCoBan, soAnPham, thuongMoiAP));
                    } else if ("UIUX".equalsIgnoreCase(loai)) {
                        int soDuAn = Integer.parseInt(parts[9].trim());
                        double phuCapUX = Double.parseDouble(parts[10].trim());
                        danhSachTKV.add(new ThietKeVienUIUX(maTKV, hoTen, ngaySinh, soDT, chuyenNganh,
                                phanMemChinh, soNamKN, luongCoBan, soDuAn, phuCapUX));
                    }
                } else if (parts.length == 8) {
                    danhSachTKV.add(new ThietKeVienDoHoa(
                            parts[0].trim(), parts[1].trim(), parts[2].trim(),
                            parts[3].trim(), parts[4].trim(), parts[5].trim(),
                            Integer.parseInt(parts[6].trim()), Double.parseDouble(parts[7].trim()), 0, 0.0));
                }
            }
            System.out.println("Doc du lieu tu file thanh cong! (" + danhSachTKV.size() + " ban ghi)!");
        } catch (IOException | NumberFormatException e) {
            System.err.println("Loi: " + e.getMessage());
        }
    }

    public boolean xuatFileCSV(String tenFile, ArrayList<ThietKeVien> danhSach) {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(tenFile), StandardCharsets.UTF_8))) {
            bw.write('\uFEFF');
            bw.write("Ma TKV,Ho Ten,Ngay Sinh,So DT,Chuyen Nganh,Phan Mem Chinh,So Nam KN,Luong Co Ban,Thuc Linh");
            bw.newLine();

            for (ThietKeVien tkv : danhSach) {
                double thucLinh = 0;
                try {
                    thucLinh = tkv.tinhThuNhap();
                } catch (Exception e) {
                    thucLinh = 0;
                }
                String line = String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",%d,%.0f,%.0f",
                        tkv.getMaTKV(),
                        tkv.getHoTen(),
                        tkv.getNgaySinh(),
                        tkv.getSoDT(),
                        tkv.getChuyenNganh(),
                        tkv.getPhanMemChinh(),
                        tkv.getSoNamKN(),
                        tkv.getLuongCoBan(),
                        thucLinh);
                bw.write(line);
                bw.newLine();
            }
            return true;
        } catch (IOException e) {
            System.err.println("Loi khi xuat file CSV: " + e.getMessage());
            return false;
        }
    }
}
