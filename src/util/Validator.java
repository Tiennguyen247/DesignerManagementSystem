package util;

public class Validator {
    public static ValidationResult validateThongTinCoBan(
            String maTKV,
            String hoTen,
            String ngaySinh,
            String soDT,
            String chuyenNganh,
            String phanMemChinh) {

        if (maTKV == null || maTKV.trim().isEmpty() || hoTen == null || hoTen.trim().isEmpty()) {
            return new ValidationResult(false, "Vui long nhap Ma TKV va Ho ten!");
        }

        String allText = (maTKV == null ? "" : maTKV.trim())
                + (hoTen == null ? "" : hoTen.trim())
                + (ngaySinh == null ? "" : ngaySinh.trim())
                + (soDT == null ? "" : soDT.trim())
                + (chuyenNganh == null ? "" : chuyenNganh.trim())
                + (phanMemChinh == null ? "" : phanMemChinh.trim());

        if (allText.contains(";")) {
            return new ValidationResult(false, "Du lieu khong duoc chua ky tu dau cham phay (;)!");
        }

        String ns = ngaySinh == null ? "" : ngaySinh.trim();
        if (!ns.isEmpty() && !ns.matches("^\\d{2}/\\d{2}/\\d{4}$")) {
            return new ValidationResult(false, "Ngay sinh phai dung dinh dang dd/MM/yyyy (VD: 24/07/2006)!");
        }

        String dt = soDT == null ? "" : soDT.trim();
        if (!dt.isEmpty() && !dt.matches("^0\\d{9}$")) {
            return new ValidationResult(false, "So dien thoai phai gom 10 chu so va bat dau bang so 0!");
        }

        return new ValidationResult(true, "");
    }

    public static ValidationResult validateChiSoVaLuong(
            String soNamKNStr,
            String luongCoBanStr,
            String chiSo1Str,
            String chiSo2Str) {

        try {
            int soNamKN = Integer.parseInt(soNamKNStr.trim());
            if (soNamKN < 0) {
                return new ValidationResult(false, "Loi: So nam kinh nghiem phai lon hon hoac bang 0!");
            }

            double luongCoBan = Double.parseDouble(luongCoBanStr.trim());
            if (luongCoBan <= 0) {
                return new ValidationResult(false, "Loi: Luong co ban phai lon hon 0!");
            }

            int chiSo1 = Integer.parseInt(chiSo1Str.trim());
            double chiSo2 = Double.parseDouble(chiSo2Str.trim());
            if (chiSo1 < 0 || chiSo2 < 0) {
                return new ValidationResult(false, "Cac chi so rieng phai >= 0!");
            }

            return new ValidationResult(true, "");
        } catch (NumberFormatException e) {
            return new ValidationResult(false,
                    "Vui long nhap dung dinh dang so cho kinh nghiem, luong va chi so rieng!");
        }
    }
}
