package bg.kaloyan.pcpartpicker.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

@Entity
@Table(name = "import_runs")
public class ImportRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private SourceType source;

    @Enumerated(EnumType.STRING)
    @Column(length = 40)
    private PartCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private ImportStatus status;

    @Column(nullable = false)
    private int requestedLimit;

    @Column(nullable = false)
    private int processedCount;

    @Column(nullable = false)
    private int createdCount;

    @Column(nullable = false)
    private int updatedCount;

    @Column(nullable = false)
    private int failedCount;

    @Column(columnDefinition = "text")
    private String message;

    @Column(nullable = false)
    private OffsetDateTime startedAt = OffsetDateTime.now();

    private OffsetDateTime finishedAt;

    protected ImportRun() {
    }

    public ImportRun(SourceType source, PartCategory category, int requestedLimit) {
        this.source = source;
        this.category = category;
        this.requestedLimit = requestedLimit;
        this.status = ImportStatus.RUNNING;
    }

    public void finish(ImportStatus status, int processedCount, int createdCount, int updatedCount, int failedCount, String message) {
        this.status = status;
        this.processedCount = processedCount;
        this.createdCount = createdCount;
        this.updatedCount = updatedCount;
        this.failedCount = failedCount;
        this.message = message;
        this.finishedAt = OffsetDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public SourceType getSource() {
        return source;
    }

    public PartCategory getCategory() {
        return category;
    }

    public ImportStatus getStatus() {
        return status;
    }

    public int getRequestedLimit() {
        return requestedLimit;
    }

    public int getProcessedCount() {
        return processedCount;
    }

    public int getCreatedCount() {
        return createdCount;
    }

    public int getUpdatedCount() {
        return updatedCount;
    }

    public int getFailedCount() {
        return failedCount;
    }

    public String getMessage() {
        return message;
    }

    public OffsetDateTime getStartedAt() {
        return startedAt;
    }

    public OffsetDateTime getFinishedAt() {
        return finishedAt;
    }
}
