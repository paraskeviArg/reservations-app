package com.assignment.reservations.integration;

import com.assignment.reservations.model.entity.SlotEntity;
import com.assignment.reservations.repository.SlotRepository;
import io.restassured.http.ContentType;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import io.restassured.module.mockmvc.specification.MockMvcRequestSpecification;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@AutoConfigureMockMvc
public class SlotControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SlotRepository slotRepository;

    private MockMvcRequestSpecification requestSpec;

    @BeforeEach
    void setupDb() {
        SlotEntity slot1 = new SlotEntity();
        slot1.setStartTime(LocalDateTime.of(2024, 12, 29, 14, 0, 0));
        slot1.setEndTime(LocalDateTime.of(2024, 12, 29, 15, 0, 0));
        slot1.setReserved(false);

        SlotEntity slot2 = new SlotEntity();
        slot2.setStartTime(LocalDateTime.of(2024, 12, 29, 15, 0, 0));
        slot2.setEndTime(LocalDateTime.of(2024, 12, 29, 16, 0, 0));
        slot2.setReserved(true);

        SlotEntity slot3 = new SlotEntity();
        slot3.setStartTime(LocalDateTime.of(2024, 12, 29, 16, 0, 0));
        slot3.setEndTime(LocalDateTime.of(2024, 12, 29, 17, 0, 0));
        slot3.setReserved(false);

        slotRepository.save(slot1);
        slotRepository.save(slot2);
        slotRepository.save(slot3);
        slotRepository.flush();
    }


    @BeforeEach
    void setup() {
        RestAssuredMockMvc.mockMvc(mockMvc);
        requestSpec = RestAssuredMockMvc.given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
    }

    @Test
    void testGetAvailableSlots() {
        requestSpec
                .queryParam("limit", 2)
                .when()
                .get("/api/slots/available")
                .then()
                .body("", hasSize(2))
                .body("[0].id", equalTo(3))
                .body("[1].id", equalTo(1))
                .statusCode(200);
    }
}
