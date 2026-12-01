package in.stonedelivery.product;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "agriculture_bookings")
public class AgricultureBooking {
    @Id private String id;
    private String orderId;
    private String cropId;
    private String cropName;
    private Integer quantityKg;
    private Long pricePaisePerKg;
    private Long totalPaise;
    private String customerName;
    private String contact;
    private String customerEmail;
    private String deliveryLocation;
    private String paymentStatus;
    private Instant createdAt;
    public AgricultureBooking() {}
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getOrderId(){return orderId;} public void setOrderId(String v){orderId=v;}
    public String getCropId(){return cropId;} public void setCropId(String v){cropId=v;}
    public String getCropName(){return cropName;} public void setCropName(String v){cropName=v;}
    public Integer getQuantityKg(){return quantityKg;} public void setQuantityKg(Integer v){quantityKg=v;}
    public Long getPricePaisePerKg(){return pricePaisePerKg;} public void setPricePaisePerKg(Long v){pricePaisePerKg=v;}
    public Long getTotalPaise(){return totalPaise;} public void setTotalPaise(Long v){totalPaise=v;}
    public String getCustomerName(){return customerName;} public void setCustomerName(String v){customerName=v;}
    public String getContact(){return contact;} public void setContact(String v){contact=v;}
    public String getCustomerEmail(){return customerEmail;} public void setCustomerEmail(String v){customerEmail=v;}
    public String getDeliveryLocation(){return deliveryLocation;} public void setDeliveryLocation(String v){deliveryLocation=v;}
    public String getPaymentStatus(){return paymentStatus;} public void setPaymentStatus(String v){paymentStatus=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
}