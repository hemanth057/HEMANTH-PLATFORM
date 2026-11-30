
package in.stonedelivery.fencingpaymentservice;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import in.stonedelivery.fencingpaymentservice.model.PaymentRecord;

public interface PaymentRepository
        extends MongoRepository<PaymentRecord, String> {

    // Customer payment history
    List<PaymentRecord>
    findByCustomerEmailOrderByCreatedAtDesc(
            String customerEmail);

    // Find payment using HEMANTH order ID
    Optional<PaymentRecord>
    findByOrderId(
            String orderId);

    // Find payment using Razorpay order ID
    Optional<PaymentRecord>
    findByProviderOrderId(
            String providerOrderId);

    // Find payment using Razorpay payment ID
    Optional<PaymentRecord>
    findByProviderPaymentId(
            String providerPaymentId);

    // Find all payments belonging to a particular status
    List<PaymentRecord>
    findByStatus(
            String status);
}
