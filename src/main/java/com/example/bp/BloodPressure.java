package com.example.bp;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public class BloodPressure {
    public enum BPCategory {
        LOW("Low Blood Pressure"),
        IDEAL("Ideal Blood Pressure"),
        PRE_HIGH("Pre-High Blood Pressure"),
        HIGH("High Blood Pressure");

        private final String displayName;

        BPCategory(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public static final int SYSTOLIC_MIN = 70;
    public static final int SYSTOLIC_MAX = 190;
    public static final int DIASTOLIC_MIN = 40;
    public static final int DIASTOLIC_MAX = 100;

    @Min(value = SYSTOLIC_MIN, message = "Invalid Systolic Value")
    @Max(value = SYSTOLIC_MAX, message = "Invalid Systolic Value")
    private Integer systolic;

    @Min(value = DIASTOLIC_MIN, message = "Invalid Diastolic Value")
    @Max(value = DIASTOLIC_MAX, message = "Invalid Diastolic Value")
    private Integer diastolic;

    public BloodPressure() {
        this.systolic = 100;
        this.diastolic = 60;
    }

    public Integer getSystolic() {
        return systolic;
    }

    public void setSystolic(Integer systolic) {
        this.systolic = systolic;
    }

    public Integer getDiastolic() {
        return diastolic;
    }

    public void setDiastolic(Integer diastolic) {
        this.diastolic = diastolic;
    }

    public BPCategory getSystolicCategory() {
        return systolic == null ? null : categorizeSystolic(systolic);
    }

    public BPCategory getDiastolicCategory() {
        return diastolic == null ? null : categorizeDiastolic(diastolic);
    }

    public BPCategory getCategory() {
        if (systolic == null || diastolic == null) {
            return null;
        }

        BPCategory systolicCategory = getSystolicCategory();
        BPCategory diastolicCategory = getDiastolicCategory();

        if (systolicCategory == BPCategory.HIGH || diastolicCategory == BPCategory.HIGH) {
            return BPCategory.HIGH;
        }
        if (systolicCategory == BPCategory.PRE_HIGH || diastolicCategory == BPCategory.PRE_HIGH) {
            return BPCategory.PRE_HIGH;
        }
        if (systolicCategory == BPCategory.IDEAL || diastolicCategory == BPCategory.IDEAL) {
            return BPCategory.IDEAL;
        }
        return BPCategory.LOW;
    }

    private BPCategory categorizeSystolic(int value) {
        if (value >= 140) {
            return BPCategory.HIGH;
        }
        if (value >= 120) {
            return BPCategory.PRE_HIGH;
        }
        if (value >= 90) {
            return BPCategory.IDEAL;
        }
        return BPCategory.LOW;
    }

    private BPCategory categorizeDiastolic(int value) {
        if (value >= 90) {
            return BPCategory.HIGH;
        }
        if (value >= 80) {
            return BPCategory.PRE_HIGH;
        }
        if (value >= 60) {
            return BPCategory.IDEAL;
        }
        return BPCategory.LOW;
    }
}
