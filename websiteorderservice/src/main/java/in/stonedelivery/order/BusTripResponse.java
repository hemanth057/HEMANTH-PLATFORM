
package in.stonedelivery.order;

public record BusTripResponse(

        String providerTripId,

        String operatorName,

        String busType,

        String departureTime,

        String arrivalTime,

        String duration,

        long farePaise,

        int availableSeats,

        String boardingPoint,

        String droppingPoint,

        String source

) {
}
