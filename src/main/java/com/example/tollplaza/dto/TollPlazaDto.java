package com.example.tollplaza.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class TollPlazaDto {
    private String name;
    private double latitude;
    private double longitude;
    private double distanceFromSource;
}

