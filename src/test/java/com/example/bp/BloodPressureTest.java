package com.example.bp;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class BloodPressureTest {
    @Test
    void calculatesIdealPressure() {
        BloodPressure pressure = new BloodPressure();
        pressure.setSystolic(100);
        pressure.setDiastolic(60);
        assertEquals(BloodPressure.BPCategory.IDEAL, pressure.getCategory());
    }

    @Test
    void calculatesLowPressure() {
        BloodPressure pressure = new BloodPressure();
        pressure.setSystolic(85);
        pressure.setDiastolic(55);
        assertEquals(BloodPressure.BPCategory.LOW, pressure.getCategory());
    }

    @Test
    void calculatesPreHighPressure() {
        BloodPressure pressure = new BloodPressure();
        pressure.setSystolic(125);
        pressure.setDiastolic(75);
        assertEquals(BloodPressure.BPCategory.PRE_HIGH, pressure.getCategory());
    }

    @Test
    void calculatesHighPressure() {
        BloodPressure pressure = new BloodPressure();
        pressure.setSystolic(150);
        pressure.setDiastolic(95);
        assertEquals(BloodPressure.BPCategory.HIGH, pressure.getCategory());
    }

    @Test
    void calculatesHighPressureFromSystolicWhenDiastolicIsPreHigh() {
        BloodPressure pressure = new BloodPressure();
        pressure.setSystolic(150);
        pressure.setDiastolic(85);
        assertEquals(BloodPressure.BPCategory.HIGH, pressure.getCategory());
    }

    @Test
    void calculatesHighPressureFromDiastolicWhenSystolicIsIdeal() {
        BloodPressure pressure = new BloodPressure();
        pressure.setSystolic(95);
        pressure.setDiastolic(100);
        assertEquals(BloodPressure.BPCategory.HIGH, pressure.getCategory());
    }

    @Test
    void yAxisIsSystolicAndXAxisIsDiastolicAcrossAllLevels() {
        assertCategory(150, 85, BloodPressure.BPCategory.HIGH);
        assertCategory(95, 100, BloodPressure.BPCategory.HIGH);
        assertCategory(130, 95, BloodPressure.BPCategory.HIGH);
        assertCategory(140, 60, BloodPressure.BPCategory.HIGH);
        assertCategory(100, 90, BloodPressure.BPCategory.HIGH);

        assertCategory(125, 75, BloodPressure.BPCategory.PRE_HIGH);
        assertCategory(115, 85, BloodPressure.BPCategory.PRE_HIGH);
        assertCategory(120, 60, BloodPressure.BPCategory.PRE_HIGH);
        assertCategory(100, 80, BloodPressure.BPCategory.PRE_HIGH);

        assertCategory(100, 55, BloodPressure.BPCategory.IDEAL);
        assertCategory(100, 60, BloodPressure.BPCategory.IDEAL);
        assertCategory(115, 75, BloodPressure.BPCategory.IDEAL);
        assertCategory(89, 65, BloodPressure.BPCategory.IDEAL);
        assertCategory(85, 60, BloodPressure.BPCategory.IDEAL);

        assertCategory(85, 55, BloodPressure.BPCategory.LOW);
        assertCategory(80, 50, BloodPressure.BPCategory.LOW);
    }

    private void assertCategory(int systolicY, int diastolicX,
                                BloodPressure.BPCategory expected) {
        BloodPressure pressure = new BloodPressure();
        pressure.setSystolic(systolicY);
        pressure.setDiastolic(diastolicX);
        assertEquals(expected, pressure.getCategory(),
                "Y=" + systolicY + " (systolic), X=" + diastolicX
                        + " (diastolic) should use the highest-severity result");
    }

    @Test
    void returnsNullCategoryWhenReadingsAreMissing() {
        BloodPressure noSystolic = new BloodPressure();
        noSystolic.setSystolic(null);
        noSystolic.setDiastolic(60);
        assertEquals(null, noSystolic.getSystolicCategory());
        assertEquals(null, noSystolic.getCategory());

        BloodPressure noDiastolic = new BloodPressure();
        noDiastolic.setSystolic(100);
        noDiastolic.setDiastolic(null);
        assertEquals(null, noDiastolic.getDiastolicCategory());
        assertEquals(null, noDiastolic.getCategory());

        BloodPressure noReadings = new BloodPressure();
        noReadings.setSystolic(null);
        noReadings.setDiastolic(null);
        assertEquals(null, noReadings.getCategory());
    }
}
