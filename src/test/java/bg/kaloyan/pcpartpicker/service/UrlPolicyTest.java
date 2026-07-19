package bg.kaloyan.pcpartpicker.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UrlPolicyTest {

    @Test
    void allowsOnlyAbsoluteHttpUrls() {
        assertThat(UrlPolicy.safeHttpUrl("https://example.com/product")).contains("https://example.com/product");
        assertThat(UrlPolicy.safeHttpUrl("http://example.com/image.png")).contains("http://example.com/image.png");

        assertThat(UrlPolicy.safeHttpUrl("javascript:alert(1)")).isEmpty();
        assertThat(UrlPolicy.safeHttpUrl("data:image/svg+xml,<svg></svg>")).isEmpty();
        assertThat(UrlPolicy.safeHttpUrl("//example.com/product")).isEmpty();
        assertThat(UrlPolicy.safeHttpUrl("/images/local.svg")).isEmpty();
        assertThat(UrlPolicy.safeHttpUrl("not a url")).isEmpty();
    }
}
