package com.example.tollplaza.routing;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class RouteDetails {
    private final double distanceInKm;
    /**
     * Ordered list of points from source to destination.
     */
    private final List<RoutePoint> points;
}

