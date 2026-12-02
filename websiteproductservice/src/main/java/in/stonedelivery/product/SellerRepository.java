package in.stonedelivery.product;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface SellerRepository
        extends MongoRepository<Seller, String> {

    List<Seller> findByActiveTrue();

    List<Seller> findBySellerTypeAndActiveTrue(
            String sellerType);

    List<Seller> findByCityAndActiveTrue(
            String city);

    List<Seller> findByVerifiedTrueAndActiveTrue();

    boolean existsByMobile(String mobile);

    boolean existsByEmail(String email);

    Seller findByEmail(String email);

    Seller findFirstByBusinessNameIgnoreCase(String businessName);

    Seller findFirstByNameIgnoreCase(String name);
}