package com.example.tollplaza.controller;

import com.example.tollplaza.dto.RouteDto;
import com.example.tollplaza.dto.TollPlazaDto;
import com.example.tollplaza.dto.TollPlazaRequest;
import com.example.tollplaza.dto.TollPlazaResponse;
import com.example.tollplaza.exception.BusinessException;
import com.example.tollplaza.service.TollPlazaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = TollPlazaController.class)
class TollPlazaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TollPlazaService tollPlazaService;

    @Test
    void returnsValidationErrorForInvalidPincode() throws Exception {
        TollPlazaRequest request = new TollPlazaRequest();
        request.setSourcePincode("123"); // invalid
        request.setDestinationPincode("560001");

        mockMvc.perform(post("/api/v1/toll-plazas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void returnsErrorWhenSamePincode() throws Exception {
        TollPlazaRequest request = new TollPlazaRequest();
        request.setSourcePincode("560001");
        request.setDestinationPincode("560001");

        Mockito.when(tollPlazaService.findTollPlazasBetween(any()))
                .thenThrow(new BusinessException("Source and destination pincodes cannot be the same"));

        mockMvc.perform(post("/api/v1/toll-plazas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Source and destination pincodes cannot be the same"));
    }

    @Test
    void returnsSuccessResponse() throws Exception {
        TollPlazaRequest request = new TollPlazaRequest();
        request.setSourcePincode("110001");
        request.setDestinationPincode("560001");

        RouteDto routeDto = RouteDto.builder()
                .sourcePincode("110001")
                .destinationPincode("560001")
                .distanceInKm(2100)
                .build();

        TollPlazaDto toll1 = TollPlazaDto.builder()
                .name("Toll Plaza 1")
                .latitude(28.7041)
                .longitude(77.1025)
                .distanceFromSource(200)
                .build();

        TollPlazaDto toll2 = TollPlazaDto.builder()
                .name("Toll Plaza 2")
                .latitude(19.076)
                .longitude(72.8777)
                .distanceFromSource(1400)
                .build();

        TollPlazaResponse response = TollPlazaResponse.builder()
                .route(routeDto)
                .tollPlazas(List.of(toll1, toll2))
                .build();

        Mockito.when(tollPlazaService.findTollPlazasBetween(any()))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/toll-plazas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route.sourcePincode").value("110001"))
                .andExpect(jsonPath("$.route.destinationPincode").value("560001"))
                .andExpect(jsonPath("$.tollPlazas", hasSize(2)));
    }
}

