package com.aws.anomaly.controller;

import com.aws.anomaly.repository.UploadBatchRepository;
import com.aws.anomaly.repository.WeatherReadingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WeatherDataControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WeatherReadingRepository weatherReadingRepository;

    @Autowired
    private UploadBatchRepository uploadBatchRepository;

    @BeforeEach
    void cleanDatabase() {
        weatherReadingRepository.deleteAll();
        uploadBatchRepository.deleteAll();
    }

    @Test
    void shouldRenderDashboardPage() throws Exception {
        MvcResult result = mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andReturn();

        String html = result.getResponse().getContentAsString();
        assertThat(html).contains("AWS Intelligent Anomaly Detection", "Upload Weather CSV");
    }

    @Test
    void shouldUploadCsvAndDisplayRecordsOnDashboard() throws Exception {
        String csv = """
                station_id,timestamp,temperature,humidity,pressure,wind_speed,wind_direction,rainfall
                AWS001,2026-12-01 09:00:00,28.5,65,1012.5,3.2,180,0.0
                """;
        MockMultipartFile file = new MockMultipartFile(
                "file", "test_aws.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/upload").file(file))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(flash().attributeExists("successMessage"));

        MvcResult result = mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andReturn();

        String html = result.getResponse().getContentAsString();
        assertThat(html).contains("AWS001", "1012.5");
    }

    @Test
    void shouldDownloadSampleCsv() throws Exception {
        MvcResult result = mockMvc.perform(get("/sample-csv"))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(result.getResponse().getContentAsString())
                .contains("station_id,timestamp,temperature");
    }
}
