package com.example.bp.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.bp.BloodPressure;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class BloodPressureSteps {
    private final BloodPressure pressure = new BloodPressure();

    @Given("a systolic reading of {int}")
    public void aSystolicReadingOf(int systolic) {
        pressure.setSystolic(systolic);
    }

    @And("a diastolic reading of {int}")
    public void aDiastolicReadingOf(int diastolic) {
        pressure.setDiastolic(diastolic);
    }

    @When("the blood pressure category is calculated")
    public void theBloodPressureCategoryIsCalculated() {
        // The category is calculated lazily by getCategory().
        pressure.getCategory();
    }

    @Then("the category should be {word}")
    public void theCategoryShouldBe(String category) {
        assertEquals(BloodPressure.BPCategory.valueOf(category), pressure.getCategory());
    }
}
