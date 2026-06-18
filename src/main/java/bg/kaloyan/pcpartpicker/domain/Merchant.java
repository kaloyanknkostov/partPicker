package bg.kaloyan.pcpartpicker.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.OffsetDateTime;

@Entity
@Table(name = "merchants", uniqueConstraints = @UniqueConstraint(name = "uk_merchants_source_name", columnNames = {"source", "name"}))
public class Merchant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private SourceType source;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(length = 600)
    private String websiteUrl;

    @Column(nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    protected Merchant() {
    }

    public Merchant(SourceType source, String name, String websiteUrl) {
        this.source = source;
        this.name = name;
        this.websiteUrl = websiteUrl;
    }

    public Long getId() {
        return id;
    }

    public SourceType getSource() {
        return source;
    }

    public String getName() {
        return name;
    }

    public String getWebsiteUrl() {
        return websiteUrl;
    }

    public void updateWebsiteUrl(String websiteUrl) {
        if (websiteUrl != null && !websiteUrl.isBlank()) {
            this.websiteUrl = websiteUrl;
        }
    }
}
