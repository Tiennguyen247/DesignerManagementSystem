package util;

public class Validator {

    public static ValidationResult validateBasicInfo(String designerId, String fullName,
            String dateOfBirth, String phoneNumber,
            String specialization, String primarySoftware) {
        if (designerId == null || designerId.trim().isEmpty()) {
            return new ValidationResult(false, "Designer ID cannot be empty.");
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            return new ValidationResult(false, "Full Name cannot be empty.");
        }
        if (dateOfBirth == null || dateOfBirth.trim().isEmpty()) {
            return new ValidationResult(false, "Date of Birth cannot be empty.");
        }
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return new ValidationResult(false, "Phone Number cannot be empty.");
        }
        if (specialization == null || specialization.trim().isEmpty()) {
            return new ValidationResult(false, "Specialization cannot be empty.");
        }
        if (primarySoftware == null || primarySoftware.trim().isEmpty()) {
            return new ValidationResult(false, "Primary Software cannot be empty.");
        }
        return new ValidationResult(true, "Valid");
    }

    public static ValidationResult validateMetricsAndSalary(String yearsExpStr, String baseSalaryStr,
            String metric1Str, String metric2Str,
            boolean isBrandDesigner) {
        int yearsExp;
        double baseSalary;
        int metric1;
        double metric2;

        try {
            yearsExp = Integer.parseInt(yearsExpStr.trim());
            if (yearsExp < 0) {
                return new ValidationResult(false, "Years of Experience must be >= 0.");
            }
        } catch (NumberFormatException e) {
            return new ValidationResult(false, "Years of Experience must be a valid integer.");
        }

        try {
            baseSalary = Double.parseDouble(baseSalaryStr.trim());
            if (baseSalary <= 0) {
                return new ValidationResult(false, "Base Salary must be greater than 0.");
            }
        } catch (NumberFormatException e) {
            return new ValidationResult(false, "Base Salary must be a valid number.");
        }

        String metric1Label = isBrandDesigner ? "Publications Count" : "App/Web Projects Count";
        String metric2Label = isBrandDesigner ? "Bonus per Publication" : "UX Research Allowance";

        try {
            metric1 = Integer.parseInt(metric1Str.trim());
            if (metric1 < 0) {
                return new ValidationResult(false, metric1Label + " must be >= 0.");
            }
        } catch (NumberFormatException e) {
            return new ValidationResult(false, metric1Label + " must be a valid integer.");
        }

        try {
            metric2 = Double.parseDouble(metric2Str.trim());
            if (metric2 < 0) {
                return new ValidationResult(false, metric2Label + " must be >= 0.");
            }
        } catch (NumberFormatException e) {
            return new ValidationResult(false, metric2Label + " must be a valid number.");
        }

        return new ValidationResult(true, "Valid");
    }
}