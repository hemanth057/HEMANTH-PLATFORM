
package in.stonedelivery.order.busbooking;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface BusRepository extends MongoRepository<Bus, String> {

    List<Bus> findByOperatorId(String operatorId);

    List<Bus> findByActiveTrue();

    List<Bus> findByFromCityIgnoreCaseAndToCityIgnoreCaseAndActiveTrue(
            String fromCity,
            String toCity
    );
}
