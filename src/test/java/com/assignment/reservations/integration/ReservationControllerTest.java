package com.assignment.reservations.integration;

import com.assignment.reservations.model.dto.ReservationDto;
import com.assignment.reservations.model.entity.ReservationEntity;
import com.assignment.reservations.model.entity.SlotEntity;
import com.assignment.reservations.model.entity.UserEntity;
import com.assignment.reservations.repository.ReservationRepository;
import com.assignment.reservations.repository.SlotRepository;
import com.assignment.reservations.repository.UserRepository;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import io.restassured.module.mockmvc.specification.MockMvcRequestSpecification;
import io.restassured.parsing.Parser;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.equalTo;
import static org.hibernate.type.descriptor.java.CoercionHelper.toInteger;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private SlotRepository slotRepository;

    @Autowired
    private UserRepository userRepository;

    private MockMvcRequestSpecification requestSpec;

    @BeforeEach
    void setupDb() {
        reservationRepository.deleteAll();
        slotRepository.deleteAll();
        userRepository.deleteAll();

        SlotEntity slot1 = new SlotEntity();
        slot1.setStartTime(LocalDateTime.of(2024, 12, 29, 14, 0, 0));
        slot1.setEndTime(LocalDateTime.of(2024, 12, 29, 15, 0, 0));
        slot1.setReserved(true);

        SlotEntity slot2 = new SlotEntity();
        slot2.setStartTime(LocalDateTime.of(2024, 12, 29, 15, 0, 0));
        slot2.setEndTime(LocalDateTime.of(2024, 12, 29, 16, 0, 0));
        slot2.setReserved(false);

        SlotEntity slot3 = new SlotEntity();
        slot3.setStartTime(LocalDateTime.of(2024, 12, 29, 16, 0, 0));
        slot3.setEndTime(LocalDateTime.of(2024, 12, 29, 17, 0, 0));
        slot3.setReserved(true);

        slotRepository.saveAll(List.of(slot1, slot2, slot3));
        slotRepository.flush();

        UserEntity user1 = new UserEntity();
        user1.setUsername("abc");
        user1.setEmail("abc@gmail.com");
        user1.setPassword("123");

        UserEntity user2 = new UserEntity();
        user2.setUsername("def");
        user2.setEmail("def@gmail.com");
        user2.setPassword("123");

        userRepository.saveAll(List.of(user1, user2));
        userRepository.flush();

        ReservationEntity reservation1 = new ReservationEntity();
        reservation1.setUserId(user1.getId());
        reservation1.setSlotId(slot1.getId());

        ReservationEntity reservation2 = new ReservationEntity();
        reservation2.setUserId(user2.getId());
        reservation2.setSlotId(slot3.getId());

        reservationRepository.saveAll(List.of(reservation1, reservation2));
        reservationRepository.flush();
    }


    @BeforeEach
    void setupRestAssured() {
        RestAssuredMockMvc.mockMvc(mockMvc);
        RestAssured.registerParser("null", Parser.JSON);
        requestSpec = RestAssuredMockMvc.given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
    }

    @Test
    void testCreateReservation() {
        UserEntity user = new UserEntity();
        user.setUsername("ghi");
        user.setEmail("ghi@gmail.com");
        user.setPassword("123");
        user = userRepository.save(user);

        SlotEntity slot = new SlotEntity();
        slot.setStartTime(LocalDateTime.of(2024, 12, 29, 15, 0));
        slot.setEndTime(LocalDateTime.of(2024, 12, 29, 16, 0));
        slot.setReserved(false);
        slot = slotRepository.save(slot);

        ReservationDto reservationDto = new ReservationDto(null, user.getId(), slot.getId());

        requestSpec
                .body(reservationDto)
                .when()
                .post("/api/reservations")
                .then()
                .body("userId", equalTo(toInteger(user.getId())))
                .body("slotId", equalTo(toInteger(slot.getId())))
                .statusCode(201);

        SlotEntity slotEntity = slotRepository.findById(slot.getId()).orElse(null);
        Assertions.assertNotNull(slotEntity);
        Assertions.assertTrue(slotEntity.isReserved());
    }

    @Test
    void testCreateExistingReservationThrowsException() {
        ReservationDto reservationDto = new ReservationDto(null, 2L, 1L);

        requestSpec
                .body(reservationDto)
                .when()
                .post("/api/reservations")
                .then()
                .statusCode(409);

        SlotEntity slotEntity = slotRepository.findById(1L).orElse(null);
        Assertions.assertNotNull(slotEntity);
        Assertions.assertTrue(slotEntity.isReserved());
    }

    @Test
    void testCreateReservationInvalidSlotIdThrowsException() {
        ReservationDto reservationDto = new ReservationDto(null, 2L, 5L);

        requestSpec
                .body(reservationDto)
                .when()
                .post("/api/reservations")
                .then()
                .statusCode(500);

    }

    @Test
    void testGetReservation() {
        UserEntity user = new UserEntity();
        user.setUsername("lmn");
        user.setEmail("lmn@gmail.com");
        user.setPassword("123");
        user = userRepository.save(user);

        SlotEntity slot = new SlotEntity();
        slot.setStartTime(LocalDateTime.of(2024, 12, 29, 14, 0));
        slot.setEndTime(LocalDateTime.of(2024, 12, 29, 15, 0));
        slot.setReserved(true);
        slot = slotRepository.save(slot);

        ReservationEntity reservation = new ReservationEntity();
        reservation.setUserId(user.getId());
        reservation.setSlotId(slot.getId());
        reservation = reservationRepository.save(reservation);

        requestSpec
                .pathParam("id", reservation.getId())
                .when()
                .get("/api/reservations/{id}")
                .then()
                .body("userId", equalTo(toInteger(user.getId())))
                .body("slotId", equalTo(toInteger(slot.getId())))
                .statusCode(200);
    }

    @Test
    void testGetReservationNotFoundThrowsException() {
        requestSpec
                .pathParam("id", 100000L)
                .when()
                .get("/api/reservations/{id}")
                .then()
                .statusCode(404);
    }


    @Test
    void testCancelReservation() {
        UserEntity user = new UserEntity();
        user.setUsername("qwe");
        user.setEmail("qwe@gmail.com");
        user.setPassword("123");
        user = userRepository.save(user);

        SlotEntity slot = new SlotEntity();
        slot.setStartTime(LocalDateTime.of(2024, 12, 29, 12, 0));
        slot.setEndTime(LocalDateTime.of(2024, 12, 29, 13, 0));
        slot.setReserved(true);
        slot = slotRepository.save(slot);

        ReservationEntity reservation = new ReservationEntity();
        reservation.setUserId(user.getId());
        reservation.setSlotId(slot.getId());
        reservation = reservationRepository.save(reservation);

        requestSpec
                .pathParam("id", reservation.getId())
                .when()
                .delete("/api/reservations/cancel/{id}")
                .then()
                .statusCode(204);

        Assertions.assertFalse(reservationRepository.findById(reservation.getId()).isPresent());

        SlotEntity slotEntity = slotRepository.findById(slot.getId()).orElse(null);
        Assertions.assertNotNull(slotEntity);
        Assertions.assertFalse(slotEntity.isReserved());
    }
}
