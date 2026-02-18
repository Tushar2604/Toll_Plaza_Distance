package com.example.tollplaza.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class TollPlazaResponse {
    private RouteDto route;
    private List<TollPlazaDto> tollPlazas;
}

