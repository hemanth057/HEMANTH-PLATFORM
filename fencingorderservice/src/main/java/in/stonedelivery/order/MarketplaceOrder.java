package in.stonedelivery.order;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "marketplace_orders")
public class MarketplaceOrder {

    @Id
    private String id;

    private String customerEmail;
    private String customerName;
    private String phone;
    private String address;

    private List<Item> items = new ArrayList<>();

    private long subtotalPaise;
    private long deliveryChargePaise;
    private long discountPaise;
    private long totalPaise;

    private String currency = "INR";
    private String status = "PENDING_PAYMENT";
    private String paymentStatus = "PENDING";

    private Instant createdAt;
    private Instant updatedAt;

    public MarketplaceOrder() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public List<Item> getItems() {
        return items;
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }

    public long getSubtotalPaise() {
        return subtotalPaise;
    }

    public void setSubtotalPaise(long subtotalPaise) {
        this.subtotalPaise = subtotalPaise;
    }

    public long getDeliveryChargePaise() {
        return deliveryChargePaise;
    }

    public void setDeliveryChargePaise(long deliveryChargePaise) {
        this.deliveryChargePaise = deliveryChargePaise;
    }

    public long getDiscountPaise() {
        return discountPaise;
    }

    public void setDiscountPaise(long discountPaise) {
        this.discountPaise = discountPaise;
    }

    public long getTotalPaise() {
        return totalPaise;
    }

    public void setTotalPaise(long totalPaise) {
        this.totalPaise = totalPaise;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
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

    public static class Item {

        private String productId;
        private String productName;
        private String imageUrl;
        private int quantity;
        private long pricePaise;

        public Item() {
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

        public String getImageUrl() {
            return imageUrl;
        }

        public void setImageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public long getPricePaise() {
            return pricePaise;
        }

        public void setPricePaise(long pricePaise) {
            this.pricePaise = pricePaise;
        }
    }
}