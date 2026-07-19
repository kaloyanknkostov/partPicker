package bg.kaloyan.pcpartpicker.domain;

import bg.kaloyan.pcpartpicker.service.UrlPolicy;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.Optional;

@Entity
@Table(name = "offers")
public class Offer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;

    @Column(length = 300)
    private String title;

    private Long priceBgnMinor;

    private Long priceEurMinor;

    @Column(length = 160)
    private String availability;

    @Column(length = 220)
    private String deliveryInfo;

    @Column(length = 900)
    private String offerUrl;

    @Column(nullable = false)
    private OffsetDateTime lastSeenAt = OffsetDateTime.now();

    protected Offer() {
    }

    public Offer(Merchant merchant, String title, Long priceBgnMinor, Long priceEurMinor, String availability, String deliveryInfo, String offerUrl) {
        this.merchant = merchant;
        this.title = title;
        this.priceBgnMinor = priceBgnMinor;
        this.priceEurMinor = priceEurMinor;
        this.availability = availability;
        this.deliveryInfo = deliveryInfo;
        this.offerUrl = offerUrl;
    }

    void attachTo(Product product) {
        this.product = product;
    }

    void updateFrom(Offer other) {
        this.merchant = other.merchant;
        this.title = other.title;
        this.priceBgnMinor = other.priceBgnMinor;
        this.priceEurMinor = other.priceEurMinor;
        this.availability = other.availability;
        this.deliveryInfo = other.deliveryInfo;
        this.offerUrl = other.offerUrl;
        this.lastSeenAt = OffsetDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public Merchant getMerchant() {
        return merchant;
    }

    public String getTitle() {
        return title;
    }

    public Long getPriceBgnMinor() {
        return priceBgnMinor;
    }

    public Long getPriceEurMinor() {
        return priceEurMinor;
    }

    public String getAvailability() {
        return availability;
    }

    public String getDeliveryInfo() {
        return deliveryInfo;
    }

    public String getOfferUrl() {
        return offerUrl;
    }

    public Optional<String> safeOfferUrl() {
        return UrlPolicy.safeHttpUrl(offerUrl);
    }

    public OffsetDateTime getLastSeenAt() {
        return lastSeenAt;
    }
}
