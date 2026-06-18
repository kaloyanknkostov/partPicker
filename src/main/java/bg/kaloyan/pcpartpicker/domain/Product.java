package bg.kaloyan.pcpartpicker.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Entity
@Table(name = "products", uniqueConstraints = @UniqueConstraint(name = "uk_products_source_key", columnNames = {"source", "source_product_id"}))
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private PartCategory category;

    @Column(nullable = false, length = 300)
    private String name;

    @Column(length = 120)
    private String manufacturer;

    @Column(length = 180)
    private String model;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private SourceType source;

    @Column(nullable = false, length = 180)
    private String sourceProductId;

    @Column(length = 800)
    private String sourceUrl;

    @Column(length = 800)
    private String imageUrl;

    private Long lowestPriceBgnMinor;

    private Long lowestPriceEurMinor;

    private BigDecimal rating;

    private Integer shopCount;

    private OffsetDateTime lastImportedAt;

    @Column(nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("specKey asc")
    private List<ProductSpec> specs = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("priceBgnMinor asc")
    private List<Offer> offers = new ArrayList<>();

    protected Product() {
    }

    public Product(PartCategory category, String name, SourceType source, String sourceProductId) {
        this.category = category;
        this.name = name;
        this.source = source;
        this.sourceProductId = sourceProductId;
    }

    public void updateCatalogData(
            String name,
            String manufacturer,
            String model,
            String sourceUrl,
            String imageUrl,
            BigDecimal rating,
            Integer shopCount,
            OffsetDateTime importedAt
    ) {
        this.name = name;
        this.manufacturer = manufacturer;
        this.model = model;
        this.sourceUrl = sourceUrl;
        this.imageUrl = imageUrl;
        this.rating = rating;
        this.shopCount = shopCount;
        this.lastImportedAt = importedAt;
        this.updatedAt = importedAt;
    }

    public void replaceSpecs(Map<String, String> replacementSpecs) {
        specs.removeIf(spec -> !replacementSpecs.containsKey(spec.getSpecKey())
                || replacementSpecs.get(spec.getSpecKey()) == null
                || replacementSpecs.get(spec.getSpecKey()).isBlank());

        replacementSpecs.forEach((key, value) -> {
            if (key != null && value != null && !value.isBlank()) {
                Optional<ProductSpec> existing = specs.stream()
                        .filter(s -> s.getSpecKey().equals(key))
                        .findFirst();
                if (existing.isPresent()) {
                    existing.get().setSpecValue(value);
                } else {
                    specs.add(new ProductSpec(this, key, value));
                }
            }
        });
    }

    public void replaceOffers(List<Offer> replacementOffers) {
        offers.clear();
        replacementOffers.forEach(offer -> {
            offer.attachTo(this);
            offers.add(offer);
        });
        refreshLowestPrices();
    }

    public void refreshLowestPrices() {
        this.lowestPriceBgnMinor = offers.stream()
                .map(Offer::getPriceBgnMinor)
                .filter(price -> price != null && price > 0)
                .min(Comparator.naturalOrder())
                .orElse(null);
        this.lowestPriceEurMinor = offers.stream()
                .map(Offer::getPriceEurMinor)
                .filter(price -> price != null && price > 0)
                .min(Comparator.naturalOrder())
                .orElse(null);
    }

    public Optional<String> specValue(String key) {
        return specs.stream()
                .filter(spec -> spec.getSpecKey().equals(key))
                .map(ProductSpec::getSpecValue)
                .findFirst();
    }

    public Map<String, String> specMap() {
        Map<String, String> map = new LinkedHashMap<>();
        specs.forEach(spec -> map.put(spec.getSpecKey(), spec.getSpecValue()));
        return map;
    }

    public String imageOrPlaceholder() {
        if (imageUrl != null && !imageUrl.isBlank()) {
            return imageUrl;
        }
        return category.placeholderImage();
    }

    public Long getId() {
        return id;
    }

    public PartCategory getCategory() {
        return category;
    }

    public String getName() {
        return name;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public String getModel() {
        return model;
    }

    public SourceType getSource() {
        return source;
    }

    public String getSourceProductId() {
        return sourceProductId;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public Long getLowestPriceBgnMinor() {
        return lowestPriceBgnMinor;
    }

    public Long getLowestPriceEurMinor() {
        return lowestPriceEurMinor;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public Integer getShopCount() {
        return shopCount;
    }

    public OffsetDateTime getLastImportedAt() {
        return lastImportedAt;
    }

    public List<ProductSpec> getSpecs() {
        return specs;
    }

    public List<Offer> getOffers() {
        return offers;
    }
}
