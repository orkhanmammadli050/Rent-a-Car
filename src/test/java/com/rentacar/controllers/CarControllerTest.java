package com.rentacar.controllers;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.junit.jupiter.api.BeforeEach;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentacar.dtos.CarCreateRequest;
import com.rentacar.enums.CarStatus;
import com.rentacar.models.Car;
import com.rentacar.security.CustomAuthenticationEntryPoint;
import com.rentacar.security.CustomUserDetailsService;
import com.rentacar.security.JwtAuthenticationFilter;
import com.rentacar.security.SecurityConfig;
import com.rentacar.services.CarService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CarController.class)
@Import(SecurityConfig.class)
class CarControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private CarService carService;

    // SecurityConfig-in özü bu 3 bean-ə ehtiyac duyur — real olmasınlar deyə mock-layırıq
    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private CustomAuthenticationEntryPoint authenticationEntryPoint;


    @BeforeEach
    void allowJwtFilterToPassThrough() throws Exception {
        doAnswer(invocation -> {
            ServletRequest request = invocation.getArgument(0);
            ServletResponse response = invocation.getArgument(1);
            FilterChain chain = invocation.getArgument(2);
            chain.doFilter(request, response); // növbəti filter-ə ötür
            return null;
        }).when(jwtAuthenticationFilter).doFilter(any(), any(), any());
    }

    @Test
    void getAllCars_whenNoAuthentication_returns200() throws Exception {
        when(carService.getAllCars(any(), any(), any(), any(), any()))
                .thenReturn(new PageImpl<>(java.util.List.of())); // boş, amma null olmayan səhifə

        mockMvc.perform(get("/api/cars"))
                .andExpect(status().isOk());
    }

    @Test
    void createCar_whenRequiredFieldsMissing_returns400() throws Exception {
        CarCreateRequest request = new CarCreateRequest(); // hər şey boş

        mockMvc.perform(post("/api/cars")
                        .with(user("admin").roles("ADMIN"))
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createCar_whenUserIsNotAdmin_returns403() throws Exception {
        CarCreateRequest request = new CarCreateRequest();
        request.setBrand("Toyota");
        request.setModel("Corolla");
        request.setYear(2023);
        request.setDailyPrice(BigDecimal.valueOf(50));

        mockMvc.perform(post("/api/cars")
                        .with(user("customer").roles("USER")) // ADMIN deyil!
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void createCar_whenAdminAndValidRequest_returns201() throws Exception {
        CarCreateRequest request = new CarCreateRequest();
        request.setBrand("Toyota");
        request.setModel("Corolla");
        request.setYear(2023);
        request.setDailyPrice(BigDecimal.valueOf(50));

        Car savedCar = new Car();
        savedCar.setId(1L);
        savedCar.setBrand("Toyota");
        savedCar.setModel("Corolla");
        savedCar.setYear(2023);
        savedCar.setDailyPrice(BigDecimal.valueOf(50));
        savedCar.setStatus(CarStatus.AVAILABLE);

        when(carService.createCar(any(Car.class))).thenReturn(savedCar);

        mockMvc.perform(post("/api/cars")
                        .with(user("admin").roles("ADMIN"))
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.brand").value("Toyota"));
    }

    @Test
    void deleteCar_whenUserIsNotAdmin_returns403() throws Exception {
        mockMvc.perform(delete("/api/cars/1").with(user("customer").roles("USER")))
                .andExpect(status().isForbidden());
    }
}