package util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import model.BrandDesigner;
import model.Designer;
import model.UIUXDesigner;

public class Formatter {

    public static String formatCurrency(double value) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setGroupingSeparator(',');
        DecimalFormat df = new DecimalFormat("#,##0", symbols);
        return df.format(value) + " VND";
    }

    public static String formatMetric1(Designer designer) {
        if (designer instanceof BrandDesigner) {
            return String.valueOf(((BrandDesigner) designer).getPublicationsCount());
        } else if (designer instanceof UIUXDesigner) {
            return String.valueOf(((UIUXDesigner) designer).getAppWebProjectsCount());
        }
        return "0";
    }

    public static String formatMetric2(Designer designer) {
        if (designer instanceof BrandDesigner) {
            return formatCurrency(((BrandDesigner) designer).getBonusPerPublication());
        } else if (designer instanceof UIUXDesigner) {
            return formatCurrency(((UIUXDesigner) designer).getUxResearchAllowance());
        }
        return "0 VND";
    }

    public static String formatSummary(int count, double totalPayroll) {
        return "Total Designers: " + count + "   |   Total Payroll: " + formatCurrency(totalPayroll);
    }
}