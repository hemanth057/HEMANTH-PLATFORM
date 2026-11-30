package in.stonedelivery.product;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class GoogleMapsService {

    @Value("${google.maps.api-key}")
    private String apiKey;

    private final RestClient restClient;

    public GoogleMapsService() {
        this.restClient = RestClient.create();
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> getDistanceAndDuration(
            String pickup,
            String destination) {

        if (pickup == null || pickup.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Pickup location is required");
        }

        if (destination == null || destination.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Destination is required");
        }

        Map<String, Object> originLocation =
                new HashMap<>();

        originLocation.put(
                "address",
                pickup);

        Map<String, Object> destinationLocation =
                new HashMap<>();

        destinationLocation.put(
                "address",
                destination);

        Map<String, Object> requestBody =
                new HashMap<>();

        requestBody.put(
                "origin",
                originLocation);

        requestBody.put(
                "destination",
                destinationLocation);

        requestBody.put(
                "travelMode",
                "DRIVE");

        requestBody.put(
                "routingPreference",
                "TRAFFIC_UNAWARE");

        requestBody.put(
                "computeAlternativeRoutes",
                false);

        requestBody.put(
                "regionCode",
                "IN");

        Map<String, Object> response =
                restClient.post()
                        .uri(
                            "https://routes.googleapis.com/"
                            + "directions/v2:computeRoutes")
                        .header(
                            "Content-Type",
                            "application/json")
                        .header(
                            "X-Goog-Api-Key",
                            apiKey)
                        .header(
                            "X-Goog-FieldMask",
                            "routes.distanceMeters,"
                            + "routes.duration")
                        .body(requestBody)
                        .retrieve()
                        .body(Map.class);

        if (response == null) {
            throw new RuntimeException(
                    "Google Maps returned an empty response");
        }

        List<Map<String, Object>> routes =
                (List<Map<String, Object>>)
                        response.get("routes");

        if (routes == null || routes.isEmpty()) {
            throw new RuntimeException(
                    "Google Maps could not find a route");
        }

        Map<String, Object> route =
                routes.get(0);

        Number distanceMeters =
                (Number) route.get("distanceMeters");

        String duration =
                (String) route.get("duration");

        if (distanceMeters == null || duration == null) {
            throw new RuntimeException(
                    "Google Maps returned incomplete route data");
        }

        double distanceKm =
                distanceMeters.doubleValue() / 1000.0;

        int travelMinutes =
                parseDurationMinutes(duration);

        Map<String, Object> result =
                new HashMap<>();

        result.put(
                "distanceKm",
                distanceKm);

        result.put(
                "estimatedTravelMinutes",
                travelMinutes);

        return result;
    }

    private int parseDurationMinutes(
            String duration) {

        String secondsText =
                duration.replace("s", "");

        double seconds =
                Double.parseDouble(secondsText);

        return (int) Math.ceil(
                seconds / 60.0);
    }
}