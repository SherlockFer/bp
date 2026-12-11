package com.example.bp;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class BloodPressureController {

    @GetMapping("/")
    public String showForm(Model model) {
        model.addAttribute("bloodPressure", new BloodPressure());
        return "index";
    }

    @PostMapping("/")
    public String calculate(@Valid BloodPressure bloodPressure,
                            BindingResult bindingResult,
                            Model model) {
        if (bloodPressure.getSystolic() != null
                && bloodPressure.getDiastolic() != null
                && bloodPressure.getSystolic() <= bloodPressure.getDiastolic()) {
            bindingResult.reject("systolicGreater", "Systolic must be greater than Diastolic");
        }
        model.addAttribute("bloodPressure", bloodPressure);
        return "index";
    }
}
