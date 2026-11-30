package in.stonedelivery.product;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface DriverRepository
        extends MongoRepository<Driver, String> {

    List<Driver> findByAvailableTrue();

    List<Driver> findByCityAndAvailableTrue(
            String city);

    List<Driver> findByVehicleTypeAndAvailableTrue(
            String vehicleType);
}