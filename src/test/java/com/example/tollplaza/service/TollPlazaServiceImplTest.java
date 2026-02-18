package com.example.tollplaza.service;

import com.example.tollplaza.dto.TollPlazaRequest;
import com.example.tollplaza.dto.TollPlazaResponse;
import com.example.tollplaza.exception.BusinessException;
import com.example.tollplaza.model.TollPlaza;
import com.example.tollplaza.repository.TollPlazaRepository;
import com.example.tollplaza.routing.RouteDetails;
import com.example.tollplaza.routing.RoutePoint;
import com.example.tollplaza.routing.RoutingClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class TollPlazaServiceImplTest {

    private RoutingClient routingClient;
    private TollPlazaRepository repository;
    private TollPlazaServiceImpl service;

    @BeforeEach
    void setUp() {
        routingClient = Mockito.mock(RoutingClient.class);
        repository = Mockito.mock(TollPlazaRepository.class);
        service = new TollPlazaServiceImpl(routingClient, repository);
    }

    @Test
    void throwsWhenSourceAndDestinationSame() {
        TollPlazaRequest request = new TollPlazaRequest();
        request.setSourcePincode("560001");
        request.setDestinationPincode("560001");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.findTollPlazasBetween(request));
        assertEquals("Source and destination pincodes cannot be the same", ex.getMessage());
    }

    @Test
    void returnsEmptyListWhenNoTollsOnRoute() {
        TollPlazaRequest request = new TollPlazaRequest();
        request.setSourcePincode("560001");
        request.setDestinationPincode("411045");

        when(routingClient.getRoute("560001", "411045"))
                .thenReturn(new RouteDetails(
                        100.0,
                        List.of(
                                new RoutePoint(12.9716, 77.5946),
                                new RoutePoint(12.9720, 77.5950)
                        )
                ));

        when(repository.findAll()).thenReturn(List.of()); // no tolls

        TollPlazaResponse response = service.findTollPlazasBetween(request);

        assertNotNull(response.getRoute());
        assertEquals(0, response.getTollPlazas().size());
        assertEquals(100.0, response.getRoute().getDistanceInKm());
    }

    @Test
    void findsTollOnRoute() {
        TollPlazaRequest request = new TollPlazaRequest();
        request.setSourcePincode("560001");
        request.setDestinationPincode("411045");

        when(routingClient.getRoute("560001", "411045"))
                .thenReturn(new RouteDetails(
                        100.0,
                        List.of(
                                new RoutePoint(12.9716, 77.5946),
                                new RoutePoint(13.0, 77.6)
                        )
                ));

        TollPlaza plaza = new TollPlaza();
        plaza.setName("Test Toll");
        plaza.setLatitude(12.985);
        plaza.setLongitude(77.598);

        when(repository.findAll()).thenReturn(List.of(plaza));

        TollPlazaResponse response = service.findTollPlazasBetween(request);

        assertEquals(1, response.getTollPlazas().size());
        assertEquals("Test Toll", response.getTollPlazas().get(0).getName());
        assertTrue(response.getTollPlazas().get(0).getDistanceFromSource() >= 0);
    }
}

