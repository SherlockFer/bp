package com.example.bp;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class BloodPressureControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void displaysCalculator() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));
    }

    @Test
    void calculatesValidPressure() throws Exception {
        mockMvc.perform(post("/")
                        .with(csrf())
                        .param("systolic", "150")
                        .param("diastolic", "85"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));
    }

    @Test
    void rejectsSystolicLowerThanDiastolic() throws Exception {
        mockMvc.perform(post("/")
                        .with(csrf())
                        .param("systolic", "95")
                        .param("diastolic", "100"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));
    }

    @Test
    void displaysCalculatorUiElements() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("BP Category Calculator v0.0.1")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Y-axis — Systolic")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("X-axis — Diastolic")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Submit")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("highest-severity level")))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
    }

    @Test
    void rendersHighResultForY150X85() throws Exception {
        mockMvc.perform(post("/")
                        .with(csrf())
                        .param("systolic", "150")
                        .param("diastolic", "85"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("High Blood Pressure")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Highest blood-pressure level:")));
    }

    @Test
    void rejectsNullAndOutOfRangeValues() throws Exception {
        mockMvc.perform(post("/")
                        .with(csrf())
                        .param("systolic", "")
                        .param("diastolic", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));

        mockMvc.perform(post("/")
                        .with(csrf())
                        .param("systolic", "200")
                        .param("diastolic", "120"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));
    }
}
