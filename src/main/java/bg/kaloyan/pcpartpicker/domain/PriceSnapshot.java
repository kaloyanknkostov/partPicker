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

import java.time.OffsetDateTime;

@Entity
@Table(name = "price_snapshots")
public class PriceSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private SourceType source;

    private Long priceBgnMinor;

    private Long priceEurMinor;

    @Column(nullable = false)
    private OffsetDateTime capturedAt = OffsetDateTime.now();

    protected PriceSnapshot() {
    }

    public PriceSnapshot(Product product, SourceType source, Long priceBgnMinor, Long priceEurMinor) {
        this.product = product;
        this.source = source;
        this.priceBgnMinor = priceBgnMinor;
        this.priceEurMinor = priceEurMinor;
    }
}
