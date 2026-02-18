package com.example.tollplaza.routing;

import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Simple routing client that simulates a straight line route between two
 * made-up coordinates per pincode. This keeps the assignment fully runnable
 * without external API keys while allowing the toll-detection logic to be tested.
 *
 * In a real-world scenario, replace this with a Mappls / Google Maps client.
 */
@Component
public class FakeRoutingClient implements RoutingClient {

    @Override
    public RouteDetails getRoute(String sourcePincode, String destinationPincode) {
        // Fake coordinates per pincode (just a few examples for demo/testing).
        // For unknown pincodes, fall back to a deterministic mapping.
        double[] src = pincodeToLatLng(sourcePincode);
        double[] dst = pincodeToLatLng(destinationPincode);

        double distanceKm = haversineKm(src[0], src[1], dst[0], dst[1]);

        // Simple polyline with just source and destination.
        List<RoutePoint> points = List.of(
                new RoutePoint(src[0], src[1]),
                new RoutePoint(dst[0], dst[1])
        );

        return new RouteDetails(distanceKm, points);
    }

    private double[] pincodeToLatLng(String pincode) {
        return switch (pincode) {
            case "560064" -> new double[]{13.0827, 77.6423}; // Bengaluru (approx)
            case "411045" -> new double[]{18.5204, 73.8567}; // Pune (approx)
            case "110001" -> new double[]{28.6139, 77.2090}; // New Delhi
            case "560001" -> new double[]{12.9716, 77.5946}; // Bengaluru
            default -> {
                // Simple hash-based fallback for other pincodes to keep behaviour deterministic.
                int hash = Math.abs(pincode.hashCode());
                double lat = 8.0 + (hash % 1700) / 100.0;   // 8 to 25 degrees
                double lng = 68.0 + (hash % 2900) / 100.0;  // 68 to 97 degrees
                yield new double[]{lat, lng};
            }
        };
    }

    private double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Earth radius in km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}

