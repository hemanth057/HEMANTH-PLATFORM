
package in.stonedelivery.order.busbooking;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface BusOperatorRepository
        extends MongoRepository<BusOperator, String> {

    BusOperator findByEmail(String email);

    boolean existsByEmail(String email);

    List<BusOperator> findByApprovalStatus(String approvalStatus);

    List<BusOperator> findByApprovalStatusAndActiveTrue(
            String approvalStatus);
}
