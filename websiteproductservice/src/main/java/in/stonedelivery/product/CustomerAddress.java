package in.stonedelivery.product;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "customer_addresses")
public class CustomerAddress {

    @Id
    private String addressId;

    private String customerEmail;

    private String label;

    private String receiverName;

    private String mobile;

    private String house;

    private String street;

    private String village;

    private String city;

    private String state;

    private String pincode;

    private boolean defaultAddress;

    private boolean active;

    private Instant createdAt;

    private Instant updatedAt;

    public CustomerAddress() {
    }

    public CustomerAddress(
            String receiverName,
            String mobile,
            String house,
            String street,
            String village,
            String city,
            String state,
            String pincode,
            String label) {

        this.addressId =
                UUID.randomUUID().toString();

        this.receiverName = receiverName;
        this.mobile = mobile;
        this.house = house;
        this.street = street;
        this.village = village;
        this.city = city;
        this.state = state;
        this.pincode = pincode;
        this.label = label;

        this.defaultAddress = false;
        this.active = true;

        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public String getAddressId() {
        return addressId;
    }

    public void setAddressId(String addressId) {
        this.addressId = addressId;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getHouse() {
        return house;
    }

    public void setHouse(String house) {
        this.house = house;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getVillage() {
        return village;
    }

    public void setVillage(String village) {
        this.village = village;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public boolean isDefaultAddress() {
        return defaultAddress;
    }

    public void setDefaultAddress(boolean defaultAddress) {
        this.defaultAddress = defaultAddress;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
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