package in.stonedelivery.product;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers/addresses")
public class CustomerAddressController {

    private final CustomerAddressRepository addressRepository;

    public CustomerAddressController(
            CustomerAddressRepository addressRepository) {

        this.addressRepository = addressRepository;
    }

    @GetMapping
    public ResponseEntity<?> getAddresses(
            Authentication authentication) {

        String email = getEmail(authentication);

        if (email == null) {
            return unauthorized();
        }

        List<CustomerAddress> addresses =
                addressRepository
                        .findByCustomerEmailAndActiveTrue(email);

        return ResponseEntity.ok(addresses);
    }

    @PostMapping
    public ResponseEntity<?> addAddress(
            Authentication authentication,
            @RequestBody CustomerAddress request) {

        String email = getEmail(authentication);

        if (email == null) {
            return unauthorized();
        }

        CustomerAddress address =
                new CustomerAddress();

        address.setAddressId(
                java.util.UUID.randomUUID().toString());

        address.setCustomerEmail(email);

        address.setLabel(
                safe(request.getLabel()));

        address.setReceiverName(
                safe(request.getReceiverName()));

        address.setMobile(
                safe(request.getMobile()));

        address.setHouse(
                safe(request.getHouse()));

        address.setStreet(
                safe(request.getStreet()));

        address.setVillage(
                safe(request.getVillage()));

        address.setCity(
                safe(request.getCity()));

        address.setState(
                safe(request.getState()));

        address.setPincode(
                safe(request.getPincode()));

        address.setDefaultAddress(
                request.isDefaultAddress());

        address.setActive(true);

        address.setCreatedAt(Instant.now());
        address.setUpdatedAt(Instant.now());

        if (address.isDefaultAddress()) {
            clearExistingDefault(email);
        }

        CustomerAddress saved =
                addressRepository.save(address);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(saved);
    }

    @PutMapping("/{addressId}")
    public ResponseEntity<?> updateAddress(
            Authentication authentication,
            @PathVariable String addressId,
            @RequestBody CustomerAddress request) {

        String email = getEmail(authentication);

        if (email == null) {
            return unauthorized();
        }

        CustomerAddress address =
                addressRepository
                        .findByAddressIdAndCustomerEmailAndActiveTrue(
                                addressId,
                                email)
                        .orElse(null);

        if (address == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Address not found.");
        }

        address.setLabel(
                safe(request.getLabel()));

        address.setReceiverName(
                safe(request.getReceiverName()));

        address.setMobile(
                safe(request.getMobile()));

        address.setHouse(
                safe(request.getHouse()));

        address.setStreet(
                safe(request.getStreet()));

        address.setVillage(
                safe(request.getVillage()));

        address.setCity(
                safe(request.getCity()));

        address.setState(
                safe(request.getState()));

        address.setPincode(
                safe(request.getPincode()));

        if (request.isDefaultAddress()) {
            clearExistingDefault(email);
        }

        address.setDefaultAddress(
                request.isDefaultAddress());

        address.setUpdatedAt(Instant.now());

        CustomerAddress saved =
                addressRepository.save(address);

        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{addressId}/default")
    public ResponseEntity<?> makeDefault(
            Authentication authentication,
            @PathVariable String addressId) {

        String email = getEmail(authentication);

        if (email == null) {
            return unauthorized();
        }

        CustomerAddress address =
                addressRepository
                        .findByAddressIdAndCustomerEmailAndActiveTrue(
                                addressId,
                                email)
                        .orElse(null);

        if (address == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Address not found.");
        }

        clearExistingDefault(email);

        address.setDefaultAddress(true);
        address.setUpdatedAt(Instant.now());

        return ResponseEntity.ok(
                addressRepository.save(address));
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<?> deleteAddress(
            Authentication authentication,
            @PathVariable String addressId) {

        String email = getEmail(authentication);

        if (email == null) {
            return unauthorized();
        }

        CustomerAddress address =
                addressRepository
                        .findByAddressIdAndCustomerEmailAndActiveTrue(
                                addressId,
                                email)
                        .orElse(null);

        if (address == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Address not found.");
        }

        address.setActive(false);
        address.setDefaultAddress(false);
        address.setUpdatedAt(Instant.now());

        addressRepository.save(address);

        return ResponseEntity.ok(
                "Address deleted successfully.");
    }

    private void clearExistingDefault(
            String email) {

        List<CustomerAddress> addresses =
                addressRepository
                        .findByCustomerEmailAndActiveTrue(email);

        for (CustomerAddress address : addresses) {

            if (address.isDefaultAddress()) {

                address.setDefaultAddress(false);
                address.setUpdatedAt(Instant.now());

                addressRepository.save(address);
            }
        }
    }

    private String getEmail(
            Authentication authentication) {

        if (authentication == null
                || authentication.getName() == null
                || authentication.getName().trim().isEmpty()) {

            return null;
        }

        return authentication.getName()
                .trim()
                .toLowerCase();
    }

    private String safe(String value) {

        if (value == null) {
            return "";
        }

        return value.trim();
    }

    private ResponseEntity<?> unauthorized() {

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body("User is not logged in.");
    }
}