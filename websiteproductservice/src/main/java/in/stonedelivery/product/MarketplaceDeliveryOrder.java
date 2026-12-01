package in.stonedelivery.product;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "marketplace_delivery_orders")
public class MarketplaceDeliveryOrder {

    @Id
    private String id;

    @Indexed(unique = true)
    private String orderId;

    private String serviceType;
    private String customerId;
    private String customerName;
    private String phone;
    private String pickupAddress;
    private String deliveryAddress;

    private List<Item> items = new ArrayList<>();

    private String status = "REQUESTED";

    // Per-seller preparation checkpoints for marketplace orders.
    private List<SellerPickup> sellerPickups = new ArrayList<>();

    private String deliveryPartnerId;
    private String deliveryPartnerName;

    private Double distanceKm;
    private Double deliveryCharge;

    // Delivery fee breakdown
    private Double baseDeliveryFee;
    private Double distanceFee;
    private Double serviceFee;
    private Double discount;

    // Location coordinates
    private Double customerLatitude;
    private Double customerLongitude;
    private Double partnerLatitude;
    private Double partnerLongitude;

    // Cancellation details
    private String cancellationReason;

    private Instant createdAt;
    private Instant updatedAt;

    public MarketplaceDeliveryOrder() {
    }

    public List<SellerPickup> getSellerPickups() {
        return sellerPickups;
    }

    public void setSellerPickups(List<SellerPickup> sellerPickups) {
        this.sellerPickups = sellerPickups == null ? new ArrayList<>() : sellerPickups;
    }

    public static class SellerPickup {
        private String sellerId;
        private String sellerName;
        private String sellerPhone;
        private String pickupAddress;
        private String status = "AWAITING_SELLER";
        private List<Item> items = new ArrayList<>();
        private Instant updatedAt;

        public SellerPickup() {
        }

        public String getSellerId() { return sellerId; }
        public void setSellerId(String sellerId) { this.sellerId = sellerId; }
        public String getSellerName() { return sellerName; }
        public void setSellerName(String sellerName) { this.sellerName = sellerName; }
        public String getSellerPhone() { return sellerPhone; }
        public void setSellerPhone(String sellerPhone) { this.sellerPhone = sellerPhone; }
        public String getPickupAddress() { return pickupAddress; }
        public void setPickupAddress(String pickupAddress) { this.pickupAddress = pickupAddress; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public List<Item> getItems() { return items; }
        public void setItems(List<Item> items) { this.items = items == null ? new ArrayList<>() : items; }
        public Instant getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    }

    public static class Item {

        private String name;
        private int quantity;

        public Item() {
        }

        public Item(String name, int quantity) {
            this.name = name;
            this.quantity = quantity;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPickupAddress() {
        return pickupAddress;
    }

    public void setPickupAddress(String pickupAddress) {
        this.pickupAddress = pickupAddress;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public List<Item> getItems() {
        return items;
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDeliveryPartnerId() {
        return deliveryPartnerId;
    }

    public void setDeliveryPartnerId(String deliveryPartnerId) {
        this.deliveryPartnerId = deliveryPartnerId;
    }

    public String getDeliveryPartnerName() {
        return deliveryPartnerName;
    }

    public void setDeliveryPartnerName(String deliveryPartnerName) {
        this.deliveryPartnerName = deliveryPartnerName;
    }

    public Double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(Double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public Double getDeliveryCharge() {
        return deliveryCharge;
    }

    public void setDeliveryCharge(Double deliveryCharge) {
        this.deliveryCharge = deliveryCharge;
    }

    public Double getBaseDeliveryFee() {
        return baseDeliveryFee;
    }

    public void setBaseDeliveryFee(Double baseDeliveryFee) {
        this.baseDeliveryFee = baseDeliveryFee;
    }

    public Double getDistanceFee() {
        return distanceFee;
    }

    public void setDistanceFee(Double distanceFee) {
        this.distanceFee = distanceFee;
    }

    public Double getServiceFee() {
        return serviceFee;
    }

    public void setServiceFee(Double serviceFee) {
        this.serviceFee = serviceFee;
    }

    public Double getDiscount() {
        return discount;
    }

    public void setDiscount(Double discount) {
        this.discount = discount;
    }

    public Double getCustomerLatitude() {
        return customerLatitude;
    }

    public void setCustomerLatitude(Double customerLatitude) {
        this.customerLatitude = customerLatitude;
    }

    public Double getCustomerLongitude() {
        return customerLongitude;
    }

    public void setCustomerLongitude(Double customerLongitude) {
        this.customerLongitude = customerLongitude;
    }

    public Double getPartnerLatitude() {
        return partnerLatitude;
    }

    public void setPartnerLatitude(Double partnerLatitude) {
        this.partnerLatitude = partnerLatitude;
    }

    public Double getPartnerLongitude() {
        return partnerLongitude;
    }

    public void setPartnerLongitude(Double partnerLongitude) {
        this.partnerLongitude = partnerLongitude;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}