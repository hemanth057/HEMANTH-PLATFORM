package in.stonedelivery.web;

import in.stonedelivery.model.QuotationRequest;
import in.stonedelivery.repository.QuotationRequestRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class QuotationController {
    private final QuotationRequestRepository repository;

    public QuotationController(QuotationRequestRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/products")
    public List<Map<String, String>> products() {
        return List.of(
                Map.of("id", "standard", "name", "Standard fencing stones",
                        "description", "Confirm dimensions and finish in your quotation."),
                Map.of("id", "large", "name", "Large fencing stones",
                        "description", "For larger posts or specific requirements."),
                Map.of("id", "custom", "name", "Custom size",
                        "description", "Tell us your required dimensions.")
        );
    }

    @PostMapping("/quotations")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> create(@Valid @RequestBody QuotationRequest request) {
        request.setStatus("NEW");
        request.setCreatedAt(Instant.now());
        request.markUpdated();
        QuotationRequest saved = repository.save(request);
        return Map.of("id", saved.getId(),
                "message", "Quotation request received. Our team will contact you to confirm pricing and delivery.");
    }

    @GetMapping("/admin/quotations")
    public List<QuotationRequest> all() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    @PatchMapping("/admin/quotations/{id}")
    public QuotationRequest update(@PathVariable String id, @RequestBody QuotationRequest changes) {
        QuotationRequest existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quotation not found"));

        if (changes.getStatus() != null && !changes.getStatus().isBlank()) {
            existing.setStatus(changes.getStatus().trim().toUpperCase());
        }
        if (changes.getStoneTotal() != null) existing.setStoneTotal(changes.getStoneTotal());
        if (changes.getTransportCharge() != null) existing.setTransportCharge(changes.getTransportCharge());
        if (changes.getWorkerCharge() != null) existing.setWorkerCharge(changes.getWorkerCharge());
        if (changes.getTaxAmount() != null) existing.setTaxAmount(changes.getTaxAmount());
        if (changes.getGrandTotal() != null) existing.setGrandTotal(changes.getGrandTotal());
        if (changes.getLorryOwner() != null) existing.setLorryOwner(changes.getLorryOwner());
        if (changes.getVehicleNumber() != null) existing.setVehicleNumber(changes.getVehicleNumber());
        if (changes.getDriverPhone() != null) existing.setDriverPhone(changes.getDriverPhone());
        if (changes.getDeliveryNotes() != null) existing.setDeliveryNotes(changes.getDeliveryNotes());

        existing.markUpdated();
        return repository.save(existing);
    }
}
