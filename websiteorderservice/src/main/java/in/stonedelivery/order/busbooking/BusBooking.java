
package in.stonedelivery.order.busbooking;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "bus_bookings")
public class BusBooking {

    @Id
    private String id;

    private String bookingReference;
    private String customerEmail;
    private String customerName;
    private String phone;

    private String tripId;
    private String operatorName;
    private String source;
    private String destination;
    private String journeyDate;

    private List<String> seatNumbers = new ArrayList<>();

    private long totalFarePaise;
    private String currency = "INR";

    private String inventoryMode = "DEVELOPMENT";

    private String bookingStatus = "PENDING_PAYMENT";
    private String paymentStatus = "PENDING";
    private String supplierStatus = "NOT_CONFIRMED";

    // Razorpay payment details
    private String razorpayOrderId;
    private String razorpayPaymentId;
    private String razorpaySignature;
    private String paymentFailureReason;

    private Instant reservationExpiresAt;
    private Instant createdAt;
    private Instant updatedAt;

    public BusBooking() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBookingReference() {
        return bookingReference;
    }

    public void setBookingReference(String value) {
        this.bookingReference = value;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String value) {
        this.customerEmail = value;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String value) {
        this.customerName = value;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String value) {
        this.phone = value;
    }

    public String getTripId() {
        return tripId;
    }

    public void setTripId(String value) {
        this.tripId = value;
    }

    public String getOperatorName() {
        return operatorName;
    }

    public void setOperatorName(String value) {
        this.operatorName = value;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String value) {
        this.source = value;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String value) {
        this.destination = value;
    }

    public String getJourneyDate() {
        return journeyDate;
    }

    public void setJourneyDate(String value) {
        this.journeyDate = value;
    }

    public List<String> getSeatNumbers() {
        return seatNumbers;
    }

    public void setSeatNumbers(List<String> value) {
        this.seatNumbers = value;
    }

    public long getTotalFarePaise() {
        return totalFarePaise;
    }

    public void setTotalFarePaise(long value) {
        this.totalFarePaise = value;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String value) {
        this.currency = value;
    }

    public String getInventoryMode() {
        return inventoryMode;
    }

    public void setInventoryMode(String value) {
        this.inventoryMode = value;
    }

    public String getBookingStatus() {
        return bookingStatus;
    }

    public void setBookingStatus(String value) {
        this.bookingStatus = value;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String value) {
        this.paymentStatus = value;
    }

    public String getSupplierStatus() {
        return supplierStatus;
    }

    public void setSupplierStatus(String value) {
        this.supplierStatus = value;
    }

    // Razorpay getters and setters

    public String getRazorpayOrderId() {
        return razorpayOrderId;
    }

    public void setRazorpayOrderId(String razorpayOrderId) {
        this.razorpayOrderId = razorpayOrderId;
    }

    public String getRazorpayPaymentId() {
        return razorpayPaymentId;
    }

    public void setRazorpayPaymentId(String razorpayPaymentId) {
        this.razorpayPaymentId = razorpayPaymentId;
    }

    public String getRazorpaySignature() {
        return razorpaySignature;
    }

    public void setRazorpaySignature(String razorpaySignature) {
        this.razorpaySignature = razorpaySignature;
    }

    public String getPaymentFailureReason() {
        return paymentFailureReason;
    }

    public void setPaymentFailureReason(String paymentFailureReason) {
        this.paymentFailureReason = paymentFailureReason;
    }

    public Instant getReservationExpiresAt() {
        return reservationExpiresAt;
    }

    public void setReservationExpiresAt(Instant value) {
        this.reservationExpiresAt = value;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant value) {
        this.createdAt = value;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant value) {
        this.updatedAt = value;
    }
}
