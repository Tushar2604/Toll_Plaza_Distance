package com.example.tollplaza.service;

import com.example.tollplaza.dto.TollPlazaRequest;
import com.example.tollplaza.dto.TollPlazaResponse;

public interface TollPlazaService {

    TollPlazaResponse findTollPlazasBetween(TollPlazaRequest request);
}

