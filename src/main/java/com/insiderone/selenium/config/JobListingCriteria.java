package com.insiderone.selenium.config;

import java.util.Locale;

public final class JobListingCriteria {

    private static final String QA = "quality assurance";
    private static final String ISTANBUL_TURKEY = "istanbul, turkey";
    private static final String ISTANBUL_TURKIYE = "istanbul, turkiye";

    private JobListingCriteria() {
    }

    public static boolean positionMatchesCaseStudy(String positionTitle, String listPageUrl) {
        if (positionTitle == null || positionTitle.isBlank()) {
            return false;
        }
        String p = positionTitle.toLowerCase(Locale.ROOT);
        if (p.contains(QA)) {
            return true;
        }
        if (listPageUrl != null && listPageUrl.contains("Quality") && listPageUrl.contains("Assurance")) {
            return p.contains(" qa") || p.contains("(qa)") || p.contains("software qa");
        }
        return false;
    }

    public static boolean departmentMatchesCaseStudy(String rowOrDepartmentText, String listPageUrl) {
        if (rowOrDepartmentText != null
                && rowOrDepartmentText.toLowerCase(Locale.ROOT).contains(QA)) {
            return true;
        }
        return listPageUrl != null && listPageUrl.contains("Quality") && listPageUrl.contains("Assurance");
    }

    public static boolean locationContainsIstanbulTurkey(String locationText, String pageUrl) {
        if (locationText == null || locationText.isBlank()) {
            return false;
        }
        String t = locationText.toLowerCase(Locale.ROOT).trim();
        if (t.contains(ISTANBUL_TURKEY) || t.contains(ISTANBUL_TURKIYE)) {
            return true;
        }
        boolean istanbulFilter = pageUrl != null && pageUrl.contains("location=Istanbul");
        boolean shortLabel = t.equals("istanbul") || t.startsWith("istanbul");
        return istanbulFilter && shortLabel;
    }
}
