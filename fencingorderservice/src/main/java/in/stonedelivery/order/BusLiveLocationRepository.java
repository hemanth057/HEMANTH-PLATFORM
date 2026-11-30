package in.stonedelivery.order;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface BusLiveLocationRepository
        extends MongoRepository<BusLiveLocation, String> {

    Optional<BusLiveLocation> findByTrackingCode(String trackingCode);

    Optional<BusLiveLocation> findByTripId(String tripId);
}