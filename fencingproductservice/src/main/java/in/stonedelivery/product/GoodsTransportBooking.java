package in.stonedelivery.product;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "goods_transport_bookings")
public class GoodsTransportBooking {

    @Id
    private String id;

    private String customerId;
    private String pickupLocation;
    private String dropLocation;
    private String goodsType;
    private double quantity;
    private double weightKg;
    private String vehicleType;
    private String deliveryRequirements;
    private double distanceKm;
    private int estimatedTravelMinutes;
    private long estimatedFarePaise;

    private String status;
    private String paymentStatus;

    private String driverId;
    private String driverName;
    private String vehicleNumber;

    private Instant createdAt;
    private Instant updatedAt;

    public GoodsTransportBooking() {
        this.status = "PENDING";
        this.paymentStatus = "UNPAID";
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public void setPickupLocation(String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public String getDropLocation() {
        return dropLocation;
    }

    public void setDropLocation(String dropLocation) {
        this.dropLocation = dropLocation;
    }

    public String getGoodsType() {
        return goodsType;
    }

    public void setGoodsType(String goodsType) {
        this.goodsType = goodsType;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(double weightKg) {
        this.weightKg = weightKg;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getDeliveryRequirements() {
        return deliveryRequirements;
    }

    public void setDeliveryRequirements(
            String deliveryRequirements) {
        this.deliveryRequirements = deliveryRequirements;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public int getEstimatedTravelMinutes() {
        return estimatedTravelMinutes;
    }

    public void setEstimatedTravelMinutes(
            int estimatedTravelMinutes) {
        this.estimatedTravelMinutes =
                estimatedTravelMinutes;
    }

    public long getEstimatedFarePaise() {
        return estimatedFarePaise;
    }

    public void setEstimatedFarePaise(
            long estimatedFarePaise) {
        this.estimatedFarePaise =
                estimatedFarePaise;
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

    public String getDriverId() {
        return driverId;
    }

    public void setDriverId(String driverId) {
        this.driverId = driverId;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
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