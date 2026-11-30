
package in.stonedelivery.product;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/marketplace")
public class AdminMarketplaceController {

    private final ProductRepository productRepository;
    private final SellerRepository sellerRepository;
    private final DriverRepository driverRepository;
    private final DeliveryBookingRepository deliveryBookingRepository;

    public AdminMarketplaceController(
            ProductRepository productRepository,
            SellerRepository sellerRepository,
            DriverRepository driverRepository,
            DeliveryBookingRepository deliveryBookingRepository) {

        this.productRepository = productRepository;
        this.sellerRepository = sellerRepository;
        this.driverRepository = driverRepository;
        this.deliveryBookingRepository = deliveryBookingRepository;
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getSummary() {

        List<Product> products = productRepository.findAll();
        List<Seller> sellers = sellerRepository.findAll();
        List<Driver> drivers = driverRepository.findAll();
        List<DeliveryBooking> bookings =
                deliveryBookingRepository.findAll();

        long activeProducts = 0;
        long availableDrivers = 0;
        long pendingBookings = 0;

        for (Product product : products) {
            if (product.isActive()) {
                activeProducts++;
            }
        }

        for (Driver driver : drivers) {
            if (driver.isAvailable()) {
                availableDrivers++;
            }
        }

        for (DeliveryBooking booking : bookings) {
            if ("PENDING".equalsIgnoreCase(booking.getStatus())) {
                pendingBookings++;
            }
        }

        Map<String, Object> summary = new LinkedHashMap<>();

        summary.put("totalProducts", products.size());
        summary.put("activeProducts", activeProducts);
        summary.put("totalSellers", sellers.size());
        summary.put("totalDrivers", drivers.size());
        summary.put("availableDrivers", availableDrivers);
        summary.put("totalDeliveryBookings", bookings.size());
        summary.put("pendingDeliveryBookings", pendingBookings);

        return new ResponseEntity<>(summary, HttpStatus.OK);
    }
}
