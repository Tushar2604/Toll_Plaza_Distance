package com.example.tollplaza.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class RouteDto {
    private String sourcePincode;
    private String destinationPincode;
    private double distanceInKm;
}

