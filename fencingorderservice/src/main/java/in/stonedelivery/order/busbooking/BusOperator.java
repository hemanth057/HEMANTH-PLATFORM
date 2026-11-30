
package in.stonedelivery.order.busbooking;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "bus_operators")
public class BusOperator {

    @Id
    private String id;

    private String ownerName;
    private String businessName;
    private String email;
    private String phone;

    private String registrationNumber;
    private String address;
    private String city;
    private String state;

    // PENDING, APPROVED, REJECTED
    private String approvalStatus = "PENDING";

    private boolean active = true;

    private String adminRemarks;

    private Instant createdAt;
    private Instant updatedAt;
    private Instant approvedAt;

    public BusOperator() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String value) { this.ownerName = value; }

    public String getBusinessName() { return businessName; }
    public void setBusinessName(String value) { this.businessName = value; }

    public String getEmail() { return email; }
    public void setEmail(String value) { this.email = value; }

    public String getPhone() { return phone; }
    public void setPhone(String value) { this.phone = value; }

    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String value) { this.registrationNumber = value; }

    public String getAddress() { return address; }
    public void setAddress(String value) { this.address = value; }

    public String getCity() { return city; }
    public void setCity(String value) { this.city = value; }

    public String getState() { return state; }
    public void setState(String value) { this.state = value; }

    public String getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(String value) { this.approvalStatus = value; }

    public boolean isActive() { return active; }
    public void setActive(boolean value) { this.active = value; }

    public String getAdminRemarks() { return adminRemarks; }
    public void setAdminRemarks(String value) { this.adminRemarks = value; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant value) { this.createdAt = value; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant value) { this.updatedAt = value; }

    public Instant getApprovedAt() { return approvedAt; }
    public void setApprovedAt(Instant value) { this.approvedAt = value; }
}
