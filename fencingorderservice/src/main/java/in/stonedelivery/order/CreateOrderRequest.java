package in.stonedelivery.order;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateOrderRequest {

    @NotBlank(message = "Product ID is required.")
    private String productId;

    @NotBlank(message = "Product name is required.")
    private String productName;

    @NotNull(message = "Quantity is required.")
    @Min(
        value = 50,
        message = "Automatic orders require at least 50 stones. "
                + "Please request a manual quotation for smaller quantities."
    )
    @Max(
        value = 10000,
        message = "Quantity cannot exceed 10000 stones."
    )
    private Integer quantity;

    @NotBlank(message = "Stone size is required.")
    private String size;

    @NotBlank(message = "Delivery town is required.")
    private String deliveryTown;

    @NotBlank(message = "Delivery address is required.")
    private String deliveryAddress;

    @Size(max = 1000, message = "Notes cannot exceed 1000 characters.")
    private String notes;

    @NotNull(message = "Delivery distance is required.")
    @DecimalMin(
        value = "0.0",
        message = "Delivery distance cannot be negative."
    )
    @DecimalMax(
        value = "1000.0",
        message = "Delivery distance cannot exceed 1000 km."
    )
    private BigDecimal distanceKm;

    public CreateOrderRequest() {
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getDeliveryTown() {
        return deliveryTown;
    }

    public void setDeliveryTown(String deliveryTown) {
        this.deliveryTown = deliveryTown;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public BigDecimal getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(BigDecimal distanceKm) {
        this.distanceKm = distanceKm;
    }
}