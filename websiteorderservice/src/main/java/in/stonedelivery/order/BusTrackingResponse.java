package in.stonedelivery.order;

import java.time.Instant;

public record BusTrackingResponse(
        String tripId,
        double latitude,
        double longitude,
        double accuracy,
        double speed,
        double heading,
        Instant recordedAt,
        Instant receivedAt,
        boolean trackingActive,
        boolean locationFresh,
        String message
) {}