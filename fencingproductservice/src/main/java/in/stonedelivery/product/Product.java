
package in.stonedelivery.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Document(collection = "products")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Product {

    @Id
    private String id;

    private String name;
    private String description;
    private String sku;

    private String brand;
    private String manufacturer;
    private String modelNumber;

    private String category;
    private String subcategory;
    private String productType;

    private String unit;
    private String size;
    private String color;
    private String material;
    private String weight;
    private String dimensions;

    private String condition;
    private String warranty;
    private String countryOfOrigin;

    private List<String> bulletPoints = new ArrayList<>();
    private List<String> searchKeywords = new ArrayList<>();

    private Map<String, Object> specifications = new HashMap<>();

    /*
     * Product prices are stored in rupees.
     * Paise properties are retained for compatibility.
     */
    private double price;
    private double mrp;

    /*
     * Seller-uploaded product photographs.
     */
    private List<String> images = new ArrayList<>();

    /*
     * Actual 3D model asset.
     * Supported model formats are GLB and GLTF.
     * The upload controller must validate the file before
     * assigning this URL.
     */
    private String model3dUrl;

    /*
     * Actual 360-degree product photographs.
     * These are image URLs, not generated product images.
     */
    private List<String> gallery360Images = new ArrayList<>();

    /*
     * Inventory.
     */
    private int stock;
    private int minimumOrder = 1;

    /*
     * Inventory verification is controlled by backend workflows.
     * It must not be trusted from seller-submitted JSON.
     */
    private boolean inventoryVerified;

    private LocalDateTime inventoryVerifiedAt;

    private String inventorySource;

    /*
     * Supplier catalogue provenance.
     */
    private String supplierId;
    private String supplierSku;
    private String catalogueSource;
    private LocalDateTime supplierLastSyncedAt;

    /*
     * Product publication state.
     */
    private boolean active = true;
    private boolean featured;

    /*
     * Seller information.
     */
    private String sellerId;
    private String sellerName;
    private String sellerType;

    /*
     * Product location.
     */
    private String location;
    private String city;
    private String state;

    private Double latitude;
    private Double longitude;

    /*
     * Delivery information.
     */
    private boolean deliveryAvailable;
    private Integer estimatedDeliveryMinutes;
    private String deliveryArea;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Product() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String getModelNumber() {
        return modelNumber;
    }

    public void setModelNumber(String modelNumber) {
        this.modelNumber = modelNumber;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSubcategory() {
        return subcategory;
    }

    public void setSubcategory(String subcategory) {
        this.subcategory = subcategory;
    }

    public String getProductType() {
        return productType;
    }

    public void setProductType(String productType) {
        this.productType = productType;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public String getWeight() {
        return weight;
    }

    public void setWeight(String weight) {
        this.weight = weight;
    }

    public String getDimensions() {
        return dimensions;
    }

    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public String getWarranty() {
        return warranty;
    }

    public void setWarranty(String warranty) {
        this.warranty = warranty;
    }

    public String getCountryOfOrigin() {
        return countryOfOrigin;
    }

    public void setCountryOfOrigin(String countryOfOrigin) {
        this.countryOfOrigin = countryOfOrigin;
    }

    public List<String> getBulletPoints() {
        return bulletPoints;
    }

    public void setBulletPoints(List<String> bulletPoints) {
        this.bulletPoints = bulletPoints == null
                ? new ArrayList<>()
                : bulletPoints;
    }

    public List<String> getSearchKeywords() {
        return searchKeywords;
    }

    public void setSearchKeywords(List<String> searchKeywords) {
        this.searchKeywords = searchKeywords == null
                ? new ArrayList<>()
                : searchKeywords;
    }

    public Map<String, Object> getSpecifications() {
        return specifications;
    }

    public void setSpecifications(Map<String, Object> specifications) {
        this.specifications = specifications == null
                ? new HashMap<>()
                : specifications;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getMrp() {
        return mrp;
    }

    public void setMrp(double mrp) {
        this.mrp = mrp;
    }

    @JsonProperty("pricePaise")
    public long getPricePaise() {
        return Math.round(price * 100);
    }

    @JsonProperty("pricePaise")
    public void setPricePaise(long pricePaise) {
        this.price = pricePaise / 100.0;
    }

    @JsonProperty("mrpPaise")
    public long getMrpPaise() {
        return Math.round(mrp * 100);
    }

    @JsonProperty("mrpPaise")
    public void setMrpPaise(long mrpPaise) {
        this.mrp = mrpPaise / 100.0;
    }

    public List<String> getImages() {
        return images;
    }

    public void setImages(List<String> images) {
        this.images = images == null
                ? new ArrayList<>()
                : images;
    }

    /*
     * 3D model URL.
     * Read-only for incoming JSON requests.
     * Backend upload service can still call the setter.
     */
    @JsonProperty(access = Access.READ_ONLY)
    public String getModel3dUrl() {
        return model3dUrl;
    }

    public void setModel3dUrl(String model3dUrl) {
        this.model3dUrl = model3dUrl;
    }

    public List<String> getGallery360Images() {
        return gallery360Images;
    }

    public void setGallery360Images(List<String> gallery360Images) {
        this.gallery360Images = gallery360Images == null
                ? new ArrayList<>()
                : gallery360Images;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = Math.max(0, stock);
    }

    public int getMinimumOrder() {
        return minimumOrder;
    }

    public void setMinimumOrder(int minimumOrder) {
        this.minimumOrder = Math.max(1, minimumOrder);
    }

    public boolean isInventoryVerified() {
        return inventoryVerified;
    }

    public void setInventoryVerified(boolean inventoryVerified) {
        this.inventoryVerified = inventoryVerified;
    }

    public LocalDateTime getInventoryVerifiedAt() {
        return inventoryVerifiedAt;
    }

    public void setInventoryVerifiedAt(
            LocalDateTime inventoryVerifiedAt) {
        this.inventoryVerifiedAt = inventoryVerifiedAt;
    }

    public String getInventorySource() {
        return inventorySource;
    }

    public void setInventorySource(String inventorySource) {
        this.inventorySource = inventorySource;
    }

    public String getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(String supplierId) {
        this.supplierId = supplierId;
    }

    public String getSupplierSku() {
        return supplierSku;
    }

    public void setSupplierSku(String supplierSku) {
        this.supplierSku = supplierSku;
    }

    public String getCatalogueSource() {
        return catalogueSource;
    }

    public void setCatalogueSource(String catalogueSource) {
        this.catalogueSource = catalogueSource;
    }

    public LocalDateTime getSupplierLastSyncedAt() {
        return supplierLastSyncedAt;
    }

    public void setSupplierLastSyncedAt(
            LocalDateTime supplierLastSyncedAt) {
        this.supplierLastSyncedAt = supplierLastSyncedAt;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    public String getSellerId() {
        return sellerId;
    }

    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    public String getSellerName() {
        return sellerName;
    }

    public void setSellerName(String sellerName) {
        this.sellerName = sellerName;
    }

    public String getSellerType() {
        return sellerType;
    }

    public void setSellerType(String sellerType) {
        this.sellerType = sellerType;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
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

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public boolean isDeliveryAvailable() {
        return deliveryAvailable;
    }

    public void setDeliveryAvailable(boolean deliveryAvailable) {
        this.deliveryAvailable = deliveryAvailable;
    }

    public Integer getEstimatedDeliveryMinutes() {
        return estimatedDeliveryMinutes;
    }

    public void setEstimatedDeliveryMinutes(
            Integer estimatedDeliveryMinutes) {
        this.estimatedDeliveryMinutes = estimatedDeliveryMinutes;
    }

    public String getDeliveryArea() {
        return deliveryArea;
    }

    public void setDeliveryArea(String deliveryArea) {
        this.deliveryArea = deliveryArea;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
