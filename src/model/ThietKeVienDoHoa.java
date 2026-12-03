package model;

public class ThietKeVienDoHoa extends ThietKeVien {
    private int soAnPham;
    private double thuongMoiAnPham;

    public ThietKeVienDoHoa() {
        super();
    }

    public ThietKeVienDoHoa(String maTKV, String hoTen, String ngaySinh, String soDT, String chuyenNganh,
            String phanMemChinh, int soNamKN, double luongCoBan, int soAnPham, double thuongMoiAnPham) {
        super(maTKV, hoTen, ngaySinh, soDT, chuyenNganh, phanMemChinh, soNamKN, luongCoBan);
        this.soAnPham = soAnPham;
        this.thuongMoiAnPham = thuongMoiAnPham;
    }

    public int getSoAnPham() {
        return soAnPham;
    }

    public double getThuongMoiAnPham() {
        return thuongMoiAnPham;
    }

    public void setSoAnPham(int soAnPham) {
        this.soAnPham = soAnPham;
    }

    public void setThuongMoiAnPham(double thuongMoiAnPham) {
        this.thuongMoiAnPham = thuongMoiAnPham;
    }

    @Override
    public String getLoaiTKV() {
        return "Do hoa";
    }

    @Override
    public double tinhThuNhap() throws Exception {
        if (luongCoBan < 0 || soAnPham < 0 || thuongMoiAnPham < 0) {
            throw new IllegalArgumentException("Du lieu tinh thu nhap khong hop le!");
        }
        return luongCoBan + (soAnPham * thuongMoiAnPham);
    }

    @Override
    public void hienThiThongTin() {
        try {
            System.out.printf(" %-10s | So DA: %-4d | Phu cap: %,9.0f | Thuc linh: %,12.0f |\n",
                    getLoaiTKV(), soAnPham, thuongMoiAnPham, tinhThuNhap());
        } catch (Exception e) {
            System.out.println("Loi hien thi thu nhap: " + e.getMessage());
        }
    }

    @Override
    public String toFileString() {
        return "DOHOA;" + super.toFileString() + ";" + soAnPham + ";" + thuongMoiAnPham;
    }
}
