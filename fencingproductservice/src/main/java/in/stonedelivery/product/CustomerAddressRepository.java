package in.stonedelivery.product;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface CustomerAddressRepository
        extends MongoRepository<CustomerAddress, String> {

    List<CustomerAddress>
    findByCustomerEmailAndActiveTrue(
            String customerEmail);

    Optional<CustomerAddress>
    findByAddressIdAndCustomerEmailAndActiveTrue(
            String addressId,
            String customerEmail);

    Optional<CustomerAddress>
    findByCustomerEmailAndDefaultAddressTrueAndActiveTrue(
            String customerEmail);
}