package com.example.tollplaza.routing;

public interface RoutingClient {

    /**
     * Resolve route details between two pincodes.
     * In a real implementation this would call Google Maps, Mappls, etc.
     */
    RouteDetails getRoute(String sourcePincode, String destinationPincode);
}

