
package in.stonedelivery.order.busbooking;

import java.util.List;

public class BusSeatLayoutResponse {

    private String tripId;
    private String layoutType;
    private String inventoryMode;
    private List<BusSeatView> seats;

    public BusSeatLayoutResponse() {
    }

    public BusSeatLayoutResponse(
            String tripId,
            String layoutType,
            String inventoryMode,
            List<BusSeatView> seats) {

        this.tripId = tripId;
        this.layoutType = layoutType;
        this.inventoryMode = inventoryMode;
        this.seats = seats;
    }

    public String getTripId() { return tripId; }
    public String getLayoutType() { return layoutType; }
    public String getInventoryMode() { return inventoryMode; }
    public List<BusSeatView> getSeats() { return seats; }
}
