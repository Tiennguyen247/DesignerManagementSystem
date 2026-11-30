package util;

import model.ThietKeVien;
import model.ThietKeVienDoHoa;
import model.ThietKeVienUIUX;

public class Formatter {
    public static String formatTien(double value) {
        return String.format("%.0f", value);
    }

    public static String formatChiSo1(ThietKeVien tkv) {
        if (tkv instanceof ThietKeVienDoHoa) {
            ThietKeVienDoHoa dh = (ThietKeVienDoHoa) tkv;
            return dh.getSoAnPham() + " an pham";
        }
        if (tkv instanceof ThietKeVienUIUX) {
            ThietKeVienUIUX ux = (ThietKeVienUIUX) tkv;
            return ux.getSoDuAnAppWeb() + " du an";
        }
        return "-";
    }

    public static String formatChiSo2(ThietKeVien tkv) {
        if (tkv instanceof ThietKeVienDoHoa) {
            ThietKeVienDoHoa dh = (ThietKeVienDoHoa) tkv;
            return formatTien(dh.getThuongMoiAnPham());
        }
        if (tkv instanceof ThietKeVienUIUX) {
            ThietKeVienUIUX ux = (ThietKeVienUIUX) tkv;
            return formatTien(ux.getPhuCapNghienCuuUX());
        }
        return "-";
    }

    public static String formatSummary(int count, double tongQuyLuong) {
        return String.format("Tong so TKV: %d  |  Tong quy luong thuc linh: %,.0f VND", count, tongQuyLuong);
    }
}
