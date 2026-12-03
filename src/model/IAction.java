package model;

public interface IAction {
    void hienThiThongTin();

    double tinhThuNhap() throws Exception;

    String toFileString();
}
