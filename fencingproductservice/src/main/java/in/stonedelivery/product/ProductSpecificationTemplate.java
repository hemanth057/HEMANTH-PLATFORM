package in.stonedelivery.product;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "product_specification_templates")
public class ProductSpecificationTemplate {

    @Id
    private String id;

    /*
     * Top-level marketplace category.
     *
     * Example:
     * construction-fencing
     * agriculture-farm-produce
     * furniture-home
     */
    private String categorySlug;

    /*
     * Marketplace subcategory.
     *
     * Example:
     * fencing-stones
     * tomatoes
     * paddy
     * sofas
     */
    private String subcategorySlug;

    /*
     * Optional product type.
     *
     * Example:
     * fencing-stone
     * tomato
     * paddy
     * sofa
     * car
     */
    private String productType;

    /*
     * Human-readable name shown to admin/seller.
     */
    private String name;

    /*
     * Whether this specification template is currently active.
     */
    private boolean active = true;

    /*
     * Fields required/available for products in this category.
     */
    private List<SpecificationField> fields = new ArrayList<>();

    private Instant createdAt;

    private Instant updatedAt;

    public ProductSpecificationTemplate() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCategorySlug() {
        return categorySlug;
    }

    public void setCategorySlug(String categorySlug) {
        this.categorySlug = categorySlug;
    }

    public String getSubcategorySlug() {
        return subcategorySlug;
    }

    public void setSubcategorySlug(String subcategorySlug) {
        this.subcategorySlug = subcategorySlug;
    }

    public String getProductType() {
        return productType;
    }

    public void setProductType(String productType) {
        this.productType = productType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public List<SpecificationField> getFields() {
        return fields;
    }

    public void setFields(List<SpecificationField> fields) {
        this.fields = fields;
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

    /*
     * Embedded specification field.
     *
     * MongoDB stores these fields inside the template document.
     */
    public static class SpecificationField {

        /*
         * Machine-readable field name.
         *
         * Examples:
         * height
         * weight
         * variety
         * harvestDate
         * material
         */
        private String key;

        /*
         * Human-readable label.
         *
         * Examples:
         * Height
         * Weight
         * Variety
         * Harvest Date
         * Material
         */
        private String label;

        /*
         * Data type.
         *
         * Supported values will be:
         *
         * text
         * number
         * decimal
         * date
         * boolean
         * select
         */
        private String type;

        /*
         * Unit displayed to the user.
         *
         * Examples:
         * cm
         * kg
         * tonne
         * km
         * years
         */
        private String unit;

        /*
         * Whether seller must provide this value.
         */
        private boolean required;

        /*
         * Whether customers should see this field.
         */
        private boolean customerVisible = true;

        /*
         * Options used for SELECT fields.
         *
         * Example:
         *
         * ["Red", "Yellow", "Green"]
         */
        private List<String> options = new ArrayList<>();

        /*
         * Display order on product page.
         */
        private int displayOrder;

        public SpecificationField() {
        }

        public String getKey() {
            return key;
        }

        public void setKey(String key) {
            this.key = key;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getUnit() {
            return unit;
        }

        public void setUnit(String unit) {
            this.unit = unit;
        }

        public boolean isRequired() {
            return required;
        }

        public void setRequired(boolean required) {
            this.required = required;
        }

        public boolean isCustomerVisible() {
            return customerVisible;
        }

        public void setCustomerVisible(boolean customerVisible) {
            this.customerVisible = customerVisible;
        }

        public List<String> getOptions() {
            return options;
        }

        public void setOptions(List<String> options) {
            this.options = options;
        }

        public int getDisplayOrder() {
            return displayOrder;
        }

        public void setDisplayOrder(int displayOrder) {
            this.displayOrder = displayOrder;
        }
    }
}