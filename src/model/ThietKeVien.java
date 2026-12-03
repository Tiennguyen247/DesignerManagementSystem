package model;

public abstract class ThietKeVien implements IAction {
    protected String maTKV;
    protected String hoTen;
    protected String ngaySinh;
    protected String soDT;
    protected String chuyenNganh;
    protected String phanMemChinh;
    protected int soNamKN;
    protected double luongCoBan;

    public ThietKeVien() {
    }

    public ThietKeVien(String maTKV, String hoTen, String ngaySinh, String soDT, String chuyenNganh,
            String phanMemChinh, int soNamKN, double luongCoBan) {
        this.maTKV = maTKV;
        this.hoTen = hoTen;
        this.ngaySinh = ngaySinh;
        this.soDT = soDT;
        this.chuyenNganh = chuyenNganh;
        this.phanMemChinh = phanMemChinh;
        this.soNamKN = soNamKN;
        this.luongCoBan = luongCoBan;
    }

    public String getMaTKV() {
        return maTKV;
    }

    public String getHoTen() {
        return hoTen;
    }

    public String getNgaySinh() {
        return ngaySinh;
    }

    public String getSoDT() {
        return soDT;
    }

    public String getChuyenNganh() {
        return chuyenNganh;
    }

    public String getPhanMemChinh() {
        return phanMemChinh;
    }

    public int getSoNamKN() {
        return soNamKN;
    }

    public double getLuongCoBan() {
        return luongCoBan;
    }

    public void setMaTKV(String maTKV) {
        this.maTKV = maTKV;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public void setNgaySinh(String ngaySinh) {
        this.ngaySinh = ngaySinh;
    }

    public void setSoDT(String soDT) {
        this.soDT = soDT;
    }

    public void setChuyenNganh(String chuyenNganh) {
        this.chuyenNganh = chuyenNganh;
    }

    public void setPhanMemChinh(String phanMemChinh) {
        this.phanMemChinh = phanMemChinh;
    }

    public void setSoNamKN(int soNamKN) {
        this.soNamKN = soNamKN;
    }

    public void setLuongCoBan(double luongCoBan) {
        this.luongCoBan = luongCoBan;
    }

    public String getLoaiTKV() {
        return "Thiet ke vien chung";
    }

    public abstract double tinhThuNhap() throws Exception;

    public void hienThiThongTin() {
        System.out.printf("| %-8s | %-18s | %-10s | %-11s | %-14s | %-12s | %2d nam | %,12.0f |",
                maTKV, hoTen, ngaySinh, soDT, chuyenNganh, phanMemChinh, soNamKN, luongCoBan);
    }

    public String toFileString() {
        return maTKV + ";" + hoTen + ";" + ngaySinh + ";" + soDT + ";"
                + chuyenNganh + ";" + phanMemChinh + ";" + soNamKN + ";" + luongCoBan;
    }

    @Override
    public String toString() {
        String thuNhapStr = "0";
        try {
            thuNhapStr = String.format("%.0f", tinhThuNhap());
        } catch (Exception e) {
            thuNhapStr = "Loi";
        }
        return "ThietKeVien{" +
                "'maTKV: " + maTKV + '\'' +
                ", hoTen: " + hoTen + '\'' +
                ", loai='" + getLoaiTKV() + '\'' +
                ", thuNhap=" + thuNhapStr +
                '}';
    }
}