package in.stonedelivery.product;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface CustomerProfileRepository
        extends MongoRepository<CustomerProfile, String> {

    CustomerProfile findByEmail(String email);
}