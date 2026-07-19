package bg.kaloyan.pcpartpicker.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.OffsetDateTime;

@Entity
@Table(name = "build_items", uniqueConstraints = @UniqueConstraint(name = "uk_build_items_single_category", columnNames = {"build_id", "category"}))
public class BuildItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "build_id", nullable = false)
    private PcBuild build;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private PartCategory category;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "offer_id")
    private Offer preferredOffer;

    @Column(nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    protected BuildItem() {
    }

    public BuildItem(PcBuild build, PartCategory category, Product product) {
        this(build, category, product, null);
    }

    public BuildItem(PcBuild build, PartCategory category, Product product, Offer preferredOffer) {
        this.build = build;
        this.category = category;
        this.product = product;
        this.preferredOffer = preferredOffer;
    }

    public Long getId() {
        return id;
    }

    public PartCategory getCategory() {
        return category;
    }

    public Product getProduct() {
        return product;
    }

    public Offer getPreferredOffer() {
        return preferredOffer;
    }

    public Long priceBgnMinor() {
        return preferredOffer != null && preferredOffer.getPriceBgnMinor() != null
                ? preferredOffer.getPriceBgnMinor()
                : product.getLowestPriceBgnMinor();
    }

    public Long priceEurMinor() {
        return preferredOffer != null && preferredOffer.getPriceEurMinor() != null
                ? preferredOffer.getPriceEurMinor()
                : product.getLowestPriceEurMinor();
    }

    void replaceProduct(Product product) {
        replaceProduct(product, null);
    }

    void replaceProduct(Product product, Offer preferredOffer) {
        this.product = product;
        this.preferredOffer = preferredOffer;
    }
}
