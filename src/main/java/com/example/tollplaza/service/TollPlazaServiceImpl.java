package com.example.tollplaza.service;

import com.example.tollplaza.dto.RouteDto;
import com.example.tollplaza.dto.TollPlazaDto;
import com.example.tollplaza.dto.TollPlazaRequest;
import com.example.tollplaza.dto.TollPlazaResponse;
import com.example.tollplaza.exception.BusinessException;
import com.example.tollplaza.model.TollPlaza;
import com.example.tollplaza.repository.TollPlazaRepository;
import com.example.tollplaza.routing.RouteDetails;
import com.example.tollplaza.routing.RoutePoint;
import com.example.tollplaza.routing.RoutingClient;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class TollPlazaServiceImpl implements TollPlazaService {

    private static final double TOLL_MATCH_RADIUS_KM = 5.0; // configurable threshold

    private final RoutingClient routingClient;
    private final TollPlazaRepository tollPlazaRepository;

    public TollPlazaServiceImpl(RoutingClient routingClient,
                                TollPlazaRepository tollPlazaRepository) {
        this.routingClient = routingClient;
        this.tollPlazaRepository = tollPlazaRepository;
    }

    @Override
    @Cacheable(cacheNames = "tollPlazasByRoute",
            key = "#request.sourcePincode + '-' + #request.destinationPincode")
    public TollPlazaResponse findTollPlazasBetween(TollPlazaRequest request) {
        if (Objects.equals(request.getSourcePincode(), request.getDestinationPincode())) {
            throw new BusinessException("Source and destination pincodes cannot be the same");
        }

        RouteDetails routeDetails = routingClient.getRoute(request.getSourcePincode(), request.getDestinationPincode());

        List<TollPlaza> allTolls = tollPlazaRepository.findAll();

        List<TollPlazaDto> tollDtos = allTolls.stream()
                .map(toll -> toDtoIfOnRoute(toll, routeDetails))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingDouble(TollPlazaDto::getDistanceFromSource))
                .collect(Collectors.toList());

        RouteDto routeDto = RouteDto.builder()
                .sourcePincode(request.getSourcePincode())
                .destinationPincode(request.getDestinationPincode())
                .distanceInKm(routeDetails.getDistanceInKm())
                .build();

        return TollPlazaResponse.builder()
                .route(routeDto)
                .tollPlazas(tollDtos)
                .build();
    }

    private TollPlazaDto toDtoIfOnRoute(TollPlaza toll, RouteDetails route) {
        double minDistanceToRouteKm = Double.MAX_VALUE;
        double distanceFromSourceKmAtClosestPoint = 0.0;

        List<RoutePoint> points = route.getPoints();
        double cumulativeDistanceFromSource = 0.0;

        for (int i = 0; i < points.size() - 1; i++) {
            RoutePoint a = points.get(i);
            RoutePoint b = points.get(i + 1);

            double segmentLength = haversineKm(a.getLatitude(), a.getLongitude(), b.getLatitude(), b.getLongitude());

            double[] projectionResult = distanceFromPointToSegmentKm(
                    toll.getLatitude(), toll.getLongitude(),
                    a.getLatitude(), a.getLongitude(),
                    b.getLatitude(), b.getLongitude(),
                    segmentLength
            );

            double distanceToSegment = projectionResult[0];
            double distanceFromSourceAlongSegment = cumulativeDistanceFromSource + projectionResult[1];

            if (distanceToSegment < minDistanceToRouteKm) {
                minDistanceToRouteKm = distanceToSegment;
                distanceFromSourceKmAtClosestPoint = distanceFromSourceAlongSegment;
            }

            cumulativeDistanceFromSource += segmentLength;
        }

        if (minDistanceToRouteKm <= TOLL_MATCH_RADIUS_KM) {
            return TollPlazaDto.builder()
                    .name(toll.getName())
                    .latitude(toll.getLatitude())
                    .longitude(toll.getLongitude())
                    .distanceFromSource(distanceFromSourceKmAtClosestPoint)
                    .build();
        }

        return null;
    }

    private double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    /**
     * Returns [distanceToSegmentKm, distanceFromAAlongSegmentKm]
     */
    private double[] distanceFromPointToSegmentKm(double latP, double lonP,
                                                  double latA, double lonA,
                                                  double latB, double lonB,
                                                  double segmentLengthKm) {
        // Approximate projection using simple 2D geometry in degrees,
        // which is good enough for small segments.
        double xP = lonP;
        double yP = latP;
        double xA = lonA;
        double yA = latA;
        double xB = lonB;
        double yB = latB;

        double dx = xB - xA;
        double dy = yB - yA;
        double length2 = dx * dx + dy * dy;

        double t;
        if (length2 == 0) {
            t = 0;
        } else {
            t = ((xP - xA) * dx + (yP - yA) * dy) / length2;
            t = Math.max(0, Math.min(1, t));
        }

        double xProj = xA + t * dx;
        double yProj = yA + t * dy;

        double distanceToSegmentKm = haversineKm(latP, lonP, yProj, xProj);
        double distanceFromAAlongSegmentKm = segmentLengthKm * t;

        return new double[]{distanceToSegmentKm, distanceFromAAlongSegmentKm};
    }
}

