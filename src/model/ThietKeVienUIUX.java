package model;

public class ThietKeVienUIUX extends ThietKeVien {
    private int soDuAnAppWeb;
    private double phuCapNghienCuuUX;

    public ThietKeVienUIUX() {
    }

    public ThietKeVienUIUX(String maTKV, String hoTen, String ngaySinh, String soDT, String chuyenNganh,
            String phanMemChinh, int soNamKN, double luongCoBan, int soDuAnAppWeb, double phuCapNghienCuuUX) {
        super(maTKV, hoTen, ngaySinh, soDT, chuyenNganh, phanMemChinh, soNamKN, luongCoBan);
        this.soDuAnAppWeb = soDuAnAppWeb;
        this.phuCapNghienCuuUX = phuCapNghienCuuUX;
    }

    public int getSoDuAnAppWeb() {
        return soDuAnAppWeb;
    }

    public double getPhuCapNghienCuuUX() {
        return phuCapNghienCuuUX;
    }

    public void setSoDuAnAppWeb(int soDuAnAppWeb) {
        this.soDuAnAppWeb = soDuAnAppWeb;
    }

    public void setPhuCapNghienCuuUX(double phuCapNghienCuuUX) {
        this.phuCapNghienCuuUX = phuCapNghienCuuUX;
    }

    @Override
    public String getLoaiTKV() {
        return "UI/UX";
    }

    @Override
    public double tinhThuNhap() throws Exception {
        if (luongCoBan < 0 || soDuAnAppWeb < 0 || phuCapNghienCuuUX < 0) {
            throw new IllegalArgumentException("Du lieu tinh thu nhap khong hop le!");
        }
        return luongCoBan + (soDuAnAppWeb * 1500000) + phuCapNghienCuuUX;
    }

    @Override
    public void hienThiThongTin() {
        try {
            System.out.printf(" %-10s | So DA: %-4d | Phu cap: %,9.0f | Thuc linh: %,12.0f |\n",
                    getLoaiTKV(), soDuAnAppWeb, phuCapNghienCuuUX, tinhThuNhap());
        } catch (Exception e) {
            System.out.println("Loi hien thi thu nhap: " + e.getMessage());
        }
    }

    @Override
    public String toFileString() {
        return "UIUX;" + super.toFileString() + ";" + soDuAnAppWeb + ";" + phuCapNghienCuuUX;
    }
}
