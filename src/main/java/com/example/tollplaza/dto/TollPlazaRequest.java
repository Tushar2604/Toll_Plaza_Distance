package com.example.tollplaza.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class TollPlazaRequest {

    @NotBlank(message = "Source pincode is required")
    @Pattern(regexp = "^[1-9][0-9]{5}$", message = "Source pincode must be a valid 6-digit Indian pincode")
    private String sourcePincode;

    @NotBlank(message = "Destination pincode is required")
    @Pattern(regexp = "^[1-9][0-9]{5}$", message = "Destination pincode must be a valid 6-digit Indian pincode")
    private String destinationPincode;
}

