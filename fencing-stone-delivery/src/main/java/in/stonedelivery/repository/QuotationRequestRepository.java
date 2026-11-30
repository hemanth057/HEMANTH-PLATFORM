package in.stonedelivery.repository;

import in.stonedelivery.model.QuotationRequest;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface QuotationRequestRepository extends MongoRepository<QuotationRequest, String> {
    List<QuotationRequest> findAllByOrderByCreatedAtDesc();
}
