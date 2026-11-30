package in.stonedelivery.product;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/goods-transport/driver/dashboard")
public class GoodsTransportDriverDashboardController {

    private final DriverRepository driverRepository;
    private final GoodsTransportBookingRepository bookingRepository;

    public GoodsTransportDriverDashboardController(
            DriverRepository driverRepository,
            GoodsTransportBookingRepository bookingRepository) {

        this.driverRepository = driverRepository;
        this.bookingRepository = bookingRepository;
    }

    @GetMapping("/{driverId}")
    public ResponseEntity<?> getDashboard(
            @PathVariable String driverId) {

        Driver driver = driverRepository
                .findById(driverId)
                .orElse(null);

        if (driver == null) {
            return ResponseEntity
                    .notFound()
                    .build();
        }

        List<GoodsTransportBooking> jobs =
                bookingRepository
                        .findByDriverIdOrderByCreatedAtDesc(
                                driverId);

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("driverId", driver.getId());
        response.put("driverName", driver.getName());
        response.put("phone", driver.getPhone());
        response.put("vehicleNumber",
                driver.getVehicleNumber());
        response.put("vehicleType",
                driver.getVehicleType());
        response.put("city", driver.getCity());
        response.put("available",
                driver.isAvailable());
        response.put("jobs", jobs);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{driverId}/return-loads")
    public ResponseEntity<?> getReturnLoads(
            @PathVariable String driverId,
            @RequestParam String location) {

        Driver driver = driverRepository
                .findById(driverId)
                .orElse(null);

        if (driver == null) {
            return ResponseEntity
                    .notFound()
                    .build();
        }

        List<GoodsTransportBooking> returnLoads =
                bookingRepository
                        .findByStatusAndPickupLocationOrderByCreatedAtAsc(
                                "PENDING",
                                location);

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("driverId", driver.getId());
        response.put("driverName", driver.getName());
        response.put("currentLocation", location);
        response.put("returnLoads", returnLoads);

        return ResponseEntity.ok(response);
    }
}