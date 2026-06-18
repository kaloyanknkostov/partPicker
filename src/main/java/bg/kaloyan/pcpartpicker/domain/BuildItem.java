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

    @Column(nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    protected BuildItem() {
    }

    public BuildItem(PcBuild build, PartCategory category, Product product) {
        this.build = build;
        this.category = category;
        this.product = product;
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

    void replaceProduct(Product product) {
        this.product = product;
    }
}
