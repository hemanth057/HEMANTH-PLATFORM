
package in.stonedelivery.product;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "carts")
public class Cart {

    @Id
    private String id;

    private String userId;

    private List<CartItem> items = new ArrayList<>();

    private long totalPaise;

    // Tracks idempotent guest-cart merge requests.
    private List<String> appliedCartMerges = new ArrayList<>();

    public List<String> getAppliedCartMerges() { return appliedCartMerges; }
    public void setAppliedCartMerges(List<String> appliedCartMerges) {
        this.appliedCartMerges = appliedCartMerges;
    }

    public Cart() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }

    public long getTotalPaise() { return totalPaise; }
    public void setTotalPaise(long totalPaise) { this.totalPaise = totalPaise; }

    public static class CartItem {

        // PRODUCT or MOVIE_TICKET
        private String itemType = "PRODUCT";

        // Existing product fields
        private String productId;
        private String productName;
        private long pricePaise;
        private int quantity;
        private String imageUrl;

        // Movie ticket fields
        private String showId;
        private String movieTitle;
        private String city;
        private String theatre;
        private String screen;
        private String showDate;
        private String showTime;
        private List<String> selectedSeats = new ArrayList<>();

        public CartItem() {
        }

        public String getItemType() { return itemType; }
        public void setItemType(String itemType) { this.itemType = itemType; }

        public String getProductId() { return productId; }
        public void setProductId(String productId) { this.productId = productId; }

        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }

        public long getPricePaise() { return pricePaise; }
        public void setPricePaise(long pricePaise) { this.pricePaise = pricePaise; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }

        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

        public String getShowId() { return showId; }
        public void setShowId(String showId) { this.showId = showId; }

        public String getMovieTitle() { return movieTitle; }
        public void setMovieTitle(String movieTitle) { this.movieTitle = movieTitle; }

        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }

        public String getTheatre() { return theatre; }
        public void setTheatre(String theatre) { this.theatre = theatre; }

        public String getScreen() { return screen; }
        public void setScreen(String screen) { this.screen = screen; }

        public String getShowDate() { return showDate; }
        public void setShowDate(String showDate) { this.showDate = showDate; }

        public String getShowTime() { return showTime; }
        public void setShowTime(String showTime) { this.showTime = showTime; }

        public List<String> getSelectedSeats() { return selectedSeats; }
        public void setSelectedSeats(List<String> selectedSeats) {
            this.selectedSeats = selectedSeats;
        }
    }
}
