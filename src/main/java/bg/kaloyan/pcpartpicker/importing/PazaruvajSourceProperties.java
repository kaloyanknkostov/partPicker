package bg.kaloyan.pcpartpicker.importing;

import bg.kaloyan.pcpartpicker.domain.PartCategory;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.util.EnumMap;
import java.util.Map;

@Validated
@ConfigurationProperties(prefix = "app.sources.pazaruvaj")
public class PazaruvajSourceProperties {

    private Duration timeout = Duration.ofSeconds(8);

    private Duration delay = Duration.ofSeconds(2);

    @NotBlank
    private String userAgent = "PcPartPickerBGPortfolio/1.0";

    private Map<PartCategory, String> categoryUrls = new EnumMap<>(PartCategory.class);

    public Duration getTimeout() {
        return timeout;
    }

    public void setTimeout(Duration timeout) {
        this.timeout = timeout;
    }

    public Duration getDelay() {
        return delay;
    }

    public void setDelay(Duration delay) {
        this.delay = delay;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public Map<PartCategory, String> getCategoryUrls() {
        return categoryUrls;
    }

    public void setCategoryUrls(Map<PartCategory, String> categoryUrls) {
        this.categoryUrls = categoryUrls;
    }
}
