package in.stonedelivery.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document("quotation_requests")
public class QuotationRequest {
    @Id
    private String id;
    @NotBlank @Size(max = 100)
    private String customerName;
    @NotBlank @Size(max = 20)
    private String phone;
    @NotBlank @Size(max = 100)
    private String product;
    @NotNull @Min(1)
    private Integer quantity;
    @Size(max = 150)
    private String dimensions;
    @NotBlank @Size(max = 100)
    private String deliveryTown;
    @NotBlank @Size(max = 1000)
    private String deliveryAddress;
    @Size(max = 40)
    private String transportPreference;
    @Size(max = 1000)
    private String notes;

    private String status = "NEW";
    private Double stoneTotal;
    private Double transportCharge;
    private Double workerCharge;
    private Double taxAmount;
    private Double grandTotal;
    private String lorryOwner;
    private String vehicleNumber;
    private String driverPhone;
    private String deliveryNotes;
    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    public QuotationRequest() {}

    public void markUpdated() { this.updatedAt = Instant.now(); }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getProduct() { return product; }
    public void setProduct(String product) { this.product = product; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public String getDimensions() { return dimensions; }
    public void setDimensions(String dimensions) { this.dimensions = dimensions; }
    public String getDeliveryTown() { return deliveryTown; }
    public void setDeliveryTown(String deliveryTown) { this.deliveryTown = deliveryTown; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public String getTransportPreference() { return transportPreference; }
    public void setTransportPreference(String transportPreference) { this.transportPreference = transportPreference; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Double getStoneTotal() { return stoneTotal; }
    public void setStoneTotal(Double stoneTotal) { this.stoneTotal = stoneTotal; }
    public Double getTransportCharge() { return transportCharge; }
    public void setTransportCharge(Double transportCharge) { this.transportCharge = transportCharge; }
    public Double getWorkerCharge() { return workerCharge; }
    public void setWorkerCharge(Double workerCharge) { this.workerCharge = workerCharge; }
    public Double getTaxAmount() { return taxAmount; }
    public void setTaxAmount(Double taxAmount) { this.taxAmount = taxAmount; }
    public Double getGrandTotal() { return grandTotal; }
    public void setGrandTotal(Double grandTotal) { this.grandTotal = grandTotal; }
    public String getLorryOwner() { return lorryOwner; }
    public void setLorryOwner(String lorryOwner) { this.lorryOwner = lorryOwner; }
    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
    public String getDriverPhone() { return driverPhone; }
    public void setDriverPhone(String driverPhone) { this.driverPhone = driverPhone; }
    public String getDeliveryNotes() { return deliveryNotes; }
    public void setDeliveryNotes(String deliveryNotes) { this.deliveryNotes = deliveryNotes; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
